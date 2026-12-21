package com.ixeken.ulama.ui.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.ripple
import com.ixeken.ulama.ui.components.ConnectedOptionButton
import com.ixeken.ulama.ui.components.ExpressiveConnectedButtonGroup
import com.ixeken.ulama.ui.components.changelogFeatureEntries
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import com.ixeken.ulama.data.update.GithubUpdateChecker
import com.ixeken.ulama.data.update.UpdateCheckResult
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.ixeken.ulama.R
import com.ixeken.ulama.core.model.AppLanguage
import com.ixeken.ulama.core.model.AppSettings
import com.ixeken.ulama.core.model.ColorPalette
import com.ixeken.ulama.core.model.ColorSchemeStyle
import com.ixeken.ulama.core.model.ContrastLevel
import com.ixeken.ulama.core.model.MotionStyle
import com.ixeken.ulama.core.model.ThemeMode
import com.ixeken.ulama.service.MatchAlarmScheduler
import com.ixeken.ulama.ui.adaptive.UlamaLayoutMode
import com.ixeken.ulama.ui.adaptive.UlamaWindowLayout
import com.ixeken.ulama.ui.adaptive.resolveSettingsPaneDirective
import com.ixeken.ulama.ui.components.animateListEntry
import com.ixeken.ulama.ui.components.bounceClick
import com.ixeken.ulama.ui.components.rememberMorphingSegmentShape
import com.ixeken.ulama.ui.theme.AmberPrimary
import com.ixeken.ulama.ui.theme.AmberSecondaryContainer
import com.ixeken.ulama.ui.theme.BluePrimary
import com.ixeken.ulama.ui.theme.BlueSecondaryContainer
import com.ixeken.ulama.ui.theme.DarkGreen
import com.ixeken.ulama.ui.theme.PurplePrimary
import com.ixeken.ulama.ui.theme.PurpleSecondaryContainer
import com.ixeken.ulama.ui.theme.RadiusLarge
import com.ixeken.ulama.ui.theme.RaspberrySeed
import com.ixeken.ulama.ui.theme.RaspberrySwatchContainer
import com.ixeken.ulama.ui.theme.TealSeed
import com.ixeken.ulama.ui.theme.TealSwatchContainer
import com.ixeken.ulama.ui.theme.TerracottaSeed
import com.ixeken.ulama.ui.theme.TerracottaSwatchContainer
import com.ixeken.ulama.ui.theme.UlamaTheme
import com.ixeken.ulama.ui.theme.VanillaWhite
import com.ixeken.ulama.ui.theme.WineSeed
import com.ixeken.ulama.ui.theme.WineSwatchContainer

/**
 * Subpantallas de detalle accesibles desde la raiz de ajustes y el panel derecho en Two-Pane.
 */
enum class SettingsDetailDestination {
    APPEARANCE,
    LANGUAGE,
    NOTIFICATIONS,
    PERMISSIONS,
    ABOUT
}

/**
 * Pantalla principal de ajustes inspirada en Google Pixel y Material 3 Expressive.
 * Unifica el color de todos los contenedores a [MaterialTheme.colorScheme.surfaceContainer],
 * organiza las secciones en tarjetas agrupadas con esquinas de 28dp y adopta
 * [NavigableListDetailPaneScaffold] de Material 3 Adaptive 1.3.0 para desplegar dos paneles
 * desde Fold desplegado hacia arriba respetando la bisagra fisica y Predictive Back nativo.
 *
 * @param appSettings Estado inmutable de preferencias de usuario.
 * @param currentLanguage Idioma activo a nivel de aplicacion.
 * @param windowLayout Disposicion adaptativa activa resuelta por [com.ixeken.ulama.ui.adaptive.rememberUlamaWindowLayout].
 * @param onThemeModeChanged Callback al modificar el modo de tema oscuro.
 * @param onColorPaletteChanged Callback al alternar entre Dynamic Color y tema Ulama.
 * @param onMotionStyleChanged Callback al conmutar entre animaciones Expressive y Standard.
 * @param onAppLanguageChanged Callback al conmutar el idioma de la aplicacion.
 * @param onNotificationLeadMinutesChanged Callback al modificar la anticipacion de avisos de inicio.
 * @param onBackClick Accion para retornar a la pantalla principal.
 * @param modifier Modificador base de Compose.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun SettingsScreen(
    appSettings: AppSettings,
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    windowLayout: UlamaWindowLayout = UlamaWindowLayout.Compact,
    initialDestination: SettingsDetailDestination? = null,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onColorPaletteChanged: (ColorPalette) -> Unit,
    onColorSchemeStyleChanged: (ColorSchemeStyle) -> Unit = {},
    onContrastLevelChanged: (ContrastLevel) -> Unit = {},
    onMotionStyleChanged: (MotionStyle) -> Unit,
    onAppLanguageChanged: (AppLanguage) -> Unit = {},
    onNotificationLeadMinutesChanged: (Int) -> Unit = {},
    onAutoFollowFavoritesChanged: (Boolean) -> Unit = {},
    onDataSaverModeChanged: (Boolean) -> Unit = {},
    onControlCenterEnabledChanged: (Boolean) -> Unit = {},
    onCheckUpdatesOnStartChanged: (Boolean) -> Unit = {},
    onShowWalkthrough: () -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val motion = UlamaTheme.motion
    val coroutineScope = rememberCoroutineScope()
    val listPaneWidth = UlamaTheme.dimensions.settingsListPaneWidth
    val expandedPaneGap = UlamaTheme.spacing.expandedPaneGap
    val baseDirective = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2())
    val scaffoldDirective = remember(baseDirective, windowLayout, listPaneWidth, expandedPaneGap) {
        resolveSettingsPaneDirective(
            baseDirective = baseDirective,
            windowLayout = windowLayout,
            listPaneWidthDp = listPaneWidth,
            expandedPaneGapDp = expandedPaneGap
        )
    }

    val navigator = rememberListDetailPaneScaffoldNavigator<SettingsDetailDestination>(
        scaffoldDirective = scaffoldDirective
    )
    LaunchedEffect(initialDestination) {
        if (initialDestination != null) {
            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, initialDestination)
        }
    }
    val isTwoPane = navigator.scaffoldDirective.maxHorizontalPartitions > 1
    val isFold = windowLayout.mode == UlamaLayoutMode.FOLD_DUAL_PANE
    val activeDetail = navigator.currentDestination?.contentKey ?: SettingsDetailDestination.APPEARANCE
    val selectedListDestination = if (isTwoPane) activeDetail else null

    val openDestination: (SettingsDetailDestination) -> Unit = { target ->
        coroutineScope.launch {
            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, target)
        }
    }
    val navigateBackInSettings: () -> Unit = {
        coroutineScope.launch {
            if (!navigator.navigateBack()) {
                onBackClick()
            }
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxSize()
    ) {
        val scaffoldModifier = when {
            isFold -> Modifier.fillMaxSize()
            isTwoPane -> Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .widthIn(max = UlamaTheme.dimensions.maxExpandedContentWidth)
            else -> Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
        }

        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize()
        ) {
            NavigableListDetailPaneScaffold(
                navigator = navigator,
                modifier = scaffoldModifier,
                listPane = {
                    AnimatedPane {
                        SettingsRootContent(
                            appSettings = appSettings,
                            currentLanguage = currentLanguage,
                            selectedDestination = selectedListDestination,
                            onDataSaverModeChanged = onDataSaverModeChanged,
                            onNavigateToAppearance = { openDestination(SettingsDetailDestination.APPEARANCE) },
                            onNavigateToLanguage = { openDestination(SettingsDetailDestination.LANGUAGE) },
                            onNavigateToNotifications = { openDestination(SettingsDetailDestination.NOTIFICATIONS) },
                            onNavigateToPermissions = { openDestination(SettingsDetailDestination.PERMISSIONS) },
                            onNavigateToAbout = { openDestination(SettingsDetailDestination.ABOUT) },
                            onBackClick = onBackClick
                        )
                    }
                },
                detailPane = {
                    AnimatedPane {
                        AnimatedContent(
                            targetState = activeDetail,
                            transitionSpec = {
                                fadeIn(animationSpec = motion.effectsSpec()) togetherWith
                                    fadeOut(animationSpec = motion.effectsSpec())
                            },
                            label = "SettingsDetailPaneContent",
                            modifier = Modifier.fillMaxSize()
                        ) { currentDetail ->
                            when (currentDetail) {
                                SettingsDetailDestination.APPEARANCE -> {
                                    AppearanceSettingsContent(
                                        appSettings = appSettings,
                                        onThemeModeChanged = onThemeModeChanged,
                                        onColorPaletteChanged = onColorPaletteChanged,
                                        onColorSchemeStyleChanged = onColorSchemeStyleChanged,
                                        onContrastLevelChanged = onContrastLevelChanged,
                                        onMotionStyleChanged = onMotionStyleChanged,
                                        onControlCenterEnabledChanged = onControlCenterEnabledChanged,
                                        showBackButton = !isTwoPane,
                                        onBackClick = navigateBackInSettings
                                    )
                                }
                                SettingsDetailDestination.LANGUAGE -> {
                                    LanguageSettingsContent(
                                        currentLanguage = currentLanguage,
                                        onAppLanguageChanged = onAppLanguageChanged,
                                        showBackButton = !isTwoPane,
                                        onBackClick = navigateBackInSettings
                                    )
                                }
                                SettingsDetailDestination.NOTIFICATIONS -> {
                                    NotificationsSettingsContent(
                                        appSettings = appSettings,
                                        onNotificationLeadMinutesChanged = onNotificationLeadMinutesChanged,
                                        onAutoFollowFavoritesChanged = onAutoFollowFavoritesChanged,
                                        onNavigateToPermissions = { openDestination(SettingsDetailDestination.PERMISSIONS) },
                                        showBackButton = !isTwoPane,
                                        onBackClick = navigateBackInSettings
                                    )
                                }
                                SettingsDetailDestination.PERMISSIONS -> {
                                    PermissionsSettingsContent(
                                        showBackButton = !isTwoPane,
                                        onBackClick = navigateBackInSettings
                                    )
                                }
                                SettingsDetailDestination.ABOUT -> {
                                    AboutSettingsContent(
                                        appSettings = appSettings,
                                        onCheckUpdatesOnStartChanged = onCheckUpdatesOnStartChanged,
                                        onShowWalkthrough = onShowWalkthrough,
                                        showBackButton = !isTwoPane,
                                        onBackClick = navigateBackInSettings
                                    )
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

/**
 * Vista raiz de ajustes organizada en un contenedor agrupado para preferencias del sistema
 * y tarjetas independientes para Modo de ahorro de datos e Informacion de la aplicacion.
 */
