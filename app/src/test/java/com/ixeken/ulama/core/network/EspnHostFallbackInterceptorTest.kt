package com.ixeken.ulama.core.network

import okhttp3.CacheControl
import okhttp3.Call
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.lang.reflect.Proxy

/**
 * Pruebas unitarias para validar la rotacion automatica de hosts de ESPN ante bloqueos 403
 * o fallos de red, la memoria del host sano en sesion y la omision de reintentos en sondas offline.
 */
class EspnHostFallbackInterceptorTest {

    @Before
    fun setUp() {
        EspnHostFallbackInterceptor.resetActiveHostForTest()
    }

    private fun fakeCall(canceled: Boolean): Call = Proxy.newProxyInstance(
        Call::class.java.classLoader,
        arrayOf(Call::class.java)
    ) { _, method, _ ->
        when (method.name) {
            "isCanceled" -> canceled
            else -> throw UnsupportedOperationException("Metodo de Call no soportado: ${method.name}")
        }
    } as Call

    private fun fakeChain(
        initialRequest: Request,
        requestedUrls: MutableList<String>,
        canceled: Boolean = false,
        respond: (Request) -> Response
    ): Interceptor.Chain {
        var currentRequest = initialRequest
        val call = fakeCall(canceled)
        return Proxy.newProxyInstance(
            Interceptor.Chain::class.java.classLoader,
            arrayOf(Interceptor.Chain::class.java)
        ) { _, method, args ->
            when (method.name) {
                "request" -> currentRequest
                "call" -> call
                "proceed" -> {
                    currentRequest = args[0] as Request
                    requestedUrls.add(currentRequest.url.toString())
                    respond(currentRequest)
                }
                else -> throw UnsupportedOperationException("Metodo no soportado en prueba: ${method.name}")
            }
        } as Interceptor.Chain
    }

    private fun buildResponse(request: Request, code: Int, body: String = "{}"): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_2)
            .code(code)
            .message(if (code == 200) "OK" else "Error")
            .body(body.toResponseBody())
            .build()

    @Test
    fun interceptor_rotatesToBackupHostOn403_andKeepsHealthyHostActive() {
        val interceptor = EspnHostFallbackInterceptor()
        val requestedUrls = mutableListOf<String>()
        val respond: (Request) -> Response = { request ->
            if (request.url.host == "site.web.api.espn.com") {
                buildResponse(request, 403, "Access Denied")
            } else {
                buildResponse(request, 200, "{\"ok\":true}")
            }
        }

        val initial = Request.Builder()
            .url("https://site.web.api.espn.com/apis/site/v2/sports/soccer/eng.1/scoreboard")
            .build()

        val first = interceptor.intercept(fakeChain(initial, requestedUrls, respond = respond))
        assertEquals(200, first.code)
        assertEquals(
            listOf(
                "https://site.web.api.espn.com/apis/site/v2/sports/soccer/eng.1/scoreboard",
                "https://site.api.espn.com/apis/site/v2/sports/soccer/eng.1/scoreboard"
            ),
            requestedUrls
        )

        // La segunda peticion debe ir directo al host que respondio 200 sin volver a chocar con el 403.
        val secondReq = Request.Builder()
            .url("https://site.web.api.espn.com/apis/v2/sports/soccer/mex.1/standings")
            .build()
        val second = interceptor.intercept(fakeChain(secondReq, requestedUrls, respond = respond))
        assertEquals(200, second.code)
        assertEquals(3, requestedUrls.size)
        assertEquals(
            "https://site.api.espn.com/apis/v2/sports/soccer/mex.1/standings",
            requestedUrls[2]
        )
    }

    @Test
    fun interceptor_rotatesToBackupHostOnIOException() {
        val interceptor = EspnHostFallbackInterceptor()
        val requestedUrls = mutableListOf<String>()
        val initial = Request.Builder()
            .url("https://site.web.api.espn.com/apis/site/v2/sports/soccer/esp.1/scoreboard?dates=20261202")
            .build()

        val response = interceptor.intercept(
            fakeChain(initial, requestedUrls) { request ->
                if (request.url.host == "site.web.api.espn.com") {
                    throw IOException("Timeout de red simulado")
                }
                buildResponse(request, 200)
            }
        )

        assertEquals(200, response.code)
        assertEquals(
            listOf(
                "https://site.web.api.espn.com/apis/site/v2/sports/soccer/esp.1/scoreboard?dates=20261202",
                "https://site.api.espn.com/apis/site/v2/sports/soccer/esp.1/scoreboard?dates=20261202"
            ),
            requestedUrls
        )
    }

    @Test
    fun interceptor_doesNotFallbackOn404OrOnlyIfCachedOrExternalHost() {
        val interceptor = EspnHostFallbackInterceptor()
        val requestedUrls = mutableListOf<String>()

        val notFoundReq = Request.Builder()
            .url("https://site.web.api.espn.com/apis/site/v2/sports/soccer/eng.1/summary?event=0")
            .build()
        val notFoundRes = interceptor.intercept(
            fakeChain(notFoundReq, requestedUrls) { buildResponse(it, 404) }
        )
        assertEquals(404, notFoundRes.code)

        val offlineReq = Request.Builder()
            .url("https://site.web.api.espn.com/apis/site/v2/sports/soccer/eng.1/scoreboard")
            .cacheControl(CacheControl.FORCE_CACHE)
            .build()
        val offlineRes = interceptor.intercept(
            fakeChain(offlineReq, requestedUrls) { buildResponse(it, 504) }
        )
        assertEquals(504, offlineRes.code)

        val cdnReq = Request.Builder()
            .url("https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/23.png&w=128&h=128")
            .build()
        val cdnRes = interceptor.intercept(
            fakeChain(cdnReq, requestedUrls) { buildResponse(it, 403) }
        )
        assertEquals(403, cdnRes.code)
        assertEquals(3, requestedUrls.size)
    }
}
