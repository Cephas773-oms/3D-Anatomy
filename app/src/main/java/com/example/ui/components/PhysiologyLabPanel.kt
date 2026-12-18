package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.physiology.PhysiologyParams
import com.example.physiology.PhysiologyPreset
import com.example.physiology.PhysiologyProcessId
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
import com.example.viewmodel.PhysiologyUiState
import kotlin.math.roundToInt

@Composable
fun PhysiologyLiveDock(
    state: PhysiologyUiState,
    isPlaying: Boolean,
    onSelectProcess: (PhysiologyProcessId) -> Unit,
    onTogglePlaying: () -> Unit,
    onReset: () -> Unit,
    onToggleParticles: () -> Unit,
    onOpenLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(state.activeProcess.accentHex)
    val snap = state.snapshot

    Surface(
        color = Color(0xFF07101F).copy(alpha = 0.92f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("physiology_live_dock")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Quick 6-system selector strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(PhysiologyProcessId.entries) { proc ->
                    val selected = proc == state.activeProcess
                    val pColor = Color(proc.accentHex)
                    Surface(
                        onClick = { onSelectProcess(proc) },
                        color = if (selected) pColor.copy(alpha = 0.24f) else NavySurface.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (selected) pColor else GlassBorder.copy(alpha = 0.55f)),
                        modifier = Modifier.testTag("proc_pill_${proc.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(pColor)
                            )
                            Text(
                                text = proc.shortTitle,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) TextPrimary else TextSecondary
                            )
                        }
                    }
                }
            }

            // Row 1: Live mini dual-trace graph + phase + metrics
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenLab() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DualTraceWaveCanvas(
                    primary = state.primaryWave,
                    secondary = state.secondaryWave,
                    primaryColor = accent,
                    secondaryColor = CyanElectric,
                    modifier = Modifier
                        .width(104.dp)
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(NavyVoid.copy(alpha = 0.85f))
                        .border(1.dp, GlassBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = snap.phaseText,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = snap.metricSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanElectric,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Row 2: Accessible simulation controls + Lab launcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onTogglePlaying,
                        modifier = Modifier.testTag("dock_play_pause")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause simulation" else "Start simulation",
                            tint = CyanElectric,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleParticles,
                        modifier = Modifier.testTag("dock_toggle_particles")
                    ) {
                        Icon(
                            imageVector = if (state.showFlowParticles) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = "Toggle 3D flow particles",
                            tint = if (state.showFlowParticles) accent else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onReset,
                        modifier = Modifier.testTag("dock_reset_sim")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reset simulation",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(
                    onClick = onOpenLab,
                    color = accent.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.75f)),
                    modifier = Modifier.testTag("open_physiology_lab_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoGraph,
                            contentDescription = "Open Physiology Lab",
                            tint = TextPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Open Lab",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PhysiologyLabPanel(
    state: PhysiologyUiState,
    isPlaying: Boolean,
    onSelectProcess: (PhysiologyProcessId) -> Unit,
    onTogglePlaying: () -> Unit,
    onReset: () -> Unit,
    onApplyPreset: (PhysiologyPreset) -> Unit,
    onUpdateParams: ((PhysiologyParams) -> PhysiologyParams) -> Unit,
    onToggleParticles: () -> Unit,
    onClose: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val proc = state.activeProcess
    val accent = Color(proc.accentHex)
    val snap = state.snapshot
    val p = state.params

    LazyColumn(
        modifier = modifier
            .background(NavyDeep)
            .testTag("physiology_lab_panel"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = proc.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Interactive Coupled Physiology Lab • Live 3D Sync",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanElectric
                    )
                }
                if (onClose != null) {
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_physiology_lab")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close lab", tint = TextSecondary)
                    }
                }
            }
        }

        // System Switcher Pills
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PhysiologyProcessId.entries.forEach { item ->
                    val selected = item == proc
                    val c = Color(item.accentHex)
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectProcess(item) },
                        label = { Text(item.shortTitle, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = c.copy(alpha = 0.24f),
                            selectedLabelColor = TextPrimary,
                            containerColor = NavySurface,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = GlassBorder,
                            selectedBorderColor = c
                        )
                    )
                }
            }
        }

        // Start/Pause, Reset, Flow Toggle & Physiological Presets
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ActionPill(
                        label = if (isPlaying) "Pause" else "Start",
                        icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        active = isPlaying,
                        accent = CyanElectric,
                        onClick = onTogglePlaying,
                        modifier = Modifier.weight(1f)
                    )
                    ActionPill(
                        label = "Reset",
                        icon = Icons.Rounded.Refresh,
                        active = false,
                        accent = TextSecondary,
                        onClick = onReset,
                        modifier = Modifier.weight(1f)
                    )
                    ActionPill(
                        label = if (state.showFlowParticles) "Flow On" else "Flow Off",
                        icon = if (state.showFlowParticles) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        active = state.showFlowParticles,
                        accent = accent,
                        onClick = onToggleParticles,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PhysiologyPreset.entries.forEach { preset ->
                        val active = p.presetName == preset.label
                        Surface(
                            onClick = { onApplyPreset(preset) },
                            color = if (active) CyanContainer else NavySurface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (active) CyanElectric else GlassBorder.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) CyanElectric else TextSecondary,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // Dual-Trace Live Oscilloscope Graph + Equation
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NavyVoid)
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = snap.phaseText,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${"%.1f".format(snap.simTimeSec)}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanElectric,
                        fontFamily = FontFamily.Monospace
                    )
                }

                DualTraceWaveCanvas(
                    primary = state.primaryWave,
                    secondary = state.secondaryWave,
                    primaryColor = accent,
                    secondaryColor = CyanElectric,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF040812))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(accent))
                        Text(proc.primaryLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontSize = 10.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(CyanElectric))
                        Text(proc.secondaryLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontSize = 10.sp)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(NavySurface.copy(alpha = 0.7f))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = proc.equation,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanElectric.copy(alpha = 0.92f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp
                    )
                }
            }
        }

        // Interactive Per-System Parameter Sliders
        item {
            GlassCard {
                Text(
                    text = "Adjust Simulation Parameters",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))

                when (proc) {
                    PhysiologyProcessId.CARDIOVASCULAR -> {
                        ParamSlider("Heart Rate", "${p.hr} BPM", p.hr.toFloat(), 45f..170f) { v ->
                            onUpdateParams { it.copy(hr = v.roundToInt(), presetName = "Custom") }
                        }
                        ParamSlider("Vascular Resistance", "${"%.2f".format(p.resistance)}×", p.resistance, 0.55f..1.55f) { v ->
                            onUpdateParams { it.copy(resistance = v, presetName = "Custom") }
                        }
                        ParamSlider("Hydration (Preload)", "${p.hydrationPct}%", p.hydrationPct.toFloat(), 15f..100f) { v ->
                            onUpdateParams { it.copy(hydrationPct = v.roundToInt(), presetName = "Custom") }
                        }
                    }
                    PhysiologyProcessId.RESPIRATORY -> {
                        ParamSlider("Respiratory Rate", "${p.rr} /min", p.rr.toFloat(), 6f..36f) { v ->
                            onUpdateParams { it.copy(rr = v.roundToInt(), presetName = "Custom") }
                        }
                        ParamSlider("Tidal Volume (VT)", "${p.tidalVolMl} mL", p.tidalVolMl.toFloat(), 250f..1100f) { v ->
                            onUpdateParams { it.copy(tidalVolMl = v.roundToInt(), presetName = "Custom") }
                        }
                        ParamSlider("Metabolic Demand (HR)", "${p.hr} BPM", p.hr.toFloat(), 45f..170f) { v ->
                            onUpdateParams { it.copy(hr = v.roundToInt(), presetName = "Custom") }
                        }
                    }
                    PhysiologyProcessId.NERVOUS -> {
                        ParamSlider("Synaptic Stimulus (I_ext)", "${"%.2f".format(p.stimulus)}", p.stimulus, 0.1f..1.2f) { v ->
                            onUpdateParams { it.copy(stimulus = v, presetName = "Custom") }
                        }
                        ParamSlider("Autonomic Heart Drive", "${p.hr} BPM", p.hr.toFloat(), 45f..170f) { v ->
                            onUpdateParams { it.copy(hr = v.roundToInt(), presetName = "Custom") }
                        }
                    }
                    PhysiologyProcessId.DIGESTIVE -> {
                        ParamSlider("Nutrient / Meal Load", "${"%.1f".format(p.nutrientLoad)}×", p.nutrientLoad, 0.2f..1.8f) { v ->
                            onUpdateParams { it.copy(nutrientLoad = v, presetName = "Custom") }
                        }
                        ParamSlider("Hydration", "${p.hydrationPct}%", p.hydrationPct.toFloat(), 15f..100f) { v ->
                            onUpdateParams { it.copy(hydrationPct = v.roundToInt(), presetName = "Custom") }
                        }
                    }
                    PhysiologyProcessId.RENAL -> {
                        ParamSlider("Hydration (ADH)", "${p.hydrationPct}%", p.hydrationPct.toFloat(), 15f..100f) { v ->
                            onUpdateParams { it.copy(hydrationPct = v.roundToInt(), presetName = "Custom") }
                        }
                        ParamSlider("Vascular Resistance", "${"%.2f".format(p.resistance)}×", p.resistance, 0.55f..1.55f) { v ->
                            onUpdateParams { it.copy(resistance = v, presetName = "Custom") }
                        }
                        ParamSlider("Exercise Load", "${p.muscleLoadPct}%", p.muscleLoadPct.toFloat(), 5f..100f) { v ->
                            onUpdateParams { it.copy(muscleLoadPct = v.roundToInt(), presetName = "Custom") }
                        }
                    }
                    PhysiologyProcessId.MUSCULOSKELETAL -> {
                        ParamSlider("Muscle Load", "${p.muscleLoadPct}%", p.muscleLoadPct.toFloat(), 5f..100f) { v ->
                            onUpdateParams { it.copy(muscleLoadPct = v.roundToInt(), presetName = "Custom") }
                        }
                        ParamSlider("Neural Drive", "${"%.2f".format(p.stimulus)}", p.stimulus, 0.1f..1.2f) { v ->
                            onUpdateParams { it.copy(stimulus = v, presetName = "Custom") }
                        }
                        ParamSlider("Heart Rate Coupling", "${p.hr} BPM", p.hr.toFloat(), 45f..170f) { v ->
                            onUpdateParams { it.copy(hr = v.roundToInt(), presetName = "Custom") }
                        }
                    }
                }

                // Playback speed
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Speed", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    listOf(0.5f, 1.0f, 1.5f, 2.0f).forEach { spd ->
                        val active = p.speedMul == spd
                        Surface(
                            onClick = { onUpdateParams { it.copy(speedMul = spd) } },
                            color = if (active) CyanContainer else NavySurface,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (active) CyanElectric else GlassBorder.copy(alpha = 0.5f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${if (spd == 1f) "1" else if (spd == 2f) "2" else spd}×",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) CyanElectric else TextSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Coupled Body Telemetry Grid
        item {
            GlassCard {
                Text(
                    text = "Live Coupled Body Telemetry",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                val tiles = listOf(
                    "Blood Pressure" to "${snap.sbp}/${snap.dbp}",
                    "MAP" to "${snap.map} mmHg",
                    "Cardiac Output" to "${"%.1f".format(snap.coLpm)} L/m",
                    "Stroke Volume" to "${snap.svMl} mL",
                    "Minute Vent." to "${"%.1f".format(snap.minuteVentLpm)} L/m",
                    "SpO₂ / PaO₂" to "${"%.1f".format(snap.spo2Pct)}% · ${snap.pao2MmHg}",
                    "GFR (Starling)" to "${snap.gfrMlMin} mL/m",
                    "Urine / Bladder" to "${snap.urineRateMlHr}/h · ${snap.bladderPct}%",
                    "GI pH / Abs." to "${"%.1f".format(snap.giPh)} · ${snap.absorptionPct}%",
                    "Neuron Vm" to "${snap.neuronMv.roundToInt()} mV",
                    "Muscle Force" to "${snap.muscleForceN} N",
                    "Elbow / Knee" to "${snap.elbowDeg}° / ${snap.kneeDeg}°"
                )
                tiles.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowItems.forEach { (label, value) ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NavySurfaceElevated.copy(alpha = 0.72f))
                                    .border(1.dp, GlassBorder.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 8.dp, vertical = 7.dp)
                            ) {
                                Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(value, style = MaterialTheme.typography.labelMedium, color = TextPrimary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        // Anatomical & Cellular Explanation
        item {
            GlassCard(accentColor = accent) {
                Text("How This Simulation Works", style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(proc.summary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                Text("Cellular & Molecular Basis", style = MaterialTheme.typography.labelMedium, color = accent, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Text(proc.cellularNote, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Educational mathematical simulation only — not for clinical diagnosis. Design by Petrus Petros Cephas.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun ActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = if (active) accent.copy(alpha = 0.22f) else NavySurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (active) accent else GlassBorder.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = if (active) accent else TextSecondary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun ParamSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(valueText, style = MaterialTheme.typography.labelSmall, color = CyanElectric, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = CyanElectric,
                activeTrackColor = CyanElectric,
                inactiveTrackColor = NavySurfaceElevated
            ),
            modifier = Modifier.height(30.dp)
        )
    }
}

@Composable
fun DualTraceWaveCanvas(
    primary: List<Float>,
    secondary: List<Float>,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val midY = h * 0.5f

        // Subtle oscilloscope gridlines
        val gridCol = Color.White.copy(alpha = 0.08f)
        drawLine(gridCol, Offset(0f, h * 0.25f), Offset(w, h * 0.25f), strokeWidth = 1f)
        drawLine(Color.White.copy(alpha = 0.16f), Offset(0f, midY), Offset(w, midY), strokeWidth = 1f)
        drawLine(gridCol, Offset(0f, h * 0.75f), Offset(w, h * 0.75f), strokeWidth = 1f)

        fun drawTrace(samples: List<Float>, color: Color, ampRatio: Float, strokeW: Float) {
            if (samples.size < 2) return
            val path = Path()
            samples.forEachIndexed { idx, v ->
                val x = (idx.toFloat() / (samples.size - 1)) * w
                val y = midY - v.coerceIn(-1.05f, 1.05f) * (h * ampRatio)
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        drawTrace(secondary, secondaryColor.copy(alpha = 0.72f), 0.34f, 2.2f)
        drawTrace(primary, primaryColor, 0.40f, 3.0f)
    }
}
