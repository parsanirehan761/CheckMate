package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.AnnotationNote
import com.example.ui.components.GridBackground
import com.example.ui.components.PaperPanel
import com.example.ui.components.SketchButton
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchOutlinedButton
import com.example.ui.components.WireframeInput
import com.example.ui.theme.TaskoraTextStyles
import com.example.ui.theme.TaskoraTheme
import kotlin.math.roundToInt

@Composable
fun OnboardingScreen(
    initialName: String,
    onComplete: (displayName: String, roleTitle: String, dailyGoal: Long, includeStarterTemplates: Boolean) -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var name by remember { mutableStateOf(initialName.ifBlank { "Creator" }) }
    var role by remember { mutableStateOf("Product Designer") }
    var dailyGoal by remember { mutableFloatStateOf(5f) }
    var includeTemplates by remember { mutableStateOf(true) }

    val roles = listOf("Product Designer", "Software Engineer", "Founder", "Student", "Content Creator", "Researcher")

    GridBackground(showMajorCrosshairs = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Step Progress Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..3).forEach { i ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp),
                            shape = RoundedCornerShape(3.dp),
                            color = if (i <= step) TaskoraTheme.colors.accentBlue else TaskoraTheme.colors.gridLine
                        ) {}
                    }
                }

                Text(
                    text = "SETUP · STEP 0$step OF 03",
                    style = TaskoraTextStyles.TechnicalTag,
                    color = TaskoraTheme.colors.accentBlue
                )

                SketchCard(
                    modifier = Modifier.fillMaxWidth(),
                    showCornerTicks = true,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    when (step) {
                        1 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "Label your notebook",
                                style = MaterialTheme.typography.headlineLarge,
                                color = TaskoraTheme.colors.inkPrimary
                            )
                            Text(
                                text = "Personalize your CheckMate workspace cover and daily greeting.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TaskoraTheme.colors.inkSecondary
                            )
                            WireframeInput(
                                value = name,
                                onValueChange = { name = it },
                                label = "Display Name",
                                placeholder = "e.g. Alex Rivera"
                            )
                            Text(
                                text = "YOUR CRAFT",
                                style = TaskoraTextStyles.TechnicalTag,
                                color = TaskoraTheme.colors.inkSecondary
                            )
                            roles.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { option ->
                                        val selected = role == option
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { role = option },
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (selected) TaskoraTheme.colors.accentBlueSoft else TaskoraTheme.colors.paperSurface,
                                            border = BorderStroke(
                                                if (selected) 1.6.dp else 1.dp,
                                                if (selected) TaskoraTheme.colors.accentBlue else TaskoraTheme.colors.sketchBorder
                                            )
                                        ) {
                                            Text(
                                                text = option,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (selected) TaskoraTheme.colors.accentBlue else TaskoraTheme.colors.inkPrimary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        2 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "Set your daily rhythm",
                                style = MaterialTheme.typography.headlineLarge,
                                color = TaskoraTheme.colors.inkPrimary
                            )
                            Text(
                                text = "How many meaningful tasks feel like a winning day?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TaskoraTheme.colors.inkSecondary
                            )
                            PaperPanel(modifier = Modifier.fillMaxWidth()) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${dailyGoal.roundToInt()}",
                                        style = MaterialTheme.typography.displayLarge,
                                        color = TaskoraTheme.colors.accentBlue
                                    )
                                    Text(
                                        text = "TASKS / DAY",
                                        style = TaskoraTextStyles.TechnicalTag,
                                        color = TaskoraTheme.colors.inkSecondary
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Slider(
                                        value = dailyGoal,
                                        onValueChange = { dailyGoal = it },
                                        valueRange = 1f..15f,
                                        steps = 13,
                                        colors = SliderDefaults.colors(
                                            thumbColor = TaskoraTheme.colors.accentBlue,
                                            activeTrackColor = TaskoraTheme.colors.accentBlue
                                        )
                                    )
                                }
                            }
                            AnnotationNote(
                                text = "small consistent sheets beat giant backlogs",
                                color = TaskoraTheme.colors.accentOrange
                            )
                        }

                        else -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "Starter blueprint pages",
                                style = MaterialTheme.typography.headlineLarge,
                                color = TaskoraTheme.colors.inkPrimary
                            )
                            Text(
                                text = "Optionally pre-populate your workspace with sample projects, tasks, habits, and time blocks you can edit or delete anytime.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TaskoraTheme.colors.inkSecondary
                            )
                            PaperPanel(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Load starter templates",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TaskoraTheme.colors.inkPrimary
                                        )
                                        Text(
                                            text = "2 projects · 5 tasks · 2 habits · 1 goal",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TaskoraTheme.colors.inkSecondary
                                        )
                                    }
                                    Switch(
                                        checked = includeTemplates,
                                        onCheckedChange = { includeTemplates = it }
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (step > 1) {
                        SketchOutlinedButton(
                            text = "Back",
                            onClick = { step-- },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    SketchButton(
                        text = if (step < 3) "Continue" else "Open CheckMate",
                        onClick = {
                            if (step < 3) {
                                step++
                            } else {
                                onComplete(
                                    name.ifBlank { "Creator" },
                                    role,
                                    dailyGoal.roundToInt().toLong(),
                                    includeTemplates
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("onboarding_continue_button")
                    )
                }
            }
        }
    }
}
