package com.pgconnect.app.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pgconnect.app.designsystem.effects.LocalReducedEffects
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.PgConnectTheme
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/** Raised card that hosts a chart on the light sheet. */
@Composable
fun ChartCard(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    content: @Composable () -> Unit,
) {
    val reduced = LocalReducedEffects.current
    NeuSurface(
        modifier = modifier.fillMaxWidth(),
        depth = if (reduced) NeuDepth.Flat else NeuDepth.Light,
        cornerRadius = PgRadius.glass,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.sm),
        ) {
            Text(text = title, style = PgType.title, color = PgPalette.TextPrimary.compose)
            subtitle?.let {
                Text(text = it, style = PgType.caption, color = PgPalette.TextSecondary.compose)
            }
            content()
        }
    }
}

/** Occupancy-style donut with the value in the middle. */
@Composable
fun DonutChart(
    percent: Float,
    centerLabel: String,
    modifier: Modifier = Modifier,
    caption: String? = null,
) {
    val palette = LocalRolePalette.current
    val clamped = percent.coerceIn(0f, 1f)
    Box(modifier = modifier.size(148.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val stroke = 14.dp.toPx()
                    val inset = stroke / 2
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    val track = PgPalette.SheetDeep.compose
                    val brush = Brush.sweepGradient(
                        listOf(palette.fill.compose, palette.strong.compose, palette.fill.compose),
                    )
                    onDrawBehind {
                        drawArc(
                            color = track,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                        drawArc(
                            brush = brush,
                            startAngle = -90f,
                            sweepAngle = 360f * clamped,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                    }
                },
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "${(clamped * 100).toInt()}%", style = PgType.numeric, color = PgPalette.TextPrimary.compose)
            Text(text = centerLabel, style = PgType.caption, color = PgPalette.TextSecondary.compose)
            caption?.let {
                Text(text = it, style = PgType.caption, color = palette.strong.compose)
            }
        }
    }
}

/** Revenue trend line with a soft gradient fill. */
@Composable
fun TrendLineChart(
    values: List<Float>,
    modifier: Modifier = Modifier,
) {
    val palette = LocalRolePalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(132.dp)
            .drawWithCache {
                val strokeWidth = 3.dp.toPx()
                val max = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
                val stepX = if (values.size > 1) size.width / (values.size - 1) else size.width
                val points = values.mapIndexed { index, value ->
                    Offset(
                        x = stepX * index,
                        y = size.height - (value / max) * (size.height - strokeWidth * 2) - strokeWidth,
                    )
                }
                val line = Path().apply {
                    points.forEachIndexed { index, point ->
                        if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                    }
                }
                val area = Path().apply {
                    addPath(line)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                val stroke = Brush.horizontalGradient(listOf(palette.fill.compose, palette.strong.compose))
                val fill = Brush.verticalGradient(
                    listOf(palette.fill.compose.copy(alpha = 0.28f), palette.fill.compose.copy(alpha = 0.02f)),
                )
                onDrawBehind {
                    drawPath(area, fill)
                    drawPath(line, stroke, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                    points.forEach { point ->
                        drawCircle(color = PaletteDot, radius = 3.5.dp.toPx(), center = point)
                    }
                }
            },
    )
}

private val PaletteDot = androidx.compose.ui.graphics.Color.White

/** Simple monthly bars with rounded tops and labels underneath. */
@Composable
fun BarSeriesChart(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
) {
    val palette = LocalRolePalette.current
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PgSpacing.xs)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .drawWithCache {
                    val max = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
                    val gap = 8.dp.toPx()
                    val barWidth = if (values.isEmpty()) 0f else (size.width - gap * (values.size + 1)) / values.size
                    val brush = Brush.verticalGradient(listOf(palette.fill.compose, palette.strong.compose))
                    val radius = CornerRadius(barWidth / 5f)
                    onDrawBehind {
                        values.forEachIndexed { index, value ->
                            val height = (value / max) * size.height
                            drawRoundRect(
                                brush = brush,
                                topLeft = Offset(gap + index * (barWidth + gap), size.height - height),
                                size = Size(barWidth, height),
                                cornerRadius = radius,
                            )
                        }
                    }
                },
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            labels.forEach {
                Text(text = it, style = PgType.caption, color = PgPalette.TextSecondary.compose)
            }
        }
    }
}

@Preview(name = "Chart cards", showBackground = true, backgroundColor = 0xFFE3E5F3, widthDp = 380)
@Composable
private fun ChartCardPreview() {
    PgConnectTheme(role = AppRole.OWNER) {
        Column(Modifier.padding(PgSpacing.md), verticalArrangement = Arrangement.spacedBy(PgSpacing.md)) {
            ChartCard(title = "Occupancy", subtitle = "Sunrise PG · 12 rooms") {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    DonutChart(percent = 0.87f, centerLabel = "occupied", caption = "87 of 100 beds")
                }
            }
            ChartCard(title = "Revenue trend", subtitle = "Last 6 months") {
                TrendLineChart(values = listOf(0.4f, 0.55f, 0.5f, 0.72f, 0.8f, 0.92f))
            }
            ChartCard(title = "Expenses") {
                BarSeriesChart(
                    values = listOf(0.8f, 0.4f, 0.25f, 0.15f),
                    labels = listOf("Maint.", "Utils", "Clean", "Other"),
                )
            }
        }
    }
}
