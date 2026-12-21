package com.ixeken.ulama.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Nivel 1: Tokens primitivos de la paleta oficial de Ulama.
 * Valores hexadecimales puros e inmutables definidos en la regla de marca.
 */
val DarkGreen = Color(0xFF386641)
val Green = Color(0xFF6A994E)
val LightGreen = Color(0xFFA7C957)
val Red = Color(0xFFBC4749)
val LightRed = Color(0xFFFB6B6E)
val VanillaWhite = Color(0xFFF2E8CF)
val LightVanilla = Color(0xFFF9F2E1)
val CharcoalBlack = Color(0xFF1F1F1F)

/**
 * Nivel 1: Tonos primitivos de acento y soporte derivados para Material 3 Expressive.
 * Los rojos se restringen exclusivamente a semantica de error, cierre y alertas destructivas.
 */
// Acentos primarios y contenedores
val DeepForestGreen = Color(0xFF142E1B)
val SoftPastelGreen = Color(0xFFCBE8B8)
val PalePrimaryContainer = Color(0xFFD7EDC5)

// Acentos secundarios sobrios (Salvia mesoamericano)
val SageGreen = Color(0xFF5A784C)
val PaleSageContainer = Color(0xFFDCE8D4)
val DeepSageContainer = Color(0xFF283822)
val DarkSageText = Color(0xFF162512)
val LightSageText = Color(0xFFDEECD5)

// Acentos terciarios organicos (Oliva tostado y cantera calida)
val WarmOlive = Color(0xFF5C6343)
val PaleOlive = Color(0xFFC4CC9E)
val PaleOliveContainer = Color(0xFFE2E7C4)
val DeepOliveContainer = Color(0xFF3A4124)
val DarkOliveText = Color(0xFF192008)
val LightOliveText = Color(0xFFE4E9C6)

// Tonos semanticos de error (Derivados estrictamente de Red y LightRed)
val DeepRed = Color(0xFF410006)
val PaleRedContainer = Color(0xFFFFDAD9)
val DarkRedContainer = Color(0xFF731A1E)
val DarkRedText = Color(0xFF5C1518)
val CrispWhite = Color(0xFFFFFFFF)

/**
 * Nivel 1: Escala tonal M3 Expressive para superficies en Modo Claro.
 * Construida sobre la base calida de VanillaWhite y LightVanilla.
 */
val LightSurfaceDim = Color(0xFFE5DCBE)
val LightSurfaceBright = Color(0xFFFAF4E5)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFF9F2E1)
val LightSurfaceContainer = Color(0xFFFAF7EE)
val LightCardSurface = Color(0xFFFAF7EE)
val LightSurfaceContainerHigh = Color(0xFFECE2CA)
val LightSurfaceContainerHighest = Color(0xFFE5DBBF)
val LightSurfaceVariant = Color(0xFFE8DECA)
val LightOnSurfaceVariant = Color(0xFF4B473D)
val LightOutline = Color(0xFF7C776B)
val LightOutlineBorder = Color(0xFFD8CCAF)
val LightGreenBorder = Color(0xFF9FB796)

/**
 * Nivel 1: Escala tonal M3 Expressive para superficies en Modo Oscuro.
 * Construida sobre el carbon verdoso DarkBackground sin tonos violetas genericos.
 */
val DarkBackground = Color(0xFF111612)
val DarkSurfaceDim = Color(0xFF0E130F)
val DarkSurfaceBright = Color(0xFF343C35)
val DarkSurfaceContainerLowest = Color(0xFF0B0E0C)
val DarkSurfaceContainerLow = Color(0xFF171E19)
val DarkSurfaceContainer = Color(0xFF1A241D)
val DarkSurfaceContainerHigh = Color(0xFF242C27)
val DarkSurfaceContainerHighest = Color(0xFF2E3831)
val DarkSurfaceVariant = Color(0xFF242D26)
val DarkOnSurfaceVariant = Color(0xFFA6B2A5)
val DarkOutline = Color(0xFF8A9788)
val DarkOutlineBorder = Color(0xFF2E3E32)
val DarkGreenBorder = Color(0xFF2E3E32)
val ScrimBlack = Color(0xFF000000)

/**
 * Nivel 1: Tokens primitivos para el tema Monocromatico (Material 3 Expressive Monochrome).
 * Escala tonal acromatica de negros, blancos y grises puros con cero saturacion cromatica.
 */
