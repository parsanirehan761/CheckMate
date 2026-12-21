package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.ViewKanban
import androidx.compose.material.icons.outlined.ViewTimeline
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ProjectItem
import com.example.data.model.TaskItem
import com.example.data.model.TaskStatus
import com.example.ui.components.PaperPanel
import com.example.ui.components.PriorityBadge
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchCheckbox
import com.example.ui.components.StatusIndicator
import com.example.ui.components.TaskCard
import com.example.ui.components.WireframeInput
import com.example.ui.components.parseHexColor
import com.example.ui.theme.TaskoraTextStyles
import com.example.ui.theme.TaskoraTheme
import com.example.util.DateUtils
import java.util.Calendar

enum class TaskViewMode(val label: String) {
    LIST("List"),
    KANBAN("Board"),
    CALENDAR("Calendar"),
    TIMELINE("Timeline"),
    TABLE("Table")
}

enum class TaskFilterBucket(val label: String) {
    ALL("All"),
    INBOX("Inbox"),
    TODAY("Today"),
    UPCOMING("Upcoming"),
    COMPLETED("Done"),
    ARCHIVED("Archived")
}

@Composable
fun TasksWorkspaceScreen(
    tasks: List<TaskItem>,
    projects: List<ProjectItem>,
    searchQuery: String,
    initialViewMode: TaskViewMode = TaskViewMode.LIST,
    onSearchChange: (String) -> Unit,
    onToggleTask: (TaskItem) -> Unit,
    onMoveStatus: (String, TaskStatus) -> Unit,
    onOpenTask: (TaskItem) -> Unit
) {
    var viewMode by remember(initialViewMode) { mutableStateOf(initialViewMode) }
    var filterBucket by remember { mutableStateOf(TaskFilterBucket.ALL) }
    var sortByPriority by remember { mutableStateOf(false) }

    val projectMap = remember(projects) { projects.associateBy { it.id } }

    val filteredTasks = remember(tasks, filterBucket, searchQuery, sortByPriority) {
        tasks
            .filter { t ->
                val matchesBucket = when (filterBucket) {
                    TaskFilterBucket.ALL -> !t.archived
                    TaskFilterBucket.INBOX -> !t.archived && t.dueDateEpoch == 0L && t.projectId.isBlank()
                    TaskFilterBucket.TODAY -> !t.archived && DateUtils.isToday(t.dueDateEpoch)
                    TaskFilterBucket.UPCOMING -> !t.archived && DateUtils.isUpcoming(t.dueDateEpoch)
                    TaskFilterBucket.COMPLETED -> !t.archived && t.taskStatus == TaskStatus.COMPLETED
                    TaskFilterBucket.ARCHIVED -> t.archived
                }
                val matchesQuery = searchQuery.isBlank() ||
                    t.title.contains(searchQuery, ignoreCase = true) ||
                    t.description.contains(searchQuery, ignoreCase = true) ||
                    t.category.contains(searchQuery, ignoreCase = true)
                matchesBucket && matchesQuery
            }
            .let { list ->
                if (sortByPriority) list.sortedByDescending { it.taskPriority.weight }
                else list.sortedBy { if (it.dueDateEpoch <= 0L) Long.MAX_VALUE else it.dueDateEpoch }
            }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search + Sort Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WireframeInput(
                value = searchQuery,
                onValueChange = onSearchChange,
                label = "Search tasks...",
                modifier = Modifier.weight(1f)
            )
            Surface(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable { sortByPriority = !sortByPriority },
                shape = RoundedCornerShape(6.dp),
                color = if (sortByPriority) TaskoraTheme.colors.accentOrangeSoft else TaskoraTheme.colors.paperSurface,
                border = BorderStroke(1.2.dp, if (sortByPriority) TaskoraTheme.colors.accentOrange else TaskoraTheme.colors.sketchBorder)
            ) {
                Box(Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (sortByPriority) "PRIO" else "DATE",
                        style = TaskoraTextStyles.TechnicalTag,
                        color = if (sortByPriority) TaskoraTheme.colors.accentOrange else TaskoraTheme.colors.inkPrimary
                    )
                }
            }
        }

        // View Mode Switcher (List / Kanban / Calendar / Timeline / Table)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TaskViewMode.entries.forEach { mode ->
                val selected = viewMode == mode
                val icon = when (mode) {
                    TaskViewMode.LIST -> Icons.Outlined.FormatListBulleted
                    TaskViewMode.KANBAN -> Icons.Outlined.ViewKanban
                    TaskViewMode.CALENDAR -> Icons.Outlined.CalendarMonth
                    TaskViewMode.TIMELINE -> Icons.Outlined.ViewTimeline
                    TaskViewMode.TABLE -> Icons.Outlined.TableChart
                }
                Surface(
                    modifier = Modifier
                        .heightIn(min = 42.dp)
                        .clickable { viewMode = mode }
                        .testTag("task_view_${mode.name.lowercase()}"),
                    shape = RoundedCornerShape(6.dp),
                    color = if (selected) TaskoraTheme.colors.accentBlue else TaskoraTheme.colors.paperSurface,
                    border = BorderStroke(1.2.dp, if (selected) TaskoraTheme.colors.inkPrimary else TaskoraTheme.colors.sketchBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (selected) MaterialTheme.colorScheme.onPrimary else TaskoraTheme.colors.inkPrimary
                        )
                        Text(
                            mode.label,
                            style = TaskoraTextStyles.TechnicalTag,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else TaskoraTheme.colors.inkPrimary
                        )
                    }
                }
            }
        }

        // Filter Buckets (All, Inbox, Today, Upcoming, Done, Archived)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TaskFilterBucket.entries.forEach { bucket ->
                val sel = filterBucket == bucket
                Surface(
                    modifier = Modifier.clickable { filterBucket = bucket },
                    shape = RoundedCornerShape(20.dp),
                    color = if (sel) TaskoraTheme.colors.accentOrangeSoft else TaskoraTheme.colors.secondarySurface.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, if (sel) TaskoraTheme.colors.accentOrange else TaskoraTheme.colors.gridLine)
                ) {
                    Text(
                        bucket.label.uppercase(),
                        style = TaskoraTextStyles.TechnicalTag,
                        color = if (sel) TaskoraTheme.colors.accentOrange else TaskoraTheme.colors.inkSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        when (viewMode) {
            TaskViewMode.LIST -> TaskListView(filteredTasks, projectMap, onToggleTask, onOpenTask)
            TaskViewMode.KANBAN -> KanbanBoardView(filteredTasks, projectMap, onMoveStatus, onOpenTask)
            TaskViewMode.CALENDAR -> CalendarMonthView(tasks.filter { !it.archived }, projectMap, onToggleTask, onOpenTask)
            TaskViewMode.TIMELINE -> TimelineView(filteredTasks, projectMap, onOpenTask)
            TaskViewMode.TABLE -> TableGridView(filteredTasks, projectMap, onToggleTask, onOpenTask)
        }
    }
}

