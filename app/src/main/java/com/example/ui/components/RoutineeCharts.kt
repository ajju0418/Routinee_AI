package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CategorySpendSummary
import com.example.ui.MonthlyTrendPoint
import com.example.ui.theme.AnalyticsTextPrimary
import com.example.ui.theme.AnalyticsTextSecondary
import com.example.ui.theme.ChartSliceColors
import com.example.ui.theme.RoutineeAmber
import com.example.ui.theme.RoutineeInkMuted
import com.example.ui.theme.RoutineeInkPrimary
import com.example.ui.theme.RoutineeRed
import com.example.ui.theme.RoutineeTeal
import com.example.util.CurrencyFormatter
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SpendDonutRing(
    usedPercent: Float?,
    modifier: Modifier = Modifier,
    size: Dp = 88.dp
) {
    val targetFraction = ((usedPercent ?: 0f) / 100f).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "spendDonut"
    )
    val arcColor = when {
        usedPercent == null -> Color(0xFFDDE3E1)
        usedPercent > 100f -> RoutineeRed
        usedPercent > 80f -> RoutineeAmber
        else -> RoutineeTeal
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 8.dp.toPx()
            val inset = stroke / 2f + 2.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            drawCircle(
                color = Color(0xFFF0F4F2),
                radius = this.size.minDimension / 2f
            )
            drawArc(
                color = Color(0xFFE3E8E6),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (animatedFraction > 0.005f) {
                drawArc(
                    color = arcColor,
                    startAngle = -90f,
                    sweepAngle = animatedFraction * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (usedPercent == null) "—" else "${usedPercent.roundToInt()}%",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (usedPercent == null) RoutineeInkPrimary else arcColor
            )
            Text(
                text = "used",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = RoutineeInkMuted
            )
        }
    }
}

