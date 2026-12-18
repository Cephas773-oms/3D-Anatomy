package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import com.example.model.AppNavItem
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

fun navItemIcon(item: AppNavItem, selected: Boolean): ImageVector = when (item) {
    AppNavItem.DASHBOARD -> if (selected) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard
    AppNavItem.EXPLORE_BODY -> if (selected) Icons.Rounded.ViewInAr else Icons.Outlined.ViewInAr
    AppNavItem.ORGAN_SYSTEMS -> if (selected) Icons.Rounded.Category else Icons.Outlined.Category
    AppNavItem.INDIVIDUAL_ORGANS -> if (selected) Icons.Rounded.Biotech else Icons.Outlined.Biotech
    AppNavItem.SKELETAL_SYSTEM -> if (selected) Icons.Rounded.AccessibilityNew else Icons.Outlined.AccessibilityNew
    AppNavItem.MUSCULAR_SYSTEM -> if (selected) Icons.Rounded.FitnessCenter else Icons.Outlined.FitnessCenter
    AppNavItem.CARDIOVASCULAR_SYSTEM -> if (selected) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder
    AppNavItem.NERVOUS_SYSTEM -> if (selected) Icons.Rounded.Psychology else Icons.Outlined.Psychology
    AppNavItem.RESPIRATORY_SYSTEM -> if (selected) Icons.Rounded.Air else Icons.Outlined.Air
    AppNavItem.DIGESTIVE_SYSTEM -> if (selected) Icons.Rounded.Restaurant else Icons.Outlined.Restaurant
    AppNavItem.LEARNING_MODE -> if (selected) Icons.Rounded.School else Icons.Outlined.School
    AppNavItem.QUIZZES -> if (selected) Icons.Rounded.Quiz else Icons.Outlined.Quiz
    AppNavItem.ABOUT -> if (selected) Icons.Rounded.Info else Icons.Outlined.Info
}

@Composable
fun AnatomySidebarContent(
    currentItem: AppNavItem,
    onSelect: (AppNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(276.dp)
            .fillMaxHeight()
            .background(
                Brush.verticalGradient(
                    colors = listOf(NavyDeep, NavyVoid)
                )
            )
            .border(1.dp, GlassBorder.copy(alpha = 0.35f))
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 14.dp)
    ) {
        // Brand Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_anatomy_logo),
                contentDescription = "ANATOMY 3D logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, CyanElectric.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "ANATOMY 3D",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Biomedical Atlas",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanElectric
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = GlassBorder.copy(alpha = 0.4f))
        Spacer(Modifier.height(8.dp))

        val grouped = AppNavItem.entries.groupBy { it.group }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            grouped.forEach { (groupName, items) ->
                Text(
                    text = groupName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
                items.forEach { item ->
                    val selected = item == currentItem
                    val bg = if (selected) {
                        Brush.horizontalGradient(
                            listOf(CyanContainer, NavySurfaceElevated)
                        )
                    } else {
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.Transparent)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(bg)
                            .then(
                                if (selected) Modifier.border(
                                    1.dp,
                                    CyanElectric.copy(alpha = 0.5f),
                                    RoundedCornerShape(12.dp)
                                ) else Modifier
                            )
                            .clickable { onSelect(item) }
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .testTag("sidebar_${item.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = navItemIcon(item, selected),
                            contentDescription = null,
                            tint = if (selected) CyanElectric else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selected) TextPrimary else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        HorizontalDivider(color = GlassBorder.copy(alpha = 0.35f))
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Design by Petrus Petros Cephas",
            style = MaterialTheme.typography.labelSmall,
            color = CyanElectric.copy(alpha = 0.85f),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun AnatomyBottomBar(
    currentItem: AppNavItem,
    onSelect: (AppNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val quickItems = listOf(
        AppNavItem.DASHBOARD to "Home",
        AppNavItem.EXPLORE_BODY to "3D Body",
        AppNavItem.ORGAN_SYSTEMS to "Systems",
        AppNavItem.LEARNING_MODE to "Learn",
        AppNavItem.QUIZZES to "Quiz"
    )
    NavigationBar(
        containerColor = NavySurface.copy(alpha = 0.96f),
        contentColor = TextPrimary,
        windowInsets = WindowInsets.navigationBars,
        modifier = modifier.border(1.dp, GlassBorder.copy(alpha = 0.45f))
    ) {
        quickItems.forEach { (item, shortLabel) ->
            val selected = currentItem == item || (
                item == AppNavItem.EXPLORE_BODY && currentItem in listOf(
                    AppNavItem.SKELETAL_SYSTEM,
                    AppNavItem.MUSCULAR_SYSTEM,
                    AppNavItem.CARDIOVASCULAR_SYSTEM,
                    AppNavItem.NERVOUS_SYSTEM,
                    AppNavItem.RESPIRATORY_SYSTEM,
                    AppNavItem.DIGESTIVE_SYSTEM
                )
            )
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(item) },
                icon = {
                    Icon(
                        imageVector = navItemIcon(item, selected),
                        contentDescription = item.title
                    )
                },
                label = {
                    Text(
                        text = shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CyanElectric,
                    selectedTextColor = CyanElectric,
                    indicatorColor = CyanContainer,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextMuted
                ),
                modifier = Modifier.testTag("bottom_nav_${item.name.lowercase()}")
            )
        }
    }
}
