package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppNavItem
import com.example.ui.components.AnatomyBottomBar
import com.example.ui.components.AnatomySidebarContent
import com.example.ui.components.MedicalTopHeader
import com.example.ui.screens.AboutAndModelsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExplorerScreen
import com.example.ui.screens.IndividualOrgansScreen
import com.example.ui.screens.LearningScreen
import com.example.ui.screens.OrganSystemsScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SearchOverlayScreen
import com.example.ui.theme.Anatomy3DTheme
import com.example.ui.theme.NavyVoid
import com.example.viewmodel.AnatomyUiState
import com.example.viewmodel.AnatomyViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            Anatomy3DTheme {
                val viewModel: AnatomyViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                AnatomyAppRoot(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun AnatomyAppRoot(
    uiState: AnatomyUiState,
    viewModel: AnatomyViewModel
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val canHandleBack = uiState.isSearchOpen ||
        uiState.learning.selectedLesson != null ||
        uiState.currentNav != AppNavItem.DASHBOARD ||
        uiState.navHistory.isNotEmpty()

    BackHandler(enabled = canHandleBack) {
        viewModel.navigateBack()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyVoid)
    ) {
        val isExpanded = maxWidth >= 840.dp

        if (isExpanded) {
            // Tablet / Wide Workstation Layout: Persistent Left Sidebar + Content
            Row(modifier = Modifier.fillMaxSize()) {
                AnatomySidebarContent(
                    currentItem = uiState.currentNav,
                    onSelect = { viewModel.navigateTo(it) },
                    modifier = Modifier.fillMaxHeight()
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .statusBarsPadding()
                ) {
                    MedicalTopHeader(
                        title = headerTitleFor(uiState.currentNav),
                        subtitle = headerSubtitleFor(uiState),
                        showMenuButton = false,
                        onMenuClick = {},
                        onSearchClick = { viewModel.openSearch() }
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        MainScreenContent(
                            uiState = uiState,
                            viewModel = viewModel,
                            isExpandedWidth = true
                        )
                    }
                }
            }
        } else {
            // Handheld / Phone Layout: Collapsible ModalNavigationDrawer + BottomBar
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = uiState.currentNav != AppNavItem.EXPLORE_BODY &&
                    uiState.currentNav !in systemExplorerNavItems(),
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = Color.Transparent,
                        windowInsets = WindowInsets(0, 0, 0, 0)
                    ) {
                        AnatomySidebarContent(
                            currentItem = uiState.currentNav,
                            onSelect = { item ->
                                scope.launch { drawerState.close() }
                                viewModel.navigateTo(item)
                            }
                        )
                    }
                }
            ) {
                Scaffold(
                    containerColor = NavyVoid,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        MedicalTopHeader(
                            title = headerTitleFor(uiState.currentNav),
                            subtitle = headerSubtitleFor(uiState),
                            showMenuButton = true,
                            onMenuClick = { scope.launch { drawerState.open() } },
                            onSearchClick = { viewModel.openSearch() },
                            modifier = Modifier.statusBarsPadding()
                        )
                    },
                    bottomBar = {
                        AnatomyBottomBar(
                            currentItem = uiState.currentNav,
                            onSelect = { viewModel.navigateTo(it) }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        MainScreenContent(
                            uiState = uiState,
                            viewModel = viewModel,
                            isExpandedWidth = false
                        )
                    }
                }
            }
        }

        // Global Anatomy Search Overlay
        AnimatedVisibility(
            visible = uiState.isSearchOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            SearchOverlayScreen(
                query = uiState.searchQuery,
                results = uiState.searchResults,
                onQueryChange = { viewModel.updateSearchQuery(it) },
                onSelectHit = { viewModel.selectSearchHit(it) },
                onClose = { viewModel.closeSearch() }
            )
        }
    }
}

