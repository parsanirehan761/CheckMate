package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FocusSession
import com.example.data.model.HabitItem
import com.example.data.model.ProjectItem
import com.example.data.model.TaskItem
import com.example.data.model.TaskStatus
import com.example.data.model.TimeBlock
import com.example.data.model.UserProfile
import com.example.ui.components.AnnotationNote
import com.example.ui.components.PaperPanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.SketchButton
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchOutlinedButton
import com.example.ui.components.TaskCard
import com.example.ui.components.parseHexColor
import com.example.ui.theme.TaskoraTextStyles
import com.example.ui.theme.TaskoraTheme
import com.example.util.DateUtils
import com.example.viewmodel.TaskoraViewModel

@Composable
fun DashboardScreen(
    profile: UserProfile?,
    tasks: List<TaskItem>,
    projects: List<ProjectItem>,
    habits: List<HabitItem>,
    focusSessions: List<FocusSession>,
    timeBlocks: List<TimeBlock>,
    onNewTask: () -> Unit,
    onOpenTask: (TaskItem) -> Unit,
    onToggleTask: (TaskItem) -> Unit,
    onNavigate: (String) -> Unit
) {
    val stats = TaskoraViewModel.computeStats(tasks, projects, habits, focusSessions)
    val animatedRate by animateFloatAsState(
        targetValue = stats.completionRate,
        animationSpec = tween(durationMillis = 600),
        label = "rate"
    )
    val projectMap = projects.associateBy { it.id }
    val todayBlocks = timeBlocks.filter { it.dateIso == DateUtils.todayIso() }
    val recentTasks = tasks.filter { !it.archived }.take(4)
    val upcomingDeadlines = tasks.filter {
        !it.archived && it.taskStatus != TaskStatus.COMPLETED && it.dueDateEpoch > 0L
    }.sortedBy { it.dueDateEpoch }.take(3)

    val greeting = "Welcome to CheckMate"
    val firstName = profile?.displayName?.substringBefore(" ")?.ifBlank { "Creator" } ?: "Creator"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Welcome Sheet
        item {
            SketchCard(
                modifier = Modifier.fillMaxWidth(),
                showCornerTicks = true,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$greeting · ${DateUtils.formatFullToday()}".uppercase(),
                                style = TaskoraTextStyles.TechnicalTag,
                                color = TaskoraTheme.colors.accentBlue
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Your Productivity Workspace",
                                style = MaterialTheme.typography.headlineLarge,
                                color = TaskoraTheme.colors.inkPrimary
                            )
                            Text(
                                text = "Hi $firstName · ${stats.pendingTasks} pending · ${stats.completedTasks} done · ${stats.activeProjects} active projects",
                                style = MaterialTheme.typography.bodySmall,
                                color = TaskoraTheme.colors.inkSecondary
                            )
                        }
                        Surface(
                            color = TaskoraTheme.colors.accentOrangeSoft,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, TaskoraTheme.colors.accentOrange.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Outlined.LocalFireDepartment, null, Modifier.size(16.dp), TaskoraTheme.colors.accentOrange)
                                Text(
                                    text = "${profile?.streakCount ?: 1}d",
                                    style = TaskoraTextStyles.TechnicalTag,
                                    color = TaskoraTheme.colors.accentOrange
                                )
                            }
                        }
                    }

                    AnnotationNote(
                        text = if (stats.overdueTasks > 0) "${stats.overdueTasks} overdue — clear one first!" else "steady momentum beats rushing",
                        color = if (stats.overdueTasks > 0) TaskoraTheme.colors.accentRed else TaskoraTheme.colors.accentGreen
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SketchButton(
                            text = "Quick Task",
                            onClick = onNewTask,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_quick_task_btn"),
                            leadingIcon = { Icon(Icons.Outlined.Add, null, Modifier.size(18.dp)) }
                        )
                        SketchOutlinedButton(
                            text = "Focus Mode",
                            onClick = { onNavigate("focus") },
                            modifier = Modifier.weight(1f),
                            leadingIcon = { Icon(Icons.Outlined.Timer, null, Modifier.size(18.dp)) }
                        )
                    }
                }
            }
        }

        // Core KPI Grid (2 x 3)
        item {
            SectionHeader(indexLabel = "01 / METRICS", title = "Snapshot")
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("TOTAL", "${stats.totalTasks}", TaskoraTheme.colors.accentBlue, Icons.Outlined.Schedule, Modifier.weight(1f))
                StatCard("DONE", "${stats.completedTasks}", TaskoraTheme.colors.accentGreen, Icons.Outlined.CheckCircle, Modifier.weight(1f))
                StatCard("OVERDUE", "${stats.overdueTasks}", TaskoraTheme.colors.accentRed, Icons.Outlined.WarningAmber, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("PROJECTS", "${stats.activeProjects}", TaskoraTheme.colors.accentBlue, Icons.Outlined.Folder, Modifier.weight(1f))
                StatCard("FOCUS TODAY", "${stats.focusMinutesToday}m", TaskoraTheme.colors.accentOrange, Icons.Outlined.Timer, Modifier.weight(1f))
                StatCard("HABITS", "${stats.habitsDoneToday}/${stats.totalHabits}", TaskoraTheme.colors.accentGreen, Icons.Outlined.LocalFireDepartment, Modifier.weight(1f))
            }
        }

        // Completion Ring + Priority Distribution Blueprint Widget
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SketchCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("COMPLETION RATE", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
                        Spacer(Modifier.height(10.dp))
                        val trackColor = TaskoraTheme.colors.gridLine
                        val arcColor = TaskoraTheme.colors.accentGreen
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(92.dp)) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 10.dp.toPx()
                                drawArc(
                                    color = trackColor,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(stroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = arcColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedRate,
                                    useCenter = false,
                                    style = Stroke(stroke, cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "${(animatedRate * 100).toInt()}%",
                                style = MaterialTheme.typography.titleLarge,
                                color = TaskoraTheme.colors.inkPrimary
                            )
                        }
                    }
                }

                SketchCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("PRIORITY SPLIT", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
                        val total = stats.totalTasks.coerceAtLeast(1)
                        PriorityBarRow("Urgent", stats.urgentCount, total, TaskoraTheme.colors.accentRed)
                        PriorityBarRow("High", stats.highPriorityCount, total, TaskoraTheme.colors.accentOrange)
                        PriorityBarRow("Medium", stats.mediumCount, total, TaskoraTheme.colors.accentBlue)
                        PriorityBarRow("Low", stats.lowCount, total, TaskoraTheme.colors.inkSecondary)
                    }
                }
            }
        }

        // Weekly Activity Blueprint Bar Chart
        item {
            SketchCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("WEEKLY ACTIVITY", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentBlue)
                        Text(
                            text = "live task logs",
                            style = TaskoraTextStyles.HandwrittenNote.copy(fontSize = androidx.compose.ui.unit.TextUnit(16f, androidx.compose.ui.unit.TextUnitType.Sp)),
                            color = TaskoraTheme.colors.inkSecondary
                        )
                    }
                    val last7 = DateUtils.recentDaysIso(7)
                    val counts = last7.map { iso ->
                        tasks.count { t ->
                            t.taskStatus == TaskStatus.COMPLETED &&
                                (t.updatedAt?.toDate()?.time?.let { DateUtils.isoFromEpoch(it) == iso } ?: false)
                        }.coerceAtLeast(0)
                    }
                    val maxVal = (counts.maxOrNull() ?: 1).coerceAtLeast(1)
                    val barColor = TaskoraTheme.colors.accentBlue
                    val gridC = TaskoraTheme.colors.gridLine

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                    ) {
                        drawLine(gridC, Offset(0f, size.height - 2f), Offset(size.width, size.height - 2f), 1.5f)
                        val slot = size.width / last7.size
                        val barW = slot * 0.48f
                        counts.forEachIndexed { idx, value ->
                            val frac = if (value == 0) 0.08f else value.toFloat() / maxVal.toFloat()
                            val h = (size.height - 10f) * frac
                            val x = idx * slot + (slot - barW) / 2f
                            drawRect(
                                color = if (value == 0) gridC.copy(alpha = 0.7f) else barColor,
                                topLeft = Offset(x, size.height - h - 2f),
                                size = Size(barW, h)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        last7.forEach { iso ->
                            Text(iso.takeLast(2), style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
                        }
                    }
                }
            }
        }

        // Today's Schedule (Time Blocks)
        item {
            SectionHeader(
                indexLabel = "02 / SCHEDULE",
                title = "Today's time blocks",
                trailing = {
                    Text(
                        text = "PLANNER →",
                        style = TaskoraTextStyles.TechnicalTag,
                        color = TaskoraTheme.colors.accentBlue,
                        modifier = Modifier
                            .clickable { onNavigate("planner") }
                            .padding(8.dp)
                    )
                }
            )
            Spacer(Modifier.height(8.dp))
            if (todayBlocks.isEmpty()) {
                PaperPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate("planner") },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("No time blocks scheduled today.", style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                        Text("+ Add", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentBlue)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    todayBlocks.take(3).forEach { block ->
                        val c = parseHexColor(block.colorHex)
                        Surface(
                            color = TaskoraTheme.colors.paperSurface,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, TaskoraTheme.colors.sketchBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(32.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(c)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(block.title, style = MaterialTheme.typography.titleSmall, color = TaskoraTheme.colors.inkPrimary)
                                    Text(
                                        String.format("%02d:%02d · %dm", block.startHour, block.startMinute, block.durationMinutes),
                                        style = TaskoraTextStyles.TechnicalTag,
                                        color = TaskoraTheme.colors.inkSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Projects Progress
        if (projects.isNotEmpty()) {
            item {
                SectionHeader(
                    indexLabel = "03 / PROJECTS",
                    title = "Make Every Move Count",
                    trailing = {
                        Text(
                            text = "VIEW ALL →",
                            style = TaskoraTextStyles.TechnicalTag,
                            color = TaskoraTheme.colors.accentBlue,
                            modifier = Modifier
                                .clickable { onNavigate("projects") }
                                .padding(8.dp)
                        )
                    }
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    projects.take(3).forEach { project ->
                        val pTasks = tasks.filter { it.projectId == project.id && !it.archived }
                        val done = pTasks.count { it.taskStatus == TaskStatus.COMPLETED }
                        val progress = if (pTasks.isEmpty()) 0f else done.toFloat() / pTasks.size
                        val pColor = parseHexColor(project.colorHex)
                        SketchCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onNavigate("projects") },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(Modifier.size(10.dp).clip(CircleShape).background(pColor))
                                        Text(project.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text("$done/${pTasks.size}", style = TaskoraTextStyles.TechnicalTag, color = pColor)
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = pColor,
                                    trackColor = TaskoraTheme.colors.gridLine
                                )
                            }
                        }
                    }
                }
            }
        }

        // Upcoming Deadlines
        if (upcomingDeadlines.isNotEmpty()) {
            item {
                SectionHeader(indexLabel = "04 / DEADLINES", title = "Up next")
                Spacer(Modifier.height(8.dp))
            }
            items(upcomingDeadlines, key = { "due_${it.id}" }) { task ->
                val p = projectMap[task.projectId]
                TaskCard(
                    task = task,
                    projectName = p?.name,
                    projectColorHex = p?.colorHex,
                    onToggleComplete = { onToggleTask(task) },
                    onClick = { onOpenTask(task) }
                )
            }
        }

        // Recent Tasks or Empty State
        item {
            SectionHeader(
                indexLabel = "05 / TASKS",
                title = "Stay on Track",
                trailing = {
                    Text(
                        text = "ALL TASKS →",
                        style = TaskoraTextStyles.TechnicalTag,
                        color = TaskoraTheme.colors.accentBlue,
                        modifier = Modifier
                            .clickable { onNavigate("tasks") }
                            .padding(8.dp)
                    )
                }
            )
            Spacer(Modifier.height(8.dp))
        }

        if (recentTasks.isEmpty()) {
            item {
                SketchCard(modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_tasks),
                            contentDescription = "Blank sketchbook illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("Every great achievement starts with a plan.", style = MaterialTheme.typography.titleMedium)
                        Text("Tap Quick Task to sketch your first move.", style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                    }
                }
            }
        } else {
            items(recentTasks, key = { "recent_${it.id}" }) { task ->
                val p = projectMap[task.projectId]
                TaskCard(
                    task = task,
                    projectName = p?.name,
                    projectColorHex = p?.colorHex,
                    onToggleComplete = { onToggleTask(task) },
                    onClick = { onOpenTask(task) }
                )
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    SketchCard(
        modifier = modifier,
        shadowOffset = 2.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Text(value, style = TaskoraTextStyles.StatNumber.copy(fontSize = androidx.compose.ui.unit.TextUnit(22f, androidx.compose.ui.unit.TextUnitType.Sp)), color = TaskoraTheme.colors.inkPrimary, maxLines = 1)
            Text(label, style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun PriorityBarRow(label: String, count: Int, total: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkPrimary)
            Text("$count", style = TaskoraTextStyles.TechnicalTag, color = color)
        }
        LinearProgressIndicator(
            progress = { (count.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = TaskoraTheme.colors.gridLine
        )
    }
}
