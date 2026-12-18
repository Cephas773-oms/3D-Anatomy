package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LoadedModelSlot
import com.example.model.ModelSourceType
import com.example.ui.components.GlassCard
import com.example.ui.components.SystemTagChip
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@Composable
fun AboutAndModelsScreen(
    modelSlots: List<LoadedModelSlot>,
    statusMessage: String?,
    onImportGlbForOrgan: (organId: String, uri: Uri) -> Unit,
    onResetOrganModel: (organId: String) -> Unit,
    onDismissStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingOrganId by remember { mutableStateOf<String?>(null) }

    val modelPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val organId = pendingOrganId
        if (uri != null && organId != null) {
            onImportGlbForOrgan(organId, uri)
        }
        pendingOrganId = null
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NavyVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(accentColor = CyanElectric) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_anatomy_logo),
                        contentDescription = "ANATOMY 3D",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, CyanElectric, RoundedCornerShape(14.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("ANATOMY 3D", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text(
                            "Explore the human body. Understand how life works.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanElectric
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Designed for medical students, biomedical engineering lecturers, and healthcare professionals. Powered by a real-time OpenGL ES 3D anatomical engine with coupled physiological simulations, live dual-trace graphs, GLB/GLTF 2.0 hot-swapping, 3D ray-picking, guided learning lessons, and a 32-question assessment suite.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Design by Petrus Petros Cephas",
                    style = MaterialTheme.typography.labelLarge,
                    color = CyanElectric
                )
            }
        }

        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = CyanElectric)
                    Spacer(Modifier.width(8.dp))
                    Text("3D Model Assets & GLB/GLTF Architecture", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Bundled .glb or .gltf files are discovered automatically inside:\napp/src/main/assets/models/<category>/<organ_id>.glb\n\nWhen external meshes are absent, ANATOMY 3D renders clearly labelled multi-part procedural anatomical representations. Use the Import GLB/GLTF button on any slot below to replace a model at runtime without rebuilding.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        if (statusMessage != null) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CyanElectric.copy(alpha = 0.14f))
                        .border(1.dp, CyanElectric, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onDismissStatus,
                        border = BorderStroke(1.dp, CyanElectric),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("OK", style = MaterialTheme.typography.labelSmall, color = CyanElectric)
                    }
                }
            }
        }

        item {
            Text(
                text = "Anatomical 3D Mesh Slots (${modelSlots.size})",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        }

        items(modelSlots, key = { it.organId }) { slot ->
            val badgeColor = when (slot.sourceType) {
                ModelSourceType.USER_IMPORTED_GLB -> SuccessEmerald
                ModelSourceType.ASSET_GLB -> CyanElectric
                ModelSourceType.PROCEDURAL_ANATOMICAL -> WarningAmber
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NavySurface)
                    .border(1.dp, GlassBorder.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(slot.organName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = slot.customDisplayName ?: slot.expectedAssetPath,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        SystemTagChip(label = slot.sourceType.label, color = badgeColor)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${slot.vertexCount} vertices • ${slot.triangleCount} triangles",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (slot.sourceType == ModelSourceType.USER_IMPORTED_GLB) {
                                IconButton(
                                    onClick = { onResetOrganModel(slot.organId) },
                                    modifier = Modifier.testTag("reset_model_${slot.organId}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Restore,
                                        contentDescription = "Restore default mesh",
                                        tint = TextSecondary
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    pendingOrganId = slot.organId
                                    modelPickerLauncher.launch(arrayOf("*/*"))
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyDeep,
                                    contentColor = CyanElectric
                                ),
                                border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("import_glb_${slot.organId}")
                            ) {
                                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Replace GLB/GLTF", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
