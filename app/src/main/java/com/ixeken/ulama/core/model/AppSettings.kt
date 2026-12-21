package com.ixeken.ulama.core.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.ixeken.ulama.R

/**
 * Modos de visualizacion para el tema oscuro de la aplicacion.
 */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    AMOLED
}

/**
 * Paleta de colores aplicada a los componentes visuales.
 * El orden coincide con la cuadricula 5x2 de Apariencia.
 */
enum class ColorPalette(
    @param:StringRes val labelRes: Int,
    @param:StringRes val descriptionRes: Int,
    val isMonochrome: Boolean = false
) {
    DYNAMIC(
        labelRes = R.string.settings_color_palette_dynamic,
        descriptionRes = R.string.settings_color_palette_dynamic_desc
    ),
    ULAMA(
        labelRes = R.string.settings_color_palette_ulama,
        descriptionRes = R.string.settings_color_palette_ulama_desc
    ),
    MONOCHROME(
        labelRes = R.string.settings_color_palette_monochrome,
        descriptionRes = R.string.settings_color_palette_monochrome_desc,
        isMonochrome = true
    ),
    PURPLE(
        labelRes = R.string.settings_color_palette_purple,
        descriptionRes = R.string.settings_color_palette_purple_desc
    ),
    BLUE(
        labelRes = R.string.settings_color_palette_blue,
        descriptionRes = R.string.settings_color_palette_blue_desc
    ),
    AMBER(
        labelRes = R.string.settings_color_palette_amber,
        descriptionRes = R.string.settings_color_palette_amber_desc
    ),
    TERRACOTTA(
        labelRes = R.string.settings_color_palette_terracotta,
        descriptionRes = R.string.settings_color_palette_terracotta_desc
    ),
    TEAL(
        labelRes = R.string.settings_color_palette_teal,
        descriptionRes = R.string.settings_color_palette_teal_desc
    ),
    RASPBERRY(
        labelRes = R.string.settings_color_palette_raspberry,
        descriptionRes = R.string.settings_color_palette_raspberry_desc
    ),
    WINE(
        labelRes = R.string.settings_color_palette_wine,
        descriptionRes = R.string.settings_color_palette_wine_desc
    )
}

/**
 * Algoritmo de generacion de esquema tonal Material 3 (DynamicScheme).
 */
enum class ColorSchemeStyle(
    @param:StringRes val labelRes: Int,
    @param:StringRes val descriptionRes: Int
) {
    TONAL_SPOT(
        labelRes = R.string.settings_color_scheme_tonal,
        descriptionRes = R.string.settings_color_scheme_tonal_desc
    ),
    VIBRANT(
        labelRes = R.string.settings_color_scheme_vibrant,
        descriptionRes = R.string.settings_color_scheme_vibrant_desc
    ),
    EXPRESSIVE(
        labelRes = R.string.settings_color_scheme_expressive,
        descriptionRes = R.string.settings_color_scheme_expressive_desc
    ),
    NEUTRAL(
        labelRes = R.string.settings_color_scheme_neutral,
        descriptionRes = R.string.settings_color_scheme_neutral_desc
    ),
    FIDELITY(
        labelRes = R.string.settings_color_scheme_fidelity,
        descriptionRes = R.string.settings_color_scheme_fidelity_desc
    ),
    CONTENT(
        labelRes = R.string.settings_color_scheme_content,
        descriptionRes = R.string.settings_color_scheme_content_desc
    ),
    RAINBOW(
        labelRes = R.string.settings_color_scheme_rainbow,
        descriptionRes = R.string.settings_color_scheme_rainbow_desc
    ),
    FRUIT_SALAD(
        labelRes = R.string.settings_color_scheme_fruit_salad,
        descriptionRes = R.string.settings_color_scheme_fruit_salad_desc
    )
}

/**
 * Nivel de contraste tonal HCT definido por Material 3 sin alterar grosores de borde.
 */
enum class ContrastLevel(
    val value: Double,
    @param:StringRes val labelRes: Int
) {
    STANDARD(0.0, R.string.settings_contrast_standard),
    MEDIUM(0.5, R.string.settings_contrast_medium),
    HIGH(1.0, R.string.settings_contrast_high)
}

/**
 * Estilo de transicion fisica para componentes animados.
 */
enum class MotionStyle {
    EXPRESSIVE,
    STANDARD
}

/**
 * Idioma configurado para los textos de la aplicacion.
 * Permite alternar entre el idioma del sistema o forzar espanol o ingles de forma explicita.
 *
 * @param nativeName Nombre del idioma en su lengua original para encabezados directos.
 * @param localizedNameRes Recurso de cadena que traduce el nombre del idioma al idioma activo.
 * @param descriptionRes Recurso de cadena explicativo opcional para opciones como la del sistema.
 */
enum class AppLanguage(
    val nativeName: String? = null,
    @param:StringRes val localizedNameRes: Int,
    @param:StringRes val descriptionRes: Int? = null
) {
    SYSTEM(
        nativeName = null,
        localizedNameRes = R.string.settings_language_system,
        descriptionRes = R.string.settings_language_system_desc
    ),
    SPANISH(
        nativeName = "Español",
        localizedNameRes = R.string.settings_language_es
    ),
    ENGLISH(
        nativeName = "English",
        localizedNameRes = R.string.settings_language_en
    );
}

/**
 * Estado inmutable de las preferencias de usuario de la aplicacion.
 */
@Immutable
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val colorPalette: ColorPalette = ColorPalette.DYNAMIC,
    val colorSchemeStyle: ColorSchemeStyle = ColorSchemeStyle.TONAL_SPOT,
    val contrastLevel: ContrastLevel = ContrastLevel.STANDARD,
    val motionStyle: MotionStyle = MotionStyle.EXPRESSIVE,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    val notificationLeadMinutes: Int = DEFAULT_NOTIFICATION_LEAD_MINUTES,
    val autoFollowFavorites: Boolean = false,
    val dataSaverMode: Boolean = false,
    val controlCenterEnabled: Boolean = false,
    val controlCenterTiles: List<ControlCenterTileConfig> = defaultControlCenterTiles(),
    val checkUpdatesOnStart: Boolean = false,
    val lastKnownVersion: String = "",
    val hasCompletedOnboarding: Boolean = false
) {
    companion object {
        const val DEFAULT_NOTIFICATION_LEAD_MINUTES = 5
    }
}