val MonoPureBlack = Color(0xFF000000)
val MonoDeepBlack = Color(0xFF121212)
val MonoDarkSurface = Color(0xFF181818)
val MonoDarkSurfaceContainer = Color(0xFF1E1E1E)
val MonoDarkSurfaceContainerHigh = Color(0xFF262626)
val MonoDarkSurfaceContainerHighest = Color(0xFF2E2E2E)
val MonoDarkOutline = Color(0xFF484848)
val MonoMidGray = Color(0xFF757575)
val MonoDarkGrayText = Color(0xFF424242)
val MonoLightGrayText = Color(0xFFB0B0B0)
val MonoLightGrayOutline = Color(0xFFCCCCCC)
val MonoLightGraySurface = Color(0xFFE8E8E8)
val MonoLightGrayContainer = Color(0xFFEEEEEE)
val MonoNearWhite = Color(0xFFF5F5F5)
val MonoPureWhite = Color(0xFFFFFFFF)

/**
 * Nivel 1: Tokens primitivos para el tema Morado Iris (Material 3 Expressive Purple).
 * Escala tonal cromatica basada en violeta imperial, lavanda y amatista suave.
 */
// Morado Claro
val PurplePrimary = Color(0xFF6750A4)
val PurpleOnPrimary = Color(0xFFFFFFFF)
val PurplePrimaryContainer = Color(0xFFEADDFF)
val PurpleOnPrimaryContainer = Color(0xFF21005D)
val PurpleSecondary = Color(0xFF625B71)
val PurpleOnSecondary = Color(0xFFFFFFFF)
val PurpleSecondaryContainer = Color(0xFFE8DEF8)
val PurpleOnSecondaryContainer = Color(0xFF1D192B)
val PurpleTertiary = Color(0xFF7D5260)
val PurpleOnTertiary = Color(0xFFFFFFFF)
val PurpleTertiaryContainer = Color(0xFFFFD8E4)
val PurpleOnTertiaryContainer = Color(0xFF31111D)
val PurpleBackground = Color(0xFFFEF7FF)
val PurpleOnBackground = Color(0xFF1D1B20)
val PurpleSurface = Color(0xFFFEF7FF)
val PurpleOnSurface = Color(0xFF1D1B20)
val PurpleSurfaceVariant = Color(0xFFE7E0EC)
val PurpleOnSurfaceVariant = Color(0xFF49454F)
val PurpleOutline = Color(0xFF79747E)
val PurpleOutlineVariant = Color(0xFFCAC4D0)
val PurpleSurfaceDim = Color(0xFFDED8E1)
val PurpleSurfaceBright = Color(0xFFFEF7FF)
val PurpleSurfaceContainerLowest = Color(0xFFFFFFFF)
val PurpleSurfaceContainerLow = Color(0xFFF7F2FA)
val PurpleSurfaceContainer = Color(0xFFF3EDF7)
val PurpleSurfaceContainerHigh = Color(0xFFECE6F0)
val PurpleSurfaceContainerHighest = Color(0xFFE6E0E9)

// Morado Oscuro
val PurpleDarkPrimary = Color(0xFFD0BCFF)
val PurpleDarkOnPrimary = Color(0xFF381E72)
val PurpleDarkPrimaryContainer = Color(0xFF4F378B)
val PurpleDarkOnPrimaryContainer = Color(0xFFEADDFF)
val PurpleDarkSecondary = Color(0xFFCCC2DC)
val PurpleDarkOnSecondary = Color(0xFF332D41)
val PurpleDarkSecondaryContainer = Color(0xFF4A4458)
val PurpleDarkOnSecondaryContainer = Color(0xFFE8DEF8)
val PurpleDarkTertiary = Color(0xFFEFB8C8)
val PurpleDarkOnTertiary = Color(0xFF492532)
val PurpleDarkTertiaryContainer = Color(0xFF633B48)
val PurpleDarkOnTertiaryContainer = Color(0xFFFFD8E4)
val PurpleDarkBackground = Color(0xFF141218)
val PurpleDarkOnBackground = Color(0xFFE6E0E9)
val PurpleDarkSurface = Color(0xFF141218)
val PurpleDarkOnSurface = Color(0xFFE6E0E9)
val PurpleDarkSurfaceVariant = Color(0xFF49454F)
val PurpleDarkOnSurfaceVariant = Color(0xFFCAC4D0)
val PurpleDarkOutline = Color(0xFF938F99)
val PurpleDarkOutlineVariant = Color(0xFF49454F)
val PurpleDarkSurfaceDim = Color(0xFF141218)
val PurpleDarkSurfaceBright = Color(0xFF3B383E)
val PurpleDarkSurfaceContainerLowest = Color(0xFF0F0D13)
val PurpleDarkSurfaceContainerLow = Color(0xFF1D1B20)
val PurpleDarkSurfaceContainer = Color(0xFF211F26)
val PurpleDarkSurfaceContainerHigh = Color(0xFF2B2930)
val PurpleDarkSurfaceContainerHighest = Color(0xFF36343B)

