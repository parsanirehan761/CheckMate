package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.ProjectItem
import com.example.data.model.RecurrenceRule
import com.example.data.model.SubtaskEntry
import com.example.data.model.TaskItem
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.ui.theme.TaskoraTextStyles
import com.example.ui.theme.TaskoraTheme
import com.example.util.DateUtils
import java.util.UUID

@Composable
fun TaskCard(
    task: TaskItem,
    projectName: String? = null,
    projectColorHex: String? = null,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val done = task.taskStatus == TaskStatus.COMPLETED
    val overdue = !done && DateUtils.isOverdue(task.dueDateEpoch)
    val accent = when {
        done -> TaskoraTheme.colors.accentGreen
        overdue -> TaskoraTheme.colors.accentRed
        else -> parseHexColor(projectColorHex ?: "#486B94", TaskoraTheme.colors.accentBlue)
    }

    SketchCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("task_card_${task.id}"),
        onClick = onClick,
        shadowOffset = if (done) 1.dp else 2.5.dp,
        borderColor = if (done) TaskoraTheme.colors.sketchBorder.copy(alpha = 0.6f)
        else TaskoraTheme.colors.inkPrimary.copy(alpha = 0.72f),
        contentPadding = PaddingValues(start = 4.dp, top = 8.dp, end = 14.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            SketchCheckbox(
                checked = done,
                onCheckedChange = { onToggleComplete() },
                accentColor = accent,
                description = if (done) "Mark ${task.title} incomplete" else "Complete ${task.title}"
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (done) TaskoraTheme.colors.inkSecondary else TaskoraTheme.colors.inkPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    PriorityBadge(priority = task.taskPriority)
                }

                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TaskoraTheme.colors.inkSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusIndicator(status = task.taskStatus)
                    if (!projectName.isNullOrBlank()) {
                        Surface(
                            color = parseHexColor(projectColorHex ?: "#486B94").copy(alpha = 0.14f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = projectName,
                                style = TaskoraTextStyles.TechnicalTag,
                                color = parseHexColor(projectColorHex ?: "#486B94"),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                maxLines = 1
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(
                            Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = if (overdue) TaskoraTheme.colors.accentRed else TaskoraTheme.colors.inkSecondary
                        )
                        Text(
                            text = DateUtils.relativeDueLabel(task.dueDateEpoch),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (overdue) TaskoraTheme.colors.accentRed else TaskoraTheme.colors.inkSecondary,
                            maxLines = 1
                        )
                    }
                }

                if (task.subtasks.isNotEmpty() || task.comments.isNotEmpty() || task.estimatedMinutes > 0L) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (task.subtasks.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Outlined.Checklist, null, Modifier.size(13.dp), TaskoraTheme.colors.inkSecondary)
                                Text(
                                    "${task.completedSubtasks}/${task.subtasks.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TaskoraTheme.colors.inkSecondary
                                )
                            }
                        }
                        if (task.estimatedMinutes > 0L) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Outlined.AccessTime, null, Modifier.size(13.dp), TaskoraTheme.colors.inkSecondary)
                                Text(
                                    DateUtils.formatDurationMinutes(task.estimatedMinutes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TaskoraTheme.colors.inkSecondary
                                )
                            }
                        }
                        if (task.comments.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Outlined.ChatBubbleOutline, null, Modifier.size(13.dp), TaskoraTheme.colors.inkSecondary)
                                Text(
                                    "${task.comments.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TaskoraTheme.colors.inkSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorSheet(
    existingTask: TaskItem?,
    defaultProjectId: String,
    projects: List<ProjectItem>,
    onDismiss: () -> Unit,
    onSave: (TaskItem) -> Unit,
    onDuplicate: (TaskItem) -> Unit,
    onArchive: (TaskItem) -> Unit,
    onDelete: (TaskItem) -> Unit,
    onAddComment: (TaskItem, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(existingTask) { mutableStateOf(existingTask?.title ?: "") }
    var description by remember(existingTask) { mutableStateOf(existingTask?.description ?: "") }
    var category by remember(existingTask) { mutableStateOf(existingTask?.category ?: "Design") }
    var status by remember(existingTask) { mutableStateOf(existingTask?.taskStatus ?: TaskStatus.TODO) }
    var priority by remember(existingTask) { mutableStateOf(existingTask?.taskPriority ?: TaskPriority.MEDIUM) }
    var recurring by remember(existingTask) { mutableStateOf(existingTask?.recurrence ?: RecurrenceRule.NONE) }
    var projectId by remember(existingTask, defaultProjectId) {
        mutableStateOf(existingTask?.projectId ?: defaultProjectId)
    }
    var dueDateEpoch by remember(existingTask) {
        mutableLongStateOf(existingTask?.dueDateEpoch ?: DateUtils.startOfTodayEpoch() + 12 * 3600_000L)
    }
    var estimatedMinutes by remember(existingTask) {
        mutableStateOf((existingTask?.estimatedMinutes ?: 30L).toString())
    }
    var labelsText by remember(existingTask) {
        mutableStateOf(existingTask?.labels?.joinToString(", ") ?: "")
    }
    val subtasks = remember(existingTask) {
        mutableStateListOf<SubtaskEntry>().apply {
            existingTask?.subtasks?.let { addAll(it) }
        }
    }
    var newSubtask by remember { mutableStateOf("") }
    var newComment by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TaskoraTheme.colors.paperSurface,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (existingTask == null) "NEW BLUEPRINT TASK" else "EDIT TASK SHEET",
                        style = TaskoraTextStyles.TechnicalTag,
                        color = TaskoraTheme.colors.accentBlue
                    )
                    Text(
                        text = if (existingTask == null) "Capture task details" else existingTask.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TaskoraTheme.colors.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close sheet")
                }
            }

            if (existingTask != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = { onDuplicate(existingTask); onDismiss() }) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Duplicate task", tint = TaskoraTheme.colors.inkPrimary)
                    }
                    IconButton(onClick = { onArchive(existingTask); onDismiss() }) {
                        Icon(Icons.Outlined.Archive, contentDescription = "Archive task", tint = TaskoraTheme.colors.inkPrimary)
                    }
                    IconButton(onClick = { onDelete(existingTask); onDismiss() }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete task", tint = TaskoraTheme.colors.accentRed)
                    }
                }
            }

            WireframeInput(
                value = title,
                onValueChange = { title = it; titleError = false },
                label = "Task Title *",
                placeholder = "e.g. Draft dashboard layout grid",
                isError = titleError,
                supportingText = if (titleError) "Title is required" else null,
                modifier = Modifier.testTag("task_title_input")
            )

            WireframeInput(
                value = description,
                onValueChange = { description = it },
                label = "Description / Notes",
                placeholder = "Context, links, or design notes...",
                singleLine = false,
                minLines = 2,
                maxLines = 4
            )

            // Status Selector
            Text("STATUS", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskStatus.entries.forEach { opt ->
                    val selected = status == opt
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clickable { status = opt },
                        shape = RoundedCornerShape(6.dp),
                        color = if (selected) TaskoraTheme.colors.accentBlueSoft else TaskoraTheme.colors.secondarySurface.copy(alpha = 0.6f),
                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) TaskoraTheme.colors.accentBlue else TaskoraTheme.colors.sketchBorder)
                    ) {
                        Box(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(opt.label, style = MaterialTheme.typography.labelSmall, color = if (selected) TaskoraTheme.colors.accentBlue else TaskoraTheme.colors.inkPrimary)
                        }
                    }
                }
            }

            // Priority Selector
            Text("PRIORITY", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskPriority.entries.forEach { opt ->
                    val selected = priority == opt
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 40.dp)
                            .clickable { priority = opt },
                        shape = RoundedCornerShape(6.dp),
                        color = if (selected) TaskoraTheme.colors.accentOrangeSoft else TaskoraTheme.colors.secondarySurface.copy(alpha = 0.6f),
                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) TaskoraTheme.colors.accentOrange else TaskoraTheme.colors.sketchBorder)
                    ) {
                        Box(Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(opt.label, style = MaterialTheme.typography.labelSmall, color = if (selected) TaskoraTheme.colors.accentOrange else TaskoraTheme.colors.inkPrimary)
                        }
                    }
                }
            }

            // Due Date Quick Picks
            Text("SCHEDULE", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
            val todayNoon = DateUtils.startOfTodayEpoch() + 12 * 3600_000L
            val quickDates = listOf(
                "Inbox" to 0L,
                "Today" to todayNoon,
                "Tomorrow" to todayNoon + DateUtils.DAY_MILLIS,
                "+3 Days" to todayNoon + 3 * DateUtils.DAY_MILLIS,
                "+1 Week" to todayNoon + 7 * DateUtils.DAY_MILLIS
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickDates.forEach { (label, epoch) ->
                    val selected = (epoch == 0L && dueDateEpoch == 0L) ||
                        (epoch > 0L && dueDateEpoch > 0L && DateUtils.isoFromEpoch(epoch) == DateUtils.isoFromEpoch(dueDateEpoch))
                    Surface(
                        modifier = Modifier.clickable { dueDateEpoch = epoch },
                        shape = RoundedCornerShape(6.dp),
                        color = if (selected) TaskoraTheme.colors.accentGreenSoft else TaskoraTheme.colors.paperSurface,
                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) TaskoraTheme.colors.accentGreen else TaskoraTheme.colors.sketchBorder)
                    ) {
                        Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) TaskoraTheme.colors.accentGreen else TaskoraTheme.colors.inkPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
                    }
                }
            }

            // Project Picker
            if (projects.isNotEmpty()) {
                Text("PROJECT", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val noneSelected = projectId.isBlank()
                    Surface(
                        modifier = Modifier.clickable { projectId = "" },
                        shape = RoundedCornerShape(6.dp),
                        color = if (noneSelected) TaskoraTheme.colors.accentBlueSoft else TaskoraTheme.colors.paperSurface,
                        border = BorderStroke(1.dp, if (noneSelected) TaskoraTheme.colors.accentBlue else TaskoraTheme.colors.sketchBorder)
                    ) {
                        Text("No project", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
                    }
                    projects.forEach { p ->
                        val sel = projectId == p.id
                        val c = parseHexColor(p.colorHex)
                        Surface(
                            modifier = Modifier.clickable { projectId = p.id },
                            shape = RoundedCornerShape(6.dp),
                            color = if (sel) c.copy(alpha = 0.16f) else TaskoraTheme.colors.paperSurface,
                            border = BorderStroke(if (sel) 1.5.dp else 1.dp, if (sel) c else TaskoraTheme.colors.sketchBorder)
                        ) {
                            Text(p.name, style = MaterialTheme.typography.labelSmall, color = if (sel) c else TaskoraTheme.colors.inkPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), maxLines = 1)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WireframeInput(
                    value = category,
                    onValueChange = { category = it },
                    label = "Category",
                    modifier = Modifier.weight(1f)
                )
                WireframeInput(
                    value = estimatedMinutes,
                    onValueChange = { estimatedMinutes = it.filter(Char::isDigit).take(4) },
                    label = "Est. min",
                    modifier = Modifier.weight(0.7f)
                )
            }

            WireframeInput(
                value = labelsText,
                onValueChange = { labelsText = it },
                label = "Labels (comma separated)",
                placeholder = "ux, sprint, review"
            )

            // Recurrence
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RecurrenceRule.entries.forEach { r ->
                    val sel = recurring == r
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { recurring = r },
                        shape = RoundedCornerShape(6.dp),
                        color = if (sel) TaskoraTheme.colors.accentBlueSoft else TaskoraTheme.colors.paperSurface,
                        border = BorderStroke(1.dp, if (sel) TaskoraTheme.colors.accentBlue else TaskoraTheme.colors.sketchBorder)
                    ) {
                        Box(Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(r.label, style = MaterialTheme.typography.labelSmall, color = if (sel) TaskoraTheme.colors.accentBlue else TaskoraTheme.colors.inkSecondary)
                        }
                    }
                }
            }

            // Subtasks Checklist
            SketchDivider()
            Text("SUBTASKS (${subtasks.count { it.done }}/${subtasks.size})", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
            subtasks.forEachIndexed { idx, sub ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SketchCheckbox(
                        checked = sub.done,
                        onCheckedChange = { checked ->
                            subtasks[idx] = sub.copy(done = checked)
                        }
                    )
                    Text(
                        text = sub.title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            textDecoration = if (sub.done) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { subtasks.removeAt(idx) }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove subtask", modifier = Modifier.size(18.dp))
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WireframeInput(
                    value = newSubtask,
                    onValueChange = { newSubtask = it },
                    label = "Add checklist step",
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        val t = newSubtask.trim()
                        if (t.isNotEmpty() && subtasks.size < 25) {
                            subtasks.add(SubtaskEntry(UUID.randomUUID().toString().take(8), t, false))
                            newSubtask = ""
                        }
                    }
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add subtask")
                }
            }

            // Comments (for existing task)
            if (existingTask != null) {
                SketchDivider()
                Text("NOTES & COMMENTS (${existingTask.comments.size})", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
                existingTask.comments.forEach { c ->
                    PaperPanel(contentPadding = PaddingValues(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Text(c.author, style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentBlue)
                            Text(c.text, style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkPrimary)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WireframeInput(
                        value = newComment,
                        onValueChange = { newComment = it },
                        label = "Post a comment",
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (newComment.isNotBlank()) {
                                onAddComment(existingTask, newComment)
                                newComment = ""
                            }
                        }
                    ) {
                        Icon(Icons.Outlined.Send, contentDescription = "Send comment")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            SketchButton(
                text = if (existingTask == null) "Save Task to Notebook" else "Update Task",
                onClick = {
                    if (title.trim().isEmpty()) {
                        titleError = true
                        return@SketchButton
                    }
                    val labels = labelsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(10)
                    onSave(
                        (existingTask ?: TaskItem()).copy(
                            title = title.trim(),
                            description = description.trim(),
                            status = status.name,
                            priority = priority.name,
                            category = category.trim().ifBlank { "General" },
                            projectId = projectId,
                            dueDateEpoch = dueDateEpoch,
                            estimatedMinutes = estimatedMinutes.toLongOrNull() ?: 30L,
                            labels = labels,
                            subtasks = subtasks.toList(),
                            recurring = recurring.name
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_task_button")
            )
        }
    }
}

@Composable
fun CommandPaletteDialog(
    tasks: List<TaskItem>,
    onDismiss: () -> Unit,
    onCreateTask: () -> Unit,
    onToggleTheme: () -> Unit,
    onNavigate: (String) -> Unit,
    onOpenTask: (TaskItem) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val actions = listOf(
        "New Task" to { onCreateTask(); onDismiss() },
        "Toggle Light / Dark Mode" to { onToggleTheme(); onDismiss() },
        "Go to Dashboard" to { onNavigate("dashboard"); onDismiss() },
        "Go to Kanban Board" to { onNavigate("tasks_kanban"); onDismiss() },
        "Go to Calendar" to { onNavigate("tasks_calendar"); onDismiss() },
        "Go to Projects" to { onNavigate("projects"); onDismiss() },
        "Open Focus Pomodoro" to { onNavigate("focus"); onDismiss() },
        "Open Habits Tracker" to { onNavigate("habits"); onDismiss() },
        "Open Goals" to { onNavigate("goals"); onDismiss() },
        "Open Analytics" to { onNavigate("analytics"); onDismiss() },
        "Open Team Workspace" to { onNavigate("team"); onDismiss() },
        "Open Settings" to { onNavigate("settings"); onDismiss() }
    )
    val matchingActions = actions.filter { query.isBlank() || it.first.contains(query, ignoreCase = true) }
    val matchingTasks = if (query.isBlank()) emptyList()
    else tasks.filter { it.title.contains(query, ignoreCase = true) }.take(5)

    Dialog(onDismissRequest = onDismiss) {
        SketchCard(
            modifier = Modifier.fillMaxWidth(),
            showCornerTicks = true,
            contentPadding = PaddingValues(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("COMMAND PALETTE", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentBlue)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close command palette")
                    }
                }
                WireframeInput(
                    value = query,
                    onValueChange = { query = it },
                    label = "Search tasks or jump...",
                    placeholder = "Type a command or task title"
                )
                HorizontalDivider(color = TaskoraTheme.colors.gridLine)
                matchingActions.forEach { (label, run) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable(onClick = run)
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Search, null, Modifier.size(16.dp), TaskoraTheme.colors.accentBlue)
                        Text(label, style = MaterialTheme.typography.titleSmall, color = TaskoraTheme.colors.inkPrimary)
                    }
                }
                if (matchingTasks.isNotEmpty()) {
                    SketchDivider()
                    Text("MATCHING TASKS", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
                    matchingTasks.forEach { task ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { onOpenTask(task); onDismiss() }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(task.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            PriorityBadge(task.taskPriority)
                        }
                    }
                }
            }
        }
    }
}
