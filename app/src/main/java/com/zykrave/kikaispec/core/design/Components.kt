package com.zykrave.kikaispec.core.design

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zykrave.kikaispec.core.model.AvailabilityStatus
import com.zykrave.kikaispec.core.model.MetricSource
import kotlin.math.max

/**
 * Cream Ink squircle card with hairline border and zero heavy shadow.
 */
@Composable
fun SpecCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = CreamInkSpacing.md,
    elevated: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalCreamInk.current
    val shape = CreamInkRadius.md
    val border = BorderStroke(CreamInkBorder.hairline, palette.divider)
    val bg = if (elevated) palette.bgSecondary else palette.surface

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = bg,
            border = border,
            tonalElevation = CreamInkElevation.flat,
            shadowElevation = CreamInkElevation.flat
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = bg,
            border = border,
            tonalElevation = CreamInkElevation.flat,
            shadowElevation = CreamInkElevation.flat
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    }
}

/**
 * Signature Cream Ink tapered brush-stroke accent detail.
 * Used sparingly (e.g., once per major section or active header).
 */
@Composable
fun BrushStrokeUnderline(
    modifier: Modifier = Modifier,
    color: Color = LocalCreamInk.current.accent,
    width: Dp = 44.dp,
    height: Dp = 6.dp
) {
    Canvas(modifier = modifier.size(width = width, height = height)) {
        val h = size.height
        val w = size.width
        val path = Path().apply {
            moveTo(0f, h * 0.72f)
            quadraticTo(w * 0.38f, 0f, w, h * 0.42f)
            quadraticTo(w * 0.55f, h * 0.65f, 0f, h * 0.92f)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(
                colors = listOf(color.copy(alpha = 0.90f), color.copy(alpha = 0.25f))
            )
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    showSignatureStroke: Boolean = false,
    trailing: @Composable (() -> Unit)? = null
) {
    val palette = LocalCreamInk.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = CreamInkSpacing.xs, bottom = CreamInkSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CreamInkRadius.sm)
                        .background(palette.accentSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
                if (showSignatureStroke) {
                    Spacer(modifier = Modifier.height(2.dp))
                    BrushStrokeUnderline()
                }
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            }
        }
        trailing?.invoke()
    }
}

/**
 * Signature Cream Ink editorial row with light-weight index numeral (like `00`, `01`, `02`).
 */
@Composable
fun EditorialIndexRow(
    indexText: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
    belowContent: @Composable (ColumnScope.() -> Unit)? = null
) {
    val palette = LocalCreamInk.current
    SpecCard(onClick = onClick, contentPadding = 14.dp, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = indexText,
                style = CreamInkNumeralStyle.copy(
                    fontSize = 28.sp,
                    lineHeight = 32.sp,
                    color = palette.textSecondary.copy(alpha = 0.72f)
                ),
                modifier = Modifier.width(46.dp),
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (trailing != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailing()
            }
        }
        if (belowContent != null) {
            Spacer(modifier = Modifier.height(10.dp))
            belowContent()
        }
    }
}

@Composable
fun KeyValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    monoValue: Boolean = true,
    showDivider: Boolean = true,
    valueColor: Color = LocalCreamInk.current.textPrimary
) {
    val palette = LocalCreamInk.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
                modifier = Modifier
                    .weight(0.42f)
                    .padding(end = 12.dp)
            )
            Text(
                text = value,
                style = if (monoValue) {
                    MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = valueColor
                    )
                } else {
                    MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = valueColor
                    )
                },
                modifier = Modifier.weight(0.58f),
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = CreamInkBorder.hairline,
                color = palette.divider.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    dot: Boolean = true
) {
    Surface(
        modifier = modifier,
        shape = CreamInkRadius.pill,
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(CreamInkBorder.hairline, color.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (dot) {
                // Cream Ink signature 6dp indicator dot
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = color,
                maxLines = 1
            )
        }
    }
}