@Composable
private fun SettingsRootContent(
    appSettings: AppSettings,
    currentLanguage: AppLanguage,
    selectedDestination: SettingsDetailDestination? = null,
    onDataSaverModeChanged: (Boolean) -> Unit,
    onNavigateToAppearance: () -> Unit,
    onNavigateToLanguage: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToPermissions: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onBackClick: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var showPrivacySheet by remember { mutableStateOf(false) }

    if (showPrivacySheet) {
        PrivacyBottomSheet(onDismissRequest = { showPrivacySheet = false })
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            LargeFlexibleTopAppBar(
                title = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.settings_title),
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .padding(start = UlamaTheme.spacing.small)
                            .size(UlamaTheme.dimensions.minTouchTarget)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.cd_back_button),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    Spacer(modifier = Modifier.size(UlamaTheme.dimensions.minTouchTarget))
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                    navigationIconContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = UlamaTheme.spacing.screenHorizontalCompact)
                .padding(top = UlamaTheme.spacing.medium)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = UlamaTheme.dimensions.maxContentWidth)
            ) {
                val appearanceSummary = buildAppearanceSummary(appSettings)
                val languageSummary = buildLanguageSummary(currentLanguage)
                val notificationsSummary = buildNotificationsSummary(appSettings)

                val restRadius = UlamaTheme.shapes.cardRestRadius
                val innerRadius = UlamaTheme.shapes.cardConnectedInnerRadius
                val activeRadius = UlamaTheme.shapes.listSegmentActiveRadius

                val isAppearanceSelected = selectedDestination == SettingsDetailDestination.APPEARANCE
                val isLanguageSelected = selectedDestination == SettingsDetailDestination.LANGUAGE
                val isNotificationsSelected = selectedDestination == SettingsDetailDestination.NOTIFICATIONS
                val isPermissionsSelected = selectedDestination == SettingsDetailDestination.PERMISSIONS
                val isAboutSelected = selectedDestination == SettingsDetailDestination.ABOUT

                val appearanceShape = rememberMorphingSegmentShape(
                    isMorphed = isAppearanceSelected,
                    topStartRest = restRadius,
                    topEndRest = restRadius,
                    bottomEndRest = innerRadius,
                    bottomStartRest = innerRadius,
                    topStartMorphed = activeRadius
                )
                val languageShape = rememberMorphingSegmentShape(
                    isMorphed = isLanguageSelected,
                    topStartRest = innerRadius,
                    topEndRest = innerRadius,
                    bottomEndRest = innerRadius,
                    bottomStartRest = innerRadius,
                    topStartMorphed = activeRadius
                )
                val notificationsShape = rememberMorphingSegmentShape(
                    isMorphed = isNotificationsSelected,
                    topStartRest = innerRadius,
                    topEndRest = innerRadius,
                    bottomEndRest = innerRadius,
                    bottomStartRest = innerRadius,
                    topStartMorphed = activeRadius
                )
                val permissionsShape = rememberMorphingSegmentShape(
                    isMorphed = isPermissionsSelected,
                    topStartRest = innerRadius,
                    topEndRest = innerRadius,
                    bottomEndRest = innerRadius,
                    bottomStartRest = innerRadius,
                    topStartMorphed = activeRadius
                )
                val bottomShape = RoundedCornerShape(
                    topStart = innerRadius,
                    topEnd = innerRadius,
                    bottomStart = restRadius,
                    bottomEnd = restRadius
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.connectedCardSpacing),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SettingsCategoryRow(
                        title = stringResource(R.string.settings_section_appearance),
                        description = appearanceSummary,
                        icon = painterResource(R.drawable.ic_palette),
                        iconContentDescription = stringResource(R.string.cd_settings_palette),
                        isSelected = isAppearanceSelected,
                        onClick = onNavigateToAppearance,
                        shape = appearanceShape,
                        modifier = Modifier.animateListEntry(index = 0, key = "settings_root_appearance")
                    )

                    SettingsCategoryRow(
                        title = stringResource(R.string.settings_section_language),
                        description = languageSummary,
                        icon = painterResource(R.drawable.ic_language),
                        iconContentDescription = stringResource(R.string.cd_settings_language),
                        isSelected = isLanguageSelected,
                        onClick = onNavigateToLanguage,
                        shape = languageShape,
                        modifier = Modifier.animateListEntry(index = 1, key = "settings_root_language")
                    )

                    SettingsCategoryRow(
                        title = stringResource(R.string.settings_section_notifications),
                        description = notificationsSummary,
                        icon = painterResource(R.drawable.ic_notifications),
                        iconContentDescription = stringResource(R.string.cd_settings_notifications),
                        isSelected = isNotificationsSelected,
                        onClick = onNavigateToNotifications,
                        shape = notificationsShape,
                        modifier = Modifier.animateListEntry(index = 2, key = "settings_root_notifications")
                    )

                    SettingsCategoryRow(
                        title = stringResource(R.string.settings_section_permissions),
                        description = stringResource(R.string.settings_section_permissions_desc),
                        icon = painterResource(R.drawable.ic_settings),
                        iconContentDescription = stringResource(R.string.cd_settings_permissions),
                        isSelected = isPermissionsSelected,
                        onClick = onNavigateToPermissions,
                        shape = permissionsShape,
                        modifier = Modifier.animateListEntry(index = 3, key = "settings_root_permissions")
                    )

                    SettingsCategoryRow(
                        title = stringResource(R.string.settings_section_privacy),
                        description = stringResource(R.string.settings_section_privacy_desc),
                        icon = painterResource(R.drawable.ic_security),
                        iconContentDescription = stringResource(R.string.cd_settings_privacy),
                        isSelected = false,
                        onClick = { showPrivacySheet = true },
                        shape = bottomShape,
                        modifier = Modifier.animateListEntry(index = 4, key = "settings_root_privacy")
                    )
                }

                Spacer(modifier = Modifier.height(UlamaTheme.spacing.medium))

                val standaloneShape = RoundedCornerShape(restRadius)

                Surface(
                    shape = standaloneShape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateListEntry(index = 5, key = "settings_root_data_saver")
                ) {
                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_data_saver_title),
                        description = stringResource(
                            if (appSettings.dataSaverMode) {
                                R.string.settings_data_saver_on_desc
                            } else {
                                R.string.settings_data_saver_off_desc
                            }
                        ),
                        checked = appSettings.dataSaverMode,
                        onCheckedChange = onDataSaverModeChanged,
                        icon = painterResource(R.drawable.ic_data_saver_on),
                        iconContentDescription = stringResource(R.string.cd_settings_data_saver),
                        shape = standaloneShape
                    )
                }

                Spacer(modifier = Modifier.height(UlamaTheme.spacing.medium))

                SettingsCategoryRow(
                    title = stringResource(R.string.settings_section_about),
                    description = stringResource(R.string.settings_section_about_desc),
                    icon = painterResource(R.drawable.ic_info),
                    iconContentDescription = stringResource(R.string.cd_settings_info),
                    isSelected = isAboutSelected,
                    onClick = onNavigateToAbout,
                    shape = standaloneShape,
                    modifier = Modifier.animateListEntry(index = 6, key = "settings_root_about")
                )
            }
        }
    }
}

/**
 * Fila interactiva de categoria de ajustes con distintivo circular pastel, resaltado
 * Material 3 Expressive en modo Two-Pane con lectura diferida en fase de dibujado y Clip Before Click.
 */
@Composable
private fun SettingsCategoryRow(
    title: String,
    description: String,
    icon: Painter,
    iconContentDescription: String,
    badgeColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    isSelected: Boolean = false,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    shape: Shape = UlamaTheme.shapes.card
) {
    val motion = UlamaTheme.motion
    val colorSpec = motion.effectsSpec<Color>()
    val containerColorState = animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = colorSpec,
        label = "SettingsCategoryContainerColor"
    )
    val badgeColorState = animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else badgeColor,
        animationSpec = colorSpec,
        label = "SettingsCategoryBadgeColor"
    )
    val iconTintState = animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else iconTint,
        animationSpec = colorSpec,
        label = "SettingsCategoryIconTint"
    )
    val titleColorState = animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = colorSpec,
        label = "SettingsCategoryTitleColor"
    )
    val descriptionColorState = animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = colorSpec,
        label = "SettingsCategoryDescColor"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val rowModifier = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .bounceClick(enabled = true, interactionSource = interactionSource)
            .clip(shape)
            .drawBehind { drawRect(containerColorState.value) }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
    } else {
        modifier
            .fillMaxWidth()
            .clip(shape)
            .drawBehind { drawRect(containerColorState.value) }
    }

    Box(modifier = rowModifier) {
        ListItem(
            supportingContent = {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = { descriptionColorState.value }
                )
            },
            leadingContent = {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .drawBehind { drawRect(badgeColorState.value) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = icon,
                        contentDescription = iconContentDescription,
                        tint = { iconTintState.value },
                        modifier = Modifier.size(22.dp)
                    )
                }
            },
            colors = ListItemDefaults.colors(
                containerColor = Color.Transparent
            )
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = { titleColorState.value }
            )
        }
    }
}

/**
 * Barra superior flexible compartida por las cinco subpantallas de ajustes.
 * Oculta el boton de retroceso cuando el detalle se muestra en paralelo en modo Two-Pane.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsSubscreenTopAppBar(
    @StringRes titleRes: Int,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior
) {
    LargeFlexibleTopAppBar(
        title = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(titleRes),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        navigationIcon = {
            if (showBackButton) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .padding(start = UlamaTheme.spacing.small)
                        .size(UlamaTheme.dimensions.minTouchTarget)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.cd_back_button),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        actions = {
            if (showBackButton) {
                Spacer(modifier = Modifier.size(UlamaTheme.dimensions.minTouchTarget))
            }
        },
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.primary,
            navigationIconContentColor = MaterialTheme.colorScheme.primary
        )
    )
}

/**
 * Subpantalla de Apariencia con diseno Pixel: tarjetas homogeneas con el mismo color de contenedor,
 * selector de muestras de paleta y conmutadores con iconos en el thumb.
 */
