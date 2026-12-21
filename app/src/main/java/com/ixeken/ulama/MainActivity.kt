package com.ixeken.ulama

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ixeken.ulama.core.model.ColorPalette
import com.ixeken.ulama.core.model.ControlCenterBuiltinTile
import com.ixeken.ulama.core.model.defaultControlCenterTiles
import com.ixeken.ulama.core.model.extractControlCenterLeagueCode
import com.ixeken.ulama.core.util.LocaleHelper
import com.ixeken.ulama.core.model.League
import com.ixeken.ulama.core.model.MatchState
import com.ixeken.ulama.core.model.MotionStyle
import com.ixeken.ulama.core.model.TemporalFilter
import com.ixeken.ulama.core.model.ThemeMode
import com.ixeken.ulama.core.util.ImagePreloadHelper
import com.ixeken.ulama.data.repository.AppSettingsRepositoryImpl
import com.ixeken.ulama.service.FavoriteAutoFollowJobService
import com.ixeken.ulama.service.MatchAlarmScheduler
import com.ixeken.ulama.service.MatchNotificationHelper
import com.ixeken.ulama.ui.adaptive.UlamaLayoutMode
import com.ixeken.ulama.ui.adaptive.rememberUlamaWindowLayout
import com.ixeken.ulama.ui.competitions.CompetitionsScreen
import com.ixeken.ulama.ui.components.ControlCenterLeagueHeader
import com.ixeken.ulama.ui.components.ControlCenterRuntimeState
import com.ixeken.ulama.ui.components.ControlCenterSidePanel
import com.ixeken.ulama.ui.components.PullToRefreshWithLoadingIndicator
import com.ixeken.ulama.ui.components.TemporalFilterTabs
import com.ixeken.ulama.ui.components.UlamaControlCenterSheet
import com.ixeken.ulama.ui.components.UlamaFoldBottomBar
import com.ixeken.ulama.ui.components.UlamaNavigationRail
import com.ixeken.ulama.ui.components.UlamaTopAppBar
import com.ixeken.ulama.ui.components.detail.MatchDetailBottomSheet
import com.ixeken.ulama.ui.matches.MatchesCompactPageContent
import com.ixeken.ulama.ui.matches.MatchesExpandedMultiPaneContent
import com.ixeken.ulama.ui.matches.MatchesFoldDualPaneContent
import com.ixeken.ulama.ui.matches.MatchesViewModel
import com.ixeken.ulama.ui.matches.resolveQuickSwitchLeagues
import com.ixeken.ulama.ui.settings.SettingsDetailDestination
import com.ixeken.ulama.ui.settings.SettingsScreen
import com.ixeken.ulama.ui.theme.UlamaTheme
import com.ixeken.ulama.data.update.GithubUpdateChecker
import com.ixeken.ulama.data.update.UpdateCheckResult
import com.ixeken.ulama.ui.components.OnboardingBottomSheet
import com.ixeken.ulama.ui.components.UpdateAvailableBottomSheet
import com.ixeken.ulama.ui.components.WhatsNewBottomSheet
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val pendingNotificationMatchId = mutableStateOf<String?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(MatchNotificationHelper.EXTRA_OPEN_MATCH_ID)?.let { matchId ->
            pendingNotificationMatchId.value = matchId
        }
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        intent?.getStringExtra(MatchNotificationHelper.EXTRA_OPEN_MATCH_ID)?.let { matchId ->
            pendingNotificationMatchId.value = matchId
        }
        setContent {
            val context = LocalContext.current
            val settingsRepository = remember { AppSettingsRepositoryImpl.provide(context) }
            val appSettings by settingsRepository.settings.collectAsStateWithLifecycle()

            var isCompetitionsOpen by rememberSaveable { mutableStateOf(false) }
            var competitionsInitialTeamsCode by rememberSaveable { mutableStateOf<String?>(null) }
            var isSettingsOpen by rememberSaveable { mutableStateOf(false) }
            var settingsInitialDestination by rememberSaveable {
                mutableStateOf<SettingsDetailDestination?>(null)
            }
            var isWhatsNewSheetOpen by remember { mutableStateOf(false) }
            var isOnboardingSheetOpen by remember { mutableStateOf(false) }
            var updateAvailableData by remember { mutableStateOf<UpdateCheckResult.NewVersionAvailable?>(null) }

            val openCompetitions: (League?) -> Unit = { initialLeague ->
                competitionsInitialTeamsCode = initialLeague?.code
                isCompetitionsOpen = true
            }
            val openSettings: (SettingsDetailDestination?) -> Unit = { destination ->
                settingsInitialDestination = destination
                isSettingsOpen = true
            }

            BackHandler(enabled = isSettingsOpen) {
                isSettingsOpen = false
                settingsInitialDestination = null
            }

            val darkTheme = when (appSettings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK, ThemeMode.AMOLED -> true
            }
            val isExpressive = appSettings.motionStyle == MotionStyle.EXPRESSIVE

            val view = LocalView.current
            if (!view.isInEditMode) {
                DisposableEffect(darkTheme) {
                    val window = (view.context as Activity).window
                    WindowCompat.getInsetsController(window, view).apply {
                        isAppearanceLightStatusBars = !darkTheme
                        isAppearanceLightNavigationBars = !darkTheme
                    }
                    onDispose {}
                }
            }

            UlamaTheme(
                darkTheme = darkTheme,
                colorPalette = appSettings.colorPalette,
                colorSchemeStyle = appSettings.colorSchemeStyle,
                contrastLevel = appSettings.contrastLevel,
                isAmoled = appSettings.themeMode == ThemeMode.AMOLED,
                isExpressiveMotion = isExpressive,
                dataSaver = appSettings.dataSaverMode
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    val viewModel: MatchesViewModel = viewModel(factory = MatchesViewModel.provideFactory(context))
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { isGranted ->
                    if (!isGranted) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.toast_notification_permission_needed),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                LaunchedEffect(appSettings.hasCompletedOnboarding) {
                    if (!appSettings.hasCompletedOnboarding) {
                        isOnboardingSheetOpen = true
                    }
                }

                LaunchedEffect(Unit) {
                    if (appSettings.hasCompletedOnboarding &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }

                    val currentVersion = try {
                        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "2.5.0"
                    } catch (_: Exception) {
                        "2.5.0"
                    }

                    val savedVersion = settingsRepository.settings.value.lastKnownVersion

                    when {
                        !appSettings.hasCompletedOnboarding -> settingsRepository.setLastKnownVersion(currentVersion)
                        savedVersion.isNotEmpty() && savedVersion != currentVersion -> {
                            isWhatsNewSheetOpen = true
                            settingsRepository.setLastKnownVersion(currentVersion)
                        }
                        savedVersion.isEmpty() -> settingsRepository.setLastKnownVersion(currentVersion)
                    }

                    if (appSettings.checkUpdatesOnStart) {
                        val checker = GithubUpdateChecker(context)
                        val result = checker.checkForUpdates()
                        if (result is UpdateCheckResult.NewVersionAvailable) {
                            updateAvailableData = result
                        }
                    }
                }

                val openMatchId by pendingNotificationMatchId
                LaunchedEffect(openMatchId) {
                    val targetId = openMatchId
                    if (!targetId.isNullOrBlank()) {
                        isSettingsOpen = false
                        isCompetitionsOpen = false
                        competitionsInitialTeamsCode = null
                        viewModel.selectMatchById(targetId)
                        pendingNotificationMatchId.value = null
                    }
                }

                LifecycleResumeEffect(Unit) {
                    MatchAlarmScheduler.rescheduleAllFollowed(context)
                    FavoriteAutoFollowJobService.syncSchedule(context)
                    viewModel.silentRefresh()
                    onPauseOrDispose {}
                }

                // Sondeo automatico cada 30s exclusivamente en primer plano (RESUMED) y con partidos en vivo
                val hasLiveMatches = remember(uiState.matches, uiState.selectedMatch) {
                    uiState.matches.any { it.status.state == MatchState.LIVE } ||
                        uiState.selectedMatch?.status?.state == MatchState.LIVE
                }
                val lifecycleOwner = LocalLifecycleOwner.current
                LaunchedEffect(lifecycleOwner, hasLiveMatches) {
                    if (!hasLiveMatches) return@LaunchedEffect
                    lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                        while (true) {
                            delay(30_000L)
                            viewModel.silentRefresh()
                        }
                    }
                }

                // Precargamos los escudos cuando el centro de competiciones tiene clubes resueltos
                // exclusivamente para la variante de tema activa y solo si el ahorro de datos esta inactivo.
                LaunchedEffect(isCompetitionsOpen, uiState.availableTeamsByLeague, darkTheme, appSettings.dataSaverMode) {
                    if (!appSettings.dataSaverMode && isCompetitionsOpen && uiState.availableTeamsByLeague.isNotEmpty()) {
                        val urls = uiState.availableTeamsByLeague.values.flatten().mapNotNull { entry ->
                            entry.getLogoUrl(darkTheme)
                        }
                        ImagePreloadHelper.preloadImages(
                            context = context,
                            urls = urls,
                            dataSaverEnabled = appSettings.dataSaverMode
                        )
                    }
                }

                // Precargamos unicamente los escudos de la pestana visible tras pintar los partidos,
                // evitando competir con el JSON inicial ni descargar escudos fuera de pantalla.
                LaunchedEffect(uiState.matches, uiState.isLoading, darkTheme, appSettings.dataSaverMode) {
                    if (!appSettings.dataSaverMode && !uiState.isLoading && uiState.matches.isNotEmpty()) {
                        val urls = uiState.matches.flatMap { match ->
                            listOfNotNull(
                                match.homeTeam.getLogoUrl(darkTheme),
                                match.awayTeam.getLogoUrl(darkTheme)
                            )
                        }
                        ImagePreloadHelper.preloadImages(
                            context = context,
                            urls = urls,
                            dataSaverEnabled = appSettings.dataSaverMode
                        )
                    }
                }

                val screenWidth = LocalConfiguration.current.screenWidthDp.dp
                val windowLayout = rememberUlamaWindowLayout()
                val layoutMode = windowLayout.mode
                val foldPosture = windowLayout.foldPosture
                val horizontalMargin = when (layoutMode) {
                    UlamaLayoutMode.FOLD_DUAL_PANE,
                    UlamaLayoutMode.EXPANDED_RAIL -> UlamaTheme.spacing.screenHorizontalCompact
                    UlamaLayoutMode.COMPACT -> if (screenWidth >= UlamaTheme.dimensions.maxContentWidth) {
                        UlamaTheme.spacing.screenHorizontalExpanded
                    } else {
                        UlamaTheme.spacing.screenHorizontalCompact
                    }
                }
                val standardLeagueNames = League.standardLeagues.associateWith { stringResource(it.nameRes) }
                val quickLeagues = remember(uiState.myLeagueCodes, standardLeagueNames) {
                    resolveQuickSwitchLeagues(uiState.myLeagueCodes) { league ->
                        standardLeagueNames[league].orEmpty()
                    }
                }
                var leagueTransitionDirection by remember { mutableIntStateOf(0) }
                // Muestra el mini paginado al entrar a la app y al interactuar con la pildora, ocultandolo tras una pausa breve
                var showLeaguePagerIndicator by rememberSaveable { mutableStateOf(true) }
                var isLeaguePillDragging by remember { mutableStateOf(false) }
                LaunchedEffect(
                    showLeaguePagerIndicator,
                    isLeaguePillDragging,
                    uiState.selectedLeague,
                    isOnboardingSheetOpen,
                    quickLeagues.size
                ) {
                    if (showLeaguePagerIndicator && !isLeaguePillDragging && !isOnboardingSheetOpen && quickLeagues.size > 1) {
                        delay(2_500L)
                        showLeaguePagerIndicator = false
                    }
                }

                if (isSettingsOpen) {
                    SettingsScreen(
                        appSettings = appSettings,
                        currentLanguage = LocaleHelper.getCurrentLanguage(context),
                        windowLayout = windowLayout,
                        initialDestination = settingsInitialDestination,
                        onThemeModeChanged = settingsRepository::setThemeMode,
                        onColorPaletteChanged = settingsRepository::setColorPalette,
                        onColorSchemeStyleChanged = settingsRepository::setColorSchemeStyle,
                        onContrastLevelChanged = settingsRepository::setContrastLevel,
                        onMotionStyleChanged = settingsRepository::setMotionStyle,
                        onAppLanguageChanged = { language ->
                            settingsRepository.setAppLanguage(language)
                            LocaleHelper.applyLanguage(context, language)
                        },
                        onNotificationLeadMinutesChanged = { minutes ->
                            settingsRepository.setNotificationLeadMinutes(minutes)
                            MatchAlarmScheduler.rescheduleAllFollowed(context, minutes)
                        },
                        onAutoFollowFavoritesChanged = settingsRepository::setAutoFollowFavorites,
                        onDataSaverModeChanged = settingsRepository::setDataSaverMode,
                        onControlCenterEnabledChanged = settingsRepository::setControlCenterEnabled,
                        onCheckUpdatesOnStartChanged = settingsRepository::setCheckUpdatesOnStart,
                        onShowWalkthrough = { isOnboardingSheetOpen = true },
                        onBackClick = {
                            isSettingsOpen = false
                            settingsInitialDestination = null
                        }
                    )
                } else if (isCompetitionsOpen) {
                    CompetitionsScreen(
                        selectedLeague = uiState.selectedLeague,
                        favoriteTeamIds = uiState.favoriteTeamIds,
                        myLeagueCodes = uiState.myLeagueCodes,
                        availableTeamsByLeague = uiState.availableTeamsByLeague,
                        loadingTeamLeagues = uiState.loadingTeamLeagues,
                        initialTeamsLeague = competitionsInitialTeamsCode?.let { League.fromCode(it) },
                        onSelectLeague = { league ->
                            leagueTransitionDirection = 0
                            viewModel.selectLeague(league)
                        },
                        onToggleMyLeague = viewModel::toggleMyLeague,
                        onToggleFavoriteTeam = viewModel::toggleFavoriteTeam,
                        onEnsureLeagueTeamsLoaded = viewModel::ensureLeagueTeamsLoaded,
                        onEnsureAllTeamsLoaded = viewModel::ensureAvailableTeamsLoaded,
                        onClose = {
                            isCompetitionsOpen = false
                            competitionsInitialTeamsCode = null
                        }
                    )
                } else {
                    val motion = UlamaTheme.motion
                    val coroutineScope = rememberCoroutineScope()
                    val pagerState = rememberPagerState(
                        initialPage = uiState.selectedFilter.ordinal,
                        pageCount = { TemporalFilter.entries.size }
                    )
                    // Sin rebote lateral para evitar dejar bordes vecinos visibles al detenerse
                    val pagerSnapSpec = remember(motion.mode) {
                        spring<Float>(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = if (motion.isExpressive) Spring.StiffnessMediumLow else Spring.StiffnessMedium
                        )
                    }
                    val activeTabFilter by remember(pagerState) {
                        derivedStateOf {
                            TemporalFilter.entries.getOrElse(pagerState.targetPage) { TemporalFilter.TODAY }
                        }
                    }
                    val currentSelectedFilter by rememberUpdatedState(uiState.selectedFilter)

                    LaunchedEffect(pagerState) {
                        snapshotFlow { pagerState.settledPage }
                            .distinctUntilChanged()
                            .collect { settled ->
                                val settledFilter = TemporalFilter.entries.getOrElse(settled) { TemporalFilter.TODAY }
                                if (currentSelectedFilter != settledFilter) {
                                    viewModel.selectFilter(settledFilter)
                                }
                            }
                    }

                    LaunchedEffect(uiState.selectedFilter) {
                        val targetPage = uiState.selectedFilter.ordinal
                        if (pagerState.currentPage != targetPage && !pagerState.isScrollInProgress) {
                            pagerState.animateScrollToPage(
                                page = targetPage,
                                animationSpec = pagerSnapSpec
                            )
                        }
                    }

                    LaunchedEffect(uiState.selectedLeague) {
                        if (leagueTransitionDirection != 0) {
                            leagueTransitionDirection = 0
                        }
                    }

                    val onTemporalFilterSelected: (TemporalFilter) -> Unit = { filter ->
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(
                                page = filter.ordinal,
                                animationSpec = pagerSnapSpec
                            )
                        }
                        viewModel.selectFilter(filter)
                    }
                    val onQuickLeagueSelected: (League, Int) -> Unit = { targetLeague, direction ->
                        leagueTransitionDirection = direction
                        showLeaguePagerIndicator = true
                        viewModel.selectLeague(targetLeague)
                    }
                    val onLeaguePillDragChange: (Boolean) -> Unit = { dragging ->
                        isLeaguePillDragging = dragging
                        if (dragging) {
                            showLeaguePagerIndicator = true
                        }
                    }

                    val useControlCenter = appSettings.controlCenterEnabled
                    val useControlCenterSheet = useControlCenter &&
                        (layoutMode == UlamaLayoutMode.COMPACT || layoutMode == UlamaLayoutMode.FOLD_DUAL_PANE)

                    val controlCenterRuntimeState = remember(
                        uiState.selectedLeague,
                        uiState.myLeagueCodes,
                        darkTheme,
                        isExpressive,
                        appSettings.dataSaverMode,
                        appSettings.autoFollowFavorites
                    ) {
                        ControlCenterRuntimeState(
                            selectedLeague = uiState.selectedLeague,
                            myLeagueCodes = uiState.myLeagueCodes,
                            isDarkActive = darkTheme,
                            isExpressiveMotion = isExpressive,
                            isDataSaverEnabled = appSettings.dataSaverMode,
                            isAutoFollowEnabled = appSettings.autoFollowFavorites
                        )
                    }

                    val onControlCenterTileClick: (String) -> Unit = { tileId ->
                        val builtin = ControlCenterBuiltinTile.fromId(tileId)
                        if (builtin != null) {
                            when (builtin) {
                                ControlCenterBuiltinTile.FAVORITES -> {
                                    leagueTransitionDirection = 0
                                    viewModel.selectLeague(League.FAVORITES)
                                }
                                ControlCenterBuiltinTile.MY_LEAGUES -> {
                                    leagueTransitionDirection = 0
                                    viewModel.selectLeague(League.MY_LEAGUES)
                                }
                                ControlCenterBuiltinTile.COMPETITIONS -> openCompetitions(null)
                                ControlCenterBuiltinTile.SETTINGS -> openSettings(null)
                                ControlCenterBuiltinTile.APPEARANCE -> openSettings(SettingsDetailDestination.APPEARANCE)
                                ControlCenterBuiltinTile.LANGUAGE -> openSettings(SettingsDetailDestination.LANGUAGE)
                                ControlCenterBuiltinTile.NOTIFICATIONS -> openSettings(SettingsDetailDestination.NOTIFICATIONS)
                                ControlCenterBuiltinTile.PERMISSIONS -> openSettings(SettingsDetailDestination.PERMISSIONS)
                                ControlCenterBuiltinTile.ABOUT -> openSettings(SettingsDetailDestination.ABOUT)
                                ControlCenterBuiltinTile.DARK_MODE -> {
                                    settingsRepository.setThemeMode(
                                        if (darkTheme) ThemeMode.LIGHT else ThemeMode.DARK
                                    )
                                }
                                ControlCenterBuiltinTile.MOTION_EXPRESSIVE -> {
                                    settingsRepository.setMotionStyle(
                                        if (isExpressive) MotionStyle.STANDARD else MotionStyle.EXPRESSIVE
                                    )
                                }
                                ControlCenterBuiltinTile.DATA_SAVER -> {
                                    settingsRepository.setDataSaverMode(!appSettings.dataSaverMode)
                                }
                                ControlCenterBuiltinTile.AUTO_FOLLOW -> {
                                    settingsRepository.setAutoFollowFavorites(!appSettings.autoFollowFavorites)
                                }
                            }
                        } else {
                            val leagueCode = extractControlCenterLeagueCode(tileId)
                            val targetLeague = leagueCode?.let { code ->
                                League.entries.firstOrNull { it.code == code && !it.isVirtual }
                            }
                            if (targetLeague != null) {
                                leagueTransitionDirection = 0
                                viewModel.selectLeague(targetLeague)
                            }
                        }
                    }

                    val leagueContent: @Composable (Modifier, Dp) -> Unit = { contentModifier, bottomContentPadding ->
                        AnimatedContent(
                            targetState = uiState.selectedLeague,
                            transitionSpec = {
                                val dir = leagueTransitionDirection
                                if (dir != 0) {
                                    (slideInHorizontally(animationSpec = motion.spatialSpec()) { fullWidth ->
                                        dir * (fullWidth / 4)
                                    } + fadeIn(animationSpec = motion.effectsSpec())) togetherWith
                                        (slideOutHorizontally(animationSpec = motion.spatialSpec()) { fullWidth ->
                                            -dir * (fullWidth / 4)
                                        } + fadeOut(animationSpec = motion.effectsSpec()))
                                } else {
                                    fadeIn(animationSpec = motion.effectsSpec()) togetherWith
                                        fadeOut(animationSpec = motion.effectsSpec())
                                }
                            },
                            label = "MainLeagueContentTransition",
                            modifier = contentModifier
                        ) { currentLeague ->
                            if (uiState.isLoading || currentLeague != uiState.selectedLeague) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ContainedLoadingIndicator(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                        indicatorColor = MaterialTheme.colorScheme.primary
                                    )
                                }
                            } else {
                                PullToRefreshWithLoadingIndicator(
                                    isRefreshing = uiState.isRefreshing,
                                    onRefresh = viewModel::refresh,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    when (layoutMode) {
                                        UlamaLayoutMode.FOLD_DUAL_PANE -> {
                                            MatchesFoldDualPaneContent(
                                                league = currentLeague,
                                                uiState = uiState,
                                                foldPosture = foldPosture,
                                                pagerState = pagerState,
                                                pagerSnapSpec = pagerSnapSpec,
                                                outerHorizontalPadding = horizontalMargin,
                                                onMatchClick = viewModel::selectMatch,
                                                onManageFavorites = { openCompetitions(League.FAVORITES) },
                                                onManageMyLeagues = { openCompetitions(null) },
                                                bottomContentPadding = bottomContentPadding
                                            )
                                        }
                                        UlamaLayoutMode.EXPANDED_RAIL -> {
                                            MatchesExpandedMultiPaneContent(
                                                league = currentLeague,
                                                uiState = uiState,
                                                windowLayout = windowLayout,
                                                pagerState = pagerState,
                                                pagerSnapSpec = pagerSnapSpec,
                                                bottomContentPadding = bottomContentPadding,
                                                onMatchClick = viewModel::selectMatch,
                                                onManageFavorites = { openCompetitions(League.FAVORITES) },
                                                onManageMyLeagues = { openCompetitions(null) }
                                            )
                                        }
                                        UlamaLayoutMode.COMPACT -> {
                                            HorizontalPager(
                                                state = pagerState,
                                                beyondViewportPageCount = 0,
                                                key = { TemporalFilter.entries[it].name },
                                                flingBehavior = PagerDefaults.flingBehavior(
                                                    state = pagerState,
                                                    snapAnimationSpec = pagerSnapSpec
                                                ),
                                                modifier = Modifier.fillMaxSize()
                                            ) { page ->
                                                val pageFilter = TemporalFilter.entries[page]
                                                val pageMatches = uiState.matchesByFilter[pageFilter]
                                                    ?: if (pageFilter == uiState.selectedFilter) uiState.matches else emptyList()

                                                MatchesCompactPageContent(
                                                    league = currentLeague,
                                                    pageFilter = pageFilter,
                                                    matches = pageMatches,
                                                    uiState = uiState,
                                                    horizontalContentPadding = horizontalMargin,
                                                    bottomContentPadding = bottomContentPadding,
                                                    onMatchClick = viewModel::selectMatch,
                                                    onManageFavorites = { openCompetitions(League.FAVORITES) },
                                                    onManageMyLeagues = { openCompetitions(null) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (useControlCenterSheet) {
                        val isFoldSheet = layoutMode == UlamaLayoutMode.FOLD_DUAL_PANE
                        val headerScrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
                        LaunchedEffect(uiState.selectedLeague) {
                            headerScrollBehavior.state.heightOffset = 0f
                        }

                        UlamaControlCenterSheet(
                            selectedLeague = uiState.selectedLeague,
                            selectedFilter = activeTabFilter,
                            onFilterSelected = onTemporalFilterSelected,
                            onSelectFavorites = {
                                leagueTransitionDirection = 0
                                viewModel.selectLeague(League.FAVORITES)
                            },
                            onSelectMyLeagues = {
                                leagueTransitionDirection = 0
                                viewModel.selectLeague(League.MY_LEAGUES)
                            },
                            onOpenCompetitions = { openCompetitions(null) },
                            onOpenSettings = { openSettings(null) },
                            tiles = appSettings.controlCenterTiles,
                            runtimeState = controlCenterRuntimeState,
                            onTileClick = onControlCenterTileClick,
                            onTilesChanged = settingsRepository::setControlCenterTiles,
                            onResetTiles = {
                                settingsRepository.setControlCenterTiles(defaultControlCenterTiles())
                            },
                            horizontalContentPadding = if (isFoldSheet) {
                                UlamaTheme.spacing.screenHorizontalExpanded
                            } else {
                                UlamaTheme.spacing.screenHorizontalCompact
                            },
                            modifier = Modifier.fillMaxSize()
                        ) { sheetPadding ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .nestedScroll(headerScrollBehavior.nestedScrollConnection)
                            ) {
                                ControlCenterLeagueHeader(
                                    selectedLeague = uiState.selectedLeague,
                                    scrollBehavior = headerScrollBehavior
                                )

                                leagueContent(
                                    if (isFoldSheet) {
                                        Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                    } else {
                                        Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .widthIn(max = UlamaTheme.dimensions.maxContentWidth + horizontalMargin * 2)
                                    },
                                    sheetPadding.calculateBottomPadding()
                                )
                            }
                        }
                    } else {
                        Scaffold(
                            topBar = {
                                if (layoutMode == UlamaLayoutMode.COMPACT) {
                                    UlamaTopAppBar(
                                        selectedLeague = uiState.selectedLeague,
                                        onLeaguePickerClick = { openCompetitions(null) },
                                        onSettingsClick = { isSettingsOpen = true },
                                        quickLeagues = quickLeagues,
                                        onQuickLeagueSelected = onQuickLeagueSelected,
                                        showPagerIndicator = showLeaguePagerIndicator,
                                        onLeaguePillDragChange = onLeaguePillDragChange
                                    )
                                }
                            },
                            bottomBar = {
                                if (layoutMode == UlamaLayoutMode.FOLD_DUAL_PANE) {
                                    UlamaFoldBottomBar(
                                        selectedLeague = uiState.selectedLeague,
                                        selectedFilter = activeTabFilter,
                                        onFilterSelected = onTemporalFilterSelected,
                                        onLeaguePickerClick = { openCompetitions(null) },
                                        onSettingsClick = { isSettingsOpen = true },
                                        quickLeagues = quickLeagues,
                                        onQuickLeagueSelected = onQuickLeagueSelected,
                                        showPagerIndicator = showLeaguePagerIndicator,
                                        onLeaguePillDragChange = onLeaguePillDragChange,
                                        horizontalPadding = horizontalMargin
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        ) { innerPadding ->
                            if (layoutMode == UlamaLayoutMode.EXPANDED_RAIL) {
                                val useRailControlCenter = useControlCenter
                                var isControlCenterOpen by rememberSaveable { mutableStateOf(false) }

                                LaunchedEffect(useRailControlCenter) {
                                    if (!useRailControlCenter) {
                                        isControlCenterOpen = false
                                    }
                                }

                                BackHandler(enabled = useRailControlCenter && isControlCenterOpen) {
                                    isControlCenterOpen = false
                                }

                                if (useRailControlCenter) {
                                    val railHeaderScrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
                                    LaunchedEffect(uiState.selectedLeague) {
                                        railHeaderScrollBehavior.state.heightOffset = 0f
                                    }
                                    val scrimAlpha by animateFloatAsState(
                                        targetValue = if (isControlCenterOpen) 0.36f else 0f,
                                        animationSpec = motion.effectsSpec(),
                                        label = "RailControlCenterScrimAlpha"
                                    )
                                    val scrimColor = MaterialTheme.colorScheme.scrim
                                    val headerLogoSize = if (windowLayout.isCompactRail) {
                                        UlamaTheme.dimensions.iconNormal
                                    } else {
                                        UlamaTheme.dimensions.leagueLogoList
                                    }

                                    // La cabecera abarca todo el ancho fisico para centrar el titulo respecto
                                    // a la pantalla completa (incluyendo el riel lateral y la barra de estado).
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .nestedScroll(railHeaderScrollBehavior.nestedScrollConnection)
                                    ) {
                                        ControlCenterLeagueHeader(
                                            selectedLeague = uiState.selectedLeague,
                                            scrollBehavior = railHeaderScrollBehavior,
                                            logoSize = headerLogoSize
                                        )

                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                        ) {
                                            UlamaNavigationRail(
                                                selectedLeague = uiState.selectedLeague,
                                                selectedFilter = activeTabFilter,
                                                onFilterSelected = onTemporalFilterSelected,
                                                onLeaguePickerClick = { openCompetitions(null) },
                                                onSettingsClick = { isSettingsOpen = true },
                                                quickLeagues = quickLeagues,
                                                onQuickLeagueSelected = onQuickLeagueSelected,
                                                showPagerIndicator = showLeaguePagerIndicator,
                                                onLeaguePillDragChange = onLeaguePillDragChange,
                                                showLabels = !windowLayout.isCompactRail,
                                                isControlCenterMode = true,
                                                isControlCenterOpen = isControlCenterOpen,
                                                onToggleControlCenter = { isControlCenterOpen = !isControlCenterOpen },
                                                excludeTopInset = true
                                            )

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.TopCenter,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End))
                                                        .padding(
                                                            start = UlamaTheme.spacing.expandedRailContentGap,
                                                            end = horizontalMargin
                                                        )
                                                ) {
                                                    leagueContent(
                                                        Modifier
                                                            .fillMaxSize()
                                                            .widthIn(max = UlamaTheme.dimensions.maxExpandedContentWidth),
                                                        innerPadding.calculateBottomPadding()
                                                    )
                                                }

                                                if (scrimAlpha > 0f) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .drawBehind {
                                                                drawRect(color = scrimColor.copy(alpha = scrimAlpha))
                                                            }
                                                            .then(
                                                                if (isControlCenterOpen) {
                                                                    Modifier.clickable(
                                                                        interactionSource = remember { MutableInteractionSource() },
                                                                        indication = null,
                                                                        onClick = { isControlCenterOpen = false }
                                                                    )
                                                                } else {
                                                                    Modifier
                                                                }
                                                            )
                                                    )
                                                }

                                                ControlCenterSidePanel(
                                                    visible = isControlCenterOpen,
                                                    selectedLeague = uiState.selectedLeague,
                                                    onSelectFavorites = {
                                                        leagueTransitionDirection = 0
                                                        viewModel.selectLeague(League.FAVORITES)
                                                    },
                                                    onSelectMyLeagues = {
                                                        leagueTransitionDirection = 0
                                                        viewModel.selectLeague(League.MY_LEAGUES)
                                                    },
                                                    onOpenCompetitions = { openCompetitions(null) },
                                                    onOpenSettings = { openSettings(null) },
                                                    onDismiss = { isControlCenterOpen = false },
                                                    tiles = appSettings.controlCenterTiles,
                                                    runtimeState = controlCenterRuntimeState,
                                                    onTileClick = onControlCenterTileClick,
                                                    onTilesChanged = settingsRepository::setControlCenterTiles,
                                                    onResetTiles = {
                                                        settingsRepository.setControlCenterTiles(defaultControlCenterTiles())
                                                    },
                                                    modifier = Modifier
                                                        .align(Alignment.BottomStart)
                                                        .windowInsetsPadding(
                                                            WindowInsets.safeDrawing.only(
                                                                WindowInsetsSides.Bottom +
                                                                    WindowInsetsSides.End
                                                            )
                                                        )
                                                        .padding(
                                                            top = UlamaTheme.spacing.screenVertical,
                                                            start = UlamaTheme.spacing.expandedRailContentGap,
                                                            end = horizontalMargin,
                                                            bottom = UlamaTheme.spacing.screenVertical
                                                        )
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        UlamaNavigationRail(
                                            selectedLeague = uiState.selectedLeague,
                                            selectedFilter = activeTabFilter,
                                            onFilterSelected = onTemporalFilterSelected,
                                            onLeaguePickerClick = { openCompetitions(null) },
                                            onSettingsClick = { isSettingsOpen = true },
                                            quickLeagues = quickLeagues,
                                            onQuickLeagueSelected = onQuickLeagueSelected,
                                            showPagerIndicator = showLeaguePagerIndicator,
                                            onLeaguePillDragChange = onLeaguePillDragChange,
                                            showLabels = !windowLayout.isCompactRail
                                        )

                                        Box(
                                            contentAlignment = Alignment.TopCenter,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End))
                                                .padding(
                                                    top = innerPadding.calculateTopPadding() + UlamaTheme.spacing.screenVertical,
                                                    start = UlamaTheme.spacing.expandedRailContentGap,
                                                    end = horizontalMargin
                                                )
                                        ) {
                                            leagueContent(
                                                Modifier
                                                    .fillMaxSize()
                                                    .widthIn(max = UlamaTheme.dimensions.maxExpandedContentWidth),
                                                innerPadding.calculateBottomPadding()
                                            )
                                        }
                                    }
                                }
                            } else {
                                val isFold = layoutMode == UlamaLayoutMode.FOLD_DUAL_PANE
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(
                                            top = innerPadding.calculateTopPadding(),
                                            bottom = if (isFold) innerPadding.calculateBottomPadding() else UlamaTheme.spacing.none
                                        )
                                        .padding(top = UlamaTheme.spacing.screenVertical)
                                ) {
                                    if (!isFold) {
                                        TemporalFilterTabs(
                                            selectedFilter = activeTabFilter,
                                            onFilterSelected = onTemporalFilterSelected,
                                            modifier = Modifier
                                                .padding(horizontal = horizontalMargin)
                                                .widthIn(max = UlamaTheme.dimensions.maxContentWidth)
                                        )

                                        Spacer(modifier = Modifier.height(UlamaTheme.spacing.contentSpacing))
                                    }

                                    leagueContent(
                                        if (isFold) {
                                            Modifier.fillMaxSize()
                                        } else {
                                            Modifier
                                                .fillMaxSize()
                                                .widthIn(max = UlamaTheme.dimensions.maxContentWidth + horizontalMargin * 2)
                                        },
                                        innerPadding.calculateBottomPadding()
                                    )
                                }
                            }
                        }
                    }
                }

            val selectedMatch = uiState.selectedMatch
            if (selectedMatch != null) {
                MatchDetailBottomSheet(
                        match = selectedMatch,
                        matchDetail = uiState.matchDetail,
                        isLoadingDetail = uiState.isLoadingDetail,
                        standings = uiState.resolvedDetailStandings,
                        cutoffs = when {
                            selectedMatch.league.tableCutoffs.isNotEmpty() -> selectedMatch.league.tableCutoffs
                            selectedMatch.league.groupCutoffs.isNotEmpty() -> selectedMatch.league.groupCutoffs
                            uiState.groups.isNotEmpty() -> uiState.groups.firstOrNull()?.cutoffs.orEmpty()
                            else -> emptyList()
                        },
                        legend = when {
                            selectedMatch.league.tableLegend.isNotEmpty() -> selectedMatch.league.tableLegend
                            selectedMatch.league.groupLegend.isNotEmpty() -> selectedMatch.league.groupLegend
                            uiState.groups.isNotEmpty() -> uiState.groups.firstOrNull()?.legend.orEmpty()
                            else -> emptyList()
                        },
                        isFollowing = uiState.followedMatchIds.contains(selectedMatch.id),
                        onFollowToggle = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            viewModel.toggleFollow(context, selectedMatch, uiState.matchDetail)
                        },
                        onDismissRequest = viewModel::dismissMatchDetail
                    )
                }

                if (isWhatsNewSheetOpen) {
                    WhatsNewBottomSheet(
                        onDismissRequest = { isWhatsNewSheetOpen = false }
                    )
                }

                updateAvailableData?.let { data ->
                    UpdateAvailableBottomSheet(
                        version = data.version,
                        releaseUrl = data.releaseUrl,
                        releaseNotes = data.releaseNotes,
                        onDismissRequest = { updateAvailableData = null }
                    )
                }

                if (isOnboardingSheetOpen) {
                    OnboardingBottomSheet(
                        appSettings = appSettings,
                        selectedLeague = uiState.selectedLeague,
                        onThemeModeChanged = settingsRepository::setThemeMode,
                        onColorPaletteChanged = settingsRepository::setColorPalette,
                        onLeagueSelected = { league ->
                            leagueTransitionDirection = 0
                            viewModel.selectLeague(league)
                        },
                        onNotificationLeadMinutesChanged = { minutes ->
                            settingsRepository.setNotificationLeadMinutes(minutes)
                            MatchAlarmScheduler.rescheduleAllFollowed(context, minutes)
                        },
                        onCompleteOnboarding = {
                            settingsRepository.setOnboardingCompleted(true)
                            isOnboardingSheetOpen = false
                        },
                        onDismissRequest = {
                            settingsRepository.setOnboardingCompleted(true)
                            isOnboardingSheetOpen = false
                        }
                    )
                }
                }
            }
        }
    }
}