@Composable
fun AvailabilityNotice(
    status: AvailabilityStatus,
    message: String,
    modifier: Modifier = Modifier,
    source: MetricSource? = null
) {
    val palette = LocalCreamInk.current
    val (color, icon) = when (status) {
        AvailabilityStatus.AVAILABLE -> palette.accent to Icons.Outlined.Info
        AvailabilityStatus.RESTRICTED -> palette.warning to Icons.Outlined.Lock
        AvailabilityStatus.PERMISSION_REQUIRED -> palette.warning to Icons.Outlined.Lock
        AvailabilityStatus.UNSUPPORTED -> palette.textSecondary to Icons.Outlined.Info
        AvailabilityStatus.TEMPORARILY_UNAVAILABLE -> palette.info to Icons.Outlined.WarningAmber
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CreamInkRadius.sm,
        color = palette.bgSecondary,
        border = BorderStroke(CreamInkBorder.hairline, palette.divider)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = status.label,
                tint = color,
                modifier = Modifier
                    .size(16.dp)
                    .padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = status.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = color
                    )
                    if (source != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "• ${source.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textPrimary
                )
            }
        }
    }
}

@Composable
fun SourceTag(source: MetricSource, modifier: Modifier = Modifier) {
    val palette = LocalCreamInk.current
    Surface(
        modifier = modifier,
        shape = CreamInkRadius.pill,
        color = palette.bgSecondary,
        border = BorderStroke(CreamInkBorder.hairline, palette.divider)
    ) {
        Text(
            text = source.label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            maxLines = 1
        )
    }
}

@Composable
fun GaugeArc(
    progress: Float,
    label: String,
    valueText: String,
    modifier: Modifier = Modifier,
    color: Color = LocalCreamInk.current.accent,
    strokeWidth: Dp = 6.dp
) {
    val palette = LocalCreamInk.current
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = CreamInkMotion.calmSpring(),
        label = "gauge_arc"
    )
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            drawArc(
                color = palette.divider,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = color,
                startAngle = 140f,
                sweepAngle = 260f * animated,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Light
                ),
                color = palette.textPrimary,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.5.sp),
                color = palette.textSecondary,
                maxLines = 1
            )
        }
    }
}

/**
 * Refined Cream Ink line chart with smooth cubic Bezier curve, subtle hairline grid,
 * minimal fade fill, and clear live endpoint indicator.
 */
@Composable
fun LiveLineChart(
    values: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = LocalCreamInk.current.accent,
    maxValue: Float = 100f,
    minValue: Float = 0f,
    height: Dp = 110.dp,
    emptyMessage: String = "Collecting real samples..."
) {
    val palette = LocalCreamInk.current
    if (values.size < 2) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(height)
                .clip(CreamInkRadius.sm)
                .background(palette.bgSecondary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
        }
        return
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CreamInkRadius.sm)
            .background(palette.bgSecondary)
            .padding(vertical = 10.dp, horizontal = 6.dp)
    ) {
        val range = max(0.0001f, maxValue - minValue)
        val gridLines = 3
        for (i in 0..gridLines) {
            val y = size.height * (i.toFloat() / gridLines.toFloat())
            drawLine(
                color = palette.divider.copy(alpha = 0.65f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 0.8.dp.toPx()
            )
        }

        val stepX = size.width / max(1, values.size - 1)
        val points = values.mapIndexed { idx, value ->
            val norm = ((value - minValue) / range).coerceIn(0f, 1f)
            Offset(idx * stepX, size.height - norm * size.height)
        }

        val linePath = Path()
        val fillPath = Path()
        linePath.moveTo(points.first().x, points.first().y)
        fillPath.moveTo(points.first().x, size.height)
        fillPath.lineTo(points.first().x, points.first().y)

        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val curr = points[i]
            val cx = (prev.x + curr.x) / 2f
            linePath.cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
            fillPath.cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
        }
        fillPath.lineTo(points.last().x, size.height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.16f), Color.Transparent)
            )
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 1.75.dp.toPx(), cap = StrokeCap.Round)
        )

        val last = points.last()
        drawCircle(
            color = lineColor.copy(alpha = 0.22f),
            radius = 5.5.dp.toPx(),
            center = last
        )
        drawCircle(
            color = lineColor,
            radius = 3.dp.toPx(),
            center = last
        )
    }
}

