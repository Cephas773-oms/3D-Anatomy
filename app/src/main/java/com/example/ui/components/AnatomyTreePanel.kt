package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.model.BodyRegion
import com.example.model.OrganInfo
import com.example.model.OrganSystemId
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * BioDigital-style hierarchical left Anatomy Tree ("By System" | "By Region")
 * with expandable groups, eye visibility toggles, and instant 3D camera focus.
 */
@Composable
fun AnatomyTreePanel(
    selectedOrganId: String?,
    activeSystem: OrganSystemId,
    hiddenOrganIds: Set<String>,
    onSelectOrgan: (String) -> Unit,
    onSelectSystem: (OrganSystemId) -> Unit,
    onToggleOrganVisibility: (String) -> Unit,
    onToggleGroupVisibility: (List<String>) -> Unit,
    onResetAllVisible: () -> Unit,
    modifier: Modifier = Modifier
) {
    var byRegion by remember { mutableStateOf(false) }
    var filterText by remember { mutableStateOf("") }
    val expandedGroups = remember {
        mutableStateMapOf(
            "Skeletal System" to true,
            "Cardiovascular System" to true,
            "Nervous System" to false,
            "Digestive System" to false,
            "Head & Neck" to true,
            "Thorax & Chest" to true
        )
    }

    val q = filterText.trim().lowercase()

    val groups: List<Triple<String, Color, List<OrganInfo>>> = remember(byRegion, q) {
        if (!byRegion) {
            SystemsData.allSystems.mapNotNull { sys ->
                val list = OrgansData.allOrgans.filter { organ ->
                    organ.systems.contains(sys.id) &&
                        (q.isEmpty() || organ.name.lowercase().contains(q) || organ.latinName.lowercase().contains(q))
                }
                if (list.isEmpty()) null else Triple(sys.name, sys.accentColor, list)
            }
        } else {
            BodyRegion.entries.mapNotNull { region ->
                val list = OrgansData.allOrgans.filter { organ ->
                    organ.region == region &&
                        (q.isEmpty() || organ.name.lowercase().contains(q) || organ.latinName.lowercase().contains(q))
                }
                if (list.isEmpty()) null else Triple(region.label, CyanElectric, list)
            }
        }
    }

    Column(
        modifier = modifier
            .background(NavyVoid.copy(alpha = 0.96f))
            .border(1.dp, GlassBorder.copy(alpha = 0.45f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header + Reset button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ANATOMY TREE",
                style = MaterialTheme.typography.labelLarge,
                color = CyanElectric,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(
                onClick = onResetAllVisible,
                border = BorderStroke(1.dp, GlassBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("tree_reset_all")
            ) {
                Text("Show All", style = MaterialTheme.typography.labelSmall)
            }
        }

        // Quick Tree Filter
        TextField(
            value = filterText,
            onValueChange = { filterText = it },
            placeholder = {
                Text("Filter structures...", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = CyanElectric, modifier = Modifier.size(16.dp))
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = NavySurface,
                unfocusedContainerColor = NavyDeep,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = CyanElectric
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // By System / By Region Segmented Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(NavyDeep)
                .border(1.dp, GlassBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                onClick = { byRegion = false },
                color = if (!byRegion) CyanContainer else Color.Transparent,
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "By System",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (!byRegion) CyanElectric else TextSecondary,
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                    maxLines = 1
                )
            }
            Surface(
                onClick = { byRegion = true },
                color = if (byRegion) CyanContainer else Color.Transparent,
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "By Region",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (byRegion) CyanElectric else TextSecondary,
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                    maxLines = 1
                )
            }
        }

        // Hierarchical Expandable Tree List
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(groups, key = { it.first }) { (groupTitle, accent, organs) ->
                val isExpanded = q.isNotEmpty() || (expandedGroups[groupTitle] ?: false)
                val allHidden = organs.all { it.id in hiddenOrganIds }
                val matchingSysId = SystemsData.allSystems.find { it.name == groupTitle }?.id
                val isSysFocused = matchingSysId != null && activeSystem == matchingSysId

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSysFocused) accent.copy(alpha = 0.12f) else NavyDeep.copy(alpha = 0.9f))
                        .border(
                            1.dp,
                            if (isSysFocused) accent.copy(alpha = 0.65f) else GlassBorder.copy(alpha = 0.35f),
                            RoundedCornerShape(12.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                expandedGroups[groupTitle] = !isExpanded
                                if (matchingSysId != null) {
                                    onSelectSystem(matchingSysId)
                                }
                            }
                            .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Expand $groupTitle",
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "$groupTitle (${organs.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (allHidden) TextMuted else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onToggleGroupVisibility(organs.map { it.id }) },
                            modifier = Modifier.testTag("tree_group_eye_${groupTitle.lowercase().replace(" ", "_")}")
                        ) {
                            Icon(
                                imageVector = if (allHidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Toggle $groupTitle visibility",
                                tint = if (allHidden) TextMuted else accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column(
                            modifier = Modifier.padding(start = 12.dp, end = 6.dp, bottom = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            organs.forEach { organ ->
                                val isSelected = organ.id == selectedOrganId
                                val isHidden = organ.id in hiddenOrganIds
                                val dotColor = Color(organ.colorRgb.first, organ.colorRgb.second, organ.colorRgb.third)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) CyanContainer else Color.Transparent)
                                        .clickable { onSelectOrgan(organ.id) }
                                        .padding(start = 10.dp, end = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = organ.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = when {
                                            isHidden -> TextMuted
                                            isSelected -> CyanElectric
                                            else -> TextSecondary
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { onToggleOrganVisibility(organ.id) },
                                        modifier = Modifier.testTag("tree_eye_${organ.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (isHidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = "Toggle ${organ.name}",
                                            tint = if (isHidden) TextMuted else CyanElectric.copy(alpha = 0.8f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