@Composable
private fun AppearanceSettingsContent(
    appSettings: AppSettings,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onColorPaletteChanged: (ColorPalette) -> Unit,
    onColorSchemeStyleChanged: (ColorSchemeStyle) -> Unit,
    onContrastLevelChanged: (ContrastLevel) -> Unit,
    onMotionStyleChanged: (MotionStyle) -> Unit,
    onControlCenterEnabledChanged: (Boolean) -> Unit,
    showBackButton: Boolean = true,
    onBackClick: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            SettingsSubscreenTopAppBar(
                titleRes = R.string.settings_section_appearance,
                showBackButton = showBackButton,
                onBackClick = onBackClick,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = UlamaTheme.spacing.screenHorizontalCompact)
                .padding(top = UlamaTheme.spacing.medium)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = UlamaTheme.dimensions.maxContentWidth)
            ) {
                // Etiqueta de seccion: Colores y tema
                Text(
                    text = stringResource(R.string.settings_section_colors_style),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(
                        start = UlamaTheme.spacing.medium,
                        bottom = UlamaTheme.spacing.small
                    )
                )

                val topConnectedShape = RoundedCornerShape(
                    topStart = UlamaTheme.shapes.cardRestRadius,
                    topEnd = UlamaTheme.shapes.cardRestRadius,
                    bottomStart = UlamaTheme.shapes.cardConnectedInnerRadius,
                    bottomEnd = UlamaTheme.shapes.cardConnectedInnerRadius
                )
                val middleConnectedShape = RoundedCornerShape(UlamaTheme.shapes.cardConnectedInnerRadius)
                val bottomConnectedShape = RoundedCornerShape(
                    topStart = UlamaTheme.shapes.cardConnectedInnerRadius,
                    topEnd = UlamaTheme.shapes.cardConnectedInnerRadius,
                    bottomStart = UlamaTheme.shapes.cardRestRadius,
                    bottomEnd = UlamaTheme.shapes.cardRestRadius
                )

                // Grupo conectado: Paleta 5x2, Esquema 4x2, Modo de tema con AMOLED y Contraste tonal M3
                Column(
                    verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.connectedCardSpacing),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ColorPaletteSettingCard(
                        colorPalette = appSettings.colorPalette,
                        onColorPaletteChanged = onColorPaletteChanged,
                        shape = topConnectedShape,
                        modifier = Modifier.animateListEntry(index = 0, key = "appearance_palette")
                    )

                    ColorSchemeSettingCard(
                        colorSchemeStyle = appSettings.colorSchemeStyle,
                        isMonochrome = appSettings.colorPalette.isMonochrome,
                        onColorSchemeStyleChanged = onColorSchemeStyleChanged,
                        shape = middleConnectedShape,
                        modifier = Modifier.animateListEntry(index = 1, key = "appearance_color_scheme")
                    )

                    ThemeModeSettingCard(
                        themeMode = appSettings.themeMode,
                        onThemeModeChanged = onThemeModeChanged,
                        shape = middleConnectedShape,
                        modifier = Modifier.animateListEntry(index = 2, key = "appearance_theme_mode")
                    )

                    ContrastSettingCard(
                        contrastLevel = appSettings.contrastLevel,
                        onContrastLevelChanged = onContrastLevelChanged,
                        shape = bottomConnectedShape,
                        modifier = Modifier.animateListEntry(index = 3, key = "appearance_contrast")
                    )
                }

                Spacer(modifier = Modifier.height(UlamaTheme.spacing.large))

                // Etiqueta de seccion: Movimiento del sistema
                Text(
                    text = stringResource(R.string.settings_section_motion_system),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(
                        start = UlamaTheme.spacing.medium,
                        bottom = UlamaTheme.spacing.small
                    )
                )

                // Tarjeta 2: Animaciones del sistema con el mismo color uniforme
                Surface(
                    shape = UlamaTheme.shapes.card,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = UlamaTheme.borders.cardBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateListEntry(index = 4, key = "appearance_motion")
                ) {
                    val isExpressive = appSettings.motionStyle == MotionStyle.EXPRESSIVE
                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_motion_toggle_title),
                        description = if (isExpressive) {
                            stringResource(R.string.settings_motion_expressive_desc)
                        } else {
                            stringResource(R.string.settings_motion_standard_desc)
                        },
                        checked = isExpressive,
                        onCheckedChange = { isChecked ->
                            onMotionStyleChanged(
                                if (isChecked) MotionStyle.EXPRESSIVE else MotionStyle.STANDARD
                            )
                        },
                        icon = painterResource(R.drawable.ic_animation),
                        iconContentDescription = stringResource(R.string.cd_settings_animation),
                        shape = UlamaTheme.shapes.card
                    )
                }

                Spacer(modifier = Modifier.height(UlamaTheme.spacing.large))

                // Etiqueta de seccion: Navegacion
                Text(
                    text = stringResource(R.string.settings_section_navigation),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(
                        start = UlamaTheme.spacing.medium,
                        bottom = UlamaTheme.spacing.small
                    )
                )

                // Tarjeta 3: Centro de control opcional para navegacion en modo compacto
                Surface(
                    shape = UlamaTheme.shapes.card,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = UlamaTheme.borders.cardBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateListEntry(index = 5, key = "appearance_navigation")
                ) {
                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_control_center_title),
                        description = stringResource(R.string.settings_control_center_desc),
                        checked = appSettings.controlCenterEnabled,
                        onCheckedChange = onControlCenterEnabledChanged,
                        icon = painterResource(R.drawable.ic_bottom_panel_open),
                        iconContentDescription = stringResource(R.string.cd_settings_control_center),
                        shape = UlamaTheme.shapes.card
                    )
                }

                Spacer(modifier = Modifier.height(UlamaTheme.spacing.large))
            }
        }
    }
}

/**
 * Muestra circular compacta de paleta de colores con metamorfosis de marco e insignia de seleccion.
 * Aisla animaciones de borde y escala en fases de dibujado y graphicsLayer para evitar recomposiciones.
 */
@Composable
internal fun ColorPaletteSwatch(
    palette: ColorPalette,
    isSelected: Boolean,
    dynamicPrimary: Color,
    dynamicSecondary: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = stringResource(palette.labelRes)
    val motion = UlamaTheme.motion
    val dimensions = UlamaTheme.dimensions
    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val surfaceContainerColor = MaterialTheme.colorScheme.surfaceContainer
    val outlineBorderColor = MaterialTheme.colorScheme.outlineVariant

    val interactionSource = remember { MutableInteractionSource() }
    val frameSize = dimensions.paletteSwatchFrameSize
    val selectedCorner = UlamaTheme.shapes.paletteSwatchSelectedRadius
    val strokeWidth = dimensions.paletteSwatchStrokeWidth
    val cornerRadiusState = animateDpAsState(
        targetValue = if (isSelected) selectedCorner else frameSize / 2f,
        animationSpec = motion.spatialSpec(),
        label = "swatchCorner"
    )
    val borderColorState = animateColorAsState(
        targetValue = if (isSelected) primaryColor else Color.Transparent,
        animationSpec = motion.effectsSpec(),
        label = "swatchBorder"
    )
    val checkScaleState = animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = motion.spatialSpec(),
        label = "swatchCheckScale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(dimensions.paletteSwatchTouchSize)
            .bounceClick(enabled = true, interactionSource = interactionSource)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, radius = frameSize / 2f),
                    onClick = onClick
                )
                .semantics {
                    contentDescription = label
                    role = Role.RadioButton
                    selected = isSelected
                }
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(frameSize)
                    .drawBehind {
                        val strokePx = strokeWidth.toPx()
                        val halfStroke = strokePx / 2f
                        val radiusPx = cornerRadiusState.value.toPx()
                        drawRoundRect(
                            color = borderColorState.value,
                            topLeft = Offset(halfStroke, halfStroke),
                            size = Size(size.width - strokePx, size.height - strokePx),
                            cornerRadius = CornerRadius(radiusPx, radiusPx),
                            style = Stroke(width = strokePx)
                        )
                    }
                    .padding(dimensions.paletteSwatchInnerPadding)
            ) {
                Canvas(modifier = Modifier.size(dimensions.paletteSwatchCanvasSize)) {
                    val borderStroke = dimensions.borderThin.toPx()
                    when (palette) {
                        ColorPalette.DYNAMIC -> drawSplitHorizontalSwatch(dynamicPrimary, dynamicSecondary, outlineBorderColor, borderStroke)
                        ColorPalette.ULAMA -> {
                            drawCircle(color = DarkGreen)
                            drawCircle(color = VanillaWhite, radius = size.minDimension / 4f)
                            drawCircle(color = outlineBorderColor, style = Stroke(width = borderStroke))
                        }
                        ColorPalette.MONOCHROME -> {
                            drawArc(color = Color.Black, startAngle = 90f, sweepAngle = 180f, useCenter = true)
                            drawArc(color = Color.White, startAngle = 270f, sweepAngle = 180f, useCenter = true)
                            drawCircle(color = outlineBorderColor, style = Stroke(width = borderStroke))
                        }
                        ColorPalette.PURPLE -> drawSplitHorizontalSwatch(PurplePrimary, PurpleSecondaryContainer, outlineBorderColor, borderStroke)
                        ColorPalette.BLUE -> drawSplitHorizontalSwatch(BluePrimary, BlueSecondaryContainer, outlineBorderColor, borderStroke)
                        ColorPalette.AMBER -> drawSplitHorizontalSwatch(AmberPrimary, AmberSecondaryContainer, outlineBorderColor, borderStroke)
                        ColorPalette.TERRACOTTA -> drawSplitHorizontalSwatch(TerracottaSeed, TerracottaSwatchContainer, outlineBorderColor, borderStroke)
                        ColorPalette.TEAL -> drawSplitHorizontalSwatch(TealSeed, TealSwatchContainer, outlineBorderColor, borderStroke)
                        ColorPalette.RASPBERRY -> drawSplitHorizontalSwatch(RaspberrySeed, RaspberrySwatchContainer, outlineBorderColor, borderStroke)
                        ColorPalette.WINE -> drawSplitHorizontalSwatch(WineSeed, WineSwatchContainer, outlineBorderColor, borderStroke)
                    }
                }
            }
        }

        // La insignia vive fuera del clip circular para evitar recortar su borde inferior derecho.
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .graphicsLayer {
                    val scale = checkScaleState.value
                    scaleX = scale
                    scaleY = scale
                    alpha = scale.coerceIn(0f, 1f)
                }
                .size(dimensions.paletteSwatchCheckSize)
                .background(surfaceContainerColor, CircleShape)
                .padding(dimensions.paletteSwatchStrokeWidth)
                .background(primaryColor, CircleShape)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = onPrimaryColor,
                modifier = Modifier.size(dimensions.iconSmall - dimensions.paletteSwatchStrokeWidth * 2)
            )
        }
    }
}

