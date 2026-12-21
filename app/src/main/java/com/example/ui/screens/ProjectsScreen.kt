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
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Flag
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ProjectItem
import com.example.data.model.ProjectStatus
import com.example.data.model.TaskItem
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.ui.components.PaperPanel
import com.example.ui.components.PriorityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SketchButton
import com.example.ui.components.SketchCard
import com.example.ui.components.TaskCard
import com.example.ui.components.WireframeInput
import com.example.ui.components.parseHexColor
import com.example.ui.theme.TaskoraTextStyles
import com.example.ui.theme.TaskoraTheme
import com.example.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsScreen(
    projects: List<ProjectItem>,
    tasks: List<TaskItem>,
    onCreateProject: (ProjectItem) -> Unit,
    onDeleteProject: (String) -> Unit,
    onNewTaskInProject: (String) -> Unit,
    onToggleTask: (TaskItem) -> Unit,
    onOpenTask: (TaskItem) -> Unit
) {
    var selectedProjectId by remember { mutableStateOf<String?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }

    val selectedProject = projects.firstOrNull { it.id == selectedProjectId }

    if (selectedProject != null) {
        val projectTasks = tasks.filter { it.projectId == selectedProject.id && !it.archived }
        val done = projectTasks.count { it.taskStatus == TaskStatus.COMPLETED }
        val color = parseHexColor(selectedProject.colorHex)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedProjectId = null }) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Back to projects")
                    }
                    Text("PROJECT BLUEPRINT", style = TaskoraTextStyles.TechnicalTag, color = color)
                    IconButton(onClick = {
                        onDeleteProject(selectedProject.id)
                        selectedProjectId = null
                    }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete project", tint = TaskoraTheme.colors.accentRed)
                    }
                }
            }

            item {
                SketchCard(modifier = Modifier.fillMaxWidth(), borderColor = color, showCornerTicks = true) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(selectedProject.name, style = MaterialTheme.typography.headlineMedium, color = TaskoraTheme.colors.inkPrimary)
                        if (selectedProject.description.isNotBlank()) {
                            Text(selectedProject.description, style = MaterialTheme.typography.bodyMedium, color = TaskoraTheme.colors.inkSecondary)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            PriorityBadge(selectedProject.projectPriority)
                            Text("${selectedProject.projectStatus.label.uppercase()} · $done/${projectTasks.size} DONE", style = TaskoraTextStyles.TechnicalTag, color = color)
                        }
                        LinearProgressIndicator(
                            progress = { if (projectTasks.isEmpty()) 0f else done.toFloat() / projectTasks.size },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = color,
                            trackColor = TaskoraTheme.colors.gridLine
                        )
                        SketchButton(
                            text = "Add Task to Project",
                            onClick = { onNewTaskInProject(selectedProject.id) },
                            containerColor = color,
                            leadingIcon = { Icon(Icons.Outlined.Add, null, Modifier.size(18.dp)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (selectedProject.milestones.isNotEmpty()) {
                item {
                    SectionHeader(indexLabel = "MILESTONES", title = "Roadmap checkpoints")
                    Spacer(Modifier.height(6.dp))
                    PaperPanel(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            selectedProject.milestones.forEachIndexed { i, m ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Outlined.Flag, null, Modifier.size(16.dp), color)
                                    Text("M${i + 1} · $m", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(indexLabel = "TASKS", title = "Project deliverables (${projectTasks.size})")
            }

            if (projectTasks.isEmpty()) {
                item {
                    PaperPanel(modifier = Modifier.fillMaxWidth()) {
                        Text("No tasks yet in this project.", style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                    }
                }
            } else {
                items(projectTasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        projectName = selectedProject.name,
                        projectColorHex = selectedProject.colorHex,
                        onToggleComplete = { onToggleTask(task) },
                        onClick = { onOpenTask(task) }
                    )
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(
                    indexLabel = "PROJECTS (${projects.size})",
                    title = "Make Every Move Count",
                    annotation = "strategic boards",
                    trailing = {
                        SketchButton(
                            text = "New",
                            onClick = { showCreateSheet = true },
                            leadingIcon = { Icon(Icons.Outlined.Add, null, Modifier.size(16.dp)) }
                        )
                    }
                )
            }

            if (projects.isEmpty()) {
                item {
                    PaperPanel(modifier = Modifier.fillMaxWidth()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp)) {
                            Text("No projects yet", style = MaterialTheme.typography.titleMedium)
                            Text("Group related tasks, milestones, and timelines.", style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                        }
                    }
                }
            } else {
                items(projects, key = { it.id }) { project ->
                    val pTasks = tasks.filter { it.projectId == project.id && !it.archived }
                    val done = pTasks.count { it.taskStatus == TaskStatus.COMPLETED }
                    val progress = if (pTasks.isEmpty()) 0f else done.toFloat() / pTasks.size
                    val color = parseHexColor(project.colorHex)

                    SketchCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { selectedProjectId = project.id },
                        showCornerTicks = true
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                    Box(Modifier.size(12.dp).clip(CircleShape).background(color))
                                    Text(project.name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                PriorityBadge(project.projectPriority)
                            }
                            if (project.description.isNotBlank()) {
                                Text(project.description, style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary, maxLines = 2)
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                                color = color,
                                trackColor = TaskoraTheme.colors.gridLine
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("$done / ${pTasks.size} TASKS", style = TaskoraTextStyles.TechnicalTag, color = color)
                                Text(
                                    if (project.endDateEpoch > 0L) "DUE ${DateUtils.formatShortDate(project.endDateEpoch).uppercase()}" else project.projectStatus.label.uppercase(),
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

    if (showCreateSheet) {
        CreateProjectSheet(
            onDismiss = { showCreateSheet = false },
            onSave = {
                onCreateProject(it)
                showCreateSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateProjectSheet(
    onDismiss: () -> Unit,
    onSave: (ProjectItem) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var colorHex by remember { mutableStateOf("#486B94") }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var milestonesText by remember { mutableStateOf("") }
    val palette = listOf("#486B94", "#D58A4B", "#78977C", "#C56D65")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TaskoraTheme.colors.paperSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("NEW PROJECT BLUEPRINT", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentBlue)
            WireframeInput(value = name, onValueChange = { name = it }, label = "Project Name *", placeholder = "e.g. Design System v3")
            WireframeInput(value = description, onValueChange = { description = it }, label = "Description", singleLine = false, minLines = 2)
            WireframeInput(value = milestonesText, onValueChange = { milestonesText = it }, label = "Milestones (comma separated)", placeholder = "Research, Draft, Launch")

            Text("ACCENT COLOR", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                palette.forEach { hex ->
                    val c = parseHexColor(hex)
                    val sel = colorHex == hex
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .clickable { colorHex = hex },
                        shape = CircleShape,
                        color = c,
                        border = BorderStroke(if (sel) 3.dp else 1.dp, if (sel) TaskoraTheme.colors.inkPrimary else TaskoraTheme.colors.gridLine)
                    ) {}
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskPriority.entries.forEach { p ->
                    val sel = priority == p
                    Surface(
                        modifier = Modifier.weight(1f).clickable { priority = p },
                        shape = RoundedCornerShape(6.dp),
                        color = if (sel) TaskoraTheme.colors.accentOrangeSoft else TaskoraTheme.colors.secondarySurface,
                        border = BorderStroke(1.dp, if (sel) TaskoraTheme.colors.accentOrange else TaskoraTheme.colors.sketchBorder)
                    ) {
                        Box(Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text(p.label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            SketchButton(
                text = "Create Project",
                onClick = {
                    if (name.trim().isNotEmpty()) {
                        onSave(
                            ProjectItem(
                                name = name.trim(),
                                description = description.trim(),
                                colorHex = colorHex,
                                status = ProjectStatus.ACTIVE.name,
                                priority = priority.name,
                                startDateEpoch = DateUtils.startOfTodayEpoch(),
                                endDateEpoch = DateUtils.addDaysEpoch(DateUtils.startOfTodayEpoch(), 21),
                                milestones = milestonesText.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(10)
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
