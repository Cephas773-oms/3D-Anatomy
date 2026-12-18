package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LessonsData
import com.example.data.SystemsData
import com.example.model.LearningLesson
import com.example.model.OrganSystemId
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
import com.example.viewmodel.LearningUiState

@Composable
fun LearningScreen(
    learningState: LearningUiState,
    onOpenLesson: (LearningLesson) -> Unit,
    onCloseLesson: () -> Unit,
    onSelectStep: (Int) -> Unit,
    onInspectIn3D: (organId: String, systemId: OrganSystemId) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeLesson = learningState.selectedLesson
    if (activeLesson != null) {
        ActiveLessonStepper(
            lesson = activeLesson,
            stepIndex = learningState.currentStepIndex,
            onBackToLessons = onCloseLesson,
            onSelectStep = onSelectStep,
            onInspectIn3D = onInspectIn3D,
            modifier = modifier
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NavyVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, GlassBorder, RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_learning_atlas),
                    contentDescription = "Guided Anatomy Learning",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(NavyVoid.copy(alpha = 0.94f), NavyDeep.copy(alpha = 0.72f))
                            )
                        )
                )
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SystemTagChip(
                        label = "GUIDED CURRICULUM",
                        color = CyanElectric,
                        icon = Icons.Rounded.School
                    )
                    Text(
                        text = "Step-by-Step Anatomy Learning",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Master organ identification, physiological functions, and clinical pearls with direct 3D model inspection.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        items(LessonsData.allLessons, key = { it.id }) { lesson ->
            val completed = lesson.id in learningState.completedLessonIds
            val sysAccent = SystemsData.findById(lesson.systemId)?.accentColor ?: CyanElectric
            GlassCard(
                accentColor = if (completed) SuccessEmerald else sysAccent,
                onClick = { onOpenLesson(lesson) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lesson_card_${lesson.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SystemTagChip(
                        label = "${lesson.level} • ${lesson.durationMinutes} min",
                        color = sysAccent
                    )
                    if (completed) {
                        SystemTagChip(
                            label = "Completed",
                            color = SuccessEmerald,
                            icon = Icons.Rounded.CheckCircle
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = lesson.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = CyanElectric,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Start ${lesson.steps.size}-Step Lesson",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyanElectric
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveLessonStepper(
    lesson: LearningLesson,
    stepIndex: Int,
    onBackToLessons: () -> Unit,
    onSelectStep: (Int) -> Unit,
    onInspectIn3D: (String, OrganSystemId) -> Unit,
    modifier: Modifier = Modifier
) {
    val step = lesson.steps[stepIndex.coerceIn(0, lesson.steps.lastIndex)]
    val progress = (stepIndex + 1).toFloat() / lesson.steps.size

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NavyVoid)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedButton(
            onClick = onBackToLessons,
            border = BorderStroke(1.dp, GlassBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("back_to_lessons_button")
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("All Lessons")
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(lesson.title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Text(
                "Step ${stepIndex + 1} of ${lesson.steps.size}",
                style = MaterialTheme.typography.labelMedium,
                color = CyanElectric
            )
            LinearProgressIndicator(
                progress = { progress },
                color = CyanElectric,
                trackColor = NavySurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
        }

        GlassCard(accentColor = CyanElectric) {
            Text(
                text = step.title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(Modifier.height(12.dp))

            Text("3D IDENTIFICATION TIP", style = MaterialTheme.typography.labelSmall, color = CyanElectric)
            Spacer(Modifier.height(4.dp))
            Text(step.identificationTip, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)

            Spacer(Modifier.height(12.dp))
            Text("ORGAN FUNCTION", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(Modifier.height(4.dp))
            Text(step.functionSummary, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(WarningAmber.copy(alpha = 0.12f))
                    .border(1.dp, WarningAmber.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalHospital,
                    contentDescription = null,
                    tint = WarningAmber,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("CLINICAL RELEVANCE", style = MaterialTheme.typography.labelSmall, color = WarningAmber)
                    Spacer(Modifier.height(2.dp))
                    Text(step.clinicalNote, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { onInspectIn3D(step.organId, step.systemId) },
                colors = ButtonDefaults.buttonColors(containerColor = CyanElectric, contentColor = NavyVoid),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lesson_inspect_3d_button")
            ) {
                Icon(Icons.Rounded.ViewInAr, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Inspect Structure in 3D", style = MaterialTheme.typography.labelLarge)
            }
        }

        // Previous / Next Step Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { onSelectStep(stepIndex - 1) },
                enabled = stepIndex > 0,
                border = BorderStroke(1.dp, GlassBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("lesson_prev_step")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Previous")
            }
            Button(
                onClick = {
                    if (stepIndex + 1 < lesson.steps.size) {
                        onSelectStep(stepIndex + 1)
                    } else {
                        onSelectStep(stepIndex)
                        onBackToLessons()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (stepIndex + 1 < lesson.steps.size) CyanElectric else SuccessEmerald,
                    contentColor = NavyVoid
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("lesson_next_step")
            ) {
                Text(
                    if (stepIndex + 1 < lesson.steps.size) "Next Step" else "Finish Lesson",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}
