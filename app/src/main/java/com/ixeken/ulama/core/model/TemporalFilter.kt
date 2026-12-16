package com.ixeken.ulama.core.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.ixeken.ulama.R

/**
 * Modelo inmutable para los tres filtros temporales de partidos.
 * Asocia cada estado con su texto en strings.xml y su vector Material Symbols Rounded Fill 1
 * alternando siluetas distintas entre pestañas adyacentes para mantener legibilidad a 16dp.
 */
@Immutable
enum class TemporalFilter(
    @param:StringRes val titleRes: Int,
    @param:DrawableRes val iconRes: Int
) {
    PAST(R.string.tab_past, R.drawable.ic_history),
    TODAY(R.string.tab_today, R.drawable.ic_today),
    UPCOMING(R.string.tab_upcoming, R.drawable.ic_schedule)
}
