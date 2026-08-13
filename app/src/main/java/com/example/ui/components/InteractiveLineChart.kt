package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

data class ChartSeries(
    val name: String,
    val color: Color,
    val dataPoints: List<Pair<Int, Double>> // Pair(Year, Value)
)

@OptIn(ExperimentalTextApi::class)
@Composable
fun InteractiveLineChart(
    title: String,
    seriesList: List<ChartSeries>,
    unit: String,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary
) {
    var selectedPoint by remember { mutableStateOf<Triple<String, Int, Double>?>(null) }
    val textMeasurer = rememberTextMeasurer()
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
    val labelTextColor = MaterialTheme.colorScheme.onSurfaceVariant

    // Calculate overall min/max
    val allPoints = seriesList.flatMap { it.dataPoints }
    if (allPoints.isEmpty()) {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No data available for selected filter", style = MaterialTheme.typography.bodyMedium)
            }
        }
        return
    }

    val years = allPoints.map { it.first }.distinct().sorted()
    val rawMinVal = allPoints.minOf { it.second }
    val rawMaxVal = allPoints.maxOf { it.second }
    val paddingRange = if (rawMaxVal == rawMinVal) 1.0 else (rawMaxVal - rawMinVal) * 0.15
    val minY = (rawMinVal - paddingRange).coerceAtLeast(0.0)
    val maxY = rawMaxVal + paddingRange

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                if (selectedPoint != null) {
                    val (seriesName, yr, valNum) = selectedPoint!!
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "$yr: ${String.format(Locale.US, "%.2f", valNum)} $unit",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (seriesList.size > 1) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    seriesList.forEach { series ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .graphicsLayer {
                                        shape = RoundedCornerShape(2.dp)
                                        clip = true
                                    }
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawRect(series.color)
                                }
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = series.name,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .pointerInput(seriesList, years) {
                        detectTapGestures { tapOffset ->
                            val leftPadding = 45.dp.toPx()
                            val rightPadding = 15.dp.toPx()
                            val topPadding = 15.dp.toPx()
                            val bottomPadding = 30.dp.toPx()
                            val chartWidth = size.width - leftPadding - rightPadding

                            if (years.isNotEmpty() && tapOffset.x >= leftPadding && tapOffset.x <= size.width - rightPadding) {
                                val stepX = chartWidth / (years.size - 1).coerceAtLeast(1)
                                val index = ((tapOffset.x - leftPadding + stepX / 2) / stepX)
                                    .toInt()
                                    .coerceIn(0, years.size - 1)
                                val tappedYear = years[index]

                                // Find nearest series
                                var closestTriple: Triple<String, Int, Double>? = null
                                var minDistance = Float.MAX_VALUE

                                seriesList.forEach { series ->
                                    val point = series.dataPoints.find { it.first == tappedYear }
                                    if (point != null) {
                                        val x = leftPadding + index * stepX
                                        val chartHeight = size.height - topPadding - bottomPadding
                                        val normY = (point.second - minY) / (maxY - minY).coerceAtLeast(0.001)
                                        val y = size.height - bottomPadding - (normY * chartHeight).toFloat()
                                        val dist = (tapOffset.x - x) * (tapOffset.x - x) + (tapOffset.y - y) * (tapOffset.y - y)
                                        if (dist < minDistance) {
                                            minDistance = dist
                                            closestTriple = Triple(series.name, point.first, point.second)
                                        }
                                    }
                                }
                                selectedPoint = closestTriple
                            }
                        }
                    }
            ) {
                val leftPadding = 45.dp.toPx()
                val rightPadding = 15.dp.toPx()
                val topPadding = 15.dp.toPx()
                val bottomPadding = 30.dp.toPx()

                val chartWidth = size.width - leftPadding - rightPadding
                val chartHeight = size.height - topPadding - bottomPadding

                // Draw Y Axis Grid Lines & Labels (4 steps)
                val gridSteps = 4
                for (i in 0..gridSteps) {
                    val ratio = i.toFloat() / gridSteps
                    val y = size.height - bottomPadding - (ratio * chartHeight)
                    val value = minY + ratio * (maxY - minY)

                    // Line
                    drawLine(
                        color = gridColor,
                        start = Offset(leftPadding, y),
                        end = Offset(size.width - rightPadding, y),
                        strokeWidth = 1.dp.toPx()
                    )

                    // Y Label
                    val yLabel = String.format(Locale.US, "%.1f", value)
                    val textLayout = textMeasurer.measure(
                        text = AnnotatedString(yLabel),
                        style = TextStyle(color = labelTextColor, fontSize = 10.sp)
                    )
                    drawText(
                        textMeasurer = textMeasurer,
                        text = yLabel,
                        style = TextStyle(color = labelTextColor, fontSize = 10.sp),
                        topLeft = Offset(leftPadding - textLayout.size.width - 6.dp.toPx(), y - textLayout.size.height / 2)
                    )
                }

                // Draw X Axis Labels (Years)
                if (years.isNotEmpty()) {
                    val stepX = chartWidth / (years.size - 1).coerceAtLeast(1)
                    years.forEachIndexed { index, yr ->
                        val x = leftPadding + index * stepX
                        val yearText = yr.toString()
                        val textLayout = textMeasurer.measure(
                            text = AnnotatedString(yearText),
                            style = TextStyle(color = labelTextColor, fontSize = 10.sp)
                        )
                        drawText(
                            textMeasurer = textMeasurer,
                            text = yearText,
                            style = TextStyle(color = labelTextColor, fontSize = 10.sp),
                            topLeft = Offset(x - textLayout.size.width / 2, size.height - bottomPadding + 6.dp.toPx())
                        )
                    }
                }

                // Draw Series Lines and Areas
                seriesList.forEach { series ->
                    val color = series.color
                    val points = series.dataPoints.sortedBy { it.first }
                    if (points.size >= 2) {
                        val path = Path()
                        val fillPath = Path()

                        val stepX = chartWidth / (years.size - 1).coerceAtLeast(1)

                        points.forEachIndexed { idx, pt ->
                            val yearIndex = years.indexOf(pt.first)
                            val x = leftPadding + yearIndex * stepX
                            val normY = (pt.second - minY) / (maxY - minY).coerceAtLeast(0.001)
                            val y = size.height - bottomPadding - (normY * chartHeight).toFloat()

                            if (idx == 0) {
                                path.moveTo(x, y)
                                fillPath.moveTo(x, size.height - bottomPadding)
                                fillPath.lineTo(x, y)
                            } else {
                                path.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }

                            if (idx == points.size - 1) {
                                fillPath.lineTo(x, size.height - bottomPadding)
                                fillPath.close()
                            }
                        }

                        // Draw Fill Gradient
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(color.copy(alpha = 0.35f), color.copy(alpha = 0.02f)),
                                startY = topPadding,
                                endY = size.height - bottomPadding
                            )
                        )

                        // Draw Line
                        drawPath(
                            path = path,
                            color = color,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )

                        // Draw Points
                        points.forEach { pt ->
                            val yearIndex = years.indexOf(pt.first)
                            val x = leftPadding + yearIndex * stepX
                            val normY = (pt.second - minY) / (maxY - minY).coerceAtLeast(0.001)
                            val y = size.height - bottomPadding - (normY * chartHeight).toFloat()

                            val isSelected = selectedPoint?.let { it.first == series.name && it.second == pt.first } ?: false

                            drawCircle(
                                color = Color.White,
                                radius = if (isSelected) 7.dp.toPx() else 4.dp.toPx(),
                                center = Offset(x, y)
                            )
                            drawCircle(
                                color = color,
                                radius = if (isSelected) 5.dp.toPx() else 3.dp.toPx(),
                                center = Offset(x, y)
                            )
                        }
                    }
                }
            }
        }
    }
}
