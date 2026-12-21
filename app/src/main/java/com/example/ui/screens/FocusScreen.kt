package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FocusModeType
import com.example.data.model.FocusSession
import com.example.data.model.TaskItem
import com.example.data.model.TaskStatus
import com.example.ui.components.AnnotationNote
import com.example.ui.components.PaperPanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.SketchButton
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchOutlinedButton
import com.example.ui.theme.TaskoraTextStyles
import com.example.ui.theme.TaskoraTheme
import com.example.viewmodel.FocusTimerState

@Composable
fun FocusScreen(
    timerState: FocusTimerState,
    tasks: List<TaskItem>,
    sessions: List<FocusSession>,
    onSelectMode: (FocusModeType) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onLinkTask: (String, String) -> Unit,
    onLogQuickSession: (Long) -> Unit
) {
    val activeTasks = tasks.filter { !it.archived && it.taskStatus != TaskStatus.COMPLETED }
    val minutes = timerState.remainingSeconds / 60
    val seconds = timerState.remainingSeconds % 60
    val progress = if (timerState.totalSeconds <= 0) 0f
    else (timerState.totalSeconds - timerState.remainingSeconds).toFloat() / timerState.totalSeconds.toFloat()

    val modeAccent = when (timerState.mode) {
        FocusModeType.FOCUS -> TaskoraTheme.colors.accentBlue
        FocusModeType.SHORT_BREAK -> TaskoraTheme.colors.accentGreen
        FocusModeType.LONG_BREAK -> TaskoraTheme.colors.accentOrange
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                indexLabel = "FOCUS MODE",
                title = "Focus. Execute. Complete.",
                annotation = "one move at a time"
            )
        }

        // Mode Switcher
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FocusModeType.entries.forEach { mode ->
                    val sel = timerState.mode == mode
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectMode(mode) },
                        shape = RoundedCornerShape(6.dp),
                        color = if (sel) modeAccent else TaskoraTheme.colors.paperSurface,
                        border = BorderStroke(1.2.dp, if (sel) TaskoraTheme.colors.inkPrimary else TaskoraTheme.colors.sketchBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                mode.label.uppercase(),
                                style = TaskoraTextStyles.TechnicalTag,
                                color = if (sel) MaterialTheme.colorScheme.onPrimary else TaskoraTheme.colors.inkPrimary,
                                maxLines = 1
                            )
                            Text(
                                "${mode.defaultMinutes}m",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (sel) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else TaskoraTheme.colors.inkSecondary
                            )
                        }
                    }
                }
            }
        }

        // Central Hourglass Dial
        item {
            SketchCard(modifier = Modifier.fillMaxWidth(), showCornerTicks = true, contentPadding = PaddingValues(20.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val trackColor = TaskoraTheme.colors.gridLine
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(210.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_focus_zen),
                            contentDescription = "Architectural focus hourglass",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(170.dp)
                                .clip(RoundedCornerShape(85.dp)),
                            alpha = 0.35f
                        )
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(10.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = modeAccent,
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                style = Stroke(10.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = String.format("%02d:%02d", minutes, seconds),
                                style = MaterialTheme.typography.displayLarge,
                                color = TaskoraTheme.colors.inkPrimary
                            )
                            Text(
                                text = if (timerState.linkedTaskTitle.isNotBlank()) timerState.linkedTaskTitle else timerState.mode.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = TaskoraTheme.colors.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        SketchButton(
                            text = if (timerState.isRunning) "Pause" else "Start Session",
                            onClick = onToggleTimer,
                            containerColor = modeAccent,
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("focus_toggle_button"),
                            leadingIcon = {
                                Icon(
                                    if (timerState.isRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                        SketchOutlinedButton(
                            text = "Reset",
                            onClick = onResetTimer,
                            modifier = Modifier.weight(0.8f),
                            leadingIcon = { Icon(Icons.Outlined.Refresh, null, Modifier.size(18.dp)) }
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15L, 25L, 45L).forEach { mins ->
                            Surface(
                                modifier = Modifier.clickable { onLogQuickSession(mins) },
                                shape = RoundedCornerShape(4.dp),
                                color = TaskoraTheme.colors.secondarySurface,
                                border = BorderStroke(1.dp, TaskoraTheme.colors.sketchBorder)
                            ) {
                                Text(
                                    "+ LOG ${mins}M",
                                    style = TaskoraTextStyles.TechnicalTag,
                                    color = TaskoraTheme.colors.inkPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Link Task Picker
        if (activeTasks.isNotEmpty()) {
            item {
                Text("LINK TO TASK", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeTasks.take(8).forEach { task ->
                        val sel = timerState.linkedTaskId == task.id
                        Surface(
                            modifier = Modifier.clickable { onLinkTask(task.id, task.title) },
                            shape = RoundedCornerShape(6.dp),
                            color = if (sel) TaskoraTheme.colors.accentBlueSoft else TaskoraTheme.colors.paperSurface,
                            border = BorderStroke(1.dp, if (sel) TaskoraTheme.colors.accentBlue else TaskoraTheme.colors.sketchBorder)
                        ) {
                            Text(
                                task.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (sel) TaskoraTheme.colors.accentBlue else TaskoraTheme.colors.inkPrimary,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }

        // Session History
        item {
            SectionHeader(indexLabel = "LOG", title = "Completed sessions (${sessions.size})")
        }
        if (sessions.isEmpty()) {
            item {
                PaperPanel(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text("No logged sessions yet.", style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                        AnnotationNote("even 15 calm minutes counts", color = TaskoraTheme.colors.accentOrange)
                    }
                }
            }
        } else {
            items(sessions.take(10), key = { it.id }) { s ->
                SketchCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.taskTitle.ifBlank { s.modeType.label }, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(s.modeType.label.uppercase(), style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = TaskoraTheme.colors.accentGreenSoft,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                "${s.durationMinutes}M",
                                style = TaskoraTextStyles.TechnicalTag,
                                color = TaskoraTheme.colors.accentGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
