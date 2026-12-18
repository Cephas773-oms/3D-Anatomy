package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.OrgansData
import com.example.data.SystemsData
import com.example.engine3d.AnatomyRenderer
import com.example.model.AnatomyLayerMode
import com.example.model.CameraViewPreset
import com.example.model.OrganSystemId
import com.example.physiology.PhysiologyParams
import com.example.physiology.PhysiologyPreset
import com.example.physiology.PhysiologyProcessId
import com.example.ui.components.AnatomyTreePanel
import com.example.ui.components.AnatomyViewport3D
import com.example.ui.components.OrganInfoPanel
import com.example.ui.components.PhysiologyLabPanel
import com.example.ui.components.PhysiologyLiveDock
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AnatomyUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplorerScreen(
    uiState: AnatomyUiState,
    renderer: AnatomyRenderer,
    isExpandedWidth: Boolean,
    onOrganTapped: (String?) -> Unit,
    onSelectOrganFromList: (String) -> Unit,
    onSelectSystem: (OrganSystemId) -> Unit,
    onSelectLayerMode: (AnatomyLayerMode) -> Unit,
    onCameraPreset: (CameraViewPreset) -> Unit,
    onZoom: (Float) -> Unit,
    onToggleBodyShell: () -> Unit,
    onToggleSkeletal: () -> Unit,
    onToggleMuscular: () -> Unit,
    onTogglePhysiology: () -> Unit,
    onCycleHeartRate: () -> Unit,
    onToggleOrganVisibility: (String) -> Unit,
    onToggleGroupVisibility: (List<String>) -> Unit,
    onShowAllOrgans: () -> Unit,
    onToggleIsolateOrgan: (String) -> Unit,
    onSetInfoSheetExpanded: (Boolean) -> Unit,
    onStartRelatedQuiz: (OrganSystemId) -> Unit,
    onSelectPhysiologyProcess: (PhysiologyProcessId) -> Unit,
    onApplyPhysiologyPreset: (PhysiologyPreset) -> Unit,
    onUpdatePhysiologyParams: ((PhysiologyParams) -> PhysiologyParams) -> Unit,
    onResetPhysiology: () -> Unit,
    onToggleFlowParticles: () -> Unit,
    onSetPhysiologyLabSheetOpen: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedOrgan = uiState.selectedOrganId?.let { OrgansData.findById(it) }
    var showTreeSheet by remember { mutableStateOf(false) }

    if (isExpandedWidth) {
        // 3-Pane BioDigital Medical Workstation: Left System Tree + Central 3D Studio + Right Info Panel
        Row(
            modifier = modifier
                .fillMaxSize()
                .background(NavyVoid)
        ) {
            AnatomyTreePanel(
                selectedOrganId = uiState.selectedOrganId,
                activeSystem = uiState.activeSystem,
                hiddenOrganIds = uiState.hiddenOrganIds,
                onSelectOrgan = onSelectOrganFromList,
                onSelectSystem = onSelectSystem,
                onToggleOrganVisibility = onToggleOrganVisibility,
                onToggleGroupVisibility = onToggleGroupVisibility,
                onResetAllVisible = onShowAllOrgans,
                modifier = Modifier
                    .width(270.dp)
                    .fillMaxHeight()
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                AnatomyViewport3D(
                    renderer = renderer,
                    selectedOrgan = selectedOrgan,
                    activeSystem = uiState.activeSystem,
                    layerMode = uiState.layerMode,
                    modelsLoading = uiState.modelsLoading,
                    modelsLoadedCount = uiState.modelsLoadedCount,
                    modelsTotalCount = uiState.modelsTotalCount,
                    showBodyShell = uiState.showBodyShell,
                    showSkeletalOverlay = uiState.showSkeletalOverlay,
                    showMuscularOverlay = uiState.showMuscularOverlay,
                    physiologyPlaying = uiState.physiologyPlaying,
                    heartRateBpm = uiState.heartRateBpm,
                    isolatedOrganId = uiState.isolatedOrganId,
                    showQuickInspectBanner = false,
                    showTreeButton = false,
                    onOrganTapped = onOrganTapped,
                    onSelectSystem = onSelectSystem,
                    onSelectLayerMode = onSelectLayerMode,
                    onCameraPreset = onCameraPreset,
                    onZoom = onZoom,
                    onToggleBodyShell = onToggleBodyShell,
                    onToggleSkeletal = onToggleSkeletal,
                    onToggleMuscular = onToggleMuscular,
                    onTogglePhysiology = onTogglePhysiology,
                    onCycleHeartRate = onCycleHeartRate,
                    onOpenOrganLayersSheet = { showTreeSheet = true },
                    onOpenInfoSheet = {},
                    modifier = Modifier.fillMaxSize()
                )
                PhysiologyLiveDock(
                    state = uiState.physiology,
                    isPlaying = uiState.physiologyPlaying,
                    onSelectProcess = onSelectPhysiologyProcess,
                    onTogglePlaying = onTogglePhysiology,
                    onReset = onResetPhysiology,
                    onToggleParticles = onToggleFlowParticles,
                    onOpenLab = { onSetPhysiologyLabSheetOpen(!uiState.physiology.isLabSheetOpen) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 14.dp, end = 14.dp, bottom = 68.dp)
                )
            }

            Box(
                modifier = Modifier
                    .width(360.dp)
                    .fillMaxHeight()
                    .background(NavyDeep)
            ) {
                if (uiState.physiology.isLabSheetOpen) {
                    PhysiologyLabPanel(
                        state = uiState.physiology,
                        isPlaying = uiState.physiologyPlaying,
                        onSelectProcess = onSelectPhysiologyProcess,
                        onTogglePlaying = onTogglePhysiology,
                        onReset = onResetPhysiology,
                        onApplyPreset = onApplyPhysiologyPreset,
                        onUpdateParams = onUpdatePhysiologyParams,
                        onToggleParticles = onToggleFlowParticles,
                        onClose = { onSetPhysiologyLabSheetOpen(false) },
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (selectedOrgan != null) {
                    OrganInfoPanel(
                        organ = selectedOrgan,
                        isIsolated = uiState.isolatedOrganId == selectedOrgan.id,
                        isHidden = selectedOrgan.id in uiState.hiddenOrganIds,
                        onFocusCamera = {
                            renderer.focusOn(selectedOrgan.focusTarget, selectedOrgan.focusDistance)
                        },
                        onToggleIsolate = { onToggleIsolateOrgan(selectedOrgan.id) },
                        onToggleVisibility = { onToggleOrganVisibility(selectedOrgan.id) },
                        onStartRelatedQuiz = onStartRelatedQuiz,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    SystemOverviewSidePanel(
                        activeSystem = uiState.activeSystem,
                        onSelectOrgan = onSelectOrganFromList,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    } else {
        // Mobile Portrait: Full-bleed 3D Studio Viewport + Tree Sheet + Organ Info Sheet
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(NavyVoid)
        ) {
            AnatomyViewport3D(
                renderer = renderer,
                selectedOrgan = selectedOrgan,
                activeSystem = uiState.activeSystem,
                layerMode = uiState.layerMode,
                modelsLoading = uiState.modelsLoading,
                modelsLoadedCount = uiState.modelsLoadedCount,
                modelsTotalCount = uiState.modelsTotalCount,
                showBodyShell = uiState.showBodyShell,
                showSkeletalOverlay = uiState.showSkeletalOverlay,
                showMuscularOverlay = uiState.showMuscularOverlay,
                physiologyPlaying = uiState.physiologyPlaying,
                heartRateBpm = uiState.heartRateBpm,
                isolatedOrganId = uiState.isolatedOrganId,
                showQuickInspectBanner = false,
                showTreeButton = true,
                onOrganTapped = onOrganTapped,
                onSelectSystem = onSelectSystem,
                onSelectLayerMode = onSelectLayerMode,
                onCameraPreset = onCameraPreset,
                onZoom = onZoom,
                onToggleBodyShell = onToggleBodyShell,
                onToggleSkeletal = onToggleSkeletal,
                onToggleMuscular = onToggleMuscular,
                onTogglePhysiology = onTogglePhysiology,
                onCycleHeartRate = onCycleHeartRate,
                onOpenOrganLayersSheet = { showTreeSheet = true },
                onOpenInfoSheet = { onSetInfoSheetExpanded(true) },
                modifier = Modifier.fillMaxSize()
            )
            PhysiologyLiveDock(
                state = uiState.physiology,
                isPlaying = uiState.physiologyPlaying,
                onSelectProcess = onSelectPhysiologyProcess,
                onTogglePlaying = onTogglePhysiology,
                onReset = onResetPhysiology,
                onToggleParticles = onToggleFlowParticles,
                onOpenLab = { onSetPhysiologyLabSheetOpen(true) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 10.dp, end = 10.dp, bottom = 68.dp)
            )
        }

        if (uiState.physiology.isLabSheetOpen) {
            val labSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { onSetPhysiologyLabSheetOpen(false) },
                sheetState = labSheetState,
                containerColor = NavyDeep,
                contentColor = TextPrimary
            ) {
                PhysiologyLabPanel(
                    state = uiState.physiology,
                    isPlaying = uiState.physiologyPlaying,
                    onSelectProcess = onSelectPhysiologyProcess,
                    onTogglePlaying = onTogglePhysiology,
                    onReset = onResetPhysiology,
                    onApplyPreset = onApplyPhysiologyPreset,
                    onUpdateParams = onUpdatePhysiologyParams,
                    onToggleParticles = onToggleFlowParticles,
                    onClose = { onSetPhysiologyLabSheetOpen(false) },
                    modifier = Modifier.heightIn(max = 620.dp)
                )
            }
        }

        if (uiState.infoSheetExpanded && selectedOrgan != null) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
            ModalBottomSheet(
                onDismissRequest = { onSetInfoSheetExpanded(false) },
                sheetState = sheetState,
                containerColor = NavyDeep,
                contentColor = TextPrimary
            ) {
                OrganInfoPanel(
                    organ = selectedOrgan,
                    isIsolated = uiState.isolatedOrganId == selectedOrgan.id,
                    isHidden = selectedOrgan.id in uiState.hiddenOrganIds,
                    onFocusCamera = {
                        renderer.focusOn(selectedOrgan.focusTarget, selectedOrgan.focusDistance)
                        onSetInfoSheetExpanded(false)
                    },
                    onToggleIsolate = { onToggleIsolateOrgan(selectedOrgan.id) },
                    onToggleVisibility = { onToggleOrganVisibility(selectedOrgan.id) },
                    onStartRelatedQuiz = {
                        onSetInfoSheetExpanded(false)
                        onStartRelatedQuiz(it)
                    },
                    onClose = { onSetInfoSheetExpanded(false) },
                    modifier = Modifier.heightIn(max = 580.dp)
                )
            }
        }
    }

    // Mobile Hierarchical System/Region Tree Sheet
    if (showTreeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTreeSheet = false },
            containerColor = NavyVoid,
            contentColor = TextPrimary
        ) {
            AnatomyTreePanel(
                selectedOrganId = uiState.selectedOrganId,
                activeSystem = uiState.activeSystem,
                hiddenOrganIds = uiState.hiddenOrganIds,
                onSelectOrgan = { organId ->
                    onSelectOrganFromList(organId)
                    showTreeSheet = false
                },
                onSelectSystem = onSelectSystem,
                onToggleOrganVisibility = onToggleOrganVisibility,
                onToggleGroupVisibility = onToggleGroupVisibility,
                onResetAllVisible = onShowAllOrgans,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 420.dp, max = 580.dp)
            )
        }
    }
}

@Composable
private fun SystemOverviewSidePanel(
    activeSystem: OrganSystemId,
    onSelectOrgan: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val sysInfo = SystemsData.findById(activeSystem)
    val organs = if (activeSystem == OrganSystemId.ALL) {
        OrgansData.coreOrgans
    } else {
        OrgansData.allOrgans.filter { it.systems.contains(activeSystem) }
    }

    LazyColumn(
        modifier = modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = sysInfo?.name ?: "Human Body Atlas",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = sysInfo?.detailedDescription
                    ?: "Tap any organ directly on the 3D model or choose a structure below to inspect its anatomy and clinical relevance.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
        items(organs, key = { it.id }) { organ ->
            val accent = Color(organ.colorRgb.first, organ.colorRgb.second, organ.colorRgb.third)
            Surface(
                onClick = { onSelectOrgan(organ.id) },
                color = NavySurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GlassBorder.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(organ.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(organ.latinName, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
            }
        }
    }
}
