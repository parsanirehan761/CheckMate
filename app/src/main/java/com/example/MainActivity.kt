package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutUser
import com.example.data.TaskoraRepository
import com.example.data.ThemePreferencesRepository
import com.example.data.model.UiState
import com.example.ui.components.CheckMateLogo
import com.example.ui.components.CommandPaletteDialog
import com.example.ui.components.GridBackground
import com.example.ui.components.SketchCard
import com.example.ui.components.TaskEditorSheet
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.DailyPlannerScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FocusScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.LandingAuthScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.StudioHubScreen
import com.example.ui.screens.TaskViewMode
import com.example.ui.screens.TasksWorkspaceScreen
import com.example.ui.screens.TeamWorkspaceScreen
import com.example.ui.theme.TaskoraAppTheme
import com.example.ui.theme.TaskoraTextStyles
import com.example.ui.theme.TaskoraTheme
import com.example.viewmodel.TaskoraViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val themePrefs = ThemePreferencesRepository(applicationContext)
        setContent {
            val isDarkMode by themePrefs.darkModeFlow.collectAsStateWithLifecycle(initialValue = false)
            val showGrid by themePrefs.gridVisibleFlow.collectAsStateWithLifecycle(initialValue = true)
            val scope = rememberCoroutineScope()

            TaskoraAppTheme(darkTheme = isDarkMode) {
                TaskoraRoot(
                    isDarkMode = isDarkMode,
                    showGrid = showGrid,
                    onToggleDarkMode = { next -> scope.launch { themePrefs.setDarkMode(next) } },
                    onToggleGrid = { next -> scope.launch { themePrefs.setGridVisible(next) } }
                )
            }
        }
    }
}

@Composable
private fun TaskoraRoot(
    isDarkMode: Boolean,
    showGrid: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleGrid: (Boolean) -> Unit
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        LandingAuthScreen(
            isDarkMode = isDarkMode,
            onToggleDarkMode = { onToggleDarkMode(!isDarkMode) },
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            val vm: TaskoraViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        TaskoraViewModel(
                            repository = TaskoraRepository(db),
                            currentUserId = user.uid,
                            initialDisplayName = user.displayName ?: user.email?.substringBefore("@") ?: "Creator",
                            initialEmail = user.email ?: ""
                        )
                    }
                }
            )
            AuthenticatedWorkspace(
                viewModel = vm,
                isDarkMode = isDarkMode,
                showGrid = showGrid,
                onToggleDarkMode = onToggleDarkMode,
                onToggleGrid = onToggleGrid
            )
        }
    }
}

private enum class TopTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD("dashboard", "Home", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    TASKS("tasks", "Tasks", Icons.Filled.CheckBox, Icons.Outlined.CheckBox),
    PROJECTS("projects", "Projects", Icons.Filled.Folder, Icons.Outlined.Folder),
    FOCUS("focus", "Focus", Icons.Filled.Timer, Icons.Outlined.Timer),
    STUDIO("studio", "Studio", Icons.Filled.Apps, Icons.Outlined.Apps)
}

