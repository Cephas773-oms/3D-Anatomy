package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SystemsData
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
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrganInfoPanel(
    organ: OrganInfo,
    isIsolated: Boolean,
    isHidden: Boolean,
    onFocusCamera: () -> Unit,
    onToggleIsolate: () -> Unit,
    onToggleVisibility: () -> Unit,
    onStartRelatedQuiz: (OrganSystemId) -> Unit,
    onClose: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val accent = Color(organ.colorRgb.first, organ.colorRgb.second, organ.colorRgb.third)

    Column(
        modifier = modifier
            .background(NavyDeep.copy(alpha = 0.96f))
            .border(1.dp, GlassBorder.copy(alpha = 0.6f), RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: Name + Latin Name + Close
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(accent)
                    .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = organ.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "${organ.latinName} • ${organ.category.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanElectric
                )
            }
            if (onClose != null) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("close_organ_panel")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close organ details",
                        tint = TextSecondary
                    )
                }
            }
        }

        // System badges
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            organ.systems.forEach { sysId ->
                val sysColor = SystemsData.findById(sysId)?.accentColor ?: CyanElectric
                SystemTagChip(label = sysId.displayName, color = sysColor)
            }
        }

        // 3D Action Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onFocusCamera,
                colors = ButtonDefaults.buttonColors(containerColor = CyanElectric, contentColor = NavyVoid),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("focus_organ_button")
            ) {
                Icon(Icons.Rounded.CenterFocusStrong, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Focus", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = onToggleIsolate,
                border = BorderStroke(1.dp, if (isIsolated) CyanElectric else GlassBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isIsolated) CyanContainer else NavySurface,
                    contentColor = if (isIsolated) CyanElectric else TextPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("isolate_organ_button")
            ) {
                Icon(Icons.Rounded.FilterCenterFocus, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isIsolated) "Show All" else "Isolate", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = onToggleVisibility,
                border = BorderStroke(1.dp, GlassBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = NavySurface,
                    contentColor = TextSecondary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("toggle_organ_visibility_button")
            ) {
                Icon(
                    imageVector = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    contentDescription = if (isHidden) "Show organ" else "Hide organ",
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // 1. Anatomical Description
        InfoSectionBlock(title = "Anatomical Description") {
            Text(
                text = organ.description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        // 2. Location in the Body
        InfoSectionBlock(
            title = "Location in the Body",
            icon = Icons.Rounded.LocationOn,
            iconTint = CyanElectric
        ) {
            Text(
                text = organ.location,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }

        // 3. Main Functions
        InfoSectionBlock(title = "Main Physiological Functions") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                organ.mainFunctions.forEach { fn ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text("•", color = CyanElectric, modifier = Modifier.padding(end = 8.dp))
                        Text(fn, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }
        }

        // 4. Important Anatomical Structures
        InfoSectionBlock(title = "Important Anatomical Structures") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                organ.importantStructures.forEach { structure ->
                    Surface(
                        color = NavySurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GlassBorder.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = structure,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // 5. Clinical Relevance
        InfoSectionBlock(
            title = "Clinical Relevance",
            icon = Icons.Rounded.LocalHospital,
            iconTint = WarningAmber,
            borderTint = WarningAmber.copy(alpha = 0.4f)
        ) {
            Text(
                text = organ.clinicalRelevance,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        // 6. Interesting Facts
        InfoSectionBlock(
            title = "Key Biomedical Facts",
            icon = Icons.Rounded.AutoAwesome,
            iconTint = CyanElectric
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                organ.interestingFacts.forEach { fact ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text("★", color = CyanElectric, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(end = 8.dp, top = 2.dp))
                        Text(fact, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }
        }

        // Related Quiz CTA
        organ.systems.firstOrNull()?.let { primarySystem ->
            OutlinedButton(
                onClick = { onStartRelatedQuiz(primarySystem) },
                border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CyanContainer.copy(alpha = 0.4f),
                    contentColor = CyanElectric
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("organ_related_quiz_button")
            ) {
                Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Test Knowledge: ${primarySystem.displayName}",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun InfoSectionBlock(
    title: String,
    icon: ImageVector? = null,
    iconTint: Color = CyanElectric,
    borderTint: Color = GlassBorder.copy(alpha = 0.45f),
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NavySurface.copy(alpha = 0.7f))
            .border(1.dp, borderTint, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted,
                fontWeight = FontWeight.Bold
            )
        }
        content()
    }
}
