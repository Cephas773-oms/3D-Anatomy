package com.example.viewmodel

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.OrgansData
import com.example.data.QuizQuestionsData
import com.example.data.SystemsData
import com.example.engine3d.AnatomyRenderer
import com.example.engine3d.ModelRepository
import com.example.engine3d.RenderSceneConfig
import com.example.model.AnatomyLayerMode
import com.example.model.AppNavItem
import com.example.model.CameraViewPreset
import com.example.model.DifficultyLevel
import com.example.model.LearningLesson
import com.example.model.LoadedModelSlot
import com.example.model.OrganCategory
import com.example.model.OrganInfo
import com.example.model.OrganSystemId
import com.example.model.QuizQuestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SearchHit {
    data class OrganHit(val organ: OrganInfo, val matchReason: String) : SearchHit
    data class SystemHit(val systemId: OrganSystemId, val title: String, val subtitle: String) : SearchHit
}

data class QuizUiState(
    val selectedSystem: OrganSystemId = OrganSystemId.ALL,
    val selectedDifficulty: DifficultyLevel = DifficultyLevel.ALL,
    val questions: List<QuizQuestion> = QuizQuestionsData.allQuestions.take(10),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isSubmitted: Boolean = false,
    val score: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val isCompleted: Boolean = false,
    val answeredMap: Map<OrganSystemId, Pair<Int, Int>> = emptyMap()
)

data class LearningUiState(
    val selectedLesson: LearningLesson? = null,
    val currentStepIndex: Int = 0,
    val completedLessonIds: Set<String> = emptySet()
)

data class AnatomyUiState(
    val currentNav: AppNavItem = AppNavItem.DASHBOARD,
    val navHistory: List<AppNavItem> = emptyList(),
    val selectedOrganId: String? = "left_ventricle",
    val activeSystem: OrganSystemId = OrganSystemId.ALL,
    val layerMode: AnatomyLayerMode = AnatomyLayerMode.FULL_STUDIO,
    val hiddenOrganIds: Set<String> = emptySet(),
    val isolatedOrganId: String? = null,
    val showBodyShell: Boolean = false,
    val showSkeletalOverlay: Boolean = true,
    val showMuscularOverlay: Boolean = false,
    val physiologyPlaying: Boolean = true,
    val heartRateBpm: Int = 72,
    val recentOrganIds: List<String> = listOf("left_ventricle", "arterial_tree", "peripheral_nerves", "liver", "cerebrum"),
    val searchQuery: String = "",
    val isSearchOpen: Boolean = false,
    val searchResults: List<SearchHit> = emptyList(),
    val selectedCategoryFilter: OrganCategory? = null,
    val modelsLoading: Boolean = true,
    val modelsLoadedCount: Int = 0,
    val modelsTotalCount: Int = OrgansData.allOrgans.size,
    val modelSlots: List<LoadedModelSlot> = emptyList(),
    val modelStatusMessage: String? = null,
    val infoSheetExpanded: Boolean = false,
    val quiz: QuizUiState = QuizUiState(),
    val learning: LearningUiState = LearningUiState()
)

class AnatomyViewModel(application: Application) : AndroidViewModel(application) {

    val modelRepository = ModelRepository(application.applicationContext)
    val renderer = AnatomyRenderer(modelRepository)

    private val _uiState = MutableStateFlow(AnatomyUiState())
    val uiState: StateFlow<AnatomyUiState> = _uiState.asStateFlow()

    init {
        preloadModels()
        syncRendererScene()
    }

    private fun preloadModels() {
        viewModelScope.launch {
            val slots = modelRepository.preloadAllOrgans { loaded, total ->
                _uiState.update {
                    it.copy(
                        modelsLoadedCount = loaded,
                        modelsTotalCount = total
                    )
                }
            }
            renderer.meshVersionToSync++
            _uiState.update {
                it.copy(
                    modelsLoading = false,
                    modelSlots = slots
                )
            }
        }
    }

