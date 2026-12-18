package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.OrgansData
import com.example.data.SystemsData
import com.example.model.OrganCategory
import com.example.model.OrganSystemId
import com.example.ui.components.GlassCard
import com.example.ui.components.SystemTagChip
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrganSystemsScreen(
    activeSystem: OrganSystemId,
    onHighlightSystemIn3D: (OrganSystemId) -> Unit,
    onSelectOrganIn3D: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var inspectedSystemId by remember(activeSystem) {
        mutableStateOf(
            if (activeSystem == OrganSystemId.ALL) OrganSystemId.CARDIOVASCULAR else activeSystem
        )
    }
    val inspectedSystem = SystemsData.findById(inspectedSystemId) ?: SystemsData.allSystems.first()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NavyVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Human Organ Systems",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Switch seamlessly between all 10 physiological systems and highlight their structures in 3D.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        // Instant System Selector Strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SystemsData.allSystems, key = { it.id.name }) { sys ->
                    val selected = sys.id == inspectedSystem.id
                    FilterChip(
                        selected = selected,
                        onClick = { inspectedSystemId = sys.id },
                        label = {
                            Text(
                                sys.name.removeSuffix(" System"),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = sys.accentColor.copy(alpha = 0.22f),
                            selectedLabelColor = sys.accentColor,
                            containerColor = NavySurface,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = GlassBorder,
                            selectedBorderColor = sys.accentColor
                        ),
                        modifier = Modifier.testTag("systems_tab_${sys.id.name.lowercase()}")
                    )
                }
            }
        }

        // Active System Deep-Dive Card
        item {
            GlassCard(accentColor = inspectedSystem.accentColor) {
                SystemTagChip(
                    label = inspectedSystem.name,
                    color = inspectedSystem.accentColor
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = inspectedSystem.shortSummary,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = inspectedSystem.detailedDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "HOMEOSTATIC ROLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanElectric
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = inspectedSystem.homeostaticRole,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "CLINICAL HIGHLIGHTS",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = inspectedSystem.clinicalHighlights,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "KEY STRUCTURES",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    inspectedSystem.keyOrgansText.forEach { k ->
                        Surface(
                            color = NavyDeep,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GlassBorder)
                        ) {
                            Text(
                                text = k,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { onHighlightSystemIn3D(inspectedSystem.id) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanElectric,
                        contentColor = NavyVoid
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("highlight_system_3d_button")
                ) {
                    Icon(Icons.Rounded.ViewInAr, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Highlight ${inspectedSystem.name} in 3D",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Selectable 3D Structures inside this System
        val linkedOrgans = inspectedSystem.linkedOrganIds.mapNotNull { OrgansData.findById(it) }
        if (linkedOrgans.isNotEmpty()) {
            item {
                Text(
                    text = "Interactive 3D Structures in ${inspectedSystem.name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
            items(linkedOrgans, key = { it.id }) { organ ->
                val accent = Color(organ.colorRgb.first, organ.colorRgb.second, organ.colorRgb.third)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NavySurface)
                        .border(1.dp, GlassBorder.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .clickable { onSelectOrganIn3D(organ.id) }
                        .padding(14.dp)
                        .testTag("system_organ_row_${organ.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(organ.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(
                            organ.location,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Inspect ${organ.name}",
                        tint = CyanElectric
                    )
                }
            }
        }
    }
}

@Composable
fun IndividualOrgansScreen(
    selectedCategory: OrganCategory?,
    onSelectCategory: (OrganCategory?) -> Unit,
    onSelectOrganIn3D: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val displayedOrgans = if (selectedCategory == null) {
        OrgansData.allOrgans
    } else {
        OrgansData.allOrgans.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NavyVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Individual Anatomical Structures",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Select any organ or landmark to inspect its isolated 3D geometry and clinical anatomy.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    val isAll = selectedCategory == null
                    FilterChip(
                        selected = isAll,
                        onClick = { onSelectCategory(null) },
                        label = { Text("All (${OrgansData.allOrgans.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanContainer,
                            selectedLabelColor = CyanElectric,
                            containerColor = NavySurface,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isAll,
                            borderColor = GlassBorder,
                            selectedBorderColor = CyanElectric
                        )
                    )
                }
                items(OrganCategory.entries) { cat ->
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanContainer,
                            selectedLabelColor = CyanElectric,
                            containerColor = NavySurface,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = GlassBorder,
                            selectedBorderColor = CyanElectric
                        )
                    )
                }
            }
        }

        items(displayedOrgans, key = { it.id }) { organ ->
            val accent = Color(organ.colorRgb.first, organ.colorRgb.second, organ.colorRgb.third)
            GlassCard(
                accentColor = accent,
                onClick = { onSelectOrganIn3D(organ.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("organ_catalog_${organ.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = organ.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${organ.latinName} • ${organ.category.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanElectric
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ViewInAr,
                        contentDescription = "Inspect ${organ.name} in 3D",
                        tint = CyanElectric
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = organ.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