/**
 * Nivel 1: Tokens primitivos para el tema Azul Zafiro (Material 3 Expressive Blue).
 * Escala tonal cromatica deportiva y sobria basada en azul cobalto, zafiro y celeste profundo.
 */
// Azul Claro
val BluePrimary = Color(0xFF0061A4)
val BlueOnPrimary = Color(0xFFFFFFFF)
val BluePrimaryContainer = Color(0xFFD1E4FF)
val BlueOnPrimaryContainer = Color(0xFF001D36)
val BlueSecondary = Color(0xFF535F70)
val BlueOnSecondary = Color(0xFFFFFFFF)
val BlueSecondaryContainer = Color(0xFFD7E3F7)
val BlueOnSecondaryContainer = Color(0xFF101C2B)
val BlueTertiary = Color(0xFF6B5778)
val BlueOnTertiary = Color(0xFFFFFFFF)
val BlueTertiaryContainer = Color(0xFFF2DAFF)
val BlueOnTertiaryContainer = Color(0xFF251431)
val BlueBackground = Color(0xFFFDFBFF)
val BlueOnBackground = Color(0xFF1A1C1E)
val BlueSurface = Color(0xFFFDFBFF)
val BlueOnSurface = Color(0xFF1A1C1E)
val BlueSurfaceVariant = Color(0xFFDFE2EB)
val BlueOnSurfaceVariant = Color(0xFF43474E)
val BlueOutline = Color(0xFF73777F)
val BlueOutlineVariant = Color(0xFFC3C7D0)
val BlueSurfaceDim = Color(0xFFDADAE0)
val BlueSurfaceBright = Color(0xFFFDFBFF)
val BlueSurfaceContainerLowest = Color(0xFFFFFFFF)
val BlueSurfaceContainerLow = Color(0xFFF3F3FA)
val BlueSurfaceContainer = Color(0xFFEDEEF6)
val BlueSurfaceContainerHigh = Color(0xFFE7E8F0)
val BlueSurfaceContainerHighest = Color(0xFFE1E2EA)

// Azul Oscuro
val BlueDarkPrimary = Color(0xFF9ECAFF)
val BlueDarkOnPrimary = Color(0xFF003258)
val BlueDarkPrimaryContainer = Color(0xFF00497D)
val BlueDarkOnPrimaryContainer = Color(0xFFD1E4FF)
val BlueDarkSecondary = Color(0xFFBBC7DB)
val BlueDarkOnSecondary = Color(0xFF253140)
val BlueDarkSecondaryContainer = Color(0xFF3B4858)
val BlueDarkOnSecondaryContainer = Color(0xFFD7E3F7)
val BlueDarkTertiary = Color(0xFFD6BEE4)
val BlueDarkOnTertiary = Color(0xFF3B2948)
val BlueDarkTertiaryContainer = Color(0xFF523F5F)
val BlueDarkOnTertiaryContainer = Color(0xFFF2DAFF)
val BlueDarkBackground = Color(0xFF1A1C1E)
val BlueDarkOnBackground = Color(0xFFE2E2E6)
val BlueDarkSurface = Color(0xFF1A1C1E)
val BlueDarkOnSurface = Color(0xFFE2E2E6)
val BlueDarkSurfaceVariant = Color(0xFF43474E)
val BlueDarkOnSurfaceVariant = Color(0xFFC3C7D0)
val BlueDarkOutline = Color(0xFF8D9199)
val BlueDarkOutlineVariant = Color(0xFF43474E)
val BlueDarkSurfaceDim = Color(0xFF111416)
val BlueDarkSurfaceBright = Color(0xFF37393D)
val BlueDarkSurfaceContainerLowest = Color(0xFF0C0E11)
val BlueDarkSurfaceContainerLow = Color(0xFF1A1C1E)
val BlueDarkSurfaceContainer = Color(0xFF1E2022)
val BlueDarkSurfaceContainerHigh = Color(0xFF282A2D)
val BlueDarkSurfaceContainerHighest = Color(0xFF333538)

/**
 * Nivel 1: Tokens primitivos para el tema Ámbar Dorado (Material 3 Expressive Amber).
 * Escala tonal calida optimizada para legibilidad mediante ambar miel y oro tostado.
 */