/**
 * Dibuja una muestra bicromatica dividida horizontalmente con contorno tonal exterior.
 */
private fun DrawScope.drawSplitHorizontalSwatch(
    topColor: Color,
    bottomColor: Color,
    outlineColor: Color,
    strokeWidthPx: Float
) {
    drawArc(color = topColor, startAngle = 180f, sweepAngle = 180f, useCenter = true)
    drawArc(color = bottomColor, startAngle = 0f, sweepAngle = 180f, useCenter = true)
    drawCircle(color = outlineColor, style = Stroke(width = strokeWidthPx))
}

/**
 * Tarjeta interactiva de seleccion de paleta de colores en cuadricula fija 5x2 para Ajustes y Bienvenida.
 * Muestra el nombre activo junto a la descripcion en cabecera eliminando etiquetas repetidas bajo las muestras.
 */
@Composable
internal fun ColorPaletteSettingCard(
    colorPalette: ColorPalette,
    onColorPaletteChanged: (ColorPalette) -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = UlamaTheme.isDark
    val dimensions = UlamaTheme.dimensions
    val dynamicColors = remember(context, isDark) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            null
        }
    }
    val dynamicPrimary = dynamicColors?.primary ?: DarkGreen
    val dynamicSecondary = dynamicColors?.secondaryContainer ?: VanillaWhite
    val paletteRows = remember { ColorPalette.entries.chunked(5) }
    val paletteName = stringResource(colorPalette.labelRes)
    val paletteDesc = stringResource(colorPalette.descriptionRes)
    val primaryColor = MaterialTheme.colorScheme.primary
    val variantColor = MaterialTheme.colorScheme.onSurfaceVariant
    val subtitleAnnotated = remember(paletteName, paletteDesc, primaryColor, variantColor) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = primaryColor, fontWeight = FontWeight.Bold)) {
                append(paletteName)
            }
            withStyle(SpanStyle(color = variantColor)) {
                append(" · ")
                append(paletteDesc)
            }
        }
    }

    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = UlamaTheme.borders.cardBorder,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(UlamaTheme.spacing.medium)
            ) {
                Box(
                    modifier = Modifier
                        .size(dimensions.settingsIconBadgeSize)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_colors),
                        contentDescription = stringResource(R.string.cd_settings_colors),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(dimensions.iconMedium)
                    )
                }

                Spacer(modifier = Modifier.width(UlamaTheme.spacing.medium))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_color_palette_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitleAnnotated,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.small),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = UlamaTheme.spacing.small)
                    .padding(bottom = UlamaTheme.spacing.medium)
            ) {
                paletteRows.forEach { rowPalettes ->
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowPalettes.forEach { palette ->
                            ColorPaletteSwatch(
                                palette = palette,
                                isSelected = colorPalette == palette,
                                dynamicPrimary = dynamicPrimary,
                                dynamicSecondary = dynamicSecondary,
                                onClick = { onColorPaletteChanged(palette) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tarjeta interactiva de seleccion de modo de tema claro, oscuro, AMOLED o del sistema.
 * Utiliza botonera conectada de Material 3 Expressive y distintivo circular uniforme.
 */
@Composable
internal fun ThemeModeSettingCard(
    themeMode: ThemeMode,
    onThemeModeChanged: (ThemeMode) -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = UlamaTheme.borders.cardBorder,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(UlamaTheme.spacing.medium)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = UlamaTheme.spacing.medium)
            ) {
                Box(
                    modifier = Modifier
                        .size(UlamaTheme.dimensions.settingsIconBadgeSize)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_dark_mode),
                        contentDescription = stringResource(R.string.cd_theme_mode_icon),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(UlamaTheme.dimensions.iconMedium)
                    )
                }

                Spacer(modifier = Modifier.width(UlamaTheme.spacing.medium))

                Text(
                    text = stringResource(R.string.settings_theme_mode_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            ExpressiveConnectedButtonGroup(
                options = ThemeMode.entries,
                selectedOption = themeMode,
                onOptionSelected = onThemeModeChanged,
                labelProvider = { mode ->
                    when (mode) {
                        ThemeMode.SYSTEM -> stringResource(R.string.settings_theme_mode_system)
                        ThemeMode.LIGHT -> stringResource(R.string.settings_theme_mode_light)
                        ThemeMode.DARK -> stringResource(R.string.settings_theme_mode_dark)
                        ThemeMode.AMOLED -> stringResource(R.string.settings_theme_mode_amoled)
                    }
                }
            )
        }
    }
}

/**
 * Tarjeta interactiva para elegir el algoritmo DynamicScheme en cuadricula conectada 4x2.
 * Se deshabilita y atenua cuando la paleta activa es Mono al tener saturacion cero.
 */
@Composable
internal fun ColorSchemeSettingCard(
    colorSchemeStyle: ColorSchemeStyle,
    isMonochrome: Boolean,
    onColorSchemeStyleChanged: (ColorSchemeStyle) -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val schemeRows = remember { ColorSchemeStyle.entries.chunked(4) }
    val controlsEnabled = !isMonochrome
    val subtitleText = if (isMonochrome) {
        stringResource(R.string.settings_color_scheme_mono_disabled)
    } else {
        stringResource(colorSchemeStyle.descriptionRes)
    }

    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = UlamaTheme.borders.cardBorder,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(UlamaTheme.spacing.medium)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = UlamaTheme.spacing.medium)
            ) {
                Box(
                    modifier = Modifier
                        .size(UlamaTheme.dimensions.settingsIconBadgeSize)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_palette),
                        contentDescription = stringResource(R.string.cd_settings_scheme),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(UlamaTheme.dimensions.iconMedium)
                    )
                }

                Spacer(modifier = Modifier.width(UlamaTheme.spacing.medium))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_color_scheme_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (controlsEnabled) 1f else 0.38f)
            ) {
                schemeRows.forEach { rowOptions ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowOptions.forEachIndexed { index, style ->
                            ConnectedOptionButton(
                                label = stringResource(style.labelRes),
                                isSelected = controlsEnabled && style == colorSchemeStyle,
                                index = index,
                                lastIndex = rowOptions.lastIndex,
                                isCompact = true,
                                enabled = controlsEnabled,
                                onClick = { onColorSchemeStyleChanged(style) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tarjeta interactiva para ajustar el nivel de contraste tonal HCT de Material 3 sin alterar grosores de borde.
 */
@Composable
internal fun ContrastSettingCard(
    contrastLevel: ContrastLevel,
    onContrastLevelChanged: (ContrastLevel) -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = UlamaTheme.borders.cardBorder,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(UlamaTheme.spacing.medium)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = UlamaTheme.spacing.medium)
            ) {
                Box(
                    modifier = Modifier
                        .size(UlamaTheme.dimensions.settingsIconBadgeSize)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_contrast),
                        contentDescription = stringResource(R.string.cd_settings_contrast),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(UlamaTheme.dimensions.iconMedium)
                    )
                }

                Spacer(modifier = Modifier.width(UlamaTheme.spacing.medium))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_contrast_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.settings_contrast_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            ExpressiveConnectedButtonGroup(
                options = ContrastLevel.entries,
                selectedOption = contrastLevel,
                onOptionSelected = onContrastLevelChanged,
                labelProvider = { level -> stringResource(level.labelRes) }
            )
        }
    }
}

/**
 * Tarjeta interactiva de seleccion de anticipacion para notificaciones de inicio de partidos.
 * Construida con botonera conectada de Material 3 Expressive y distintivo circular uniforme.
 */
@Composable
internal fun NotificationLeadSettingCard(
    leadMinutes: Int,
    onNotificationLeadMinutesChanged: (Int) -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = UlamaTheme.borders.cardBorder,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = UlamaTheme.spacing.medium)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = UlamaTheme.spacing.medium)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_notifications_active),
                        contentDescription = stringResource(R.string.cd_settings_notifications_lead),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(UlamaTheme.spacing.medium))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_notifications_lead_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.settings_notifications_lead_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val leadOptions = listOf(0, 5, 10)
            val selectedOption = if (leadMinutes in leadOptions) {
                leadMinutes
            } else {
                5
            }

            ExpressiveConnectedButtonGroup(
                options = leadOptions,
                selectedOption = selectedOption,
                onOptionSelected = onNotificationLeadMinutesChanged,
                labelProvider = { minutes ->
                    when (minutes) {
                        0 -> stringResource(R.string.settings_notifications_lead_0)
                        10 -> stringResource(R.string.settings_notifications_lead_10)
                        else -> stringResource(R.string.settings_notifications_lead_5)
                    }
                }
            )
        }
    }
}

/**
 * Tarjeta interactiva de configuracion y estado del permiso de notificaciones del sistema.
 * Disenada para su reutilizacion en el walkthrough de bienvenida y la pantalla de ajustes de permisos.
 *
 * @param hasPermission Indica si el permiso POST_NOTIFICATIONS se encuentra concedido.
 * @param onRequestPermission Callback para invocar el launcher de permisos o ajustes del sistema.
 * @param shape Forma geometrica exterior adaptada a esquinas independientes o listas conectadas.
 * @param modifier Modificador base de Compose.
 */
@Composable
internal fun NotificationPermissionSettingCard(
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    PermissionStatusCard(
        title = stringResource(R.string.settings_permissions_notif_title),
        description = stringResource(R.string.settings_permissions_notif_desc),
        icon = painterResource(R.drawable.ic_notifications),
        isGranted = hasPermission,
        grantedLabel = stringResource(R.string.settings_permissions_notif_granted),
        actionLabel = stringResource(R.string.settings_permissions_notif_action),
        onRequest = onRequestPermission,
        shape = shape,
        modifier = modifier
    )
}