    fun navigateTo(item: AppNavItem) {
        _uiState.update { state ->
            val nextHistory = if (state.currentNav != item) {
                (state.navHistory + state.currentNav).takeLast(12)
            } else {
                state.navHistory
            }
            val systemFromNav = when (item) {
                AppNavItem.SKELETAL_SYSTEM -> OrganSystemId.SKELETAL
                AppNavItem.MUSCULAR_SYSTEM -> OrganSystemId.MUSCULAR
                AppNavItem.CARDIOVASCULAR_SYSTEM -> OrganSystemId.CARDIOVASCULAR
                AppNavItem.NERVOUS_SYSTEM -> OrganSystemId.NERVOUS
                AppNavItem.RESPIRATORY_SYSTEM -> OrganSystemId.RESPIRATORY
                AppNavItem.DIGESTIVE_SYSTEM -> OrganSystemId.DIGESTIVE
                AppNavItem.EXPLORE_BODY -> OrganSystemId.ALL
                else -> state.activeSystem
            }
            val showMuscular = if (item == AppNavItem.MUSCULAR_SYSTEM) true else state.showMuscularOverlay
            val showSkeletal = if (item == AppNavItem.SKELETAL_SYSTEM) true else state.showSkeletalOverlay

            state.copy(
                currentNav = item,
                navHistory = nextHistory,
                activeSystem = systemFromNav,
                showMuscularOverlay = showMuscular,
                showSkeletalOverlay = showSkeletal,
                isolatedOrganId = if (item == AppNavItem.EXPLORE_BODY) null else state.isolatedOrganId
            )
        }

        when (item) {
            AppNavItem.SKELETAL_SYSTEM,
            AppNavItem.MUSCULAR_SYSTEM,
            AppNavItem.CARDIOVASCULAR_SYSTEM,
            AppNavItem.NERVOUS_SYSTEM,
            AppNavItem.RESPIRATORY_SYSTEM,
            AppNavItem.DIGESTIVE_SYSTEM -> {
                val sysId = _uiState.value.activeSystem
                SystemsData.findById(sysId)?.let { sys ->
                    renderer.focusOn(sys.defaultFocus, sys.defaultDistance)
                }
            }
            AppNavItem.EXPLORE_BODY -> {
                renderer.applyPreset(CameraViewPreset.RESET)
            }
            else -> Unit
        }
        syncRendererScene()
    }

    fun navigateBack(): Boolean {
        val state = _uiState.value
        if (state.isSearchOpen) {
            closeSearch()
            return true
        }
        if (state.learning.selectedLesson != null && state.currentNav == AppNavItem.LEARNING_MODE) {
            closeLesson()
            return true
        }
        if (state.navHistory.isNotEmpty()) {
            val prev = state.navHistory.last()
            _uiState.update {
                it.copy(
                    currentNav = prev,
                    navHistory = it.navHistory.dropLast(1)
                )
            }
            return true
        }
        if (state.currentNav != AppNavItem.DASHBOARD) {
            _uiState.update { it.copy(currentNav = AppNavItem.DASHBOARD) }
            return true
        }
        return false
    }

    fun selectOrgan(organId: String?, focusCamera: Boolean = false, openExplorer: Boolean = false) {
        val organ = organId?.let { OrgansData.findById(it) }
        _uiState.update { state ->
            val updatedRecent = if (organ != null) {
                (listOf(organ.id) + state.recentOrganIds.filter { it != organ.id }).take(6)
            } else {
                state.recentOrganIds
            }
            state.copy(
                selectedOrganId = organ?.id,
                recentOrganIds = updatedRecent,
                infoSheetExpanded = organ != null,
                currentNav = if (openExplorer) AppNavItem.EXPLORE_BODY else state.currentNav,
                hiddenOrganIds = if (organ != null) state.hiddenOrganIds - organ.id else state.hiddenOrganIds
            )
        }
        if (organ != null && focusCamera) {
            renderer.focusOn(organ.focusTarget, organ.focusDistance)
        }
        syncRendererScene()
    }

    fun selectSystem(systemId: OrganSystemId, openExplorer: Boolean = false) {
        _uiState.update { state ->
            val firstOrganInSystem = if (systemId == OrganSystemId.ALL) {
                state.selectedOrganId
            } else {
                OrgansData.allOrgans.firstOrNull { it.systems.contains(systemId) }?.id
            }
            state.copy(
                activeSystem = systemId,
                selectedOrganId = firstOrganInSystem,
                isolatedOrganId = null,
                showMuscularOverlay = if (systemId == OrganSystemId.MUSCULAR) true else state.showMuscularOverlay,
                showSkeletalOverlay = if (systemId == OrganSystemId.SKELETAL) true else state.showSkeletalOverlay,
                currentNav = if (openExplorer) AppNavItem.EXPLORE_BODY else state.currentNav
            )
        }
        if (systemId == OrganSystemId.ALL) {
            renderer.applyPreset(CameraViewPreset.RESET)
        } else {
            SystemsData.findById(systemId)?.let { sys ->
                renderer.focusOn(sys.defaultFocus, sys.defaultDistance)
            }
        }
        syncRendererScene()
    }