// Ambar Claro
val AmberPrimary = Color(0xFF755B00)
val AmberOnPrimary = Color(0xFFFFFFFF)
val AmberPrimaryContainer = Color(0xFFFFE088)
val AmberOnPrimaryContainer = Color(0xFF241A00)
val AmberSecondary = Color(0xFF675E40)
val AmberOnSecondary = Color(0xFFFFFFFF)
val AmberSecondaryContainer = Color(0xFFEFE2BC)
val AmberOnSecondaryContainer = Color(0xFF211B04)
val AmberTertiary = Color(0xFF44664E)
val AmberOnTertiary = Color(0xFFFFFFFF)
val AmberTertiaryContainer = Color(0xFFC6ECD0)
val AmberOnTertiaryContainer = Color(0xFF00210E)
val AmberBackground = Color(0xFFFFFBFF)
val AmberOnBackground = Color(0xFF1E1B16)
val AmberSurface = Color(0xFFFFFBFF)
val AmberOnSurface = Color(0xFF1E1B16)
val AmberSurfaceVariant = Color(0xFFECE1CF)
val AmberOnSurfaceVariant = Color(0xFF4D4639)
val AmberOutline = Color(0xFF7F7667)
val AmberOutlineVariant = Color(0xFFD0C5B4)
val AmberSurfaceDim = Color(0xFFE0D9D0)
val AmberSurfaceBright = Color(0xFFFFFBFF)
val AmberSurfaceContainerLowest = Color(0xFFFFFFFF)
val AmberSurfaceContainerLow = Color(0xFFF9F3EA)
val AmberSurfaceContainer = Color(0xFFF3EDE3)
val AmberSurfaceContainerHigh = Color(0xFFEDE7DD)
val AmberSurfaceContainerHighest = Color(0xFFE7E1D8)

// Ambar Oscuro
val AmberDarkPrimary = Color(0xFFECC248)
val AmberDarkOnPrimary = Color(0xFF3D2E00)
val AmberDarkPrimaryContainer = Color(0xFF594400)
val AmberDarkOnPrimaryContainer = Color(0xFFFFE088)
val AmberDarkSecondary = Color(0xFFD2C6A1)
val AmberDarkOnSecondary = Color(0xFF373016)
val AmberDarkSecondaryContainer = Color(0xFF4E462A)
val AmberDarkOnSecondaryContainer = Color(0xFFEFE2BC)
val AmberDarkTertiary = Color(0xFFAAD0B4)
val AmberDarkOnTertiary = Color(0xFF153722)
val AmberDarkTertiaryContainer = Color(0xFF2C4E37)
val AmberDarkOnTertiaryContainer = Color(0xFFC6ECD0)
val AmberDarkBackground = Color(0xFF1E1B16)
val AmberDarkOnBackground = Color(0xFFE8E2D9)
val AmberDarkSurface = Color(0xFF1E1B16)
val AmberDarkOnSurface = Color(0xFFE8E2D9)
val AmberDarkSurfaceVariant = Color(0xFF4D4639)
val AmberDarkOnSurfaceVariant = Color(0xFFD0C5B4)
val AmberDarkOutline = Color(0xFF999080)
val AmberDarkOutlineVariant = Color(0xFF4D4639)
val AmberDarkSurfaceDim = Color(0xFF16130E)
val AmberDarkSurfaceBright = Color(0xFF3D3933)
val AmberDarkSurfaceContainerLowest = Color(0xFF100E0A)
val AmberDarkSurfaceContainerLow = Color(0xFF1E1B16)
val AmberDarkSurfaceContainer = Color(0xFF221F1A)
val AmberDarkSurfaceContainerHigh = Color(0xFF2C2924)
val AmberDarkSurfaceContainerHighest = Color(0xFF37342E)

/**
 * Nivel 1: Semillas y contenedores de muestra para las paletas adicionales generadas con MaterialKolor.
 */
val TerracottaSeed = Color(0xFFA83924)
val TerracottaSwatchContainer = Color(0xFFFFDAD2)
val TealSeed = Color(0xFF006A6A)
val TealSwatchContainer = Color(0xFFB2F1EF)
val RaspberrySeed = Color(0xFF9C3661)
val RaspberrySwatchContainer = Color(0xFFFFD9E4)
val WineSeed = Color(0xFF7F2941)
val WineSwatchContainer = Color(0xFFFFD9DF)

/**
 * Nivel 1: Tonos primitivos deportivos para tarjetas disciplinarias y pizarra tactica.
 * Se mantienen independientes del esquema de acentos para preservar legibilidad reglamentaria.
 */
val RefereeYellowCard = Color(0xFFF4C430)
val RefereeRedCard = Color(0xFFE53935)
val PitchTurfGreen = Color(0xFF26472D)
val PitchLineWhite = Color(0x60FFFFFF)