@Composable
private fun MainScreenContent(
    uiState: AnatomyUiState,
    viewModel: AnatomyViewModel,
    isExpandedWidth: Boolean
) {
    when (uiState.currentNav) {
        AppNavItem.DASHBOARD -> DashboardScreen(
            recentOrganIds = uiState.recentOrganIds,
            completedLessonsCount = uiState.learning.completedLessonIds.size,
            onExploreAnatomy = { viewModel.navigateTo(AppNavItem.EXPLORE_BODY) },
            onOpenSearch = { viewModel.openSearch() },
            onSelectOrgan = { organId ->
                viewModel.selectOrgan(organId, focusCamera = true, openExplorer = true)
            },
            onSelectCategory = { cat ->
                viewModel.setCategoryFilter(cat)
                viewModel.navigateTo(AppNavItem.INDIVIDUAL_ORGANS)
            },
            onStartSimulation = { proc, openLab ->
                viewModel.startPhysiologyProcess(proc, openExplorer = true, openLab = openLab)
            },
            onNavigate = { viewModel.navigateTo(it) }
        )

        AppNavItem.EXPLORE_BODY,
        AppNavItem.SKELETAL_SYSTEM,
        AppNavItem.MUSCULAR_SYSTEM,
        AppNavItem.CARDIOVASCULAR_SYSTEM,
        AppNavItem.NERVOUS_SYSTEM,
        AppNavItem.RESPIRATORY_SYSTEM,
        AppNavItem.DIGESTIVE_SYSTEM -> ExplorerScreen(
            uiState = uiState,
            renderer = viewModel.renderer,
            isExpandedWidth = isExpandedWidth,
            onOrganTapped = { hitId ->
                viewModel.selectOrgan(hitId, focusCamera = false, openExplorer = false)
            },
            onSelectOrganFromList = { organId ->
                viewModel.selectOrgan(organId, focusCamera = true, openExplorer = false)
            },
            onSelectSystem = { sysId ->
                viewModel.selectSystem(sysId, openExplorer = false)
            },
            onSelectLayerMode = { mode ->
                viewModel.setLayerMode(mode)
            },
            onCameraPreset = { preset ->
                viewModel.applyCameraPreset(preset)
            },
            onZoom = { factor ->
                viewModel.zoomCamera(factor)
            },
            onToggleBodyShell = { viewModel.toggleBodyShell() },
            onToggleSkeletal = { viewModel.toggleSkeletalOverlay() },
            onToggleMuscular = { viewModel.toggleMuscularOverlay() },
            onTogglePhysiology = { viewModel.togglePhysiologyPlaying() },
            onCycleHeartRate = { viewModel.cycleHeartRate() },
            onToggleOrganVisibility = { organId -> viewModel.toggleOrganVisibility(organId) },
            onToggleGroupVisibility = { ids -> viewModel.toggleGroupVisibility(ids) },
            onShowAllOrgans = { viewModel.showAllOrgans() },
            onToggleIsolateOrgan = { organId -> viewModel.toggleIsolateOrgan(organId) },
            onSetInfoSheetExpanded = { expanded -> viewModel.setInfoSheetExpanded(expanded) },
            onStartRelatedQuiz = { sysId -> viewModel.startQuizForOrganSystem(sysId) },
            onSelectPhysiologyProcess = { proc -> viewModel.startPhysiologyProcess(proc) },
            onApplyPhysiologyPreset = { preset -> viewModel.applyPhysiologyPreset(preset) },
            onUpdatePhysiologyParams = { transform -> viewModel.updatePhysiologyParams(transform) },
            onResetPhysiology = { viewModel.resetPhysiologySimulation() },
            onToggleFlowParticles = { viewModel.toggleFlowParticles() },
            onSetPhysiologyLabSheetOpen = { open -> viewModel.setPhysiologyLabSheetOpen(open) }
        )

        AppNavItem.ORGAN_SYSTEMS -> OrganSystemsScreen(
            activeSystem = uiState.activeSystem,
            onHighlightSystemIn3D = { sysId ->
                viewModel.selectSystem(sysId, openExplorer = true)
            },
            onSelectOrganIn3D = { organId ->
                viewModel.selectOrgan(organId, focusCamera = true, openExplorer = true)
            }
        )

        AppNavItem.INDIVIDUAL_ORGANS -> IndividualOrgansScreen(
            selectedCategory = uiState.selectedCategoryFilter,
            onSelectCategory = { viewModel.setCategoryFilter(it) },
            onSelectOrganIn3D = { organId ->
                viewModel.selectOrgan(organId, focusCamera = true, openExplorer = true)
            }
        )

        AppNavItem.LEARNING_MODE -> LearningScreen(
            learningState = uiState.learning,
            onOpenLesson = { viewModel.openLesson(it) },
            onCloseLesson = { viewModel.closeLesson() },
            onSelectStep = { viewModel.setLessonStep(it) },
            onInspectIn3D = { organId, sysId ->
                viewModel.inspectLessonStepIn3D(organId, sysId)
            }
        )

        AppNavItem.QUIZZES -> QuizScreen(
            quizState = uiState.quiz,
            onConfigureQuiz = { sys, diff -> viewModel.configureQuiz(sys, diff) },
            onSelectOption = { viewModel.selectQuizOption(it) },
            onSubmitAnswer = { viewModel.submitQuizAnswer() },
            onNextQuestion = { viewModel.nextQuizQuestion() },
            onRestartQuiz = { viewModel.restartQuiz() },
            onInspectRelatedOrgan = { organId ->
                viewModel.selectOrgan(organId, focusCamera = true, openExplorer = true)
            }
        )

        AppNavItem.ABOUT -> AboutAndModelsScreen(
            modelSlots = uiState.modelSlots,
            statusMessage = uiState.modelStatusMessage,
            onImportGlbForOrgan = { organId, uri -> viewModel.importGlbForOrgan(organId, uri) },
            onResetOrganModel = { organId -> viewModel.resetOrganModel(organId) },
            onDismissStatus = { viewModel.clearModelStatusMessage() }
        )
    }
}

