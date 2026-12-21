package com.example.data

import com.example.data.model.CommentEntry
import com.example.data.model.FocusModeType
import com.example.data.model.FocusSession
import com.example.data.model.GoalItem
import com.example.data.model.GoalStatus
import com.example.data.model.HabitFrequency
import com.example.data.model.HabitItem
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationType
import com.example.data.model.ProjectItem
import com.example.data.model.ProjectStatus
import com.example.data.model.RecurrenceRule
import com.example.data.model.SubtaskEntry
import com.example.data.model.TaskItem
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.data.model.TeamWorkspace
import com.example.data.model.TimeBlock
import com.example.data.model.UserProfile
import com.example.data.model.WorkspaceActivity
import com.example.data.model.WorkspaceRole
import com.example.util.DateUtils
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Single authoritative Cloud Firestore repository for CheckMate.
 * Always receives a FirebaseFirestore instance configured with R.string.firestore_database_id.
 */
class TaskoraRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)
    private fun tasksCol(uid: String) = userDoc(uid).collection("tasks")
    private fun projectsCol(uid: String) = userDoc(uid).collection("projects")
    private fun habitsCol(uid: String) = userDoc(uid).collection("habits")
    private fun goalsCol(uid: String) = userDoc(uid).collection("goals")
    private fun focusCol(uid: String) = userDoc(uid).collection("focusSessions")
    private fun notificationsCol(uid: String) = userDoc(uid).collection("notifications")
    private fun timeBlocksCol(uid: String) = userDoc(uid).collection("timeBlocks")
    private fun workspacesCol() = db.collection("workspaces")

    // --- Helper for safe real-time flow error logging ---
    private fun <T> Flow<T>.logAndRethrow(uid: String, op: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val ex = firestoreError ?: (error as? Exception)
            if (ex != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(ex, op, path)
            }
            throw error
        }

    // --- REAL-TIME STREAMS ---
    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            userDoc(userId).snapshots()
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(userId, OperationType.GET, path)
        )
    }

    fun observeTasks(userId: String): Flow<List<TaskItem>> = flow {
        val path = "users/$userId/tasks"
        emitAll(
            tasksCol(userId).snapshots()
                .map { snap ->
                    snap.toObjects(TaskItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeProjects(userId: String): Flow<List<ProjectItem>> = flow {
        val path = "users/$userId/projects"
        emitAll(
            projectsCol(userId).snapshots()
                .map { snap ->
                    snap.toObjects(ProjectItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeHabits(userId: String): Flow<List<HabitItem>> = flow {
        val path = "users/$userId/habits"
        emitAll(
            habitsCol(userId).snapshots()
                .map { snap ->
                    snap.toObjects(HabitItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.streakCount }
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeGoals(userId: String): Flow<List<GoalItem>> = flow {
        val path = "users/$userId/goals"
        emitAll(
            goalsCol(userId).snapshots()
                .map { snap ->
                    snap.toObjects(GoalItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeFocusSessions(userId: String): Flow<List<FocusSession>> = flow {
        val path = "users/$userId/focusSessions"
        emitAll(
            focusCol(userId).snapshots()
                .map { snap ->
                    snap.toObjects(FocusSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeNotifications(userId: String): Flow<List<NotificationItem>> = flow {
        val path = "users/$userId/notifications"
        emitAll(
            notificationsCol(userId).snapshots()
                .map { snap ->
                    snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeTimeBlocks(userId: String): Flow<List<TimeBlock>> = flow {
        val path = "users/$userId/timeBlocks"
        emitAll(
            timeBlocksCol(userId).snapshots()
                .map { snap ->
                    snap.toObjects(TimeBlock::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy({ it.dateIso }, { it.startHour }, { it.startMinute }))
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeWorkspaces(userId: String): Flow<List<TeamWorkspace>> = flow {
        val path = "workspaces"
        emitAll(
            workspacesCol()
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TeamWorkspace::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeWorkspaceActivities(workspaceId: String, userId: String): Flow<List<WorkspaceActivity>> = flow {
        val path = "workspaces/$workspaceId/activities"
        emitAll(
            workspacesCol().document(workspaceId).collection("activities")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WorkspaceActivity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    // --- PROFILE & ONBOARDING ---
    suspend fun ensureProfileExists(
        userId: String,
        displayName: String,
        email: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Session mismatch" }
            val ref = userDoc(uid)
            val existing = ref.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifBlank { "Designer" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to email.take(160),
                    "roleTitle" to "Product Designer",
                    "dailyGoalCount" to 5L,
                    "onboardingDone" to false,
                    "streakCount" to 1L,
                    "lastActiveDate" to DateUtils.todayIso(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun completeOnboarding(
        displayName: String,
        roleTitle: String,
        dailyGoalCount: Long,
        includeStarterTemplates: Boolean
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val ref = userDoc(uid)
            val safeName = displayName.trim().ifBlank { "Designer" }.take(80)
            val safeRole = roleTitle.trim().ifBlank { "Creator" }.take(80)
            val safeGoal = dailyGoalCount.coerceIn(1L, 50L)

            ref.update(
                mapOf(
                    "displayName" to safeName,
                    "roleTitle" to safeRole,
                    "dailyGoalCount" to safeGoal,
                    "onboardingDone" to true,
                    "lastActiveDate" to DateUtils.todayIso(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (includeStarterTemplates) {
                seedStarterWorkspace(uid, safeName)
            }
            addNotification(
                title = "Notebook ready",
                message = "Welcome to CheckMate, $safeName! Your productivity workspace is synced.",
                type = NotificationType.TASK
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(displayName: String, roleTitle: String, dailyGoalCount: Long): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            userDoc(uid).update(
                mapOf(
                    "displayName" to displayName.trim().ifBlank { "Designer" }.take(80),
                    "roleTitle" to roleTitle.trim().ifBlank { "Creator" }.take(80),
                    "dailyGoalCount" to dailyGoalCount.coerceIn(1L, 50L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- TASK CRUD ---
    suspend fun createTask(task: TaskItem): Result<String> {
        var path = "users/unknown/tasks"
        return try {
            val uid = requireUserId()
            val ref = tasksCol(uid).document()
            path = ref.path
            val safeTitle = task.title.trim().take(200)
            require(safeTitle.isNotEmpty()) { "Task title is required" }

            val payload = mapOf(
                "title" to safeTitle,
                "description" to task.description.trim().take(2000),
                "status" to task.taskStatus.name,
                "priority" to task.taskPriority.name,
                "category" to task.category.trim().ifBlank { "General" }.take(40),
                "projectId" to task.projectId.take(128),
                "dueDateEpoch" to task.dueDateEpoch.coerceAtLeast(0L),
                "startDateEpoch" to task.startDateEpoch.coerceAtLeast(0L),
                "estimatedMinutes" to task.estimatedMinutes.coerceIn(0L, 10000L),
                "actualMinutes" to task.actualMinutes.coerceIn(0L, 10000L),
                "labels" to task.labels.map { it.trim().take(24) }.filter { it.isNotEmpty() }.take(10),
                "subtasks" to task.subtasks.take(25).map { it.toMap() },
                "comments" to task.comments.take(30).map { it.toMap() },
                "recurring" to task.recurrence.name,
                "assigneeName" to task.assigneeName.trim().take(80),
                "archived" to task.archived,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTask(task: TaskItem): Result<Unit> {
        var path = "users/unknown/tasks/${task.id}"
        return try {
            val uid = requireUserId()
            require(task.id.isNotBlank()) { "Task ID required" }
            val ref = tasksCol(uid).document(task.id)
            path = ref.path
            val safeTitle = task.title.trim().take(200)
            require(safeTitle.isNotEmpty()) { "Task title is required" }

            ref.update(
                mapOf(
                    "title" to safeTitle,
                    "description" to task.description.trim().take(2000),
                    "status" to task.taskStatus.name,
                    "priority" to task.taskPriority.name,
                    "category" to task.category.trim().ifBlank { "General" }.take(40),
                    "projectId" to task.projectId.take(128),
                    "dueDateEpoch" to task.dueDateEpoch.coerceAtLeast(0L),
                    "startDateEpoch" to task.startDateEpoch.coerceAtLeast(0L),
                    "estimatedMinutes" to task.estimatedMinutes.coerceIn(0L, 10000L),
                    "actualMinutes" to task.actualMinutes.coerceIn(0L, 10000L),
                    "labels" to task.labels.map { it.trim().take(24) }.filter { it.isNotEmpty() }.take(10),
                    "subtasks" to task.subtasks.take(25).map { it.toMap() },
                    "comments" to task.comments.take(30).map { it.toMap() },
                    "recurring" to task.recurrence.name,
                    "assigneeName" to task.assigneeName.trim().take(80),
                    "archived" to task.archived,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTaskStatus(taskId: String, status: TaskStatus): Result<Unit> {
        var path = "users/unknown/tasks/$taskId"
        return try {
            val uid = requireUserId()
            val ref = tasksCol(uid).document(taskId)
            path = ref.path
            ref.update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleTaskArchived(taskId: String, archived: Boolean): Result<Unit> {
        var path = "users/unknown/tasks/$taskId"
        return try {
            val uid = requireUserId()
            val ref = tasksCol(uid).document(taskId)
            path = ref.path
            ref.update(
                mapOf(
                    "archived" to archived,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        var path = "users/unknown/tasks/$taskId"
        return try {
            val uid = requireUserId()
            val ref = tasksCol(uid).document(taskId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addCommentToTask(task: TaskItem, author: String, text: String): Result<Unit> {
        val cleaned = text.trim().take(400)
        if (cleaned.isEmpty()) return Result.failure(IllegalArgumentException("Empty comment"))
        val updated = task.comments + CommentEntry(
            id = UUID.randomUUID().toString().take(8),
            author = author.ifBlank { "Me" }.take(60),
            text = cleaned,
            createdEpoch = System.currentTimeMillis()
        )
        return updateTask(task.copy(comments = updated.takeLast(30)))
    }

    // --- PROJECT CRUD ---
    suspend fun createProject(project: ProjectItem): Result<String> {
        var path = "users/unknown/projects"
        return try {
            val uid = requireUserId()
            val ref = projectsCol(uid).document()
            path = ref.path
            val safeName = project.name.trim().take(120)
            require(safeName.isNotEmpty()) { "Project name required" }

            ref.set(
                mapOf(
                    "name" to safeName,
                    "description" to project.description.trim().take(1000),
                    "colorHex" to project.colorHex.ifBlank { "#486B94" }.take(9),
                    "iconKey" to project.iconKey.ifBlank { "blueprint" }.take(32),
                    "status" to project.projectStatus.name,
                    "priority" to project.projectPriority.name,
                    "startDateEpoch" to project.startDateEpoch.coerceAtLeast(0L),
                    "endDateEpoch" to project.endDateEpoch.coerceAtLeast(0L),
                    "ownerName" to project.ownerName.trim().take(80),
                    "members" to project.members.take(20),
                    "milestones" to project.milestones.take(15),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProject(projectId: String): Result<Unit> {
        var path = "users/unknown/projects/$projectId"
        return try {
            val uid = requireUserId()
            val ref = projectsCol(uid).document(projectId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- HABIT CRUD ---
    suspend fun createHabit(habit: HabitItem): Result<String> {
        var path = "users/unknown/habits"
        return try {
            val uid = requireUserId()
            val ref = habitsCol(uid).document()
            path = ref.path
            val safeTitle = habit.title.trim().take(100)
            require(safeTitle.isNotEmpty()) { "Habit title required" }

            ref.set(
                mapOf(
                    "title" to safeTitle,
                    "description" to habit.description.trim().take(300),
                    "frequency" to habit.habitFrequency.name,
                    "targetPerPeriod" to habit.targetPerPeriod.coerceIn(1L, 31L),
                    "streakCount" to habit.streakCount.coerceIn(0L, 10000L),
                    "bestStreak" to habit.bestStreak.coerceIn(0L, 10000L),
                    "colorHex" to habit.colorHex.ifBlank { "#78977C" }.take(9),
                    "completedDates" to habit.completedDates.take(366),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleHabitToday(habit: HabitItem): Result<Unit> {
        var path = "users/unknown/habits/${habit.id}"
        return try {
            val uid = requireUserId()
            val ref = habitsCol(uid).document(habit.id)
            path = ref.path
            val today = DateUtils.todayIso()
            val updatedDates = if (today in habit.completedDates) {
                habit.completedDates.filter { it != today }
            } else {
                (habit.completedDates + today).distinct().takeLast(366)
            }
            val streak = calculateStreak(updatedDates)
            val best = maxOf(habit.bestStreak, streak)
            ref.update(
                mapOf(
                    "completedDates" to updatedDates,
                    "streakCount" to streak,
                    "bestStreak" to best,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteHabit(habitId: String): Result<Unit> {
        var path = "users/unknown/habits/$habitId"
        return try {
            val uid = requireUserId()
            val ref = habitsCol(uid).document(habitId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun calculateStreak(dates: List<String>): Long {
        if (dates.isEmpty()) return 0L
        val set = dates.toSet()
        var streak = 0L
        var offset = 0
        val todayStart = DateUtils.startOfTodayEpoch()
        // If today is not yet completed, allow streak from yesterday
        if (DateUtils.todayIso() !in set) offset = 1
        while (offset < 366) {
            val iso = DateUtils.isoFromEpoch(todayStart - offset * DateUtils.DAY_MILLIS)
            if (iso in set) {
                streak++
                offset++
            } else break
        }
        return streak
    }

    // --- GOAL CRUD ---
    suspend fun createGoal(goal: GoalItem): Result<String> {
        var path = "users/unknown/goals"
        return try {
            val uid = requireUserId()
            val ref = goalsCol(uid).document()
            path = ref.path
            val safeTitle = goal.title.trim().take(120)
            require(safeTitle.isNotEmpty()) { "Goal title required" }

            ref.set(
                mapOf(
                    "title" to safeTitle,
                    "description" to goal.description.trim().take(600),
                    "targetValue" to goal.targetValue.coerceIn(1L, 1_000_000L),
                    "currentValue" to goal.currentValue.coerceIn(0L, 1_000_000L),
                    "unit" to goal.unit.trim().ifBlank { "units" }.take(30),
                    "dueDateEpoch" to goal.dueDateEpoch.coerceAtLeast(0L),
                    "colorHex" to goal.colorHex.ifBlank { "#D58A4B" }.take(9),
                    "status" to goal.goalStatus.name,
                    "milestones" to goal.milestones.take(15),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateGoalProgress(goal: GoalItem, newValue: Long): Result<Unit> {
        var path = "users/unknown/goals/${goal.id}"
        return try {
            val uid = requireUserId()
            val ref = goalsCol(uid).document(goal.id)
            path = ref.path
            val clamped = newValue.coerceIn(0L, 1_000_000L)
            val newStatus = if (clamped >= goal.targetValue) GoalStatus.ACHIEVED.name else GoalStatus.ACTIVE.name
            ref.update(
                mapOf(
                    "currentValue" to clamped,
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGoal(goalId: String): Result<Unit> {
        var path = "users/unknown/goals/$goalId"
        return try {
            val uid = requireUserId()
            val ref = goalsCol(uid).document(goalId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- FOCUS SESSIONS ---
    suspend fun logFocusSession(
        taskId: String,
        taskTitle: String,
        durationMinutes: Long,
        mode: FocusModeType
    ): Result<Unit> {
        var path = "users/unknown/focusSessions"
        return try {
            val uid = requireUserId()
            val ref = focusCol(uid).document()
            path = ref.path
            ref.set(
                mapOf(
                    "taskId" to taskId.take(128),
                    "taskTitle" to taskTitle.take(200),
                    "durationMinutes" to durationMinutes.coerceIn(1L, 240L),
                    "mode" to mode.name,
                    "completed" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            // Also increment actualMinutes on the linked task if present
            if (taskId.isNotBlank() && mode == FocusModeType.FOCUS) {
                tasksCol(uid).document(taskId).update(
                    mapOf(
                        "actualMinutes" to FieldValue.increment(durationMinutes),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- NOTIFICATIONS ---
    suspend fun addNotification(
        title: String,
        message: String,
        type: NotificationType
    ): Result<Unit> {
        var path = "users/unknown/notifications"
        return try {
            val uid = requireUserId()
            val ref = notificationsCol(uid).document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to title.trim().take(120),
                    "message" to message.trim().take(400),
                    "type" to type.name,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        var path = "users/unknown/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val ref = notificationsCol(uid).document(notificationId)
            path = ref.path
            ref.update(
                mapOf(
                    "read" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- TIME BLOCKS ---
    suspend fun createTimeBlock(block: TimeBlock): Result<Unit> {
        var path = "users/unknown/timeBlocks"
        return try {
            val uid = requireUserId()
            val ref = timeBlocksCol(uid).document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to block.title.trim().take(120),
                    "dateIso" to block.dateIso.ifBlank { DateUtils.todayIso() }.take(12),
                    "startHour" to block.startHour.coerceIn(0L, 23L),
                    "startMinute" to block.startMinute.coerceIn(0L, 59L),
                    "durationMinutes" to block.durationMinutes.coerceIn(15L, 480L),
                    "colorHex" to block.colorHex.ifBlank { "#486B94" }.take(9),
                    "taskId" to block.taskId.take(128),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTimeBlock(blockId: String): Result<Unit> {
        var path = "users/unknown/timeBlocks/$blockId"
        return try {
            val uid = requireUserId()
            val ref = timeBlocksCol(uid).document(blockId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- WORKSPACES & TEAM COLLABORATION ---
    suspend fun createWorkspace(
        name: String,
        description: String,
        ownerEmail: String
    ): Result<String> {
        var path = "workspaces"
        return try {
            val uid = requireUserId()
            val ref = workspacesCol().document()
            path = ref.path
            val code = "TSK-" + UUID.randomUUID().toString().take(4).uppercase()
            ref.set(
                mapOf(
                    "name" to name.trim().take(100),
                    "description" to description.trim().take(500),
                    "ownerId" to uid,
                    "memberUids" to listOf(uid),
                    "memberEmails" to listOf(ownerEmail.ifBlank { "owner@checkmate.app" }.take(160)),
                    "memberRoles" to mapOf(uid to WorkspaceRole.OWNER.name),
                    "inviteCode" to code,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            postWorkspaceActivity(
                workspaceId = ref.id,
                memberUids = listOf(uid),
                authorName = auth.currentUser?.displayName ?: "Owner",
                action = "Created workspace \"$name\""
            )
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun inviteEmailToWorkspace(workspace: TeamWorkspace, email: String): Result<Unit> {
        val cleaned = email.trim().lowercase()
        if (!cleaned.contains("@")) return Result.failure(IllegalArgumentException("Enter a valid email"))
        var path = "workspaces/${workspace.id}"
        return try {
            val uid = requireUserId()
            val ref = workspacesCol().document(workspace.id)
            path = ref.path
            val updatedEmails = (workspace.memberEmails + cleaned).distinct().take(25)
            ref.update(
                mapOf(
                    "memberEmails" to updatedEmails,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            postWorkspaceActivity(
                workspaceId = workspace.id,
                memberUids = workspace.memberUids,
                authorName = auth.currentUser?.displayName ?: "Owner",
                action = "Added collaborator $cleaned to invite list"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun postWorkspaceActivity(
        workspaceId: String,
        memberUids: List<String>,
        authorName: String,
        action: String
    ): Result<Unit> {
        var path = "workspaces/$workspaceId/activities"
        return try {
            val uid = requireUserId()
            val ref = workspacesCol().document(workspaceId).collection("activities").document()
            path = ref.path
            ref.set(
                mapOf(
                    "authorUid" to uid,
                    "authorName" to authorName.trim().ifBlank { "Member" }.take(80),
                    "action" to action.trim().take(300),
                    "memberUids" to memberUids.ifEmpty { listOf(uid) }.take(25),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- STARTER BLUEPRINT SEED (Optional, user-triggered during onboarding) ---
    private suspend fun seedStarterWorkspace(uid: String, displayName: String) {
        val today = DateUtils.startOfTodayEpoch()
        val proj1 = createProject(
            ProjectItem(
                name = "Brand Refresh 2027",
                description = "Typography, wireframe design system, and launch assets.",
                colorHex = "#486B94",
                iconKey = "blueprint",
                status = ProjectStatus.ACTIVE.name,
                priority = TaskPriority.HIGH.name,
                startDateEpoch = today - 3 * DateUtils.DAY_MILLIS,
                endDateEpoch = today + 21 * DateUtils.DAY_MILLIS,
                ownerName = displayName,
                members = listOf(displayName),
                milestones = listOf("Wireframe Audit", "Design Tokens", "QA & Launch")
            )
        ).getOrNull() ?: ""

        val proj2 = createProject(
            ProjectItem(
                name = "Mobile App v2.0",
                description = "Focus timer polish, Kanban gestures, and analytics view.",
                colorHex = "#78977C",
                iconKey = "grid",
                status = ProjectStatus.ACTIVE.name,
                priority = TaskPriority.MEDIUM.name,
                startDateEpoch = today,
                endDateEpoch = today + 30 * DateUtils.DAY_MILLIS,
                ownerName = displayName,
                members = listOf(displayName),
                milestones = listOf("Alpha Prototype", "User Testing", "Store Release")
            )
        ).getOrNull() ?: ""

        val starterTasks = listOf(
            TaskItem(
                title = "Audit wireframe spacing grid",
                description = "Verify 8dp rhythm across dashboard cards and mobile nav.",
                status = TaskStatus.IN_PROGRESS.name,
                priority = TaskPriority.HIGH.name,
                category = "Design",
                projectId = proj1,
                dueDateEpoch = today + 12 * 3600_000L,
                startDateEpoch = today,
                estimatedMinutes = 45,
                actualMinutes = 20,
                labels = listOf("ux", "grid"),
                subtasks = listOf(
                    SubtaskEntry("s1", "Measure card padding", true),
                    SubtaskEntry("s2", "Tune header scale", false)
                ),
                assigneeName = displayName
            ),
            TaskItem(
                title = "Draft Q1 product roadmap",
                description = "Outline top 3 milestones for the studio launch.",
                status = TaskStatus.TODO.name,
                priority = TaskPriority.URGENT.name,
                category = "Strategy",
                projectId = proj1,
                dueDateEpoch = today + 15 * 3600_000L,
                startDateEpoch = today,
                estimatedMinutes = 60,
                labels = listOf("roadmap"),
                assigneeName = displayName
            ),
            TaskItem(
                title = "Polish Pomodoro sound cues",
                description = "Check gentle chime timings for focus breaks.",
                status = TaskStatus.IN_REVIEW.name,
                priority = TaskPriority.MEDIUM.name,
                category = "Product",
                projectId = proj2,
                dueDateEpoch = today + 2 * DateUtils.DAY_MILLIS,
                startDateEpoch = today,
                estimatedMinutes = 30,
                labels = listOf("focus"),
                assigneeName = displayName
            ),
            TaskItem(
                title = "Capture ideas for notebook templates",
                description = "Brainstorm weekly review and sprint planning layouts.",
                status = TaskStatus.BACKLOG.name,
                priority = TaskPriority.LOW.name,
                category = "Inbox",
                projectId = "",
                dueDateEpoch = 0L,
                estimatedMinutes = 25,
                labels = listOf("ideas"),
                assigneeName = displayName
            ),
            TaskItem(
                title = "Configure graph-paper color tokens",
                description = "Finalized Light Paper and Dark Draft surface palettes.",
                status = TaskStatus.COMPLETED.name,
                priority = TaskPriority.HIGH.name,
                category = "Design",
                projectId = proj1,
                dueDateEpoch = today - DateUtils.DAY_MILLIS,
                startDateEpoch = today - 2 * DateUtils.DAY_MILLIS,
                estimatedMinutes = 40,
                actualMinutes = 40,
                labels = listOf("tokens"),
                subtasks = listOf(
                    SubtaskEntry("s1", "Light cream contrast", true),
                    SubtaskEntry("s2", "Dark slate ink check", true)
                ),
                assigneeName = displayName
            )
        )
        starterTasks.forEach { createTask(it) }

        createHabit(
            HabitItem(
                title = "Morning plan sketch",
                description = "Write top 3 priorities before opening messages.",
                frequency = HabitFrequency.DAILY.name,
                targetPerPeriod = 1,
                streakCount = 1,
                bestStreak = 1,
                colorHex = "#486B94",
                completedDates = listOf(DateUtils.todayIso())
            )
        )
        createHabit(
            HabitItem(
                title = "Deep focus block (25m)",
                description = "Complete one distraction-free Pomodoro sprint.",
                frequency = HabitFrequency.DAILY.name,
                targetPerPeriod = 1,
                streakCount = 0,
                bestStreak = 0,
                colorHex = "#D58A4B",
                completedDates = emptyList()
            )
        )
        createGoal(
            GoalItem(
                title = "Ship Brand Refresh v2",
                description = "Complete all core wireframe deliverables and tokens.",
                targetValue = 10,
                currentValue = 4,
                unit = "tasks",
                dueDateEpoch = today + 21 * DateUtils.DAY_MILLIS,
                colorHex = "#486B94",
                status = GoalStatus.ACTIVE.name,
                milestones = listOf("Palette locked", "Core screens", "Handoff")
            )
        )
        createTimeBlock(
            TimeBlock(
                title = "Morning wireframe review",
                dateIso = DateUtils.todayIso(),
                startHour = 9,
                startMinute = 30,
                durationMinutes = 60,
                colorHex = "#486B94"
            )
        )
        createTimeBlock(
            TimeBlock(
                title = "Deep work: roadmap draft",
                dateIso = DateUtils.todayIso(),
                startHour = 13,
                startMinute = 0,
                durationMinutes = 90,
                colorHex = "#D58A4B"
            )
        )
    }
}