/**
 * Tarjeta interactiva para gestionar y solicitar el permiso de alarmas exactas del sistema.
 * Garantiza que el despertador de partidos arranque puntual sin retrasos de Doze.
 *
 * @param hasPermission Indica si el permiso de alarmas exactas esta concedido.
 * @param onRequestPermission Callback para abrir los ajustes de alarmas y recordatorios del sistema.
 * @param shape Forma geometrica exterior adaptada a listas conectadas.
 * @param modifier Modificador base de Compose.
 */
@Composable
internal fun ExactAlarmPermissionSettingCard(
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    PermissionStatusCard(
        title = stringResource(R.string.settings_permissions_alarm_title),
        description = stringResource(R.string.settings_permissions_alarm_desc),
        icon = painterResource(R.drawable.ic_notifications_active),
        isGranted = hasPermission,
        grantedLabel = stringResource(R.string.settings_permissions_alarm_granted),
        actionLabel = stringResource(R.string.settings_permissions_alarm_action),
        onRequest = onRequestPermission,
        shape = shape,
        modifier = modifier
    )
}

/**
 * Tarjeta interactiva para gestionar y solicitar la excepcion de optimizaciones de bateria.
 * Permite que los servicios en segundo plano de Ulama funcionen sin restricciones del sistema.
 *
 * @param isIgnoringBatteryOptimizations Indica si la app ya esta exenta de restricciones de bateria.
 * @param onRequestIgnoreBattery Callback para abrir el dialogo del sistema o ajustes de bateria.
 * @param shape Forma geometrica exterior adaptada a esquinas independientes o listas conectadas.
 * @param modifier Modificador base de Compose.
 */
@Composable
internal fun BatteryOptimizationSettingCard(
    isIgnoringBatteryOptimizations: Boolean,
    onRequestIgnoreBattery: () -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    PermissionStatusCard(
        title = stringResource(R.string.settings_permissions_battery_title),
        description = stringResource(R.string.settings_permissions_battery_desc),
        icon = painterResource(R.drawable.ic_system_update),
        isGranted = isIgnoringBatteryOptimizations,
        grantedLabel = stringResource(R.string.settings_permissions_battery_unrestricted),
        actionLabel = stringResource(R.string.settings_permissions_battery_action),
        onRequest = onRequestIgnoreBattery,
        shape = shape,
        modifier = modifier
    )
}

/**
 * Contenedor visual generico para elementos de estado de permisos y capacidades del sistema.
 * Presenta el estado concedido con distintivo de confirmacion o un boton de accion directa.
 */
@Composable
private fun PermissionStatusCard(
    title: String,
    description: String,
    icon: Painter,
    isGranted: Boolean,
    grantedLabel: String,
    actionLabel: String,
    onRequest: () -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = UlamaTheme.borders.cardBorder,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(UlamaTheme.spacing.medium)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = UlamaTheme.spacing.small)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(UlamaTheme.spacing.medium))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (isGranted) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = UlamaTheme.spacing.small)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(UlamaTheme.spacing.small))
                        Text(
                            text = grantedLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            } else {
                Button(
                    onClick = onRequest,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        painter = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(UlamaTheme.spacing.small))
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/**
 * Fila interactiva con interruptor de Material 3 Expressive que incluye iconos de verificacion y cierre en el thumb.
 */
@Composable
private fun SettingsSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    iconContentDescription: String? = null,
    shape: androidx.compose.ui.graphics.Shape? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val clickModifier = if (shape != null) {
        modifier
            .fillMaxWidth()
            .bounceClick(enabled = true, interactionSource = interactionSource)
            .clip(shape)
    } else {
        modifier
            .fillMaxWidth()
            .bounceClick(enabled = true, interactionSource = interactionSource)
    }

    Box(
        modifier = clickModifier
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = { onCheckedChange(!checked) }
            )
    ) {
        ListItem(
            supportingContent = {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            leadingContent = if (icon != null) {
                {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = icon,
                            contentDescription = iconContentDescription,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            } else null,
            trailingContent = {
                Switch(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    thumbContent = {
                        if (checked) {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                modifier = Modifier.size(SwitchDefaults.IconSize)
                            )
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = null,
                                modifier = Modifier.size(SwitchDefaults.IconSize)
                            )
                        }
                    }
                )
            },
            colors = ListItemDefaults.colors(
                containerColor = Color.Transparent
            )
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Genera el resumen dinamico de la configuracion de apariencia activa.
 */
@Composable
@NonRestartableComposable
private fun buildAppearanceSummary(settings: AppSettings): String {
    val themeLabel = when (settings.themeMode) {
        ThemeMode.SYSTEM -> stringResource(R.string.settings_theme_mode_system)
        ThemeMode.LIGHT -> stringResource(R.string.settings_theme_mode_light)
        ThemeMode.DARK -> stringResource(R.string.settings_theme_mode_dark)
        ThemeMode.AMOLED -> stringResource(R.string.settings_theme_mode_amoled)
    }
    val paletteLabel = stringResource(settings.colorPalette.labelRes)
    val motionLabel = when (settings.motionStyle) {
        MotionStyle.EXPRESSIVE -> stringResource(R.string.settings_motion_expressive)
        MotionStyle.STANDARD -> stringResource(R.string.settings_motion_standard)
    }
    return "$themeLabel · $paletteLabel · $motionLabel"
}

/**
 * Genera el resumen contextual del idioma de la aplicacion actualmente seleccionado.
 * Utiliza when para mapear de manera estricta cada valor del enum a su cadena correspondiente.
 */
@Composable
@NonRestartableComposable
private fun buildLanguageSummary(language: AppLanguage): String {
    return stringResource(language.localizedNameRes)
}

/**
 * Genera el resumen dinamico de la configuracion de notificaciones activa.
 */
@Composable
@NonRestartableComposable
private fun buildNotificationsSummary(settings: AppSettings): String {
    return when (settings.notificationLeadMinutes) {
        0 -> stringResource(R.string.settings_notifications_lead_summary_0)
        10 -> stringResource(R.string.settings_notifications_lead_summary_10)
        else -> stringResource(R.string.settings_notifications_lead_summary_5)
    }
}

/**
 * Subpantalla de seleccion de idioma inspirada en Google Pixel y Material 3 Expressive.
 * Permite conmutar la aplicacion entre la configuracion regional del sistema, espanol e ingles,
 * aplicando el cambio inmediatamente mediante LocaleManager en Android 13+.
 *
 * @param currentLanguage Idioma actualmente configurado en la app.
 * @param onAppLanguageChanged Callback invocado al seleccionar un idioma diferente.
 * @param onBackClick Accion para retornar a la vista raiz de ajustes.
 */
@Composable
private fun LanguageSettingsContent(
    currentLanguage: AppLanguage,
    onAppLanguageChanged: (AppLanguage) -> Unit,
    showBackButton: Boolean = true,
    onBackClick: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            SettingsSubscreenTopAppBar(
                titleRes = R.string.settings_section_language,
                showBackButton = showBackButton,
                onBackClick = onBackClick,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = UlamaTheme.spacing.screenHorizontalCompact)
                .padding(top = UlamaTheme.spacing.medium)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = UlamaTheme.dimensions.maxContentWidth)
            ) {
                Text(
                    text = stringResource(R.string.settings_language_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(
                        start = UlamaTheme.spacing.medium,
                        bottom = UlamaTheme.spacing.small
                    )
                )

                val topShape = RoundedCornerShape(
                    topStart = UlamaTheme.shapes.cardRestRadius,
                    topEnd = UlamaTheme.shapes.cardRestRadius,
                    bottomStart = UlamaTheme.shapes.cardConnectedInnerRadius,
                    bottomEnd = UlamaTheme.shapes.cardConnectedInnerRadius
                )
                val middleShape = RoundedCornerShape(UlamaTheme.shapes.cardConnectedInnerRadius)
                val bottomShape = RoundedCornerShape(
                    topStart = UlamaTheme.shapes.cardConnectedInnerRadius,
                    topEnd = UlamaTheme.shapes.cardConnectedInnerRadius,
                    bottomStart = UlamaTheme.shapes.cardRestRadius,
                    bottomEnd = UlamaTheme.shapes.cardRestRadius
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.connectedCardSpacing),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val languages = AppLanguage.entries
                    languages.forEachIndexed { index, language ->
                        val shape = when (index) {
                            0 -> topShape
                            languages.lastIndex -> bottomShape
                            else -> middleShape
                        }
                        val title = language.nativeName ?: stringResource(language.localizedNameRes)
                        val description = if (language.nativeName != null) {
                            stringResource(language.localizedNameRes)
                        } else {
                            stringResource(language.descriptionRes ?: language.localizedNameRes)
                        }

                        LanguageOptionCard(
                            title = title,
                            description = description,
                            isSelected = currentLanguage == language,
                            onClick = { onAppLanguageChanged(language) },
                            shape = shape,
                            modifier = Modifier.animateListEntry(index = index, key = language.name)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Tarjeta interactiva de seleccion de idioma para la lista conectada.
 * Aplica la regla Clip Before Click para asegurar que la respuesta tactil coincida con las esquinas redondeadas.
 *
 * @param title Titulo descriptivo de la opcion de idioma.
 * @param description Subtitulo explicativo de la procedencia del idioma.
 * @param isSelected Estado de seleccion de esta opcion.
 * @param onClick Accion al pulsar sobre la tarjeta.
 * @param shape Geometria de la tarjeta adaptada a su posicion en la lista conectada.
 * @param modifier Modificador base de Compose.
 */
@Composable
private fun LanguageOptionCard(
    title: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = UlamaTheme.borders.cardBorder,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                    onClick = onClick
                )
        ) {
            ListItem(
                supportingContent = {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingContent = if (isSelected) {
                    {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else null,
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent
                )
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/**
 * Subpantalla de Notificaciones con diseno Pixel: tarjeta homogenea con selector
 * de 3 opciones (0 min, 5 min y 10 min) utilizando UlamaSegmentedTabs.
 */
@Composable
private fun NotificationsSettingsContent(
    appSettings: AppSettings,
    onNotificationLeadMinutesChanged: (Int) -> Unit,
    onAutoFollowFavoritesChanged: (Boolean) -> Unit,
    onNavigateToPermissions: () -> Unit,
    showBackButton: Boolean = true,
    onBackClick: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val context = LocalContext.current

    var hasAllPermissions by remember {
        mutableStateOf(
            checkNotificationPermission(context) &&
                MatchAlarmScheduler.canScheduleExactAlarms(context) &&
                checkBatteryOptimization(context)
        )
    }

    LifecycleResumeEffect(Unit) {
        hasAllPermissions = checkNotificationPermission(context) &&
            MatchAlarmScheduler.canScheduleExactAlarms(context) &&
            checkBatteryOptimization(context)
        onPauseOrDispose { }
    }

    val showPermissionsWarning = appSettings.autoFollowFavorites && !hasAllPermissions
    val restRadius = UlamaTheme.shapes.cardRestRadius
    val innerRadius = UlamaTheme.shapes.cardConnectedInnerRadius
    val topConnectedShape = remember(restRadius, innerRadius) {
        RoundedCornerShape(
            topStart = restRadius,
            topEnd = restRadius,
            bottomStart = innerRadius,
            bottomEnd = innerRadius
        )
    }
    val bottomConnectedShape = remember(restRadius, innerRadius) {
        RoundedCornerShape(
            topStart = innerRadius,
            topEnd = innerRadius,
            bottomStart = restRadius,
            bottomEnd = restRadius
        )
    }
    val autoFollowCardShape = if (showPermissionsWarning) topConnectedShape else UlamaTheme.shapes.card

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            SettingsSubscreenTopAppBar(
                titleRes = R.string.settings_section_notifications,
                showBackButton = showBackButton,
                onBackClick = onBackClick,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = UlamaTheme.spacing.screenHorizontalCompact)
                .padding(top = UlamaTheme.spacing.medium)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = UlamaTheme.dimensions.maxContentWidth)
            ) {
                Text(
                    text = stringResource(R.string.settings_notifications_section_lead),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(
                        start = UlamaTheme.spacing.medium,
                        bottom = UlamaTheme.spacing.small
                    )
                )

                // Elemento superior: Selector de anticipacion de inicio con Connected Button Group
                NotificationLeadSettingCard(
                    leadMinutes = appSettings.notificationLeadMinutes,
                    onNotificationLeadMinutesChanged = onNotificationLeadMinutesChanged,
                    shape = UlamaTheme.shapes.card,
                    modifier = Modifier.animateListEntry(index = 0, key = "notifications_lead")
                )

                Spacer(modifier = Modifier.height(UlamaTheme.spacing.large))

                Text(
                    text = stringResource(R.string.settings_notifications_section_favorites),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(
                        start = UlamaTheme.spacing.medium,
                        bottom = UlamaTheme.spacing.small
                    )
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.connectedCardSpacing),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = autoFollowCardShape,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = UlamaTheme.borders.cardBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateListEntry(index = 1, key = "notifications_auto_follow")
                    ) {
                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_notifications_auto_follow_favorites_title),
                            description = stringResource(R.string.settings_notifications_auto_follow_favorites_desc),
                            checked = appSettings.autoFollowFavorites,
                            onCheckedChange = onAutoFollowFavoritesChanged,
                            icon = painterResource(R.drawable.ic_star),
                            iconContentDescription = stringResource(R.string.cd_fav_teams_star),
                            shape = autoFollowCardShape
                        )
                    }

                    if (showPermissionsWarning) {
                        val warningInteractionSource = remember { MutableInteractionSource() }
                        Surface(
                            shape = bottomConnectedShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateListEntry(index = 2, key = "notifications_permissions_warning")
                                .clip(bottomConnectedShape)
                                .bounceClick(enabled = true, interactionSource = warningInteractionSource)
                                .clickable(
                                    interactionSource = warningInteractionSource,
                                    indication = ripple(),
                                    onClick = onNavigateToPermissions
                                )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(UlamaTheme.spacing.medium)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_security),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(UlamaTheme.spacing.medium))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.settings_notifications_permissions_warning_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = stringResource(R.string.settings_notifications_permissions_warning_desc),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }

                                Spacer(modifier = Modifier.width(UlamaTheme.spacing.small))

                                Icon(
                                    painter = painterResource(R.drawable.ic_chevron_right),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(UlamaTheme.spacing.large))
            }
        }
    }
}