private fun systemExplorerNavItems(): Set<AppNavItem> = setOf(
    AppNavItem.SKELETAL_SYSTEM,
    AppNavItem.MUSCULAR_SYSTEM,
    AppNavItem.CARDIOVASCULAR_SYSTEM,
    AppNavItem.NERVOUS_SYSTEM,
    AppNavItem.RESPIRATORY_SYSTEM,
    AppNavItem.DIGESTIVE_SYSTEM
)

private fun headerTitleFor(item: AppNavItem): String = when (item) {
    AppNavItem.DASHBOARD -> "ANATOMY 3D"
    AppNavItem.EXPLORE_BODY -> "3D Human Body Explorer"
    else -> item.title
}

private fun headerSubtitleFor(uiState: AnatomyUiState): String = when (uiState.currentNav) {
    AppNavItem.DASHBOARD -> "Interactive Biomedical Visualization"
    AppNavItem.EXPLORE_BODY,
    AppNavItem.SKELETAL_SYSTEM,
    AppNavItem.MUSCULAR_SYSTEM,
    AppNavItem.CARDIOVASCULAR_SYSTEM,
    AppNavItem.NERVOUS_SYSTEM,
    AppNavItem.RESPIRATORY_SYSTEM,
    AppNavItem.DIGESTIVE_SYSTEM -> uiState.activeSystem.displayName
    AppNavItem.ORGAN_SYSTEMS -> "10 Physiological Systems"
    AppNavItem.INDIVIDUAL_ORGANS -> "${com.example.data.OrgansData.allOrgans.size} Selectable Structures"
    AppNavItem.LEARNING_MODE -> "Guided Curriculum"
    AppNavItem.QUIZZES -> "32-Question Assessment"
    AppNavItem.ABOUT -> "GLB/GLTF Model Management"
}
