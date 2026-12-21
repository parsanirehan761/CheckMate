package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.TaskoraRepository
import com.example.data.model.FocusModeType
import com.example.data.model.FocusSession
import com.example.data.model.GoalItem
import com.example.data.model.HabitItem
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationType
import com.example.data.model.ProjectItem
import com.example.data.model.TaskItem
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.data.model.TeamWorkspace
import com.example.data.model.TimeBlock
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.WorkspaceActivity
import com.example.util.DateUtils
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardStats(
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val pendingTasks: Int = 0,
    val overdueTasks: Int = 0,
    val completionRate: Float = 0f,
    val activeProjects: Int = 0,
    val focusMinutesToday: Int = 0,
    val habitsDoneToday: Int = 0,
    val totalHabits: Int = 0,
    val highPriorityCount: Int = 0,
    val urgentCount: Int = 0,
    val mediumCount: Int = 0,
    val lowCount: Int = 0
)

data class FocusTimerState(
    val mode: FocusModeType = FocusModeType.FOCUS,
    val totalSeconds: Int = FocusModeType.FOCUS.defaultMinutes * 60,
    val remainingSeconds: Int = FocusModeType.FOCUS.defaultMinutes * 60,
    val isRunning: Boolean = false,
    val linkedTaskId: String = "",
    val linkedTaskTitle: String = ""
)