@Composable
fun DualLineChart(
    primaryValues: List<Float>,
    secondaryValues: List<Float>,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 120.dp
) {
    val palette = LocalCreamInk.current
    val count = minOf(primaryValues.size, secondaryValues.size)
    if (count < 2) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(height)
                .clip(CreamInkRadius.sm)
                .background(palette.bgSecondary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Sampling live network throughput...",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
        }
        return
    }

    val dynamicMax = max(1024f, max(primaryValues.maxOrNull() ?: 0f, secondaryValues.maxOrNull() ?: 0f) * 1.2f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CreamInkRadius.sm)
            .background(palette.bgSecondary)
            .padding(vertical = 10.dp, horizontal = 6.dp)
    ) {
        for (i in 0..3) {
            val y = size.height * (i / 3f)
            drawLine(palette.divider.copy(alpha = 0.65f), Offset(0f, y), Offset(size.width, y), 0.8.dp.toPx())
        }
        val stepX = size.width / max(1, count - 1)
        val pts1 = (0 until count).map { i ->
            Offset(i * stepX, size.height - ((primaryValues[i] / dynamicMax).coerceIn(0f, 1f) * size.height))
        }
        val pts2 = (0 until count).map { i ->
            Offset(i * stepX, size.height - ((secondaryValues[i] / dynamicMax).coerceIn(0f, 1f) * size.height))
        }
        val p1 = Path().apply {
            moveTo(pts1.first().x, pts1.first().y)
            for (i in 1 until pts1.size) {
                val cx = (pts1[i - 1].x + pts1[i].x) / 2f
                cubicTo(cx, pts1[i - 1].y, cx, pts1[i].y, pts1[i].x, pts1[i].y)
            }
        }
        val p2 = Path().apply {
            moveTo(pts2.first().x, pts2.first().y)
            for (i in 1 until pts2.size) {
                val cx = (pts2[i - 1].x + pts2[i].x) / 2f
                cubicTo(cx, pts2[i - 1].y, cx, pts2[i].y, pts2[i].x, pts2[i].y)
            }
        }
        drawPath(p1, color = primaryColor, style = Stroke(width = 1.75.dp.toPx(), cap = StrokeCap.Round))
        drawPath(p2, color = secondaryColor, style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
fun MetricProgressBar(
    progress: Float,
    color: Color = LocalCreamInk.current.accent,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp
) {
    val palette = LocalCreamInk.current
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = CreamInkMotion.calmSpring(),
        label = "metric_bar"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CreamInkRadius.pill)
            .background(palette.divider.copy(alpha = 0.72f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animated)
                .height(height)
                .clip(CreamInkRadius.pill)
                .background(color)
        )
    }
}

@Composable
fun MiniHeroStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Color = LocalCreamInk.current.textPrimary
) {
    val palette = LocalCreamInk.current
    Surface(
        modifier = modifier,
        shape = CreamInkRadius.sm,
        color = palette.bgSecondary,
        border = BorderStroke(CreamInkBorder.hairline, palette.divider)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = accent
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SettingsToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCreamInk.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = palette.textPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.onAccent,
                checkedTrackColor = palette.accent,
                uncheckedThumbColor = palette.textSecondary,
                uncheckedTrackColor = palette.bgSecondary,
                uncheckedBorderColor = palette.divider
            )
        )
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalCreamInk.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(CreamInkSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CreamInkRadius.md)
                .background(palette.bgSecondary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.textSecondary,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary
        )
    }
}
