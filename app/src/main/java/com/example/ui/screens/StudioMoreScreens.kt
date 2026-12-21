package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FocusSession
import com.example.data.model.HabitItem
import com.example.data.model.NotificationItem
import com.example.data.model.ProjectItem
import com.example.data.model.TaskItem
import com.example.data.model.TaskStatus
import com.example.data.model.TeamWorkspace
import com.example.data.model.TimeBlock
import com.example.data.model.UserProfile
import com.example.data.model.WorkspaceActivity
import com.example.ui.components.AnnotationNote
import com.example.ui.components.PaperPanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.SketchButton
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchOutlinedButton
import com.example.ui.components.WireframeInput
import com.example.ui.components.parseHexColor
import com.example.ui.theme.TaskoraTextStyles
import com.example.ui.theme.TaskoraTheme
import com.example.util.DateUtils
import com.example.viewmodel.TaskoraViewModel

@Composable
fun StudioHubScreen(
    unreadNotifications: Int,
    habitsCount: Int,
    goalsCount: Int,
    workspacesCount: Int,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        Triple("habits", "Habits", "$habitsCount tracked routines") to Icons.Outlined.LocalFireDepartment,
        Triple("goals", "Goals", "$goalsCount measurable objectives") to Icons.Outlined.Flag,
        Triple("planner", "Daily Planner", "Time-block your day") to Icons.Outlined.Schedule,
        Triple("team", "Team Workspace", "$workspacesCount shared workspaces") to Icons.Outlined.Groups,
        Triple("analytics", "Analytics", "Trends, velocity & splits") to Icons.Outlined.Analytics,
        Triple("notifications", "Notifications", "$unreadNotifications unread updates") to Icons.Outlined.Notifications,
        Triple("profile", "Profile & Settings", "Account, dark mode & grid") to Icons.Outlined.Settings
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(indexLabel = "WORKSPACE INDEX", title = "Studio Tools", annotation = "everything organized")
        }
        items(items, key = { it.first.first }) { (meta, icon) ->
            val (route, title, subtitle) = meta
            SketchCard(
                modifier = Modifier.fillMaxWidth().testTag("studio_item_$route"),
                onClick = { onNavigate(route) },
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = TaskoraTheme.colors.accentBlueSoft,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, TaskoraTheme.colors.accentBlue.copy(alpha = 0.4f))
                    ) {
                        Icon(icon, null, Modifier.padding(10.dp).size(20.dp), TaskoraTheme.colors.accentBlue)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleMedium, color = TaskoraTheme.colors.inkPrimary)
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = TaskoraTheme.colors.inkSecondary)
                }
            }
        }
    }
}

