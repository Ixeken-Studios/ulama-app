package com.ixeken.ulama.core.network

import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger

/**
 * Interceptor de respaldo automatico entre los hosts publicos de la API de ESPN.
 *
 * Se decidio rotar de forma transparente entre site.web.api.espn.com y site.api.espn.com
 * dentro de OkHttp para proteger la longevidad de la app ante bloqueos de borde como 403
 * de Akamai o caidas temporales sin duplicar logica en repositorios ni emitir parches.
 */
class EspnHostFallbackInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val requestHost = original.url.host
        if (requestHost !in ESPN_HOSTS) {
            return chain.proceed(original)
        }

        val startIndex = activeHostIndex.get()
        // Las sondas offline a disco solo reescriben al host activo sin reintentar contra la red.
        if (original.cacheControl.onlyIfCached) {
            return chain.proceed(rewriteHost(original, ESPN_HOSTS[startIndex]))
        }

        var lastException: IOException? = null
        for (offset in ESPN_HOSTS.indices) {
            val candidateIndex = (startIndex + offset) % ESPN_HOSTS.size
            val attempt = rewriteHost(original, ESPN_HOSTS[candidateIndex])
            val isLastAttempt = offset == ESPN_HOSTS.lastIndex

            try {
                val response = chain.proceed(attempt)
                val shouldFallback = response.code == 403 || response.code == 429 || response.code >= 500
                if (!shouldFallback || isLastAttempt) {
                    if (response.isSuccessful) {
                        activeHostIndex.set(candidateIndex)
                    }
                    return response
                }
                response.close()
            } catch (e: IOException) {
                if (chain.call().isCanceled() || isLastAttempt) {
                    throw e
                }
                lastException = e
            }
        }

        throw lastException ?: IOException("Todos los hosts de ESPN fallaron")
    }

    private fun rewriteHost(request: Request, targetHost: String): Request {
        if (request.url.host == targetHost) return request
        return request.newBuilder()
            .url(request.url.newBuilder().host(targetHost).build())
            .build()
    }

    companion object {
        // ponytail: lista fija de 2 hosts publicos; ampliar solo si ESPN incorpora un tercer espejo oficial.
        internal val ESPN_HOSTS = listOf(
            "site.web.api.espn.com",
            "site.api.espn.com"
        )

        private val activeHostIndex = AtomicInteger(0)

        /**
         * Restablece el host activo inicial para aislar el estado entre pruebas unitarias.
         */
        internal fun resetActiveHostForTest() {
            activeHostIndex.set(0)
        }
    }
}