    fun setLayerMode(mode: AnatomyLayerMode) {
        _uiState.update {
            it.copy(
                layerMode = mode,
                isolatedOrganId = null,
                showMuscularOverlay = if (mode == AnatomyLayerMode.MUSCULAR_SURFACE) true else it.showMuscularOverlay
            )
        }
        syncRendererScene()
    }

    fun toggleOrganVisibility(organId: String) {
        _uiState.update { state ->
            val nextHidden = if (organId in state.hiddenOrganIds) {
                state.hiddenOrganIds - organId
            } else {
                state.hiddenOrganIds + organId
            }
            state.copy(hiddenOrganIds = nextHidden)
        }
        syncRendererScene()
    }

    fun toggleGroupVisibility(organIds: List<String>) {
        _uiState.update { state ->
            val allHidden = organIds.isNotEmpty() && organIds.all { it in state.hiddenOrganIds }
            val nextHidden = if (allHidden) {
                state.hiddenOrganIds - organIds.toSet()
            } else {
                state.hiddenOrganIds + organIds.toSet()
            }
            state.copy(hiddenOrganIds = nextHidden)
        }
        syncRendererScene()
    }

    fun showAllOrgans() {
        _uiState.update {
            it.copy(
                hiddenOrganIds = emptySet(),
                isolatedOrganId = null,
                activeSystem = OrganSystemId.ALL,
                layerMode = AnatomyLayerMode.FULL_STUDIO,
                showSkeletalOverlay = true
            )
        }
        syncRendererScene()
    }

    fun toggleIsolateOrgan(organId: String) {
        _uiState.update { state ->
            val nextIso = if (state.isolatedOrganId == organId) null else organId
            state.copy(isolatedOrganId = nextIso)
        }
        OrgansData.findById(organId)?.let {
            renderer.focusOn(it.focusTarget, it.focusDistance)
        }
        syncRendererScene()
    }

    fun toggleBodyShell() {
        _uiState.update { it.copy(showBodyShell = !it.showBodyShell) }
        syncRendererScene()
    }

    fun toggleSkeletalOverlay() {
        _uiState.update { it.copy(showSkeletalOverlay = !it.showSkeletalOverlay) }
        syncRendererScene()
    }

    fun toggleMuscularOverlay() {
        _uiState.update { it.copy(showMuscularOverlay = !it.showMuscularOverlay) }
        syncRendererScene()
    }

    fun togglePhysiologyPlaying() {
        _uiState.update { it.copy(physiologyPlaying = !it.physiologyPlaying) }
        syncRendererScene()
    }

    fun cycleHeartRate() {
        _uiState.update { state ->
            val nextBpm = when (state.heartRateBpm) {
                60 -> 72
                72 -> 105
                105 -> 135
                else -> 60
            }
            state.copy(heartRateBpm = nextBpm)
        }
        syncRendererScene()
    }

    fun setInfoSheetExpanded(expanded: Boolean) {
        _uiState.update { it.copy(infoSheetExpanded = expanded) }
    }

    fun applyCameraPreset(preset: CameraViewPreset) {
        renderer.applyPreset(preset)
    }

    fun zoomCamera(factor: Float) {
        renderer.zoomBy(factor)
    }

    // ==================== SEARCH ====================
    fun openSearch() {
        _uiState.update {
            it.copy(
                isSearchOpen = true,
                searchResults = computeSearchResults(it.searchQuery)
            )
        }
    }