/**
 * Subpantalla de Permisos del sistema inspirada en Material 3 Expressive.
 * Centraliza la verificacion y solicitud del permiso de notificaciones y la
 * excepcion de optimizaciones de bateria para garantizar el funcionamiento
 * en segundo plano de las alertas y la Now Bar.
 *
 * @param onBackClick Accion para retornar a la vista raiz de ajustes.
 */
@Composable
private fun PermissionsSettingsContent(
    showBackButton: Boolean = true,
    onBackClick: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val context = LocalContext.current

    var hasNotificationPermission by remember {
        mutableStateOf(checkNotificationPermission(context))
    }
    var hasExactAlarmPermission by remember {
        mutableStateOf(MatchAlarmScheduler.canScheduleExactAlarms(context))
    }
    var isIgnoringBattery by remember {
        mutableStateOf(checkBatteryOptimization(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
    }

    LifecycleResumeEffect(Unit) {
        hasNotificationPermission = checkNotificationPermission(context)
        hasExactAlarmPermission = MatchAlarmScheduler.canScheduleExactAlarms(context)
        isIgnoringBattery = checkBatteryOptimization(context)
        onPauseOrDispose { }
    }

    val restRadius = UlamaTheme.shapes.cardRestRadius
    val innerRadius = UlamaTheme.shapes.cardConnectedInnerRadius
    val topConnectedShape = remember(restRadius, innerRadius) {
        RoundedCornerShape(
            topStart = restRadius,
            topEnd = restRadius,
            bottomStart = innerRadius,
            bottomEnd = innerRadius
        )
    }
    val middleConnectedShape = remember(innerRadius) {
        RoundedCornerShape(innerRadius)
    }
    val bottomConnectedShape = remember(restRadius, innerRadius) {
        RoundedCornerShape(
            topStart = innerRadius,
            topEnd = innerRadius,
            bottomStart = restRadius,
            bottomEnd = restRadius
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            SettingsSubscreenTopAppBar(
                titleRes = R.string.settings_section_permissions,
                showBackButton = showBackButton,
                onBackClick = onBackClick,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = UlamaTheme.spacing.screenHorizontalCompact)
                .padding(top = UlamaTheme.spacing.medium)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = UlamaTheme.dimensions.maxContentWidth)
            ) {
                Text(
                    text = stringResource(R.string.settings_section_permissions),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(
                        start = UlamaTheme.spacing.medium,
                        bottom = UlamaTheme.spacing.small
                    )
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.connectedCardSpacing),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    NotificationPermissionSettingCard(
                        hasPermission = hasNotificationPermission,
                        onRequestPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                openAppNotificationSettings(context)
                            }
                        },
                        shape = topConnectedShape,
                        modifier = Modifier.animateListEntry(index = 0, key = "permissions_notif")
                    )

                    ExactAlarmPermissionSettingCard(
                        hasPermission = hasExactAlarmPermission,
                        onRequestPermission = {
                            requestExactAlarmPermission(context)
                        },
                        shape = middleConnectedShape,
                        modifier = Modifier.animateListEntry(index = 1, key = "permissions_exact_alarm")
                    )

                    BatteryOptimizationSettingCard(
                        isIgnoringBatteryOptimizations = isIgnoringBattery,
                        onRequestIgnoreBattery = {
                            requestIgnoreBatteryOptimizations(context)
                        },
                        shape = bottomConnectedShape,
                        modifier = Modifier.animateListEntry(index = 2, key = "permissions_battery")
                    )
                }
            }
        }
    }
}

/**
 * Determina si el permiso POST_NOTIFICATIONS se encuentra concedido en el sistema.
 */
private fun checkNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

/**
 * Determina si la aplicacion esta exenta de optimizaciones de bateria del sistema.
 */
private fun checkBatteryOptimization(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        powerManager?.isIgnoringBatteryOptimizations(context.packageName) == true
    } else {
        true
    }
}

/**
 * Redirige a los ajustes de notificaciones de la aplicacion en el sistema.
 */
private fun openAppNotificationSettings(context: Context) {
    try {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        context.startActivity(fallback)
    }
}

/**
 * Abre la pantalla del sistema para otorgar permiso de alarmas y recordatorios exactos.
 */
private fun requestExactAlarmPermission(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        try {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
            context.startActivity(fallback)
        }
    }
}

/**
 * Solicita la exclusion de optimizaciones de bateria o abre la pantalla correspondiente del sistema.
 */
private fun requestIgnoreBatteryOptimizations(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        try {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:${context.packageName}")
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                context.startActivity(intent)
            } catch (_: Exception) {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                context.startActivity(intent)
            }
        }
    }
}

/**
 * Subpantalla de Informacion de la aplicacion inspirada en Material 3 Expressive.
 * Despliega tarjetas independientes con esquinas redondeadas generosas para
 * presentar la identidad de Ulama, su version, la autoria de ixeken studios y la licencia GPL-3.0.
 *
 * @param onBackClick Accion para retornar a la vista principal de ajustes.
 */
