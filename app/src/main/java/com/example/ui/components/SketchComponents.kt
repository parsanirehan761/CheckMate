package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.ui.theme.TaskoraTextStyles
import com.example.ui.theme.TaskoraTheme

/**
 * Full-bleed blueprint graph-paper background honoring Light & Dark modes.
 */
@Composable
fun GridBackground(
    modifier: Modifier = Modifier,
    cellSize: Dp = 24.dp,
    showMajorCrosshairs: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val bgColor = MaterialTheme.colorScheme.background
    val gridColor = TaskoraTheme.colors.gridLine
    val majorGridColor = TaskoraTheme.colors.sketchBorder.copy(alpha = 0.25f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .drawBehind {
                val step = cellSize.toPx()
                if (step <= 0f) return@drawBehind
                val majorEvery = 4

                var col = 0
                var x = 0f
                while (x <= size.width) {
                    val isMajor = col % majorEvery == 0
                    drawLine(
                        color = if (isMajor) majorGridColor else gridColor.copy(alpha = 0.55f),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = if (isMajor) 1.2f else 0.9f
                    )
                    x += step
                    col++
                }

                var row = 0
                var y = 0f
                while (y <= size.height) {
                    val isMajor = row % majorEvery == 0
                    drawLine(
                        color = if (isMajor) majorGridColor else gridColor.copy(alpha = 0.55f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = if (isMajor) 1.2f else 0.9f
                    )
                    y += step
                    row++
                }

                if (showMajorCrosshairs) {
                    val majorStep = step * majorEvery
                    var mx = majorStep
                    while (mx < size.width) {
                        var my = majorStep
                        while (my < size.height) {
                            drawLine(
                                color = majorGridColor.copy(alpha = 0.7f),
                                start = Offset(mx - 4f, my),
                                end = Offset(mx + 4f, my),
                                strokeWidth = 1.4f
                            )
                            drawLine(
                                color = majorGridColor.copy(alpha = 0.7f),
                                start = Offset(mx, my - 4f),
                                end = Offset(mx, my + 4f),
                                strokeWidth = 1.4f
                            )
                            my += majorStep
                        }
                        mx += majorStep
                    }
                }
            },
        content = content
    )
}

/**
 * Hand-drafted paper card with offset ink shadow and optional corner blueprint ticks.
 */
@Composable
fun SketchCard(
    modifier: Modifier = Modifier,
    containerColor: Color = TaskoraTheme.colors.paperSurface,
    borderColor: Color = TaskoraTheme.colors.inkPrimary.copy(alpha = 0.78f),
    shadowOffset: Dp = 3.dp,
    cornerRadius: Dp = 6.dp,
    showCornerTicks: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val shadowColor = TaskoraTheme.colors.inkPrimary.copy(alpha = if (TaskoraTheme.colors.isDark) 0.45f else 0.14f)
    val tickColor = TaskoraTheme.colors.sketchBorder
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .drawBehind {
                val offsetPx = shadowOffset.toPx()
                val radiusPx = cornerRadius.toPx()
                if (offsetPx > 0f) {
                    drawRoundRect(
                        color = shadowColor,
                        topLeft = Offset(offsetPx, offsetPx),
                        size = Size(size.width, size.height),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radiusPx, radiusPx)
                    )
                }
                if (showCornerTicks) {
                    val t = 6.dp.toPx()
                    drawLine(tickColor, Offset(-t, 0f), Offset(0f, 0f), 1.5f)
                    drawLine(tickColor, Offset(0f, -t), Offset(0f, 0f), 1.5f)
                    drawLine(tickColor, Offset(size.width, -t), Offset(size.width, 0f), 1.5f)
                    drawLine(tickColor, Offset(size.width, 0f), Offset(size.width + t, 0f), 1.5f)
                }
            }
            .clip(shape)
            .background(containerColor)
            .border(BorderStroke(1.25.dp, borderColor), shape)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
            .padding(contentPadding),
        content = content
    )
}

/**
 * Dashed wireframe panel for secondary groupings, drop zones, and blueprints.
 */
@Composable
fun PaperPanel(
    modifier: Modifier = Modifier,
    containerColor: Color = TaskoraTheme.colors.secondarySurface.copy(alpha = 0.65f),
    borderColor: Color = TaskoraTheme.colors.sketchBorder,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .drawBehind {
                val stroke = Stroke(
                    width = 1.4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
                drawRoundRect(
                    color = borderColor,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                    style = stroke
                )
            }
            .padding(contentPadding),
        content = content
    )
}

/**
 * Crisp dashed horizontal blueprint divider.
 */
@Composable
fun SketchDivider(
    modifier: Modifier = Modifier,
    color: Color = TaskoraTheme.colors.sketchBorder.copy(alpha = 0.7f)
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
    ) {
        drawLine(
            color = color,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 1.2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f)
        )
    }
}

/**
 * Hand-drawn pencil annotation note using Caveat font with subtle tilt & underline.
 */
