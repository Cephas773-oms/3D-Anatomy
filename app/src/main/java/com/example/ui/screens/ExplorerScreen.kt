package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.OrgansData
import com.example.data.SystemsData
import com.example.engine3d.AnatomyRenderer
import com.example.model.CameraViewPreset
import com.example.model.OrganSystemId
import com.example.ui.components.AnatomyViewport3D
import com.example.ui.components.OrganInfoPanel
import com.example.ui.theme.CyanElectric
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
    onCameraPreset: (CameraViewPreset) -> Unit,
    onZoom: (Float) -> Unit,
    onToggleBodyShell: () -> Unit,
    onToggleSkeletal: () -> Unit,
    onToggleMuscular: () -> Unit,
    onToggleOrganVisibility: (String) -> Unit,
    onShowAllOrgans: () -> Unit,
    onToggleIsolateOrgan: (String) -> Unit,
    onSetInfoSheetExpanded: (Boolean) -> Unit,
    onStartRelatedQuiz: (OrganSystemId) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedOrgan = uiState.selectedOrganId?.let { OrgansData.findById(it) }
    var showLayersSheet by remember { mutableStateOf(false) }

    if (isExpandedWidth) {
        // Tablet / Wide Screen: Side-by-side 3D Viewport + Docked Organ Information Panel
        Row(
            modifier = modifier
                .fillMaxSize()
                .background(NavyVoid)
        ) {
            AnatomyViewport3D(
                renderer = renderer,
                selectedOrgan = selectedOrgan,
                activeSystem = uiState.activeSystem,
                modelsLoading = uiState.modelsLoading,
                modelsLoadedCount = uiState.modelsLoadedCount,
                modelsTotalCount = uiState.modelsTotalCount,
                showBodyShell = uiState.showBodyShell,
                showSkeletalOverlay = uiState.showSkeletalOverlay,
                showMuscularOverlay = uiState.showMuscularOverlay,
                isolatedOrganId = uiState.isolatedOrganId,
                showQuickInspectBanner = false,
                onOrganTapped = onOrganTapped,
                onSelectSystem = onSelectSystem,
                onCameraPreset = onCameraPreset,
                onZoom = onZoom,
                onToggleBodyShell = onToggleBodyShell,
                onToggleSkeletal = onToggleSkeletal,
                onToggleMuscular = onToggleMuscular,
                onOpenOrganLayersSheet = { showLayersSheet = true },
                onOpenInfoSheet = {},
                modifier = Modifier
                    .weight(1.45f)
                    .fillMaxHeight()
            )

            Box(
                modifier = Modifier
                    .width(380.dp)
                    .fillMaxHeight()
                    .background(NavyDeep)
            ) {
                if (selectedOrgan != null) {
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
        // Mobile Portrait: Full-bleed 3D Viewport + Modal Sheet for Organ Info
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(NavyVoid)
        ) {
            AnatomyViewport3D(
                renderer = renderer,
                selectedOrgan = selectedOrgan,
                activeSystem = uiState.activeSystem,
                modelsLoading = uiState.modelsLoading,
                modelsLoadedCount = uiState.modelsLoadedCount,
                modelsTotalCount = uiState.modelsTotalCount,
                showBodyShell = uiState.showBodyShell,
                showSkeletalOverlay = uiState.showSkeletalOverlay,
                showMuscularOverlay = uiState.showMuscularOverlay,
                isolatedOrganId = uiState.isolatedOrganId,
                showQuickInspectBanner = true,
                onOrganTapped = onOrganTapped,
                onSelectSystem = onSelectSystem,
                onCameraPreset = onCameraPreset,
                onZoom = onZoom,
                onToggleBodyShell = onToggleBodyShell,
                onToggleSkeletal = onToggleSkeletal,
                onToggleMuscular = onToggleMuscular,
                onOpenOrganLayersSheet = { showLayersSheet = true },
                onOpenInfoSheet = { onSetInfoSheetExpanded(true) },
                modifier = Modifier.fillMaxSize()
            )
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

    // Anatomical Visibility & Structure Selector Sheet
    if (showLayersSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLayersSheet = false },
            containerColor = NavyDeep,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Anatomical Structures",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Tap a structure to focus or toggle visibility",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Button(
                        onClick = onShowAllOrgans,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanElectric,
                            contentColor = NavyVoid
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("show_all_organs_button")
                    ) {
                        Text("Show All", style = MaterialTheme.typography.labelLarge)
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(OrgansData.allOrgans, key = { it.id }) { organ ->
                        val isHidden = organ.id in uiState.hiddenOrganIds
                        val isSelected = organ.id == uiState.selectedOrganId
                        val accent = Color(organ.colorRgb.first, organ.colorRgb.second, organ.colorRgb.third)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) NavySurface else NavyDeep
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) CyanElectric else GlassBorder.copy(alpha = 0.4f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    onSelectOrganFromList(organ.id)
                                    showLayersSheet = false
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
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
                                Text(
                                    text = organ.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isHidden) TextMuted else TextPrimary
                                )
                                Text(
                                    text = organ.category.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                            IconButton(
                                onClick = { onToggleOrganVisibility(organ.id) },
                                modifier = Modifier.testTag("layer_toggle_${organ.id}")
                            ) {
                                Icon(
                                    imageVector = if (isHidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (isHidden) "Show ${organ.name}" else "Hide ${organ.name}",
                                    tint = if (isHidden) TextMuted else CyanElectric
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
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