@Composable
private fun AboutSettingsContent(
    appSettings: AppSettings,
    onCheckUpdatesOnStartChanged: (Boolean) -> Unit,
    onShowWalkthrough: () -> Unit,
    showBackButton: Boolean = true,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var activeSheet by remember { mutableStateOf(AboutSheetType.NONE) }
    val uriHandler = LocalUriHandler.current

    var showManualConfirmDialog by remember { mutableStateOf(false) }
    var showStartConfirmDialog by remember { mutableStateOf(false) }
    var isCheckingUpdates by remember { mutableStateOf(false) }
    var updateResult by remember { mutableStateOf<UpdateCheckResult?>(null) }
    val updateChecker = remember(context) { GithubUpdateChecker(context) }

    when (activeSheet) {
        AboutSheetType.CHANGELOG -> ChangelogBottomSheet(onDismissRequest = { activeSheet = AboutSheetType.NONE })
        AboutSheetType.THIRD_PARTY -> ThirdPartyBottomSheet(onDismissRequest = { activeSheet = AboutSheetType.NONE })
        AboutSheetType.LICENSE -> LicenseBottomSheet(onDismissRequest = { activeSheet = AboutSheetType.NONE })
        AboutSheetType.NONE -> Unit
    }

    if (showManualConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showManualConfirmDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.dialog_update_confirm_manual_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.dialog_update_confirm_manual_desc),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showManualConfirmDialog = false
                        isCheckingUpdates = true
                        coroutineScope.launch {
                            val result = updateChecker.checkForUpdates()
                            isCheckingUpdates = false
                            updateResult = result
                        }
                    }
                ) {
                    Text(text = stringResource(R.string.dialog_update_action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualConfirmDialog = false }) {
                    Text(text = stringResource(R.string.dialog_update_action_cancel))
                }
            }
        )
    }

    if (showStartConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showStartConfirmDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.dialog_update_confirm_on_start_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.dialog_update_confirm_on_start_desc),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showStartConfirmDialog = false
                        onCheckUpdatesOnStartChanged(true)
                    }
                ) {
                    Text(text = stringResource(R.string.dialog_update_action_enable))
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartConfirmDialog = false }) {
                    Text(text = stringResource(R.string.dialog_update_action_cancel))
                }
            }
        )
    }

    if (isCheckingUpdates) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(UlamaTheme.spacing.medium)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp
                    )
                    Spacer(modifier = Modifier.width(UlamaTheme.spacing.medium))
                    Text(
                        text = stringResource(R.string.dialog_update_checking),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        )
    }

    when (val result = updateResult) {
        is UpdateCheckResult.NoInternet -> {
            AlertDialog(
                onDismissRequest = { updateResult = null },
                title = {
                    Text(
                        text = stringResource(R.string.dialog_update_no_internet_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.dialog_update_no_internet_desc),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(onClick = { updateResult = null }) {
                        Text(text = stringResource(R.string.dialog_update_action_accept))
                    }
                }
            )
        }
        is UpdateCheckResult.RepoNotFoundOrPrivate -> {
            AlertDialog(
                onDismissRequest = { updateResult = null },
                title = {
                    Text(
                        text = stringResource(R.string.dialog_update_repo_unavailable_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.dialog_update_repo_unavailable_desc),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(onClick = { updateResult = null }) {
                        Text(text = stringResource(R.string.dialog_update_action_accept))
                    }
                }
            )
        }
        is UpdateCheckResult.UpToDate -> {
            AlertDialog(
                onDismissRequest = { updateResult = null },
                title = {
                    Text(
                        text = stringResource(R.string.dialog_update_up_to_date_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.dialog_update_up_to_date_desc, result.version),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(onClick = { updateResult = null }) {
                        Text(text = stringResource(R.string.dialog_update_action_accept))
                    }
                }
            )
        }
        is UpdateCheckResult.NewVersionAvailable -> {
            AlertDialog(
                onDismissRequest = { updateResult = null },
                title = {
                    Text(
                        text = stringResource(R.string.dialog_update_new_version_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.dialog_update_new_version_desc, result.version),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            try {
                                uriHandler.openUri(result.releaseUrl)
                            } catch (_: Exception) {
                            }
                            updateResult = null
                        }
                    ) {
                        Text(text = stringResource(R.string.dialog_update_new_version_action_download))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { updateResult = null }) {
                        Text(text = stringResource(R.string.dialog_update_new_version_action_later))
                    }
                }
            )
        }
        is UpdateCheckResult.AheadOfRelease -> {
            AlertDialog(
                onDismissRequest = { updateResult = null },
                title = {
                    Text(
                        text = stringResource(R.string.dialog_update_ahead_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = stringResource(
                            R.string.dialog_update_ahead_desc,
                            result.installedVersion,
                            result.releaseVersion
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(onClick = { updateResult = null }) {
                        Text(text = stringResource(R.string.dialog_update_action_accept))
                    }
                }
            )
        }
        null -> Unit
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            SettingsSubscreenTopAppBar(
                titleRes = R.string.settings_section_about,
                showBackButton = showBackButton,
                onBackClick = onBackClick,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = UlamaTheme.spacing.screenHorizontalCompact)
                .padding(top = UlamaTheme.spacing.medium, bottom = UlamaTheme.spacing.extraLarge)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = UlamaTheme.dimensions.maxContentWidth)
            ) {
                val topConnectedShape = RoundedCornerShape(
                    topStart = UlamaTheme.shapes.cardRestRadius,
                    topEnd = UlamaTheme.shapes.cardRestRadius,
                    bottomStart = UlamaTheme.shapes.cardConnectedInnerRadius,
                    bottomEnd = UlamaTheme.shapes.cardConnectedInnerRadius
                )
                val middleConnectedShape = RoundedCornerShape(
                    topStart = UlamaTheme.shapes.cardConnectedInnerRadius,
                    topEnd = UlamaTheme.shapes.cardConnectedInnerRadius,
                    bottomStart = UlamaTheme.shapes.cardConnectedInnerRadius,
                    bottomEnd = UlamaTheme.shapes.cardConnectedInnerRadius
                )
                val bottomConnectedShape = RoundedCornerShape(
                    topStart = UlamaTheme.shapes.cardConnectedInnerRadius,
                    topEnd = UlamaTheme.shapes.cardConnectedInnerRadius,
                    bottomStart = UlamaTheme.shapes.cardRestRadius,
                    bottomEnd = UlamaTheme.shapes.cardRestRadius
                )

                // Tarjeta de marca con emblema mesoamericano y version
                AboutBrandCard(modifier = Modifier.animateListEntry(index = 0, key = "about_brand"))

                Spacer(modifier = Modifier.height(UlamaTheme.spacing.small))

                // Grupo conectado de notas de cambios y repositorio
                Column(
                    verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.connectedCardSpacing),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Opcion para consultar el registro historico de cambios
                    AboutActionCard(
                        title = stringResource(R.string.settings_about_changelog_title),
                        icon = painterResource(R.drawable.ic_history),
                        iconContentDescription = stringResource(R.string.cd_settings_about_changelog),
                        onClick = { activeSheet = AboutSheetType.CHANGELOG },
                        shape = topConnectedShape,
                        modifier = Modifier.animateListEntry(index = 1, key = "about_changelog")
                    )

                    // Opcion para repetir la guia de bienvenida
                    AboutActionCard(
                        title = stringResource(R.string.settings_about_walkthrough_title),
                        icon = painterResource(R.drawable.ic_animation),
                        iconContentDescription = stringResource(R.string.cd_settings_about_walkthrough),
                        onClick = onShowWalkthrough,
                        shape = middleConnectedShape,
                        modifier = Modifier.animateListEntry(index = 2, key = "about_walkthrough")
                    )

                    // Tarjeta de autoria que enlaza al perfil de organizacion en GitHub con el logo de Ixeken
                    AboutActionCard(
                        title = stringResource(R.string.settings_about_creator_label) + " " + stringResource(R.string.settings_about_creator_name),
                        icon = painterResource(R.drawable.ic_ixeken_logo),
                        iconContentDescription = stringResource(R.string.cd_settings_about_creator),
                        onClick = {
                            try {
                                uriHandler.openUri("https://github.com/Ixeken-Studios")
                            } catch (_: Exception) {
                            }
                        },
                        shape = middleConnectedShape,
                        modifier = Modifier.animateListEntry(index = 3, key = "about_creator")
                    )

                    // Opcion para explorar el repositorio de codigo fuente
                    AboutActionCard(
                        title = stringResource(R.string.settings_about_repository_title),
                        icon = painterResource(R.drawable.ic_code),
                        iconContentDescription = stringResource(R.string.cd_settings_about_repository),
                        onClick = {
                            try {
                                uriHandler.openUri("https://github.com/Ixeken-Studios/ulama-app")
                            } catch (_: Exception) {
                            }
                        },
                        shape = middleConnectedShape,
                        modifier = Modifier.animateListEntry(index = 4, key = "about_repo")
                    )

                    // Tarjeta interactiva para consultar la licencia GPL-3.0
                    AboutActionCard(
                        title = stringResource(R.string.settings_about_license_name),
                        icon = painterResource(R.drawable.ic_description),
                        iconContentDescription = stringResource(R.string.cd_settings_about_license),
                        onClick = { activeSheet = AboutSheetType.LICENSE },
                        shape = middleConnectedShape,
                        modifier = Modifier.animateListEntry(index = 5, key = "about_license")
                    )

                    // Tarjeta interactiva para consultar licencias y fuentes de terceros
                    AboutActionCard(
                        title = stringResource(R.string.settings_about_third_party_title),
                        icon = painterResource(R.drawable.ic_info),
                        iconContentDescription = stringResource(R.string.cd_settings_about_third_party),
                        onClick = { activeSheet = AboutSheetType.THIRD_PARTY },
                        shape = bottomConnectedShape,
                        modifier = Modifier.animateListEntry(index = 6, key = "about_third_party")
                    )
                }

                Spacer(modifier = Modifier.height(UlamaTheme.spacing.small))

                // Grupo conectado de opciones de actualizacion
                Column(
                    verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.connectedCardSpacing),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Opcion para consultar actualizaciones disponibles
                    AboutActionCard(
                        title = stringResource(R.string.settings_about_check_updates_title),
                        icon = painterResource(R.drawable.ic_update),
                        iconContentDescription = stringResource(R.string.cd_settings_about_check_updates),
                        onClick = { showManualConfirmDialog = true },
                        shape = topConnectedShape,
                        modifier = Modifier.animateListEntry(index = 7, key = "about_check_updates")
                    )

                    // Conmutador para comprobar actualizaciones al iniciar la aplicacion
                    AboutSwitchCard(
                        title = stringResource(R.string.settings_about_check_on_start_title),
                        description = stringResource(R.string.settings_about_check_on_start_desc),
                        icon = painterResource(R.drawable.ic_system_update),
                        iconContentDescription = stringResource(R.string.cd_settings_about_check_on_start),
                        checked = appSettings.checkUpdatesOnStart,
                        onCheckedChange = { willEnable ->
                            if (willEnable) {
                                showStartConfirmDialog = true
                            } else {
                                onCheckUpdatesOnStartChanged(false)
                            }
                        },
                        shape = bottomConnectedShape,
                        modifier = Modifier.animateListEntry(index = 8, key = "about_check_on_start")
                    )
                }

                Spacer(modifier = Modifier.height(UlamaTheme.spacing.large))

                Text(
                    text = stringResource(R.string.settings_about_palestine_support),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateListEntry(index = 9, key = "about_palestine_support")
                )
            }
        }
    }
}

/**
 * Tarjeta de identidad de marca que despliega el emblema de Ulama junto
 * con el nombre de la aplicacion y su distintivo de version en formato pildora.
 */
