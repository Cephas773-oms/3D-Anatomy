package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LessonsData
import com.example.data.OrgansData
import com.example.data.QuizQuestionsData
import com.example.data.SystemsData
import com.example.model.AppNavItem
import com.example.model.OrganCategory
import com.example.model.OrganInfo
import com.example.physiology.PhysiologyProcessId
import com.example.ui.components.GlassCard
import com.example.ui.components.SystemTagChip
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
fun DashboardScreen(
    recentOrganIds: List<String>,
    completedLessonsCount: Int,
    onExploreAnatomy: () -> Unit,
    onOpenSearch: () -> Unit,
    onSelectOrgan: (String) -> Unit,
    onSelectCategory: (OrganCategory) -> Unit,
    onStartSimulation: (PhysiologyProcessId, Boolean) -> Unit,
    onNavigate: (AppNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val recentOrgans = recentOrganIds.mapNotNull { OrgansData.findById(it) }
    val featuredOrgans = listOfNotNull(
        OrgansData.findById("left_ventricle"),
        OrgansData.findById("cerebrum"),
        OrgansData.findById("right_lung"),
        OrgansData.findById("liver"),
        OrgansData.findById("stomach"),
        OrgansData.findById("right_kidney")
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NavyVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Hero Banner Card with Logo, Tagline, Search & Explore Anatomy CTA
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, CyanElectric.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_anatomy),
                    contentDescription = "ANATOMY 3D biomedical illustration",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    NavyVoid.copy(alpha = 0.94f),
                                    NavyDeep.copy(alpha = 0.80f),
                                    NavyVoid.copy(alpha = 0.48f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_anatomy_logo),
                            contentDescription = "ANATOMY 3D Icon",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.5.dp, CyanElectric, RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "ANATOMY 3D",
                                style = MaterialTheme.typography.displaySmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "Explore the human body. Understand how life works.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyanElectric
                            )
                            Text(
                                text = "Design by Petrus Petros Cephas",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Search Anatomy Trigger
                    Surface(
                        onClick = onOpenSearch,
                        shape = RoundedCornerShape(14.dp),
                        color = NavySurface.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_search_bar")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = CyanElectric
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Search organs, structures, or body systems...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onExploreAnatomy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanElectric,
                                contentColor = NavyVoid
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("explore_anatomy_cta")
                        ) {
                            Icon(Icons.Rounded.ViewInAr, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Explore Anatomy", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { onNavigate(AppNavItem.LEARNING_MODE) },
                            border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = NavySurface.copy(alpha = 0.7f),
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("dashboard_learning_cta")
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Learn", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // 1b. Live Coupled Physiology Simulations (Immediate Interactive Launchers)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitleRow(
                    title = "Live Physiology Simulations",
                    actionLabel = "Open Lab",
                    onAction = { onStartSimulation(PhysiologyProcessId.CARDIOVASCULAR, true) }
                )
                PhysiologyProcessId.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { proc ->
                            val accent = Color(proc.accentHex)
                            GlassCard(
                                accentColor = accent,
                                onClick = { onStartSimulation(proc, false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sim_card_${proc.name.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(accent)
                                    )
                                    Text(
                                        text = proc.shortTitle.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = proc.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Run Live in 3D →",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanElectric,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // 2. Educational Statistics Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitleRow(
                    title = "Educational Atlas Metrics",
                    actionLabel = "All Systems",
                    onAction = { onNavigate(AppNavItem.ORGAN_SYSTEMS) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        value = "${OrgansData.allOrgans.size}",
                        label = "3D Structures",
                        icon = Icons.Rounded.Biotech,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        value = "${SystemsData.allSystems.size}",
                        label = "Organ Systems",
                        icon = Icons.Rounded.Category,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        value = "${QuizQuestionsData.allQuestions.size}",
                        label = "Quiz Items",
                        icon = Icons.Rounded.Quiz,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        value = "$completedLessonsCount/${LessonsData.allLessons.size}",
                        label = "Lessons",
                        icon = Icons.Rounded.School,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Recently Explored Organs
        if (recentOrgans.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitleRow(
                        title = "Recently Explored Organs",
                        actionLabel = "View 3D",
                        onAction = onExploreAnatomy
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(recentOrgans, key = { it.id }) { organ ->
                            RecentOrganCard(
                                organ = organ,
                                onClick = { onSelectOrgan(organ.id) }
                            )
                        }
                    }
                }
            }
        }

        // 4. Anatomy Categories
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitleRow(
                    title = "Anatomy Categories",
                    actionLabel = "All Organs",
                    onAction = { onNavigate(AppNavItem.INDIVIDUAL_ORGANS) }
                )
                val categories = OrganCategory.entries
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    categories.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { cat ->
                                val count = OrgansData.allOrgans.count { it.category == cat }
                                GlassCard(
                                    onClick = { onSelectCategory(cat) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("category_card_${cat.name.lowercase()}")
                                ) {
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "$count interactive models",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CyanElectric
                                    )
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 5. Featured 3D Anatomy Models
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitleRow(
                    title = "Featured 3D Anatomy Models",
                    actionLabel = "Quiz Mode",
                    onAction = { onNavigate(AppNavItem.QUIZZES) }
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    featuredOrgans.forEach { organ ->
                        FeaturedModelRow(
                            organ = organ,
                            onClick = { onSelectOrgan(organ.id) }
                        )
                    }
                }
            }
        }

        // 6. Designer Credit Footer
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ANATOMY 3D • Design by Petrus Petros Cephas",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun SectionTitleRow(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        Surface(
            onClick = onAction,
            color = Color.Transparent,
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = CyanElectric
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = CyanElectric,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    value: String,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CyanElectric,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RecentOrganCard(
    organ: OrganInfo,
    onClick: () -> Unit
) {
    val accent = Color(organ.colorRgb.first, organ.colorRgb.second, organ.colorRgb.third)
    GlassCard(
        accentColor = accent,
        onClick = onClick,
        modifier = Modifier
            .width(196.dp)
            .testTag("recent_organ_${organ.id}")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = organ.category.folderName.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = CyanElectric
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = organ.name,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = organ.latinName,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = CyanElectric,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "Inspect in 3D",
                style = MaterialTheme.typography.labelMedium,
                color = CyanElectric
            )
        }
    }
}

@Composable
private fun FeaturedModelRow(
    organ: OrganInfo,
    onClick: () -> Unit
) {
    val accent = Color(organ.colorRgb.first, organ.colorRgb.second, organ.colorRgb.third)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(NavySurfaceElevated.copy(alpha = 0.72f))
            .border(1.dp, GlassBorder.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag("featured_organ_${organ.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.22f))
                .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ViewInAr,
                contentDescription = null,
                tint = accent
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = organ.name,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = organ.location,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            organ.systems.firstOrNull()?.let { sys ->
                SystemTagChip(
                    label = sys.displayName,
                    color = SystemsData.findById(sys)?.accentColor ?: CyanElectric
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = "Open in 3D",
            tint = CyanElectric
        )
    }
}
