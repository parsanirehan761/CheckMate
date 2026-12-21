package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.model.GoalItem
import com.example.data.model.GoalStatus
import com.example.data.model.HabitFrequency
import com.example.data.model.HabitItem
import com.example.ui.components.PaperPanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.SketchButton
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchCheckbox
import com.example.ui.components.WireframeInput
import com.example.ui.components.parseHexColor
import com.example.ui.theme.TaskoraTextStyles
import com.example.ui.theme.TaskoraTheme
import com.example.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    habits: List<HabitItem>,
    onCreateHabit: (HabitItem) -> Unit,
    onToggleToday: (HabitItem) -> Unit,
    onDeleteHabit: (String) -> Unit
) {
    var showSheet by remember { mutableStateOf(false) }
    val today = DateUtils.todayIso()
    val recent7 = DateUtils.recentDaysIso(7)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                indexLabel = "ROUTINES",
                title = "Habit Tracker",
                annotation = "consistency > intensity",
                trailing = {
                    SketchButton(
                        text = "New",
                        onClick = { showSheet = true },
                        leadingIcon = { Icon(Icons.Outlined.Add, null, Modifier.size(16.dp)) }
                    )
                }
            )
        }
        if (habits.isEmpty()) {
            item {
                PaperPanel(modifier = Modifier.fillMaxWidth()) {
                    Text("No habits tracked yet. Tap New to start a daily ritual.", style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                }
            }
        } else {
            items(habits, key = { it.id }) { habit ->
                val doneToday = today in habit.completedDates
                val accent = parseHexColor(habit.colorHex)
                SketchCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SketchCheckbox(
                                checked = doneToday,
                                onCheckedChange = { onToggleToday(habit) },
                                accentColor = accent
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(habit.title, style = MaterialTheme.typography.titleMedium)
                                if (habit.description.isNotBlank()) {
                                    Text(habit.description, style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                                }
                            }
                            Surface(
                                color = TaskoraTheme.colors.accentOrangeSoft,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Row(Modifier.padding(horizontal = 7.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Icon(Icons.Outlined.LocalFireDepartment, null, Modifier.size(14.dp), TaskoraTheme.colors.accentOrange)
                                    Text("${habit.streakCount}d", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentOrange)
                                }
                            }
                            IconButton(onClick = { onDeleteHabit(habit.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, "Delete habit", tint = TaskoraTheme.colors.inkSecondary, modifier = Modifier.size(18.dp))
                            }
                        }

                        // 7-day blueprint dot strip
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            recent7.forEach { iso ->
                                val filled = iso in habit.completedDates
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (filled) accent else TaskoraTheme.colors.gridLine.copy(alpha = 0.7f))
                                    )
                                    Text(iso.takeLast(2), style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var colorHex by remember { mutableStateOf("#78977C") }
        ModalBottomSheet(onDismissRequest = { showSheet = false }, sheetState = sheetState, containerColor = TaskoraTheme.colors.paperSurface) {
            Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("NEW HABIT", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentBlue)
                WireframeInput(title, { title = it }, "Habit Title *", placeholder = "e.g. Sketch 10 minutes")
                WireframeInput(desc, { desc = it }, "Short cue or note")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("#78977C", "#486B94", "#D58A4B", "#C56D65").forEach { hex ->
                        Surface(
                            modifier = Modifier.size(40.dp).clickable { colorHex = hex },
                            shape = CircleShape,
                            color = parseHexColor(hex),
                            border = BorderStroke(if (colorHex == hex) 3.dp else 1.dp, TaskoraTheme.colors.inkPrimary)
                        ) {}
                    }
                }
                SketchButton(
                    text = "Add Habit",
                    onClick = {
                        if (title.isNotBlank()) {
                            onCreateHabit(HabitItem(title = title.trim(), description = desc.trim(), frequency = HabitFrequency.DAILY.name, colorHex = colorHex))
                            showSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(
    goals: List<GoalItem>,
    onCreateGoal: (GoalItem) -> Unit,
    onStepGoal: (GoalItem, Long) -> Unit,
    onDeleteGoal: (String) -> Unit
) {
    var showSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                indexLabel = "OBJECTIVES",
                title = "Goals & Milestones",
                annotation = "measure what matters",
                trailing = {
                    SketchButton(
                        text = "New",
                        onClick = { showSheet = true },
                        leadingIcon = { Icon(Icons.Outlined.Add, null, Modifier.size(16.dp)) }
                    )
                }
            )
        }
        if (goals.isEmpty()) {
            item {
                PaperPanel(modifier = Modifier.fillMaxWidth()) {
                    Text("No goals defined yet. Add a measurable target to track progress.", style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                }
            }
        } else {
            items(goals, key = { it.id }) { goal ->
                val accent = parseHexColor(goal.colorHex)
                val achieved = goal.goalStatus == GoalStatus.ACHIEVED
                SketchCard(modifier = Modifier.fillMaxWidth(), borderColor = if (achieved) TaskoraTheme.colors.accentGreen else accent, showCornerTicks = true) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(goal.title, style = MaterialTheme.typography.titleMedium)
                                if (goal.description.isNotBlank()) {
                                    Text(goal.description, style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                                }
                            }
                            IconButton(onClick = { onDeleteGoal(goal.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, "Delete goal", tint = TaskoraTheme.colors.inkSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                        LinearProgressIndicator(
                            progress = { goal.progressFraction },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = if (achieved) TaskoraTheme.colors.accentGreen else accent,
                            trackColor = TaskoraTheme.colors.gridLine
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${goal.currentValue} / ${goal.targetValue} ${goal.unit.uppercase()} (${(goal.progressFraction * 100).toInt()}%)",
                                style = TaskoraTextStyles.TechnicalTag,
                                color = if (achieved) TaskoraTheme.colors.accentGreen else accent
                            )
                            Row {
                                IconButton(onClick = { onStepGoal(goal, -1) }) {
                                    Icon(Icons.Outlined.Remove, "Decrease goal progress")
                                }
                                IconButton(onClick = { onStepGoal(goal, 1) }) {
                                    Icon(Icons.Outlined.Add, "Increase goal progress")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var title by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("10") }
        var unit by remember { mutableStateOf("tasks") }
        ModalBottomSheet(onDismissRequest = { showSheet = false }, sheetState = sheetState, containerColor = TaskoraTheme.colors.paperSurface) {
            Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("NEW MEASURABLE GOAL", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentBlue)
                WireframeInput(title, { title = it }, "Goal Title *", placeholder = "e.g. Ship v2.0 release")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    WireframeInput(target, { target = it.filter(Char::isDigit).take(6) }, "Target", modifier = Modifier.weight(1f))
                    WireframeInput(unit, { unit = it }, "Unit", placeholder = "tasks", modifier = Modifier.weight(1f))
                }
                SketchButton(
                    text = "Save Goal",
                    onClick = {
                        val tv = target.toLongOrNull()?.coerceAtLeast(1L) ?: 10L
                        if (title.isNotBlank()) {
                            onCreateGoal(GoalItem(title = title.trim(), targetValue = tv, currentValue = 0L, unit = unit.ifBlank { "units" }))
                            showSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