@Composable
fun AnnotationNote(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = TaskoraTheme.colors.accentBlue,
    tiltDegrees: Float = -1.5f
) {
    Column(modifier = modifier.rotate(tiltDegrees)) {
        Text(
            text = text,
            style = TaskoraTextStyles.HandwrittenNote,
            color = color,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Canvas(
            modifier = Modifier
                .width(68.dp)
                .height(4.dp)
        ) {
            val path = Path().apply {
                moveTo(0f, size.height * 0.6f)
                quadraticTo(size.width * 0.45f, 0f, size.width, size.height * 0.75f)
            }
            drawPath(
                path = path,
                color = color.copy(alpha = 0.55f),
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Blueprint section header with technical index label, heading, and optional trailing action.
 */
@Composable
fun SectionHeader(
    indexLabel: String,
    title: String,
    modifier: Modifier = Modifier,
    annotation: String? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = indexLabel.uppercase(),
                    style = TaskoraTextStyles.TechnicalTag,
                    color = TaskoraTheme.colors.accentBlue,
                    maxLines = 1
                )
                if (annotation != null) {
                    Text(
                        text = annotation,
                        style = TaskoraTextStyles.HandwrittenNote.copy(fontSize = androidx.compose.ui.unit.TextUnit(16f, androidx.compose.ui.unit.TextUnitType.Sp)),
                        color = TaskoraTheme.colors.accentOrange,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TaskoraTheme.colors.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) trailing()
    }
}

/**
 * Primary ink-framed sketch button with subtle offset shadow and >=48dp touch height.
 */
@Composable
fun SketchButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    val shadowColor = TaskoraTheme.colors.inkPrimary.copy(alpha = if (enabled) 0.25f else 0.08f)
    val shape = RoundedCornerShape(6.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        border = BorderStroke(1.4.dp, TaskoraTheme.colors.inkPrimary.copy(alpha = if (enabled) 0.85f else 0.3f)),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .drawBehind {
                val off = 2.5.dp.toPx()
                drawRoundRect(
                    color = shadowColor,
                    topLeft = Offset(off, off),
                    size = size,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SketchOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.25.dp, TaskoraTheme.colors.inkPrimary.copy(alpha = 0.65f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = TaskoraTheme.colors.paperSurface,
            contentColor = TaskoraTheme.colors.inkPrimary
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Animated hand-drawn square checkbox with guaranteed 48.dp touch target.
 */
@Composable
fun SketchCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = TaskoraTheme.colors.accentGreen,
    description: String = "Toggle task completion"
) {
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
        label = "check_progress"
    )
    val inkColor = TaskoraTheme.colors.inkPrimary
    val bgColor = if (checked) accentColor.copy(alpha = 0.18f) else TaskoraTheme.colors.paperSurface

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Checkbox, onClick = { onCheckedChange(!checked) })
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(22.dp)) {
            val corner = 3.dp.toPx()
            drawRoundRect(
                color = bgColor,
                size = size,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner)
            )
            drawRoundRect(
                color = if (checked) accentColor else inkColor.copy(alpha = 0.75f),
                size = size,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner),
                style = Stroke(width = 1.8.dp.toPx())
            )
            if (progress > 0f) {
                val p1 = Offset(size.width * 0.22f, size.height * 0.52f)
                val p2 = Offset(size.width * 0.43f, size.height * 0.74f)
                val p3 = Offset(size.width * 0.84f, size.height * 0.24f)
                val path = Path().apply {
                    moveTo(p1.x, p1.y)
                    if (progress <= 0.45f) {
                        val t = progress / 0.45f
                        lineTo(p1.x + (p2.x - p1.x) * t, p1.y + (p2.y - p1.y) * t)
                    } else {
                        lineTo(p2.x, p2.y)
                        val t = (progress - 0.45f) / 0.55f
                        lineTo(p2.x + (p3.x - p2.x) * t, p2.y + (p3.y - p2.y) * t)
                    }
                }
                drawPath(
                    path = path,
                    color = accentColor,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

@Composable
fun PriorityBadge(priority: TaskPriority, modifier: Modifier = Modifier) {
    val colors = TaskoraTheme.colors
    val (bg, fg, label) = when (priority) {
        TaskPriority.URGENT -> Triple(colors.accentRedSoft, colors.accentRed, "URGENT")
        TaskPriority.HIGH -> Triple(colors.accentOrangeSoft, colors.accentOrange, "HIGH")
        TaskPriority.MEDIUM -> Triple(colors.accentBlueSoft, colors.accentBlue, "MED")
        TaskPriority.LOW -> Triple(colors.secondarySurface, colors.inkSecondary, "LOW")
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Text(
                text = label,
                style = TaskoraTextStyles.TechnicalTag,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StatusIndicator(status: TaskStatus, modifier: Modifier = Modifier) {
    val colors = TaskoraTheme.colors
    val (fg, label) = when (status) {
        TaskStatus.BACKLOG -> colors.inkSecondary to "BACKLOG"
        TaskStatus.TODO -> colors.accentBlue to "TO DO"
        TaskStatus.IN_PROGRESS -> colors.accentOrange to "IN PROG"
        TaskStatus.IN_REVIEW -> colors.accentBlue to "REVIEW"
        TaskStatus.COMPLETED -> colors.accentGreen to "DONE"
    }
    Surface(
        modifier = modifier,
        color = fg.copy(alpha = 0.12f),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.4f))
    ) {
        Text(
            text = label,
            style = TaskoraTextStyles.TechnicalTag,
            color = fg,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            maxLines = 1
        )
    }
}

@Composable
fun WireframeInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 4,
    isError: Boolean = false,
    supportingText: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        placeholder = if (placeholder.isNotEmpty()) {
            { Text(placeholder, color = TaskoraTheme.colors.inkSecondary.copy(alpha = 0.6f)) }
        } else null,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        isError = isError,
        supportingText = supportingText?.let { { Text(it) } },
        shape = RoundedCornerShape(6.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = TaskoraTheme.colors.paperSurface,
            unfocusedContainerColor = TaskoraTheme.colors.paperSurface.copy(alpha = 0.85f),
            focusedBorderColor = TaskoraTheme.colors.accentBlue,
            unfocusedBorderColor = TaskoraTheme.colors.sketchBorder,
            focusedTextColor = TaskoraTheme.colors.inkPrimary,
            unfocusedTextColor = TaskoraTheme.colors.inkPrimary
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/**
 * Hand-drawn blueprint arrow connector accent.
 */
@Composable
fun SketchArrow(
    modifier: Modifier = Modifier,
    color: Color = TaskoraTheme.colors.inkSecondary
) {
    Canvas(modifier = modifier.size(width = 36.dp, height = 16.dp)) {
        val y = size.height / 2f
        val path = Path().apply {
            moveTo(2f, y + 2f)
            quadraticTo(size.width * 0.48f, 0f, size.width - 4f, y)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = 1.6.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
            )
        )
        drawLine(color, Offset(size.width - 10f, y - 4f), Offset(size.width - 3f, y), 1.6.dp.toPx(), StrokeCap.Round)
        drawLine(color, Offset(size.width - 10f, y + 5f), Offset(size.width - 3f, y), 1.6.dp.toPx(), StrokeCap.Round)
    }
}

/**
 * Parse a hex color string safely with a fallback accent color.
 */
fun parseHexColor(hex: String, fallback: Color = Color(0xFF486B94)): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: Exception) {
    fallback
}

/**
 * Geometric CheckMate brand mark: minimal rook crown base merged with a crisp
 * sweeping checkmark and strategic amber accent dot. Compatible with light & dark modes.
 */
@Composable
fun CheckMateLogo(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    badgeBackground: Color = MaterialTheme.colorScheme.primary,
    glyphColor: Color = MaterialTheme.colorScheme.onPrimary,
    accentDot: Color = TaskoraTheme.colors.accentOrange,
    showBorder: Boolean = true
) {
    val borderColor = TaskoraTheme.colors.inkPrimary
    Canvas(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(6.dp))
            .background(badgeBackground)
            .then(
                if (showBorder) Modifier.border(BorderStroke(1.2.dp, borderColor), RoundedCornerShape(6.dp))
                else Modifier
            )
            .semantics { contentDescription = "CheckMate logo" }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Minimal rook crown top (3 geometric battlements)
        val crownPath = Path().apply {
            moveTo(w * 0.24f, h * 0.22f)
            lineTo(w * 0.34f, h * 0.22f)
            lineTo(w * 0.34f, h * 0.30f)
            lineTo(w * 0.44f, h * 0.30f)
            lineTo(w * 0.44f, h * 0.22f)
            lineTo(w * 0.56f, h * 0.22f)
            lineTo(w * 0.56f, h * 0.30f)
            lineTo(w * 0.66f, h * 0.30f)
            lineTo(w * 0.66f, h * 0.22f)
            lineTo(w * 0.76f, h * 0.22f)
            lineTo(w * 0.76f, h * 0.38f)
            lineTo(w * 0.24f, h * 0.38f)
            close()
        }
        drawPath(path = crownPath, color = glyphColor)

        // Sweeping strategic checkmark integrated beneath the crown
        val checkPath = Path().apply {
            moveTo(w * 0.26f, h * 0.58f)
            lineTo(w * 0.45f, h * 0.76f)
            lineTo(w * 0.76f, h * 0.44f)
        }
        drawPath(
            path = checkPath,
            color = glyphColor,
            style = Stroke(
                width = w * 0.115f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Subtle drafting amber accent dot
        drawCircle(
            color = accentDot,
            radius = w * 0.075f,
            center = Offset(w * 0.78f, h * 0.38f)
        )
    }
}