    fun closeSearch() {
        _uiState.update { it.copy(isSearchOpen = false) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update {
            it.copy(
                searchQuery = query,
                searchResults = computeSearchResults(query)
            )
        }
    }

    fun selectSearchHit(hit: SearchHit) {
        when (hit) {
            is SearchHit.OrganHit -> {
                _uiState.update {
                    it.copy(
                        isSearchOpen = false,
                        activeSystem = OrganSystemId.ALL,
                        isolatedOrganId = null,
                        layerMode = AnatomyLayerMode.FULL_STUDIO,
                        showSkeletalOverlay = if (hit.organ.category == OrganCategory.SKELETAL) true else it.showSkeletalOverlay,
                        showMuscularOverlay = if (hit.organ.category == OrganCategory.MUSCULAR) true else it.showMuscularOverlay
                    )
                }
                selectOrgan(hit.organ.id, focusCamera = true, openExplorer = true)
            }
            is SearchHit.SystemHit -> {
                _uiState.update { it.copy(isSearchOpen = false) }
                selectSystem(hit.systemId, openExplorer = true)
            }
        }
    }

    private fun computeSearchResults(rawQuery: String): List<SearchHit> {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) {
            return OrgansData.coreOrgans.take(8).map {
                SearchHit.OrganHit(it, it.category.label)
            }
        }
        val hits = ArrayList<SearchHit>()
        SystemsData.allSystems.forEach { sys ->
            if (sys.name.lowercase().contains(q) || sys.shortSummary.lowercase().contains(q)) {
                hits.add(SearchHit.SystemHit(sys.id, sys.name, sys.shortSummary))
            }
        }
        OrgansData.allOrgans.forEach { organ ->
            val reason = when {
                organ.name.lowercase().contains(q) -> "Organ • ${organ.category.label}"
                organ.latinName.lowercase().contains(q) -> "Latin: ${organ.latinName}"
                organ.importantStructures.any { it.lowercase().contains(q) } -> {
                    val matched = organ.importantStructures.first { it.lowercase().contains(q) }
                    "Structure: $matched"
                }
                organ.region.label.lowercase().contains(q) || organ.location.lowercase().contains(q) -> "Region: ${organ.region.label}"
                organ.systems.any { it.displayName.lowercase().contains(q) } -> "System: ${organ.systems.first().displayName}"
                organ.description.lowercase().contains(q) -> "Anatomical match"
                else -> null
            }
            if (reason != null) {
                hits.add(SearchHit.OrganHit(organ, reason))
            }
        }
        return hits
    }

    fun setCategoryFilter(cat: OrganCategory?) {
        _uiState.update { it.copy(selectedCategoryFilter = cat) }
    }

    // ==================== QUIZ ENGINE ====================
    fun configureQuiz(system: OrganSystemId, difficulty: DifficultyLevel) {
        val filtered = QuizQuestionsData.allQuestions.filter { q ->
            (system == OrganSystemId.ALL || q.system == system) &&
                (difficulty == DifficultyLevel.ALL || q.difficulty == difficulty)
        }.let { list ->
            if (list.isEmpty()) QuizQuestionsData.allQuestions.take(10) else list
        }
        _uiState.update {
            it.copy(
                quiz = QuizUiState(
                    selectedSystem = system,
                    selectedDifficulty = difficulty,
                    questions = filtered.shuffled()
                )
            )
        }
    }

    fun startQuizForOrganSystem(system: OrganSystemId) {
        configureQuiz(system, DifficultyLevel.ALL)
        navigateTo(AppNavItem.QUIZZES)
    }

    fun selectQuizOption(index: Int) {
        val q = _uiState.value.quiz
        if (q.isSubmitted) return
        _uiState.update {
            it.copy(quiz = q.copy(selectedOptionIndex = index))
        }
    }

    fun submitQuizAnswer() {
        _uiState.update { state ->
            val qState = state.quiz
            val chosen = qState.selectedOptionIndex ?: return@update state
            if (qState.isSubmitted || qState.questions.isEmpty()) return@update state

            val currentQ = qState.questions[qState.currentIndex]
            val isCorrect = chosen == currentQ.correctIndex
            val nextScore = if (isCorrect) qState.score + 1 else qState.score
            val nextStreak = if (isCorrect) qState.streak + 1 else 0
            val nextBest = maxOf(qState.bestStreak, nextStreak)

            val prevSysStats = qState.answeredMap[currentQ.system] ?: (0 to 0)
            val updatedMap = qState.answeredMap + (
                currentQ.system to ((prevSysStats.first + if (isCorrect) 1 else 0) to (prevSysStats.second + 1))
            )

            state.copy(
                quiz = qState.copy(
                    isSubmitted = true,
                    score = nextScore,
                    streak = nextStreak,
                    bestStreak = nextBest,
                    answeredMap = updatedMap
                )
            )
        }
    }