@Composable
fun TaskProgressRing(
    percent: Float,
    modifier: Modifier = Modifier,
    size: Dp = 82.dp
) {
    val animated by animateFloatAsState(
        targetValue = (percent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "taskRing"
    )
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 7.dp.toPx()
            val inset = stroke / 2f + 3.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val radius = arcSize.width / 2f

            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = radius - stroke / 2f,
                center = center
            )
            drawArc(
                color = Color.White.copy(alpha = 0.22f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (animated > 0.005f) {
                drawArc(
                    color = RoutineeAmber,
                    startAngle = -90f,
                    sweepAngle = animated * 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            // Signature golden indicator dot at 12 o'clock / tip (matches Screenshot 9)
            val angleRad = ((-90f + animated * 360f) * PI / 180.0).toFloat()
            val dotX = center.x + radius * cos(angleRad)
            val dotY = center.y + radius * sin(angleRad)
            drawCircle(
                color = RoutineeAmber,
                radius = 4.dp.toPx(),
                center = Offset(dotX, dotY)
            )
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "${percent.roundToInt()}",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = "%",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
    }
}

@Composable
fun InteractiveCategoryDonutChart(
    slices: List<CategorySpendSummary>,
    selectedIndex: Int?,
    currency: String,
    onSliceSelected: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val total = slices.sumOf { it.amount }
    val selected = selectedIndex?.let { slices.getOrNull(it) }

    Box(
        modifier = modifier.size(210.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(slices) {
                    detectTapGestures { offset ->
                        if (slices.isEmpty() || total <= 0.0) return@detectTapGestures
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val dx = offset.x - cx
                        val dy = offset.y - cy
                        val dist = hypot(dx, dy)
                        val outerR = minOf(cx, cy)
                        val innerR = outerR * 0.45f
                        if (dist in innerR..outerR) {
                            var angle = (atan2(dy, dx) * 180.0 / PI).toFloat() + 90f
                            if (angle < 0f) angle += 360f
                            var acc = 0f
                            slices.forEachIndexed { idx, slice ->
                                val sweep = ((slice.amount / total) * 360.0).toFloat()
                                if (angle >= acc && angle <= acc + sweep) {
                                    onSliceSelected(if (selectedIndex == idx) null else idx)
                                    return@detectTapGestures
                                }
                                acc += sweep
                            }
                        } else {
                            onSliceSelected(null)
                        }
                    }
                }
        ) {
            val baseStroke = 26.dp.toPx()
            val inset = baseStroke / 2f + 8.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            if (slices.isEmpty() || total <= 0.0) {
                drawArc(
                    color = Color(0xFF232842),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = baseStroke)
                )
            } else {
                var startAngle = -90f
                slices.forEachIndexed { idx, slice ->
                    val sweep = ((slice.amount / total) * 360.0).toFloat()
                    val color = ChartSliceColors[idx % ChartSliceColors.size]
                    val isSelected = selectedIndex == idx
                    drawArc(
                        color = if (selectedIndex == null || isSelected) color else color.copy(alpha = 0.35f),
                        startAngle = startAngle,
                        sweepAngle = (sweep - 1.5f).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(
                            width = if (isSelected) baseStroke + 6.dp.toPx() else baseStroke,
                            cap = StrokeCap.Butt
                        )
                    )
                    startAngle += sweep
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (selected != null) {
                Text(
                    text = selected.categoryName,
                    style = MaterialTheme.typography.labelMedium,
                    color = AnalyticsTextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = CurrencyFormatter.format(selected.amount, currency),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = "${selected.percentage.roundToInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFA78BFA)
                )
            } else {
                Text(
                    text = CurrencyFormatter.format(total, currency),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = AnalyticsTextPrimary
                )
                Text(
                    text = if (slices.isEmpty()) "No data" else "${slices.size} categories",
                    style = MaterialTheme.typography.bodySmall,
                    color = AnalyticsTextSecondary
                )
            }
        }
    }
}

@Composable
fun SavingsGrowthLineChart(
    points: List<Pair<String, Double>>,
    currency: String,
    modifier: Modifier = Modifier
) {
    val hasData = points.any { it.second > 0.0 }
    val maxVal = (points.maxOfOrNull { it.second } ?: 0.0).coerceAtLeast(1.0)
    val startLabel = points.firstOrNull()?.first ?: ""
    val midLabel = points.getOrNull(points.size / 2)?.first ?: ""
    val endLabel = points.lastOrNull()?.first ?: "Today"

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val leftPad = 4.dp.toPx()
                val rightPad = 36.dp.toPx()
                val topPad = 14.dp.toPx()
                val bottomPad = 12.dp.toPx()
                val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                // Top & mid dotted lines, solid baseline (matches Screenshot 15)
                for (i in 0..1) {
                    val y = topPad + (chartH / 2f) * i
                    drawLine(
                        color = Color(0xFFE6EAEF),
                        start = Offset(leftPad, y),
                        end = Offset(size.width - rightPad, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect
                    )
                }
                drawLine(
                    color = Color(0xFFD8DFE6),
                    start = Offset(leftPad, topPad + chartH),
                    end = Offset(size.width - rightPad, topPad + chartH),
                    strokeWidth = 1.2.dp.toPx()
                )

                if (hasData && points.size >= 2) {
                    val stepX = chartW / (points.size - 1).coerceAtLeast(1)
                    val coords = points.mapIndexed { idx, (_, value) ->
                        val x = leftPad + idx * stepX
                        val norm = (value / maxVal).toFloat().coerceIn(0f, 1f)
                        val y = topPad + chartH * (1f - norm)
                        Offset(x, y)
                    }

                    val fillPath = Path().apply {
                        moveTo(coords.first().x, topPad + chartH)
                        coords.forEach { lineTo(it.x, it.y) }
                        lineTo(coords.last().x, topPad + chartH)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                RoutineeTeal.copy(alpha = 0.24f),
                                RoutineeTeal.copy(alpha = 0.02f)
                            ),
                            startY = topPad,
                            endY = topPad + chartH
                        )
                    )

                    val strokePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 1 until coords.size) {
                            lineTo(coords[i].x, coords[i].y)
                        }
                    }
                    drawPath(
                        path = strokePath,
                        color = RoutineeTeal,
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                    )

                    coords.lastOrNull()?.let { end ->
                        drawCircle(color = Color.White, radius = 5.5.dp.toPx(), center = end)
                        drawCircle(color = RoutineeTeal, radius = 3.5.dp.toPx(), center = end)
                    }
                }
            }

            // Right-aligned Y-axis labels (matches Screenshot 15!)
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .height(130.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = CurrencyFormatter.format(maxVal, currency),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = RoutineeInkMuted
                )
                Text(
                    text = CurrencyFormatter.format(if (hasData) maxVal / 2.0 else 1.0, currency),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = RoutineeInkMuted
                )
                Text(
                    text = CurrencyFormatter.format(0.0, currency),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = RoutineeInkMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 36.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(startLabel, style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
            Text(midLabel, style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
            Text(
                endLabel,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color(0xFFD97706)
            )
        }
    }
}

@Composable
fun MonthlyTrendBarChart(
    points: List<MonthlyTrendPoint>,
    modifier: Modifier = Modifier
) {
    val maxVal = points.maxOfOrNull { maxOf(it.spent, it.income) }?.coerceAtLeast(1.0) ?: 1.0
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            val count = points.size.coerceAtLeast(1)
            val groupW = size.width / count
            val barW = (groupW * 0.28f).coerceIn(8.dp.toPx(), 18.dp.toPx())
            val maxH = size.height - 10.dp.toPx()

            drawLine(
                color = Color(0xFF242840),
                start = Offset(0f, maxH),
                end = Offset(size.width, maxH),
                strokeWidth = 1.dp.toPx()
            )

            points.forEachIndexed { idx, pt ->
                val centerX = groupW * idx + groupW / 2f
                val incomeH = ((pt.income / maxVal).toFloat() * (maxH - 8.dp.toPx())).coerceAtLeast(3.dp.toPx())
                val spentH = ((pt.spent / maxVal).toFloat() * (maxH - 8.dp.toPx())).coerceAtLeast(3.dp.toPx())

                drawRoundRect(
                    color = Color(0xFF10B981),
                    topLeft = Offset(centerX - barW - 2.dp.toPx(), maxH - incomeH),
                    size = Size(barW, incomeH),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
                drawRoundRect(
                    color = Color(0xFF8B5CF6),
                    topLeft = Offset(centerX + 2.dp.toPx(), maxH - spentH),
                    size = Size(barW, spentH),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = AnalyticsTextSecondary
                )
            }
        }
    }
}
