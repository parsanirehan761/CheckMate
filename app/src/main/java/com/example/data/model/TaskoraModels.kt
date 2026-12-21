package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TaskStatus(val label: String) {
    BACKLOG("Backlog"),
    TODO("To Do"),
    IN_PROGRESS("In Progress"),
    IN_REVIEW("In Review"),
    COMPLETED("Completed");

    companion object {
        fun safeFrom(raw: String?): TaskStatus =
            entries.firstOrNull { it.name == raw } ?: TODO
    }
}

enum class TaskPriority(val label: String, val weight: Int) {
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3),
    URGENT("Urgent", 4);

    companion object {
        fun safeFrom(raw: String?): TaskPriority =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class RecurrenceRule(val label: String) {
    NONE("None"),
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly");

    companion object {
        fun safeFrom(raw: String?): RecurrenceRule =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class ProjectStatus(val label: String) {
    ACTIVE("Active"),
    ON_HOLD("On Hold"),
    COMPLETED("Completed"),
    ARCHIVED("Archived");

    companion object {
        fun safeFrom(raw: String?): ProjectStatus =
            entries.firstOrNull { it.name == raw } ?: ACTIVE
    }
}

enum class HabitFrequency(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly");

    companion object {
        fun safeFrom(raw: String?): HabitFrequency =
            entries.firstOrNull { it.name == raw } ?: DAILY
    }
}

enum class GoalStatus(val label: String) {
    ACTIVE("Active"),
    ACHIEVED("Achieved"),
    PAUSED("Paused");

    companion object {
        fun safeFrom(raw: String?): GoalStatus =
            entries.firstOrNull { it.name == raw } ?: ACTIVE
    }
}

enum class FocusModeType(val label: String, val defaultMinutes: Int) {
    FOCUS("Deep Focus", 25),
    SHORT_BREAK("Short Break", 5),
    LONG_BREAK("Long Break", 15);

    companion object {
        fun safeFrom(raw: String?): FocusModeType =
            entries.firstOrNull { it.name == raw } ?: FOCUS
    }
}

enum class NotificationType(val label: String) {
    TASK("Task"),
    PROJECT("Project"),
    HABIT("Habit"),
    GOAL("Goal"),
    FOCUS("Focus"),
    TEAM("Team");

    companion object {
        fun safeFrom(raw: String?): NotificationType =
            entries.firstOrNull { it.name == raw } ?: TASK
    }
}

enum class WorkspaceRole(val label: String) {
    OWNER("Owner"),
    ADMIN("Admin"),
    MANAGER("Manager"),
    MEMBER("Member"),
    GUEST("Guest");

    companion object {
        fun safeFrom(raw: String?): WorkspaceRole =
            entries.firstOrNull { it.name == raw } ?: MEMBER
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val roleTitle: String = "Product Designer",
    val dailyGoalCount: Long = 5L,
    val onboardingDone: Boolean = false,
    val streakCount: Long = 0L,
    val lastActiveDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SubtaskEntry(
    val id: String = "",
    val title: String = "",
    val done: Boolean = false
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "title" to title,
        "done" to done
    )
}

@Keep
@IgnoreExtraProperties
data class CommentEntry(
    val id: String = "",
    val author: String = "",
    val text: String = "",
    val createdEpoch: Long = 0L
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "author" to author,
        "text" to text,
        "createdEpoch" to createdEpoch
    )
}

@Keep
@IgnoreExtraProperties
data class TaskItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val status: String = TaskStatus.TODO.name,
    val priority: String = TaskPriority.MEDIUM.name,
    val category: String = "General",
    val projectId: String = "",
    val dueDateEpoch: Long = 0L,
    val startDateEpoch: Long = 0L,
    val estimatedMinutes: Long = 30L,
    val actualMinutes: Long = 0L,
    val labels: List<String> = emptyList(),
    val subtasks: List<SubtaskEntry> = emptyList(),
    val comments: List<CommentEntry> = emptyList(),
    val recurring: String = RecurrenceRule.NONE.name,
    val assigneeName: String = "",
    val archived: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val taskStatus: TaskStatus get() = TaskStatus.safeFrom(status)
    val taskPriority: TaskPriority get() = TaskPriority.safeFrom(priority)
    val recurrence: RecurrenceRule get() = RecurrenceRule.safeFrom(recurring)
    val completedSubtasks: Int get() = subtasks.count { it.done }
    val subtaskProgress: Float
        get() = if (subtasks.isEmpty()) (if (taskStatus == TaskStatus.COMPLETED) 1f else 0f)
        else completedSubtasks.toFloat() / subtasks.size.toFloat()
}

@Keep
@IgnoreExtraProperties
data class ProjectItem(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val colorHex: String = "#486B94",
    val iconKey: String = "blueprint",
    val status: String = ProjectStatus.ACTIVE.name,
    val priority: String = TaskPriority.MEDIUM.name,
    val startDateEpoch: Long = 0L,
    val endDateEpoch: Long = 0L,
    val ownerName: String = "",
    val members: List<String> = emptyList(),
    val milestones: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val projectStatus: ProjectStatus get() = ProjectStatus.safeFrom(status)
    val projectPriority: TaskPriority get() = TaskPriority.safeFrom(priority)
}

@Keep
@IgnoreExtraProperties
data class HabitItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val frequency: String = HabitFrequency.DAILY.name,
    val targetPerPeriod: Long = 1L,
    val streakCount: Long = 0L,
    val bestStreak: Long = 0L,
    val colorHex: String = "#78977C",
    val completedDates: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val habitFrequency: HabitFrequency get() = HabitFrequency.safeFrom(frequency)
}

@Keep
@IgnoreExtraProperties
data class GoalItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val targetValue: Long = 100L,
    val currentValue: Long = 0L,
    val unit: String = "units",
    val dueDateEpoch: Long = 0L,
    val colorHex: String = "#D58A4B",
    val status: String = GoalStatus.ACTIVE.name,
    val milestones: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val goalStatus: GoalStatus get() = GoalStatus.safeFrom(status)
    val progressFraction: Float
        get() = if (targetValue <= 0L) 0f else (currentValue.toFloat() / targetValue.toFloat()).coerceIn(0f, 1f)
}

@Keep
@IgnoreExtraProperties
data class FocusSession(
    @DocumentId val id: String = "",
    val taskId: String = "",
    val taskTitle: String = "",
    val durationMinutes: Long = 25L,
    val mode: String = FocusModeType.FOCUS.name,
    val completed: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val modeType: FocusModeType get() = FocusModeType.safeFrom(mode)
}

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = NotificationType.TASK.name,
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val notificationType: NotificationType get() = NotificationType.safeFrom(type)
}

@Keep
@IgnoreExtraProperties
data class TimeBlock(
    @DocumentId val id: String = "",
    val title: String = "",
    val dateIso: String = "",
    val startHour: Long = 9L,
    val startMinute: Long = 0L,
    val durationMinutes: Long = 60L,
    val colorHex: String = "#486B94",
    val taskId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TeamWorkspace(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val memberEmails: List<String> = emptyList(),
    val memberRoles: Map<String, String> = emptyMap(),
    val inviteCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkspaceActivity(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val action: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