    fun nextQuizQuestion() {
        _uiState.update { state ->
            val qState = state.quiz
            if (qState.currentIndex + 1 >= qState.questions.size) {
                state.copy(quiz = qState.copy(isCompleted = true))
            } else {
                state.copy(
                    quiz = qState.copy(
                        currentIndex = qState.currentIndex + 1,
                        selectedOptionIndex = null,
                        isSubmitted = false
                    )
                )
            }
        }
    }

    fun restartQuiz() {
        val q = _uiState.value.quiz
        configureQuiz(q.selectedSystem, q.selectedDifficulty)
    }

    // ==================== LEARNING MODE ====================
    fun openLesson(lesson: LearningLesson) {
        _uiState.update {
            it.copy(
                learning = it.learning.copy(
                    selectedLesson = lesson,
                    currentStepIndex = 0
                )
            )
        }
    }

    fun closeLesson() {
        _uiState.update {
            it.copy(learning = it.learning.copy(selectedLesson = null, currentStepIndex = 0))
        }
    }

    fun setLessonStep(index: Int) {
        _uiState.update { state ->
            val lesson = state.learning.selectedLesson ?: return@update state
            val clamped = index.coerceIn(0, lesson.steps.lastIndex)
            val completed = if (clamped == lesson.steps.lastIndex) {
                state.learning.completedLessonIds + lesson.id
            } else {
                state.learning.completedLessonIds
            }
            state.copy(
                learning = state.learning.copy(
                    currentStepIndex = clamped,
                    completedLessonIds = completed
                )
            )
        }
    }

    fun inspectLessonStepIn3D(organId: String, systemId: OrganSystemId) {
        _uiState.update {
            it.copy(
                activeSystem = systemId,
                isolatedOrganId = null,
                layerMode = AnatomyLayerMode.FULL_STUDIO
            )
        }
        selectOrgan(organId, focusCamera = true, openExplorer = true)
    }

    // ==================== 3D MODEL IMPORT / HOT-SWAP ====================
    fun importGlbForOrgan(organId: String, uri: Uri) {
        val resolver = getApplication<Application>().contentResolver
        val fileName = resolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        } ?: "custom_model.glb"

        viewModelScope.launch {
            _uiState.update { it.copy(modelStatusMessage = "Loading $fileName into $organId...") }
            val result = modelRepository.importCustomModelForOrgan(organId, uri, fileName)
            result.onSuccess { slot ->
                renderer.meshVersionToSync++
                _uiState.update {
                    it.copy(
                        modelSlots = modelRepository.getModelSlots(),
                        modelStatusMessage = "Loaded ${slot.customDisplayName} (${slot.triangleCount} triangles) for ${slot.organName}"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(modelStatusMessage = "Failed to parse GLB/GLTF: ${err.message}")
                }
            }
        }
    }

    fun resetOrganModel(organId: String) {
        viewModelScope.launch {
            modelRepository.resetOrganToDefault(organId)
            renderer.meshVersionToSync++
            _uiState.update {
                it.copy(
                    modelSlots = modelRepository.getModelSlots(),
                    modelStatusMessage = "Restored default anatomical mesh for $organId"
                )
            }
        }
    }

    fun clearModelStatusMessage() {
        _uiState.update { it.copy(modelStatusMessage = null) }
    }

    private fun syncRendererScene() {
        val s = _uiState.value
        renderer.sceneConfig = RenderSceneConfig(
            selectedOrganId = s.selectedOrganId,
            activeSystem = s.activeSystem,
            layerMode = s.layerMode,
            hiddenOrganIds = s.hiddenOrganIds,
            isolatedOrganId = s.isolatedOrganId,
            showBodyShell = s.showBodyShell,
            showSkeletalOverlay = s.showSkeletalOverlay,
            showMuscularOverlay = s.showMuscularOverlay,
            physiologyPlaying = s.physiologyPlaying,
            heartRateBpm = s.heartRateBpm
        )
    }
}