@Composable
private fun AuthenticatedWorkspace(
    viewModel: TaskoraViewModel,
    isDarkMode: Boolean,
    showGrid: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleGrid: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val projectsState by viewModel.projectsState.collectAsStateWithLifecycle()
    val habitsState by viewModel.habitsState.collectAsStateWithLifecycle()
    val goalsState by viewModel.goalsState.collectAsStateWithLifecycle()
    val focusState by viewModel.focusSessionsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val timeBlocksState by viewModel.timeBlocksState.collectAsStateWithLifecycle()
    val workspacesState by viewModel.workspacesState.collectAsStateWithLifecycle()
    val selectedWorkspaceId by viewModel.selectedWorkspaceId.collectAsStateWithLifecycle()
    val activities by viewModel.activities.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val showCommandPalette by viewModel.showCommandPalette.collectAsStateWithLifecycle()
    val showTaskSheet by viewModel.showCreateTaskSheet.collectAsStateWithLifecycle()
    val editingTask by viewModel.editingTask.collectAsStateWithLifecycle()
    val defaultProjId by viewModel.selectedProjectIdForNewTask.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.toastMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val profile = (profileState as? UiState.Success)?.data
    val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
    val projects = (projectsState as? UiState.Success)?.data.orEmpty()
    val habits = (habitsState as? UiState.Success)?.data.orEmpty()
    val goals = (goalsState as? UiState.Success)?.data.orEmpty()
    val focusSessions = (focusState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val timeBlocks = (timeBlocksState as? UiState.Success)?.data.orEmpty()
    val workspaces = (workspacesState as? UiState.Success)?.data.orEmpty()
    val unreadCount = notifications.count { !it.read }

    LaunchedEffect(workspaces) {
        if (selectedWorkspaceId == null && workspaces.isNotEmpty()) {
            viewModel.selectWorkspace(workspaces.first().id)
        }
    }

    // Show onboarding once if profile has not completed onboarding
    if (profileState is UiState.Success && profile != null && !profile.onboardingDone) {
        OnboardingScreen(
            initialName = profile.displayName,
            onComplete = { name, role, goal, templates ->
                viewModel.completeOnboarding(name, role, goal, templates)
            }
        )
        return
    }

    var currentRoute by remember { mutableStateOf("dashboard") }
    var requestedTaskViewMode by remember { mutableStateOf(TaskViewMode.LIST) }

    val navigateTo: (String) -> Unit = { route ->
        when (route) {
            "tasks_kanban" -> {
                requestedTaskViewMode = TaskViewMode.KANBAN
                currentRoute = "tasks"
            }
            "tasks_calendar" -> {
                requestedTaskViewMode = TaskViewMode.CALENDAR
                currentRoute = "tasks"
            }
            "settings" -> currentRoute = "profile"
            else -> currentRoute = route
        }
    }

    val isSubRoute = currentRoute in setOf("habits", "goals", "planner", "team", "analytics", "notifications", "profile")
    BackHandler(enabled = isSubRoute) {
        currentRoute = "studio"
    }

    val activeTab = when (currentRoute) {
        "dashboard" -> TopTab.DASHBOARD
        "tasks" -> TopTab.TASKS
        "projects" -> TopTab.PROJECTS
        "focus" -> TopTab.FOCUS
        else -> TopTab.STUDIO
    }

    val mainBody: @Composable (Modifier) -> Unit = { bodyMod ->
        Box(modifier = bodyMod.fillMaxSize()) {
            if (profileState is UiState.Loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = TaskoraTheme.colors.accentBlue)
                }
            } else {
                when (currentRoute) {
                    "dashboard" -> DashboardScreen(
                        profile = profile,
                        tasks = tasks,
                        projects = projects,
                        habits = habits,
                        focusSessions = focusSessions,
                        timeBlocks = timeBlocks,
                        onNewTask = { viewModel.openNewTaskSheet() },
                        onOpenTask = { viewModel.openEditTaskSheet(it) },
                        onToggleTask = { viewModel.toggleTaskComplete(it) },
                        onNavigate = navigateTo
                    )
                    "tasks" -> TasksWorkspaceScreen(
                        tasks = tasks,
                        projects = projects,
                        searchQuery = searchQuery,
                        initialViewMode = requestedTaskViewMode,
                        onSearchChange = viewModel::updateSearchQuery,
                        onToggleTask = viewModel::toggleTaskComplete,
                        onMoveStatus = viewModel::moveTaskStatus,
                        onOpenTask = viewModel::openEditTaskSheet
                    )
                    "projects" -> ProjectsScreen(
                        projects = projects,
                        tasks = tasks,
                        onCreateProject = viewModel::createProject,
                        onDeleteProject = viewModel::deleteProject,
                        onNewTaskInProject = { pid -> viewModel.openNewTaskSheet(pid) },
                        onToggleTask = viewModel::toggleTaskComplete,
                        onOpenTask = viewModel::openEditTaskSheet
                    )
                    "focus" -> FocusScreen(
                        timerState = timerState,
                        tasks = tasks,
                        sessions = focusSessions,
                        onSelectMode = viewModel::setFocusMode,
                        onToggleTimer = viewModel::toggleFocusTimer,
                        onResetTimer = viewModel::resetFocusTimer,
                        onLinkTask = viewModel::linkFocusTask,
                        onLogQuickSession = viewModel::logQuickFocusSession
                    )
                    "studio" -> StudioHubScreen(
                        unreadNotifications = unreadCount,
                        habitsCount = habits.size,
                        goalsCount = goals.size,
                        workspacesCount = workspaces.size,
                        onNavigate = navigateTo
                    )
                    "habits" -> HabitsScreen(
                        habits = habits,
                        onCreateHabit = viewModel::createHabit,
                        onToggleToday = viewModel::toggleHabitToday,
                        onDeleteHabit = viewModel::deleteHabit
                    )
                    "goals" -> GoalsScreen(
                        goals = goals,
                        onCreateGoal = viewModel::createGoal,
                        onStepGoal = viewModel::stepGoal,
                        onDeleteGoal = viewModel::deleteGoal
                    )
                    "planner" -> DailyPlannerScreen(
                        timeBlocks = timeBlocks,
                        onCreateBlock = viewModel::createTimeBlock,
                        onDeleteBlock = viewModel::deleteTimeBlock
                    )
                    "team" -> TeamWorkspaceScreen(
                        workspaces = workspaces,
                        selectedWorkspaceId = selectedWorkspaceId,
                        activities = activities,
                        onSelectWorkspace = viewModel::selectWorkspace,
                        onCreateWorkspace = viewModel::createWorkspace,
                        onInviteEmail = viewModel::inviteCollaborator,
                        onPostNote = viewModel::postTeamNote
                    )
                    "analytics" -> AnalyticsScreen(
                        tasks = tasks,
                        projects = projects,
                        habits = habits,
                        focusSessions = focusSessions
                    )
                    "notifications" -> NotificationsScreen(
                        notifications = notifications,
                        onMarkRead = viewModel::markNotificationRead
                    )
                    "profile" -> ProfileSettingsScreen(
                        profile = profile,
                        isDarkMode = isDarkMode,
                        showGrid = showGrid,
                        onToggleDarkMode = onToggleDarkMode,
                        onToggleGrid = onToggleGrid,
                        onSaveProfile = viewModel::updateProfile,
                        onSignOut = {
                            signOutUser(credentialManager, scope)
                        }
                    )
                }
            }
        }
    }

    val topBar: @Composable () -> Unit = {
        Surface(
            color = TaskoraTheme.colors.paperSurface.copy(alpha = 0.94f),
            tonalElevation = 0.dp
        ) {
            Column(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isSubRoute) {
                            IconButton(onClick = { currentRoute = "studio" }) {
                                Icon(Icons.Outlined.ArrowBack, contentDescription = "Back to Studio")
                            }
                        } else {
                            Spacer(Modifier.width(4.dp))
                            CheckMateLogo(size = 28.dp)
                            Spacer(Modifier.width(10.dp))
                        }
                        Column {
                            Text(
                                text = "CHECKMATE",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TaskoraTheme.colors.inkPrimary
                            )
                            Text(
                                text = currentRoute.uppercase(),
                                style = TaskoraTextStyles.TechnicalTag,
                                color = TaskoraTheme.colors.accentBlue
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.setCommandPaletteVisible(true) },
                            modifier = Modifier.testTag("command_palette_button")
                        ) {
                            Icon(Icons.Outlined.Search, contentDescription = "Open Command Palette")
                        }
                        IconButton(
                            onClick = { currentRoute = "notifications" },
                            modifier = Modifier.testTag("notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) {
                                        Box(
                                            Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(TaskoraTheme.colors.accentOrange)
                                        )
                                    }
                                }
                            ) {
                                Icon(Icons.Outlined.Notifications, contentDescription = "Notifications")
                            }
                        }
                        IconButton(
                            onClick = { onToggleDarkMode(!isDarkMode) },
                            modifier = Modifier.testTag("topbar_theme_toggle")
                        ) {
                            Icon(
                                if (isDarkMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = "Toggle theme"
                            )
                        }
                    }
                }
                HorizontalDivider(color = TaskoraTheme.colors.sketchBorder.copy(alpha = 0.6f))
            }
        }
    }

    val backgroundWrap: @Composable (@Composable () -> Unit) -> Unit = { content ->
        if (showGrid) {
            GridBackground(showMajorCrosshairs = true) { content() }
        } else {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        backgroundWrap {
            if (useRail) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = TaskoraTheme.colors.paperSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.weight(0.15f))
                        TopTab.entries.forEach { tab ->
                            val sel = activeTab == tab
                            NavigationRailItem(
                                selected = sel,
                                onClick = { navigateTo(tab.route) },
                                icon = { Icon(if (sel) tab.selectedIcon else tab.unselectedIcon, contentDescription = tab.label) },
                                label = { Text(tab.label, style = TaskoraTextStyles.TechnicalTag) }
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                    Scaffold(
                        containerColor = Color.Transparent,
                        topBar = topBar,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        floatingActionButton = {
                            if (currentRoute in setOf("dashboard", "tasks", "projects")) {
                                FloatingActionButton(
                                    onClick = { viewModel.openNewTaskSheet() },
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("fab_add_task")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "New task")
                                }
                            }
                        }
                    ) { innerPadding ->
                        mainBody(Modifier.padding(innerPadding))
                    }
                }
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    topBar = topBar,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    floatingActionButton = {
                        if (currentRoute in setOf("dashboard", "tasks", "projects")) {
                            FloatingActionButton(
                                onClick = { viewModel.openNewTaskSheet() },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("fab_add_task")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "New task")
                            }
                        }
                    },
                    bottomBar = {
                        Surface(
                            color = TaskoraTheme.colors.paperSurface,
                            border = BorderStroke(1.dp, TaskoraTheme.colors.sketchBorder.copy(alpha = 0.6f))
                        ) {
                            NavigationBar(containerColor = TaskoraTheme.colors.paperSurface) {
                                TopTab.entries.forEach { tab ->
                                    val sel = activeTab == tab
                                    NavigationBarItem(
                                        selected = sel,
                                        onClick = { navigateTo(tab.route) },
                                        icon = {
                                            Icon(
                                                if (sel) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label, style = TaskoraTextStyles.TechnicalTag) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = TaskoraTheme.colors.accentBlue,
                                            selectedTextColor = TaskoraTheme.colors.accentBlue,
                                            indicatorColor = TaskoraTheme.colors.accentBlueSoft,
                                            unselectedIconColor = TaskoraTheme.colors.inkSecondary,
                                            unselectedTextColor = TaskoraTheme.colors.inkSecondary
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    mainBody(Modifier.padding(innerPadding))
                }
            }
        }
    }

    if (showTaskSheet) {
        TaskEditorSheet(
            existingTask = editingTask,
            defaultProjectId = defaultProjId,
            projects = projects,
            onDismiss = viewModel::closeTaskSheet,
            onSave = viewModel::saveTask,
            onDuplicate = viewModel::duplicateTask,
            onArchive = { t -> viewModel.archiveTask(t.id, !t.archived) },
            onDelete = { t -> viewModel.deleteTask(t.id) },
            onAddComment = viewModel::addComment
        )
    }

    if (showCommandPalette) {
        CommandPaletteDialog(
            tasks = tasks,
            onDismiss = { viewModel.setCommandPaletteVisible(false) },
            onCreateTask = { viewModel.openNewTaskSheet() },
            onToggleTheme = { onToggleDarkMode(!isDarkMode) },
            onNavigate = navigateTo,
            onOpenTask = { viewModel.openEditTaskSheet(it) }
        )
    }
}