@Composable
private fun TaskListView(
    tasks: List<TaskItem>,
    projectMap: Map<String, ProjectItem>,
    onToggleTask: (TaskItem) -> Unit,
    onOpenTask: (TaskItem) -> Unit
) {
    if (tasks.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            PaperPanel(modifier = Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("Every great achievement starts with a plan.", style = MaterialTheme.typography.titleMedium)
                    Text("Try another filter or tap + to add your next move.", style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(tasks, key = { it.id }) { task ->
                val proj = projectMap[task.projectId]
                TaskCard(
                    task = task,
                    projectName = proj?.name,
                    projectColorHex = proj?.colorHex,
                    onToggleComplete = { onToggleTask(task) },
                    onClick = { onOpenTask(task) }
                )
            }
        }
    }
}

@Composable
private fun KanbanBoardView(
    tasks: List<TaskItem>,
    projectMap: Map<String, ProjectItem>,
    onMoveStatus: (String, TaskStatus) -> Unit,
    onOpenTask: (TaskItem) -> Unit
) {
    val stages = TaskStatus.entries
    Row(
        modifier = Modifier
            .fillMaxSize()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        stages.forEachIndexed { stageIdx, stage ->
            val colTasks = tasks.filter { it.taskStatus == stage }
            PaperPanel(
                modifier = Modifier
                    .width(268.dp)
                    .padding(bottom = 84.dp),
                contentPadding = PaddingValues(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stage.label.uppercase(),
                            style = TaskoraTextStyles.TechnicalTag,
                            color = TaskoraTheme.colors.inkPrimary
                        )
                        Surface(
                            color = TaskoraTheme.colors.paperSurface,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, TaskoraTheme.colors.sketchBorder)
                        ) {
                            Text(
                                "${colTasks.size}",
                                style = TaskoraTextStyles.TechnicalTag,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (colTasks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Drop tasks here", style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(colTasks, key = { it.id }) { task ->
                                val p = projectMap[task.projectId]
                                SketchCard(
                                    onClick = { onOpenTask(task) },
                                    shadowOffset = 2.dp,
                                    contentPadding = PaddingValues(10.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Text(
                                                task.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            PriorityBadge(task.taskPriority)
                                        }
                                        if (p != null) {
                                            Text(
                                                p.name,
                                                style = TaskoraTextStyles.TechnicalTag,
                                                color = parseHexColor(p.colorHex)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                DateUtils.relativeDueLabel(task.dueDateEpoch),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TaskoraTheme.colors.inkSecondary
                                            )
                                            Row {
                                                if (stageIdx > 0) {
                                                    IconButton(onClick = { onMoveStatus(task.id, stages[stageIdx - 1]) }) {
                                                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Move left", modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                                if (stageIdx < stages.lastIndex) {
                                                    IconButton(onClick = { onMoveStatus(task.id, stages[stageIdx + 1]) }) {
                                                        Icon(Icons.Outlined.ArrowForward, contentDescription = "Move right", modifier = Modifier.size(16.dp))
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
            }
        }
    }
}

@Composable
private fun CalendarMonthView(
    tasks: List<TaskItem>,
    projectMap: Map<String, ProjectItem>,
    onToggleTask: (TaskItem) -> Unit,
    onOpenTask: (TaskItem) -> Unit
) {
    val now = remember { Calendar.getInstance() }
    var year by remember { mutableIntStateOf(now.get(Calendar.YEAR)) }
    var month by remember { mutableIntStateOf(now.get(Calendar.MONTH)) }
    var selectedIso by remember { mutableStateOf(DateUtils.todayIso()) }

    val tasksByIso = remember(tasks) {
        tasks.filter { it.dueDateEpoch > 0L }.groupBy { DateUtils.isoFromEpoch(it.dueDateEpoch) }
    }

    val cal = remember(year, month) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
    }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val startOffset = cal.get(Calendar.DAY_OF_WEEK) - 1
    val dayTasks = tasksByIso[selectedIso].orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SketchCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            if (month == 0) { month = 11; year-- } else month--
                        }) { Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous month") }
                        Text(
                            DateUtils.formatMonthYear(year, month).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = TaskoraTheme.colors.inkPrimary
                        )
                        IconButton(onClick = {
                            if (month == 11) { month = 0; year++ } else month++
                        }) { Icon(Icons.Rounded.ChevronRight, contentDescription = "Next month") }
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                Text(d, style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
                            }
                        }
                    }

                    val cells = List(startOffset) { 0 } + (1..daysInMonth).toList()
                    cells.chunked(7).forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (i in 0..6) {
                                val day = week.getOrNull(i) ?: 0
                                if (day == 0) {
                                    Spacer(Modifier.weight(1f).height(44.dp))
                                } else {
                                    val iso = DateUtils.isoFromEpoch(DateUtils.epochForDay(year, month, day))
                                    val isSel = iso == selectedIso
                                    val isToday = iso == DateUtils.todayIso()
                                    val count = tasksByIso[iso]?.size ?: 0
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .padding(2.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when {
                                                    isSel -> TaskoraTheme.colors.accentBlue
                                                    isToday -> TaskoraTheme.colors.accentOrangeSoft
                                                    else -> TaskoraTheme.colors.paperSurface
                                                }
                                            )
                                            .clickable { selectedIso = iso },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                "$day",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontWeight = if (isSel || isToday) FontWeight.Bold else FontWeight.Normal
                                                ),
                                                color = if (isSel) MaterialTheme.colorScheme.onPrimary else TaskoraTheme.colors.inkPrimary
                                            )
                                            if (count > 0) {
                                                Box(
                                                    Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isSel) MaterialTheme.colorScheme.onPrimary else TaskoraTheme.colors.accentOrange)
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

        item {
            Text(
                "TASKS ON $selectedIso (${dayTasks.size})",
                style = TaskoraTextStyles.TechnicalTag,
                color = TaskoraTheme.colors.accentBlue
            )
        }

        if (dayTasks.isEmpty()) {
            item {
                PaperPanel(modifier = Modifier.fillMaxWidth()) {
                    Text("No tasks scheduled on this date.", style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                }
            }
        } else {
            items(dayTasks, key = { it.id }) { task ->
                val proj = projectMap[task.projectId]
                TaskCard(
                    task = task,
                    projectName = proj?.name,
                    projectColorHex = proj?.colorHex,
                    onToggleComplete = { onToggleTask(task) },
                    onClick = { onOpenTask(task) }
                )
            }
        }
    }
}

@Composable
private fun TimelineView(
    tasks: List<TaskItem>,
    projectMap: Map<String, ProjectItem>,
    onOpenTask: (TaskItem) -> Unit
) {
    val scheduled = tasks.sortedBy { if (it.dueDateEpoch <= 0L) Long.MAX_VALUE else it.dueDateEpoch }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "BLUEPRINT TIMELINE · HORIZONTAL SCHEDULE",
                style = TaskoraTextStyles.TechnicalTag,
                color = TaskoraTheme.colors.inkSecondary
            )
        }
        items(scheduled, key = { it.id }) { task ->
            val p = projectMap[task.projectId]
            val barColor = parseHexColor(p?.colorHex ?: when (task.taskStatus) {
                TaskStatus.COMPLETED -> "#78977C"
                TaskStatus.IN_PROGRESS -> "#D58A4B"
                else -> "#486B94"
            })
            val spanFraction = ((task.estimatedMinutes.coerceIn(15L, 240L)) / 240f).coerceIn(0.2f, 1f)
            SketchCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onOpenTask(task) },
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(task.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Text(DateUtils.relativeDueLabel(task.dueDateEpoch), style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(TaskoraTheme.colors.gridLine.copy(alpha = 0.55f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(spanFraction)
                                .height(22.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(barColor.copy(alpha = if (task.taskStatus == TaskStatus.COMPLETED) 0.55f else 0.9f)),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                "${task.taskStatus.label} · ${DateUtils.formatDurationMinutes(task.estimatedMinutes)}",
                                style = TaskoraTextStyles.TechnicalTag,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TableGridView(
    tasks: List<TaskItem>,
    projectMap: Map<String, ProjectItem>,
    onToggleTask: (TaskItem) -> Unit,
    onOpenTask: (TaskItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp)
    ) {
        item {
            Surface(
                color = TaskoraTheme.colors.secondarySurface,
                shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp),
                border = BorderStroke(1.dp, TaskoraTheme.colors.inkPrimary.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TASK", style = TaskoraTextStyles.TechnicalTag, modifier = Modifier.weight(2f))
                    Text("STATUS", style = TaskoraTextStyles.TechnicalTag, modifier = Modifier.weight(1f))
                    Text("DUE", style = TaskoraTextStyles.TechnicalTag, modifier = Modifier.weight(0.9f))
                }
            }
        }
        items(tasks, key = { it.id }) { task ->
            val done = task.taskStatus == TaskStatus.COMPLETED
            Surface(
                color = TaskoraTheme.colors.paperSurface,
                border = BorderStroke(0.6.dp, TaskoraTheme.colors.gridLine),
                modifier = Modifier.clickable { onOpenTask(task) }
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SketchCheckbox(
                            checked = done,
                            onCheckedChange = { onToggleTask(task) }
                        )
                        Column(modifier = Modifier.weight(1.9f)) {
                            Text(task.title, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(projectMap[task.projectId]?.name ?: task.category, style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary, maxLines = 1)
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            StatusIndicator(task.taskStatus)
                        }
                        Text(
                            DateUtils.formatShortDate(task.dueDateEpoch),
                            style = MaterialTheme.typography.labelSmall,
                            color = TaskoraTheme.colors.inkSecondary,
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                    HorizontalDivider(color = TaskoraTheme.colors.gridLine)
                }
            }
        }
    }
}
