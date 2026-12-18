package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DifficultyLevel
import com.example.model.OrganSystemId
import com.example.ui.components.GlassCard
import com.example.ui.components.SystemTagChip
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.QuizUiState

@Composable
fun QuizScreen(
    quizState: QuizUiState,
    onConfigureQuiz: (OrganSystemId, DifficultyLevel) -> Unit,
    onSelectOption: (Int) -> Unit,
    onSubmitAnswer: () -> Unit,
    onNextQuestion: () -> Unit,
    onRestartQuiz: () -> Unit,
    onInspectRelatedOrgan: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val quizSystems = listOf(
        OrganSystemId.ALL,
        OrganSystemId.NERVOUS,
        OrganSystemId.CARDIOVASCULAR,
        OrganSystemId.RESPIRATORY,
        OrganSystemId.DIGESTIVE,
        OrganSystemId.URINARY,
        OrganSystemId.ENDOCRINE,
        OrganSystemId.SKELETAL,
        OrganSystemId.MUSCULAR
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NavyVoid)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Quiz Header & Filters
        Text(
            text = "Anatomy Knowledge Assessment",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quizSystems) { sys ->
                val selected = quizState.selectedSystem == sys
                FilterChip(
                    selected = selected,
                    onClick = { onConfigureQuiz(sys, quizState.selectedDifficulty) },
                    label = { Text(sys.displayName.removeSuffix(" System")) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanContainer,
                        selectedLabelColor = CyanElectric,
                        containerColor = NavySurface,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = GlassBorder,
                        selectedBorderColor = CyanElectric
                    )
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(DifficultyLevel.entries) { diff ->
                val selected = quizState.selectedDifficulty == diff
                FilterChip(
                    selected = selected,
                    onClick = { onConfigureQuiz(quizState.selectedSystem, diff) },
                    label = { Text(diff.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = WarningAmber.copy(alpha = 0.2f),
                        selectedLabelColor = WarningAmber,
                        containerColor = NavySurface,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = GlassBorder,
                        selectedBorderColor = WarningAmber
                    )
                )
            }
        }

        if (quizState.isCompleted) {
            QuizResultsCard(
                quizState = quizState,
                onRestart = onRestartQuiz,
                onSwitchAllSystems = { onConfigureQuiz(OrganSystemId.ALL, DifficultyLevel.ALL) }
            )
            return@Column
        }

        val currentQ = quizState.questions.getOrNull(quizState.currentIndex)
        if (currentQ != null) {
            // Live Progress & Score Row
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question ${quizState.currentIndex + 1} / ${quizState.questions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyanElectric
                    )
                    Text(
                        text = "Score: ${quizState.score} • Streak: ${quizState.streak}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (quizState.currentIndex + 1).toFloat() / quizState.questions.size },
                    color = CyanElectric,
                    trackColor = NavyDeep,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                )
            }

            // Question Card
            GlassCard(accentColor = CyanElectric) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SystemTagChip(label = currentQ.system.displayName, color = CyanElectric)
                    SystemTagChip(label = currentQ.difficulty.label, color = WarningAmber)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = currentQ.question,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    currentQ.options.forEachIndexed { idx, optText ->
                        val isSelected = quizState.selectedOptionIndex == idx
                        val isCorrectOption = idx == currentQ.correctIndex
                        val borderColor = when {
                            quizState.isSubmitted && isCorrectOption -> SuccessEmerald
                            quizState.isSubmitted && isSelected && !isCorrectOption -> ErrorRose
                            isSelected -> CyanElectric
                            else -> GlassBorder.copy(alpha = 0.6f)
                        }
                        val bgColor = when {
                            quizState.isSubmitted && isCorrectOption -> SuccessEmerald.copy(alpha = 0.16f)
                            quizState.isSubmitted && isSelected && !isCorrectOption -> ErrorRose.copy(alpha = 0.16f)
                            isSelected -> CyanContainer
                            else -> NavyDeep
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(bgColor)
                                .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
                                .clickable(enabled = !quizState.isSubmitted) { onSelectOption(idx) }
                                .padding(14.dp)
                                .testTag("quiz_option_$idx"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(borderColor.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ('A' + idx).toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = borderColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = optText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            if (quizState.isSubmitted && isCorrectOption) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = SuccessEmerald)
                            } else if (quizState.isSubmitted && isSelected && !isCorrectOption) {
                                Icon(Icons.Rounded.Cancel, contentDescription = "Incorrect", tint = ErrorRose)
                            }
                        }
                    }
                }

                // Immediate Feedback & Explanation
                if (quizState.isSubmitted) {
                    Spacer(Modifier.height(14.dp))
                    val wasCorrect = quizState.selectedOptionIndex == currentQ.correctIndex
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (wasCorrect) SuccessEmerald.copy(alpha = 0.12f)
                                else ErrorRose.copy(alpha = 0.12f)
                            )
                            .border(
                                1.dp,
                                if (wasCorrect) SuccessEmerald.copy(alpha = 0.5f) else ErrorRose.copy(alpha = 0.5f),
                                RoundedCornerShape(14.dp)
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (wasCorrect) "Correct Answer!" else "Incorrect — Review Explanation",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (wasCorrect) SuccessEmerald else ErrorRose
                        )
                        Text(
                            text = currentQ.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        currentQ.relatedOrganId?.let { organId ->
                            Spacer(Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = { onInspectRelatedOrgan(organId) },
                                border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanElectric),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Rounded.ViewInAr, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("View Structure in 3D", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                if (!quizState.isSubmitted) {
                    Button(
                        onClick = onSubmitAnswer,
                        enabled = quizState.selectedOptionIndex != null,
                        colors = ButtonDefaults.buttonColors(containerColor = CyanElectric, contentColor = NavyVoid),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_submit_button")
                    ) {
                        Text("Check Answer", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Button(
                        onClick = onNextQuestion,
                        colors = ButtonDefaults.buttonColors(containerColor = CyanElectric, contentColor = NavyVoid),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_next_button")
                    ) {
                        Text(
                            if (quizState.currentIndex + 1 < quizState.questions.size) "Next Question" else "View Final Results",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizResultsCard(
    quizState: QuizUiState,
    onRestart: () -> Unit,
    onSwitchAllSystems: () -> Unit
) {
    val total = quizState.questions.size.coerceAtLeast(1)
    val pct = (quizState.score * 100) / total

    GlassCard(accentColor = if (pct >= 70) SuccessEmerald else CyanElectric) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = if (pct >= 70) WarningAmber else CyanElectric,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = "Quiz Complete!",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                text = "${quizState.score} / $total ($pct%)",
                style = MaterialTheme.typography.displaySmall,
                color = CyanElectric
            )
            Text(
                text = "Best Streak: ${quizState.bestStreak} consecutive correct answers",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        if (quizState.answeredMap.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text("SYSTEM BREAKDOWN", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                quizState.answeredMap.forEach { (sys, counts) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(NavyDeep)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(sys.displayName, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Text(
                            "${counts.first} / ${counts.second}",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyanElectric
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onSwitchAllSystems,
                border = BorderStroke(1.dp, GlassBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("All Systems Quiz")
            }
            Button(
                onClick = onRestart,
                colors = ButtonDefaults.buttonColors(containerColor = CyanElectric, contentColor = NavyVoid),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("quiz_retry_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Retry")
            }
        }
    }
}
