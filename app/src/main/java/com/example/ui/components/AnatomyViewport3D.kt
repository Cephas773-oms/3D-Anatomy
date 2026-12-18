package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tune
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
import com.example.data.OrgansData
import com.example.data.SystemsData
import com.example.engine3d.AnatomyGLSurfaceView
import com.example.engine3d.AnatomyRenderer
import com.example.model.CameraViewPreset
import com.example.model.OrganInfo
import com.example.model.OrganSystemId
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
    modelsLoading: Boolean,
    modelsLoadedCount: Int,
    modelsTotalCount: Int,
    showBodyShell: Boolean,
    showSkeletalOverlay: Boolean,
    showMuscularOverlay: Boolean,
    isolatedOrganId: String?,
    showQuickInspectBanner: Boolean,
    onOrganTapped: (String?) -> Unit,
    onSelectSystem: (OrganSystemId) -> Unit,
    onCameraPreset: (CameraViewPreset) -> Unit,
    onZoom: (Float) -> Unit,
    onToggleBodyShell: () -> Unit,
    onToggleSkeletal: () -> Unit,
    onToggleMuscular: () -> Unit,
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
                    colors = listOf(Color(0xFF0A1B38), NavyVoid)
                )
            )
    ) {
        // Real 3D OpenGL ES Viewport
        AndroidView(
            factory = { glSurfaceView },
            modifier = Modifier
                .fillMaxSize()
                .testTag("anatomy_3d_canvas")
        )

        // Top System Switcher Strip
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    val selected = activeSystem == OrganSystemId.ALL
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectSystem(OrganSystemId.ALL) },
                        label = { Text("All Systems", style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanContainer,
                            selectedLabelColor = CyanElectric,
                            containerColor = NavyDeep.copy(alpha = 0.85f),
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = GlassBorder,
                            selectedBorderColor = CyanElectric
                        ),
                        modifier = Modifier.testTag("system_chip_all")
                    )
                }
                items(SystemsData.allSystems) { sys ->
                    val selected = activeSystem == sys.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectSystem(sys.id) },
                        label = {
                            Text(
                                sys.name.removeSuffix(" System"),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = sys.accentColor.copy(alpha = 0.22f),
                            selectedLabelColor = sys.accentColor,
                            containerColor = NavyDeep.copy(alpha = 0.85f),
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = GlassBorder,
                            selectedBorderColor = sys.accentColor
                        ),
                        modifier = Modifier.testTag("system_chip_${sys.id.name.lowercase()}")
                    )
                }
            }

            // Gesture Hint + Active System Banner
            Row(
                modifier = Modifier
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NavyVoid.copy(alpha = 0.68f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isolatedOrganId != null) {
                        "Isolated: ${OrgansData.findById(isolatedOrganId)?.name ?: ""}"
                    } else if (activeSystem != OrganSystemId.ALL) {
                        "System Highlight: ${activeSystem.displayName}"
                    } else {
                        "Drag to rotate • Pinch to zoom • Tap organ to inspect"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanElectric.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Right-side Zoom & Layer Quick Controls
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(NavyDeep.copy(alpha = 0.84f))
                .border(1.dp, GlassBorder.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconButton(
                onClick = { onZoom(1.22f) },
                modifier = Modifier.testTag("zoom_in_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Zoom in", tint = TextPrimary)
            }
            IconButton(
                onClick = { onZoom(0.82f) },
                modifier = Modifier.testTag("zoom_out_button")
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Zoom out", tint = TextPrimary)
            }
            IconButton(
                onClick = onToggleBodyShell,
                modifier = Modifier.testTag("toggle_body_shell_button")
            ) {
                Icon(
                    Icons.Rounded.PersonOutline,
                    contentDescription = "Toggle body shell",
                    tint = if (showBodyShell) CyanElectric else TextMuted
                )
            }
            IconButton(
                onClick = onToggleSkeletal,
                modifier = Modifier.testTag("toggle_skeletal_button")
            ) {
                Icon(
                    Icons.Rounded.AccessibilityNew,
                    contentDescription = "Toggle skeletal layer",
                    tint = if (showSkeletalOverlay) CyanElectric else TextMuted
                )
            }
            IconButton(
                onClick = onToggleMuscular,
                modifier = Modifier.testTag("toggle_muscular_button")
            ) {
                Icon(
                    Icons.Rounded.FitnessCenter,
                    contentDescription = "Toggle muscular layer",
                    tint = if (showMuscularOverlay) CyanElectric else TextMuted
                )
            }
            IconButton(
                onClick = onOpenOrganLayersSheet,
                modifier = Modifier.testTag("open_layers_sheet_button")
            ) {
                Icon(
                    Icons.Rounded.Tune,
                    contentDescription = "Show or hide individual organs",
                    tint = CyanElectric
                )
            }
        }

        // Bottom Controls: Camera View Presets + Selected Organ Quick Pill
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
                                text = "${selectedOrgan.latinName} • Tap for full anatomical guide",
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

            // Camera Preset Bar (Front, Back, Left, Right, Reset)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .clip(RoundedCornerShape(16.dp))
                    .background(NavyDeep.copy(alpha = 0.88f))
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

        // Loading Indicator Overlay during initial mesh build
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