@Composable
fun DailyPlannerScreen(
    timeBlocks: List<TimeBlock>,
    onCreateBlock: (TimeBlock) -> Unit,
    onDeleteBlock: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var startHour by remember { mutableStateOf("10") }
    var duration by remember { mutableStateOf("60") }
    val todayBlocks = timeBlocks.filter { it.dateIso == DateUtils.todayIso() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(indexLabel = "TIME BLOCKING", title = "Daily Planner", annotation = DateUtils.formatFullToday())
        }
        item {
            SketchCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ADD BLOCK", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentBlue)
                    WireframeInput(title, { title = it }, "Block Title", placeholder = "Deep work: prototype")
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        WireframeInput(startHour, { startHour = it.filter(Char::isDigit).take(2) }, "Start Hr (0-23)", modifier = Modifier.weight(1f))
                        WireframeInput(duration, { duration = it.filter(Char::isDigit).take(3) }, "Minutes", modifier = Modifier.weight(1f))
                    }
                    SketchButton(
                        text = "Schedule Block",
                        onClick = {
                            if (title.isNotBlank()) {
                                onCreateBlock(
                                    TimeBlock(
                                        title = title.trim(),
                                        dateIso = DateUtils.todayIso(),
                                        startHour = (startHour.toLongOrNull() ?: 9L).coerceIn(0L, 23L),
                                        startMinute = 0L,
                                        durationMinutes = (duration.toLongOrNull() ?: 60L).coerceIn(15L, 480L),
                                        colorHex = "#486B94"
                                    )
                                )
                                title = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Outlined.Add, null, Modifier.size(18.dp)) }
                    )
                }
            }
        }
        items(todayBlocks, key = { it.id }) { block ->
            val c = parseHexColor(block.colorHex)
            SketchCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.width(5.dp).height(38.dp).clip(RoundedCornerShape(3.dp)).background(c))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(block.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            String.format("%02d:%02d · %dm", block.startHour, block.startMinute, block.durationMinutes),
                            style = TaskoraTextStyles.TechnicalTag,
                            color = TaskoraTheme.colors.inkSecondary
                        )
                    }
                    IconButton(onClick = { onDeleteBlock(block.id) }) {
                        Icon(Icons.Outlined.DeleteOutline, "Remove time block", tint = TaskoraTheme.colors.inkSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun TeamWorkspaceScreen(
    workspaces: List<TeamWorkspace>,
    selectedWorkspaceId: String?,
    activities: List<WorkspaceActivity>,
    onSelectWorkspace: (String) -> Unit,
    onCreateWorkspace: (String, String) -> Unit,
    onInviteEmail: (TeamWorkspace, String) -> Unit,
    onPostNote: (TeamWorkspace, String) -> Unit
) {
    var wsName by remember { mutableStateOf("") }
    var wsDesc by remember { mutableStateOf("") }
    var inviteEmail by remember { mutableStateOf("") }
    var feedNote by remember { mutableStateOf("") }
    val active = workspaces.firstOrNull { it.id == selectedWorkspaceId } ?: workspaces.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(indexLabel = "COLLABORATION", title = "Team Workspace", annotation = "role-secured")
        }
        item {
            SketchCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("CREATE SHARED WORKSPACE", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentBlue)
                    WireframeInput(wsName, { wsName = it }, "Workspace Name", placeholder = "Studio Alpha")
                    WireframeInput(wsDesc, { wsDesc = it }, "Purpose", placeholder = "Shared product sprint")
                    SketchButton(
                        text = "Create Workspace",
                        onClick = {
                            if (wsName.isNotBlank()) {
                                onCreateWorkspace(wsName.trim(), wsDesc.trim())
                                wsName = ""
                                wsDesc = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (workspaces.isNotEmpty()) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    workspaces.forEach { ws ->
                        val sel = active?.id == ws.id
                        Surface(
                            modifier = Modifier.clickable { onSelectWorkspace(ws.id) },
                            shape = RoundedCornerShape(6.dp),
                            color = if (sel) TaskoraTheme.colors.accentBlue else TaskoraTheme.colors.paperSurface,
                            border = BorderStroke(1.dp, TaskoraTheme.colors.inkPrimary)
                        ) {
                            Text(
                                ws.name,
                                style = TaskoraTextStyles.TechnicalTag,
                                color = if (sel) MaterialTheme.colorScheme.onPrimary else TaskoraTheme.colors.inkPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        if (active != null) {
            item {
                SketchCard(modifier = Modifier.fillMaxWidth(), showCornerTicks = true) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(active.name, style = MaterialTheme.typography.titleLarge)
                                Text(active.description.ifBlank { "Shared workspace" }, style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                            }
                            Surface(color = TaskoraTheme.colors.accentOrangeSoft, shape = RoundedCornerShape(4.dp)) {
                                Text(active.inviteCode, style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentOrange, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                        Text("MEMBERS (${active.memberEmails.size})", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
                        active.memberEmails.forEach { email ->
                            Text("• $email", style = MaterialTheme.typography.bodySmall)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            WireframeInput(inviteEmail, { inviteEmail = it }, "Invite email", modifier = Modifier.weight(1f))
                            SketchOutlinedButton("Invite", onClick = {
                                if (inviteEmail.isNotBlank()) {
                                    onInviteEmail(active, inviteEmail)
                                    inviteEmail = ""
                                }
                            })
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            WireframeInput(feedNote, { feedNote = it }, "Post activity update", modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                if (feedNote.isNotBlank()) {
                                    onPostNote(active, feedNote)
                                    feedNote = ""
                                }
                            }) { Icon(Icons.Outlined.Send, "Post note") }
                        }
                    }
                }
            }
            items(activities, key = { it.id }) { act ->
                PaperPanel(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Column {
                        Text(act.authorName.uppercase(), style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentBlue)
                        Text(act.action, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsScreen(
    tasks: List<TaskItem>,
    projects: List<ProjectItem>,
    habits: List<HabitItem>,
    focusSessions: List<FocusSession>
) {
    val stats = TaskoraViewModel.computeStats(tasks, projects, habits, focusSessions)
    val totalFocusMins = focusSessions.sumOf { it.durationMinutes.toInt() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(indexLabel = "INSIGHTS", title = "Analytics", annotation = "computed from live data")
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SketchCard(modifier = Modifier.weight(1f)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("COMPLETION", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
                        Text("${(stats.completionRate * 100).toInt()}%", style = MaterialTheme.typography.displayMedium, color = TaskoraTheme.colors.accentGreen)
                    }
                }
                SketchCard(modifier = Modifier.weight(1f)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("TOTAL FOCUS", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
                        Text(DateUtils.formatDurationMinutes(totalFocusMins.toLong()), style = MaterialTheme.typography.displayMedium, color = TaskoraTheme.colors.accentBlue)
                    }
                }
            }
        }
        item {
            SketchCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("STATUS BREAKDOWN", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentBlue)
                    val counts = TaskStatus.entries.map { st -> st to tasks.count { !it.archived && it.taskStatus == st } }
                    val maxC = (counts.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                    val barColors = listOf(
                        TaskoraTheme.colors.inkSecondary,
                        TaskoraTheme.colors.accentBlue,
                        TaskoraTheme.colors.accentOrange,
                        TaskoraTheme.colors.accentBlue,
                        TaskoraTheme.colors.accentGreen
                    )
                    counts.forEachIndexed { idx, (status, count) ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(status.label, style = MaterialTheme.typography.bodySmall)
                                Text("$count", style = TaskoraTextStyles.TechnicalTag, color = barColors[idx])
                            }
                            LinearProgressIndicator(
                                progress = { count.toFloat() / maxC.toFloat() },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = barColors[idx],
                                trackColor = TaskoraTheme.colors.gridLine
                            )
                        }
                    }
                }
            }
        }
        if (projects.isNotEmpty()) {
            item {
                SketchCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("PROJECT COMPLETION", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentBlue)
                        projects.forEach { p ->
                            val pt = tasks.filter { it.projectId == p.id && !it.archived }
                            val done = pt.count { it.taskStatus == TaskStatus.COMPLETED }
                            val frac = if (pt.isEmpty()) 0f else done.toFloat() / pt.size
                            val c = parseHexColor(p.colorHex)
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(p.name, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Text("${(frac * 100).toInt()}%", style = TaskoraTextStyles.TechnicalTag, color = c)
                                }
                                LinearProgressIndicator(
                                    progress = { frac },
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                                    color = c,
                                    trackColor = TaskoraTheme.colors.gridLine
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<NotificationItem>,
    onMarkRead: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(indexLabel = "ACTIVITY", title = "Notifications")
        }
        if (notifications.isEmpty()) {
            item {
                PaperPanel(modifier = Modifier.fillMaxWidth()) {
                    Text("You're all caught up.", style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                }
            }
        } else {
            items(notifications, key = { it.id }) { item ->
                SketchCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { if (!item.read) onMarkRead(item.id) },
                    borderColor = if (item.read) TaskoraTheme.colors.gridLine else TaskoraTheme.colors.accentBlue,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (item.read) TaskoraTheme.colors.gridLine else TaskoraTheme.colors.accentOrange)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (item.read) FontWeight.Normal else FontWeight.Bold))
                            if (item.message.isNotBlank()) {
                                Text(item.message, style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                            }
                        }
                        Text(item.notificationType.label.uppercase(), style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentBlue)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileSettingsScreen(
    profile: UserProfile?,
    isDarkMode: Boolean,
    showGrid: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleGrid: (Boolean) -> Unit,
    onSaveProfile: (String, String, Long) -> Unit,
    onSignOut: () -> Unit
) {
    var name by remember(profile) { mutableStateOf(profile?.displayName ?: "") }
    var role by remember(profile) { mutableStateOf(profile?.roleTitle ?: "Product Designer") }
    var dailyGoal by remember(profile) { mutableStateOf((profile?.dailyGoalCount ?: 5L).toString()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(indexLabel = "ACCOUNT & APPEARANCE", title = "Profile & Settings")
        }
        item {
            SketchCard(modifier = Modifier.fillMaxWidth(), showCornerTicks = true) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(color = TaskoraTheme.colors.accentBlueSoft, shape = CircleShape) {
                            Icon(Icons.Outlined.Person, null, Modifier.padding(14.dp).size(26.dp), TaskoraTheme.colors.accentBlue)
                        }
                        Column {
                            Text(profile?.displayName ?: "Creator", style = MaterialTheme.typography.titleLarge)
                            Text(profile?.email.orEmpty(), style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                        }
                    }
                    WireframeInput(name, { name = it }, "Display Name")
                    WireframeInput(role, { role = it }, "Role / Craft")
                    WireframeInput(dailyGoal, { dailyGoal = it.filter(Char::isDigit).take(2) }, "Daily Task Goal")
                    SketchButton(
                        text = "Save Profile",
                        onClick = { onSaveProfile(name, role, dailyGoal.toLongOrNull() ?: 5L) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        item {
            SketchCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("APPEARANCE", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentBlue)
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Outlined.DarkMode, null, tint = TaskoraTheme.colors.inkPrimary)
                            Column {
                                Text("Dark Draft Mode", style = MaterialTheme.typography.titleSmall)
                                Text("Charcoal board & warm ivory ink", style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                            }
                        }
                        Switch(checked = isDarkMode, onCheckedChange = onToggleDarkMode, modifier = Modifier.testTag("settings_dark_mode_switch"))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Outlined.GridOn, null, tint = TaskoraTheme.colors.inkPrimary)
                            Column {
                                Text("Graph-Paper Grid", style = MaterialTheme.typography.titleSmall)
                                Text("Show subtle blueprint gridlines", style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                            }
                        }
                        Switch(checked = showGrid, onCheckedChange = onToggleGrid)
                    }
                }
            }
        }
        item {
            SketchOutlinedButton(
                text = "Sign out of CheckMate",
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().testTag("sign_out_button"),
                leadingIcon = { Icon(Icons.AutoMirrored.Outlined.Logout, null, Modifier.size(18.dp)) }
            )
            Spacer(Modifier.height(10.dp))
            AnnotationNote("all data synced safely to your account", color = TaskoraTheme.colors.accentGreen)
        }
    }
}