@Composable
private fun AboutBrandCard(
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(UlamaTheme.shapes.cardRestRadius)

    Surface(
        shape = cardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = UlamaTheme.borders.cardBorder,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(UlamaTheme.spacing.large)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(RadiusLarge))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_launcher_monochrome),
                    contentDescription = stringResource(R.string.cd_settings_about_app_logo),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(46.dp)
                )
            }

            Spacer(modifier = Modifier.width(UlamaTheme.spacing.large))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.width(UlamaTheme.spacing.small))

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = stringResource(R.string.settings_about_version_label),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(
                                horizontal = UlamaTheme.spacing.small,
                                vertical = UlamaTheme.spacing.extraSmall
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(UlamaTheme.spacing.extraSmall))

                Text(
                    text = stringResource(R.string.settings_about_brand_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Tarjeta interactiva generica para filas informativas y de navegacion en la seccion Acerca de.
 * Centraliza la geometria de esquinas, el distintivo circular y la respuesta tactil para evitar duplicacion.
 */
@Composable
private fun AboutActionCard(
    title: String,
    icon: Painter,
    iconContentDescription: String?,
    onClick: () -> Unit,
    shape: Shape = RoundedCornerShape(UlamaTheme.shapes.cardRestRadius),
    modifier: Modifier = Modifier
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = UlamaTheme.borders.cardBorder,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = UlamaTheme.spacing.normal,
                    vertical = UlamaTheme.spacing.normal
                )
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Icon(
                    painter = icon,
                    contentDescription = iconContentDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(UlamaTheme.spacing.normal))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Tarjeta interactiva con conmutador Switch para configurar la verificacion de actualizaciones al arrancar.
 * Implementa el patron visual de Google Pixel con iconos en el thumb para estados activo e inactivo.
 */
@Composable
private fun AboutSwitchCard(
    title: String,
    description: String,
    icon: Painter,
    iconContentDescription: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    shape: Shape = RoundedCornerShape(UlamaTheme.shapes.cardRestRadius),
    modifier: Modifier = Modifier
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = UlamaTheme.borders.cardBorder,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = { onCheckedChange(!checked) }
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = UlamaTheme.spacing.normal,
                    vertical = UlamaTheme.spacing.normal
                )
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Icon(
                    painter = icon,
                    contentDescription = iconContentDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(UlamaTheme.spacing.normal))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(UlamaTheme.spacing.small))

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                thumbContent = if (checked) {
                    {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize)
                        )
                    }
                } else {
                    {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize)
                        )
                    }
                }
            )
        }
    }
}

/**
 * Tipos de hojas modales inferiores desplegables en la seccion Acerca de.
 * Centraliza la seleccion modal para evitar proliferacion de banderas booleanas independientes.
 */
private enum class AboutSheetType {
    NONE,
    CHANGELOG,
    THIRD_PARTY,
    LICENSE
}

/**
 * Contenedor base para hojas modales inferiores en la seccion Acerca de.
 * Provee barra de arrastre estandarizada, cabecera con titulo, subtitulo y boton de cierre circular.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AboutBaseBottomSheet(
    title: String,
    subtitle: String,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = UlamaTheme.spacing.normal)
                .padding(bottom = UlamaTheme.spacing.listBottomPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = UlamaTheme.spacing.medium)
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(end = 48.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onDismissRequest,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .clip(CircleShape)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.cd_close_sheet),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = UlamaTheme.dimensions.maxContentWidth)
                    .verticalScroll(rememberScrollState()),
                content = content
            )
        }
    }
}

/**
 * Tarjeta de caracteristica para hojas modales con distintivo circular e informacion estructurada.
 */
@Composable
private fun AboutFeatureItemCard(
    title: String,
    description: String,
    icon: Painter,
    shape: Shape = RoundedCornerShape(UlamaTheme.shapes.cardRestRadius),
    modifier: Modifier = Modifier
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = UlamaTheme.borders.cardBorder,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxWidth()
                .padding(UlamaTheme.spacing.medium)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(UlamaTheme.spacing.medium))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(UlamaTheme.spacing.extraSmall))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Hoja modal con el desglose de cambios y nuevas caracteristicas en Ulama 2.5.0.
 */
@Composable
private fun ChangelogBottomSheet(
    onDismissRequest: () -> Unit
) {
    val restRadius = UlamaTheme.shapes.cardRestRadius
    val innerRadius = UlamaTheme.shapes.cardConnectedInnerRadius
    val singleShape = remember(restRadius) { RoundedCornerShape(restRadius) }
    val topShape = remember(restRadius, innerRadius) {
        RoundedCornerShape(
            topStart = restRadius,
            topEnd = restRadius,
            bottomStart = innerRadius,
            bottomEnd = innerRadius
        )
    }
    val middleShape = remember(innerRadius) { RoundedCornerShape(innerRadius) }
    val bottomShape = remember(restRadius, innerRadius) {
        RoundedCornerShape(
            topStart = innerRadius,
            topEnd = innerRadius,
            bottomStart = restRadius,
            bottomEnd = restRadius
        )
    }
    AboutBaseBottomSheet(
        title = stringResource(R.string.settings_about_changelog_sheet_title),
        subtitle = stringResource(R.string.settings_about_changelog_sheet_subtitle),
        onDismissRequest = onDismissRequest
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.connectedCardSpacing),
            modifier = Modifier.fillMaxWidth()
        ) {
            changelogFeatureEntries.forEachIndexed { index, (titleRes, descRes, iconRes) ->
                val shape = when {
                    changelogFeatureEntries.size == 1 -> singleShape
                    index == 0 -> topShape
                    index == changelogFeatureEntries.lastIndex -> bottomShape
                    else -> middleShape
                }
                AboutFeatureItemCard(
                    title = stringResource(titleRes),
                    description = stringResource(descRes),
                    icon = painterResource(iconRes),
                    shape = shape
                )
            }
        }
    }
}

/**
 * Hoja modal con el detalle de las fuentes de datos deportivas y licencias de terceros.
 */
@Composable
private fun ThirdPartyBottomSheet(
    onDismissRequest: () -> Unit
) {
    val topShape = RoundedCornerShape(
        topStart = UlamaTheme.shapes.cardRestRadius,
        topEnd = UlamaTheme.shapes.cardRestRadius,
        bottomStart = UlamaTheme.shapes.cardConnectedInnerRadius,
        bottomEnd = UlamaTheme.shapes.cardConnectedInnerRadius
    )
    val bottomShape = RoundedCornerShape(
        topStart = UlamaTheme.shapes.cardConnectedInnerRadius,
        topEnd = UlamaTheme.shapes.cardConnectedInnerRadius,
        bottomStart = UlamaTheme.shapes.cardRestRadius,
        bottomEnd = UlamaTheme.shapes.cardRestRadius
    )

    AboutBaseBottomSheet(
        title = stringResource(R.string.settings_about_third_party_sheet_title),
        subtitle = stringResource(R.string.settings_about_third_party_sheet_subtitle),
        onDismissRequest = onDismissRequest
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.connectedCardSpacing),
            modifier = Modifier.fillMaxWidth()
        ) {
            AboutFeatureItemCard(
                title = stringResource(R.string.settings_about_third_party_espn_title),
                description = stringResource(R.string.settings_about_third_party_espn_desc),
                icon = painterResource(R.drawable.ic_info),
                shape = topShape
            )
            AboutFeatureItemCard(
                title = stringResource(R.string.settings_about_third_party_oss_title),
                description = stringResource(R.string.settings_about_third_party_oss_desc),
                icon = painterResource(R.drawable.ic_code),
                shape = bottomShape
            )
        }
    }
}

/**
 * Hoja modal con los terminos de la licencia GNU GPL v3.0 de Ulama.
 */
@Composable
private fun LicenseBottomSheet(
    onDismissRequest: () -> Unit
) {
    AboutBaseBottomSheet(
        title = stringResource(R.string.settings_about_license_sheet_title),
        subtitle = stringResource(R.string.settings_about_license_sheet_subtitle),
        onDismissRequest = onDismissRequest
    ) {
        Surface(
            shape = RoundedCornerShape(UlamaTheme.shapes.cardRestRadius),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = UlamaTheme.borders.cardBorder,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.settings_about_license_text),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(UlamaTheme.spacing.large)
            )
        }
    }
}

/**
 * Hoja modal con la politica de privacidad y transparencia de uso de red de Ulama.
 * Detalla que no existe telemetria ni recoleccion de datos personales, explicando
 * el consumo de datos de las APIs publicas de ESPN.
 */
@Composable
private fun PrivacyBottomSheet(
    onDismissRequest: () -> Unit
) {
    val topShape = RoundedCornerShape(
        topStart = UlamaTheme.shapes.cardRestRadius,
        topEnd = UlamaTheme.shapes.cardRestRadius,
        bottomStart = UlamaTheme.shapes.cardConnectedInnerRadius,
        bottomEnd = UlamaTheme.shapes.cardConnectedInnerRadius
    )
    val middleShape = RoundedCornerShape(UlamaTheme.shapes.cardConnectedInnerRadius)
    val bottomShape = RoundedCornerShape(
        topStart = UlamaTheme.shapes.cardConnectedInnerRadius,
        topEnd = UlamaTheme.shapes.cardConnectedInnerRadius,
        bottomStart = UlamaTheme.shapes.cardRestRadius,
        bottomEnd = UlamaTheme.shapes.cardRestRadius
    )

    AboutBaseBottomSheet(
        title = stringResource(R.string.settings_about_privacy_sheet_title),
        subtitle = stringResource(R.string.settings_about_privacy_sheet_subtitle),
        onDismissRequest = onDismissRequest
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.connectedCardSpacing),
            modifier = Modifier.fillMaxWidth()
        ) {
            AboutFeatureItemCard(
                title = stringResource(R.string.settings_about_privacy_no_data_title),
                description = stringResource(R.string.settings_about_privacy_no_data_desc),
                icon = painterResource(R.drawable.ic_check),
                shape = topShape
            )
            AboutFeatureItemCard(
                title = stringResource(R.string.settings_about_privacy_internet_title),
                description = stringResource(R.string.settings_about_privacy_internet_desc),
                icon = painterResource(R.drawable.ic_soccer_ball),
                shape = middleShape
            )
            AboutFeatureItemCard(
                title = stringResource(R.string.settings_about_privacy_espn_title),
                description = stringResource(R.string.settings_about_privacy_espn_desc),
                icon = painterResource(R.drawable.ic_code),
                shape = bottomShape
            )
        }
    }
}