class TaskoraViewModel(
    private val repository: TaskoraRepository,
    val currentUserId: String,
    private val initialDisplayName: String,
    private val initialEmail: String
) : ViewModel() {

    private fun <T> Flow<T>.asUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId).asUiState("profile")

    val tasksState: StateFlow<UiState<List<TaskItem>>> =
        repository.observeTasks(currentUserId).asUiState("tasks")

    val projectsState: StateFlow<UiState<List<ProjectItem>>> =
        repository.observeProjects(currentUserId).asUiState("projects")

    val habitsState: StateFlow<UiState<List<HabitItem>>> =
        repository.observeHabits(currentUserId).asUiState("habits")

    val goalsState: StateFlow<UiState<List<GoalItem>>> =
        repository.observeGoals(currentUserId).asUiState("goals")

    val focusSessionsState: StateFlow<UiState<List<FocusSession>>> =
        repository.observeFocusSessions(currentUserId).asUiState("focus sessions")

    val notificationsState: StateFlow<UiState<List<NotificationItem>>> =
        repository.observeNotifications(currentUserId).asUiState("notifications")

    val timeBlocksState: StateFlow<UiState<List<TimeBlock>>> =
        repository.observeTimeBlocks(currentUserId).asUiState("time blocks")

    val workspacesState: StateFlow<UiState<List<TeamWorkspace>>> =
        repository.observeWorkspaces(currentUserId).asUiState("workspaces")

    private val _selectedWorkspaceId = MutableStateFlow<String?>(null)
    val selectedWorkspaceId: StateFlow<String?> = _selectedWorkspaceId.asStateFlow()

    private val _activities = MutableStateFlow<List<WorkspaceActivity>>(emptyList())
    val activities: StateFlow<List<WorkspaceActivity>> = _activities.asStateFlow()
    private var activitiesJob: Job? = null

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessages: SharedFlow<String> = _toastMessages.asSharedFlow()

    // Focus timer state
    private val _timerState = MutableStateFlow(FocusTimerState())
    val timerState: StateFlow<FocusTimerState> = _timerState.asStateFlow()
    private var timerJob: Job? = null

    // Task search & filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _showCommandPalette = MutableStateFlow(false)
    val showCommandPalette: StateFlow<Boolean> = _showCommandPalette.asStateFlow()

    private val _editingTask = MutableStateFlow<TaskItem?>(null)
    val editingTask: StateFlow<TaskItem?> = _editingTask.asStateFlow()

    private val _showCreateTaskSheet = MutableStateFlow(false)
    val showCreateTaskSheet: StateFlow<Boolean> = _showCreateTaskSheet.asStateFlow()

    private val _selectedProjectIdForNewTask = MutableStateFlow("")
    val selectedProjectIdForNewTask: StateFlow<String> = _selectedProjectIdForNewTask.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(currentUserId, initialDisplayName, initialEmail)
        }
    }

    fun selectWorkspace(workspaceId: String) {
        if (_selectedWorkspaceId.value == workspaceId) return
        _selectedWorkspaceId.value = workspaceId
        activitiesJob?.cancel()
        activitiesJob = viewModelScope.launch {
            repository.observeWorkspaceActivities(workspaceId, currentUserId)
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                }
                .collect { _activities.value = it }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCommandPaletteVisible(visible: Boolean) {
        _showCommandPalette.value = visible
    }

    fun openNewTaskSheet(defaultProjectId: String = "") {
        _selectedProjectIdForNewTask.value = defaultProjectId
        _editingTask.value = null
        _showCreateTaskSheet.value = true
    }

    fun openEditTaskSheet(task: TaskItem) {
        _editingTask.value = task
        _showCreateTaskSheet.value = true
    }

    fun closeTaskSheet() {
        _showCreateTaskSheet.value = false
        _editingTask.value = null
    }

    private fun notify(message: String) {
        _toastMessages.tryEmit(message)
    }

    // --- ONBOARDING & PROFILE ---
    fun completeOnboarding(
        displayName: String,
        roleTitle: String,
        dailyGoal: Long,
        includeStarterTemplates: Boolean
    ) {
        viewModelScope.launch {
            val result = repository.completeOnboarding(displayName, roleTitle, dailyGoal, includeStarterTemplates)
            if (result.isSuccess) notify("Workspace ready!")
            else notify("Couldn't save onboarding: ${result.exceptionOrNull()?.localizedMessage}")
        }
    }

    fun updateProfile(displayName: String, roleTitle: String, dailyGoal: Long) {
        viewModelScope.launch {
            val result = repository.updateProfile(displayName, roleTitle, dailyGoal)
            if (result.isSuccess) notify("Profile updated")
            else notify("Update failed: ${result.exceptionOrNull()?.localizedMessage}")
        }
    }

    // --- TASK ACTIONS ---
    fun saveTask(task: TaskItem) {
        viewModelScope.launch {
            val result = if (task.id.isBlank()) {
                repository.createTask(task).map { Unit }
            } else {
                repository.updateTask(task)
            }
            if (result.isSuccess) {
                closeTaskSheet()
                notify(if (task.id.isBlank()) "Task added to notebook" else "Task updated")
            } else {
                notify("Could not save task: ${result.exceptionOrNull()?.localizedMessage}")
            }
        }
    }

    fun duplicateTask(task: TaskItem) {
        viewModelScope.launch {
            val copy = task.copy(id = "", title = "${task.title} (copy)")
            val result = repository.createTask(copy)
            if (result.isSuccess) notify("Task duplicated")
        }
    }

    fun toggleTaskComplete(task: TaskItem) {
        val next = if (task.taskStatus == TaskStatus.COMPLETED) TaskStatus.TODO else TaskStatus.COMPLETED
        viewModelScope.launch {
            val res = repository.updateTaskStatus(task.id, next)
            if (res.isSuccess && next == TaskStatus.COMPLETED) {
                notify("Checked off \"${task.title}\"")
                repository.addNotification("Task completed", task.title, NotificationType.TASK)
            }
        }
    }

    fun moveTaskStatus(taskId: String, status: TaskStatus) {
        viewModelScope.launch {
            val res = repository.updateTaskStatus(taskId, status)
            if (res.isSuccess) notify("Moved to ${status.label}")
        }
    }

    fun archiveTask(taskId: String, archive: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleTaskArchived(taskId, archive)
            if (res.isSuccess) notify(if (archive) "Archived" else "Restored from archive")
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            val res = repository.deleteTask(taskId)
            if (res.isSuccess) notify("Task removed")
        }
    }

    fun addComment(task: TaskItem, text: String) {
        val author = (profileState.value as? UiState.Success)?.data?.displayName ?: initialDisplayName
        viewModelScope.launch {
            val res = repository.addCommentToTask(task, author, text)
            if (res.isSuccess) notify("Comment added")
        }
    }

    fun toggleSubtask(task: TaskItem, subtaskId: String) {
        val updatedSubs = task.subtasks.map { if (it.id == subtaskId) it.copy(done = !it.done) else it }
        viewModelScope.launch {
            repository.updateTask(task.copy(subtasks = updatedSubs))
        }
    }

    // --- PROJECT ACTIONS ---
    fun createProject(project: ProjectItem) {
        val owner = (profileState.value as? UiState.Success)?.data?.displayName ?: initialDisplayName
        viewModelScope.launch {
            val res = repository.createProject(project.copy(ownerName = owner, members = listOf(owner)))
            if (res.isSuccess) {
                notify("Project \"${project.name}\" created")
                repository.addNotification("New project", project.name, NotificationType.PROJECT)
            } else {
                notify("Could not create project")
            }
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            if (repository.deleteProject(projectId).isSuccess) notify("Project removed")
        }
    }

    // --- HABIT ACTIONS ---
    fun createHabit(habit: HabitItem) {
        viewModelScope.launch {
            if (repository.createHabit(habit).isSuccess) notify("Habit added")
        }
    }

    fun toggleHabitToday(habit: HabitItem) {
        viewModelScope.launch {
            val res = repository.toggleHabitToday(habit)
            if (res.isSuccess) {
                val nowDone = DateUtils.todayIso() !in habit.completedDates
                notify(if (nowDone) "Streak updated!" else "Unchecked for today")
            }
        }
    }

    fun deleteHabit(habitId: String) {
        viewModelScope.launch {
            if (repository.deleteHabit(habitId).isSuccess) notify("Habit deleted")
        }
    }

    // --- GOAL ACTIONS ---
    fun createGoal(goal: GoalItem) {
        viewModelScope.launch {
            if (repository.createGoal(goal).isSuccess) notify("Goal created")
        }
    }

    fun stepGoal(goal: GoalItem, delta: Long) {
        viewModelScope.launch {
            val next = (goal.currentValue + delta).coerceAtLeast(0L)
            if (repository.updateGoalProgress(goal, next).isSuccess && next >= goal.targetValue) {
                notify("Goal achieved: ${goal.title}!")
                repository.addNotification("Goal achieved", goal.title, NotificationType.GOAL)
            }
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            if (repository.deleteGoal(goalId).isSuccess) notify("Goal removed")
        }
    }

    // --- TIME BLOCKS ---
    fun createTimeBlock(block: TimeBlock) {
        viewModelScope.launch {
            if (repository.createTimeBlock(block).isSuccess) notify("Time block scheduled")
        }
    }

    fun deleteTimeBlock(blockId: String) {
        viewModelScope.launch {
            if (repository.deleteTimeBlock(blockId).isSuccess) notify("Block removed")
        }
    }

    // --- WORKSPACE ---
    fun createWorkspace(name: String, description: String) {
        viewModelScope.launch {
            val res = repository.createWorkspace(name, description, initialEmail)
            if (res.isSuccess) {
                res.getOrNull()?.let { selectWorkspace(it) }
                notify("Workspace created")
            } else {
                notify("Could not create workspace")
            }
        }
    }

    fun inviteCollaborator(workspace: TeamWorkspace, email: String) {
        viewModelScope.launch {
            val res = repository.inviteEmailToWorkspace(workspace, email)
            if (res.isSuccess) notify("Invited $email")
            else notify(res.exceptionOrNull()?.localizedMessage ?: "Invalid email")
        }
    }

    fun postTeamNote(workspace: TeamWorkspace, message: String) {
        val author = (profileState.value as? UiState.Success)?.data?.displayName ?: initialDisplayName
        viewModelScope.launch {
            if (repository.postWorkspaceActivity(workspace.id, workspace.memberUids, author, message).isSuccess) {
                notify("Posted to feed")
            }
        }
    }

    // --- NOTIFICATIONS ---
    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    // --- FOCUS MODE TIMER ---
    fun setFocusMode(mode: FocusModeType) {
        timerJob?.cancel()
        val secs = mode.defaultMinutes * 60
        _timerState.value = _timerState.value.copy(
            mode = mode,
            totalSeconds = secs,
            remainingSeconds = secs,
            isRunning = false
        )
    }

    fun linkFocusTask(taskId: String, title: String) {
        _timerState.value = _timerState.value.copy(linkedTaskId = taskId, linkedTaskTitle = title)
    }

    fun toggleFocusTimer() {
        val current = _timerState.value
        if (current.isRunning) {
            timerJob?.cancel()
            _timerState.value = current.copy(isRunning = false)
        } else {
            _timerState.value = current.copy(isRunning = true)
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (_timerState.value.remainingSeconds > 0 && _timerState.value.isRunning) {
                    delay(1000L)
                    _timerState.value = _timerState.value.copy(
                        remainingSeconds = (_timerState.value.remainingSeconds - 1).coerceAtLeast(0)
                    )
                }
                if (_timerState.value.remainingSeconds == 0 && _timerState.value.isRunning) {
                    val finished = _timerState.value
                    _timerState.value = finished.copy(
                        isRunning = false,
                        remainingSeconds = finished.totalSeconds
                    )
                    repository.logFocusSession(
                        taskId = finished.linkedTaskId,
                        taskTitle = finished.linkedTaskTitle,
                        durationMinutes = (finished.totalSeconds / 60).toLong().coerceAtLeast(1L),
                        mode = finished.mode
                    )
                    repository.addNotification(
                        title = "${finished.mode.label} complete",
                        message = "Logged ${finished.totalSeconds / 60}m session.",
                        type = NotificationType.FOCUS
                    )
                    notify("${finished.mode.label} complete! Logged.")
                }
            }
        }
    }

    fun resetFocusTimer() {
        timerJob?.cancel()
        val current = _timerState.value
        _timerState.value = current.copy(remainingSeconds = current.totalSeconds, isRunning = false)
    }

    fun logQuickFocusSession(minutes: Long) {
        val current = _timerState.value
        viewModelScope.launch {
            val res = repository.logFocusSession(
                taskId = current.linkedTaskId,
                taskTitle = current.linkedTaskTitle,
                durationMinutes = minutes,
                mode = current.mode
            )
            if (res.isSuccess) notify("Logged ${minutes}m focus session")
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        activitiesJob?.cancel()
    }

    companion object {
        fun computeStats(
            tasks: List<TaskItem>,
            projects: List<ProjectItem>,
            habits: List<HabitItem>,
            focusSessions: List<FocusSession>
        ): DashboardStats {
            val active = tasks.filter { !it.archived }
            val completed = active.count { it.taskStatus == TaskStatus.COMPLETED }
            val pending = active.size - completed
            val overdue = active.count {
                it.taskStatus != TaskStatus.COMPLETED && DateUtils.isOverdue(it.dueDateEpoch)
            }
            val rate = if (active.isEmpty()) 0f else completed.toFloat() / active.size.toFloat()
            val activeProjects = projects.count { it.projectStatus.name == "ACTIVE" }
            val todayIso = DateUtils.todayIso()
            val focusToday = focusSessions
                .filter {
                    it.modeType == FocusModeType.FOCUS &&
                        (it.createdAt?.toDate()?.time?.let { t -> DateUtils.isoFromEpoch(t) == todayIso } ?: true)
                }
                .sumOf { it.durationMinutes.toInt() }
            val habitsDone = habits.count { todayIso in it.completedDates }

            return DashboardStats(
                totalTasks = active.size,
                completedTasks = completed,
                pendingTasks = pending,
                overdueTasks = overdue,
                completionRate = rate,
                activeProjects = activeProjects,
                focusMinutesToday = focusToday,
                habitsDoneToday = habitsDone,
                totalHabits = habits.size,
                highPriorityCount = active.count { it.taskPriority == TaskPriority.HIGH },
                urgentCount = active.count { it.taskPriority == TaskPriority.URGENT },
                mediumCount = active.count { it.taskPriority == TaskPriority.MEDIUM },
                lowCount = active.count { it.taskPriority == TaskPriority.LOW }
            )
        }
    }
}
