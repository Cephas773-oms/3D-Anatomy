package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.SystemsData
import com.example.engine3d.AnatomyGLSurfaceView
import com.example.engine3d.AnatomyRenderer
import com.example.model.AnatomyLayerMode
import com.example.model.CameraViewPreset
import com.example.model.OrganInfo
import com.example.model.OrganSystemId
import com.example.ui.theme.AccentHeart
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AnatomyViewport3D(
    renderer: AnatomyRenderer,
    selectedOrgan: OrganInfo?,
    activeSystem: OrganSystemId,
    layerMode: AnatomyLayerMode,
    modelsLoading: Boolean,
    modelsLoadedCount: Int,
    modelsTotalCount: Int,
    showBodyShell: Boolean,
    showSkeletalOverlay: Boolean,
    showMuscularOverlay: Boolean,
    physiologyPlaying: Boolean,
    heartRateBpm: Int,
    isolatedOrganId: String?,
    showQuickInspectBanner: Boolean,
    showTreeButton: Boolean,
    onOrganTapped: (String?) -> Unit,
    onSelectSystem: (OrganSystemId) -> Unit,
    onSelectLayerMode: (AnatomyLayerMode) -> Unit,
    onCameraPreset: (CameraViewPreset) -> Unit,
    onZoom: (Float) -> Unit,
    onToggleBodyShell: () -> Unit,
    onToggleSkeletal: () -> Unit,
    onToggleMuscular: () -> Unit,
    onTogglePhysiology: () -> Unit,
    onCycleHeartRate: () -> Unit,
    onOpenOrganLayersSheet: () -> Unit,
    onOpenInfoSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val glSurfaceView = remember {
        AnatomyGLSurfaceView(context, renderer, onOrganTapped)
    }

    DisposableEffect(lifecycleOwner, glSurfaceView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glSurfaceView.onResume()
                Lifecycle.Event.ON_PAUSE -> glSurfaceView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glSurfaceView.onPause()
        }
    }

    Box(
        modifier = modifier
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF0A0F18), Color(0xFF030508))
                )
            )
    ) {
        AndroidView(
            factory = { glSurfaceView },
            modifier = Modifier
                .fillMaxSize()
                .testTag("anatomy_3d_canvas")
        )

        // Top Dissection Layer & System Switcher + Live Physiology HUD
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Live Physiology Telemetry + Dissection Layer Modes
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Live Physiology Pill (BPM + Play/Pause)
                item {
                    Surface(
                        color = Color(0xFF0B111C).copy(alpha = 0.90f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, AccentHeart.copy(alpha = 0.55f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 10.dp, end = 4.dp)
                        ) {
                            Surface(
                                onClick = onCycleHeartRate,
                                color = Color.Transparent,
                                modifier = Modifier.testTag("cycle_bpm_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Favorite,
                                        contentDescription = "Cycle heart rate",
                                        tint = AccentHeart,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "$heartRateBpm BPM",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextPrimary
                                    )
                                }
                            }
                            IconButton(
                                onClick = onTogglePhysiology,
                                modifier = Modifier.testTag("toggle_physiology_button")
                            ) {
                                Icon(
                                    imageVector = if (physiologyPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (physiologyPlaying) "Pause physiology" else "Play physiology",
                                    tint = CyanElectric,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Dissection Layer Chips
                items(AnatomyLayerMode.entries) { mode ->
                    val selected = layerMode == mode && activeSystem == OrganSystemId.ALL
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onSelectSystem(OrganSystemId.ALL)
                            onSelectLayerMode(mode)
                        },
                        label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanContainer,
                            selectedLabelColor = CyanElectric,
                            containerColor = Color(0xFF0B111C).copy(alpha = 0.85f),
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = GlassBorder,
                            selectedBorderColor = CyanElectric
                        ),
                        modifier = Modifier.testTag("layer_mode_${mode.name.lowercase()}")
                    )
                }
            }

            // System Quick Filter Strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SystemsData.allSystems) { sys ->
                    val selected = activeSystem == sys.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectSystem(if (selected) OrganSystemId.ALL else sys.id) },
                        label = {
                            Text(
                                sys.name.removeSuffix(" System"),
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = sys.accentColor.copy(alpha = 0.24f),
                            selectedLabelColor = sys.accentColor,
                            containerColor = Color(0xFF080D16).copy(alpha = 0.82f),
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = GlassBorder.copy(alpha = 0.6f),
                            selectedBorderColor = sys.accentColor
                        ),
                        modifier = Modifier.testTag("system_chip_${sys.id.name.lowercase()}")
                    )
                }
            }
        }

        // Left-side BioDigital Tree Trigger (Phones)
        if (showTreeButton) {
            Surface(
                onClick = onOpenOrganLayersSheet,
                color = Color(0xFF0B111C).copy(alpha = 0.90f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.55f)),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 10.dp)
                    .testTag("open_layers_sheet_button")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountTree,
                        contentDescription = "Open Anatomy System Tree",
                        tint = CyanElectric,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Tree",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary
                    )
                }
            }
        }

        // Right-side Zoom & Anatomical Layer Quick Controls
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0B111C).copy(alpha = 0.88f))
                .border(1.dp, GlassBorder.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconButton(onClick = { onZoom(1.22f) }, modifier = Modifier.testTag("zoom_in_button")) {
                Icon(Icons.Rounded.Add, contentDescription = "Zoom in", tint = TextPrimary)
            }
            IconButton(onClick = { onZoom(0.82f) }, modifier = Modifier.testTag("zoom_out_button")) {
                Icon(Icons.Rounded.Remove, contentDescription = "Zoom out", tint = TextPrimary)
            }
            IconButton(onClick = onToggleSkeletal, modifier = Modifier.testTag("toggle_skeletal_button")) {
                Icon(
                    Icons.Rounded.AccessibilityNew,
                    contentDescription = "Toggle skeletal layer",
                    tint = if (showSkeletalOverlay) CyanElectric else TextMuted
                )
            }
            IconButton(onClick = onToggleMuscular, modifier = Modifier.testTag("toggle_muscular_button")) {
                Icon(
                    Icons.Rounded.FitnessCenter,
                    contentDescription = "Toggle muscular layer",
                    tint = if (showMuscularOverlay) CyanElectric else TextMuted
                )
            }
            IconButton(onClick = onToggleBodyShell, modifier = Modifier.testTag("toggle_body_shell_button")) {
                Icon(
                    Icons.Rounded.PersonOutline,
                    contentDescription = "Toggle outer body shell",
                    tint = if (showBodyShell) CyanElectric else TextMuted
                )
            }
        }

        // Bottom Controls: Selected Organ Banner + Camera View Presets
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (showQuickInspectBanner && selectedOrgan != null) {
                val accent = Color(
                    selectedOrgan.colorRgb.first,
                    selectedOrgan.colorRgb.second,
                    selectedOrgan.colorRgb.third
                )
                Surface(
                    onClick = onOpenInfoSheet,
                    color = NavySurfaceElevated.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("selected_organ_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedOrgan.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${selectedOrgan.latinName} • Tap for anatomical guide",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyanElectric,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Open organ info",
                            tint = CyanElectric
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0B111C).copy(alpha = 0.88f))
                    .border(1.dp, GlassBorder.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CameraViewPreset.entries.forEach { preset ->
                    Surface(
                        onClick = { onCameraPreset(preset) },
                        color = NavySurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GlassBorder.copy(alpha = 0.5f)),
                        modifier = Modifier.testTag("camera_preset_${preset.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (preset == CameraViewPreset.RESET) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = CyanElectric,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (preset == CameraViewPreset.RESET) CyanElectric else TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Loading Indicator Overlay
        AnimatedVisibility(
            visible = modelsLoading,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            GlassCard(
                accentColor = CyanElectric,
                modifier = Modifier.width(240.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CircularProgressIndicator(color = CyanElectric, strokeWidth = 3.dp)
                    Text(
                        text = "Building 3D Anatomy Engine",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    LinearProgressIndicator(
                        progress = {
                            if (modelsTotalCount > 0) modelsLoadedCount.toFloat() / modelsTotalCount else 0f
                        },
                        color = CyanElectric,
                        trackColor = NavySurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "$modelsLoadedCount / $modelsTotalCount anatomical structures",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}
