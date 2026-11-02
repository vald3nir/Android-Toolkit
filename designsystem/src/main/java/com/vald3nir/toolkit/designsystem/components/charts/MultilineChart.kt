package com.vald3nir.toolkit.designsystem.components.charts

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.vald3nir.toolkit.designsystem.annotations.ThemePreviews
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingXs
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitText
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitTextStyle
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer

@Composable
fun ToolkitMultilineChart(
    modifier: Modifier = Modifier,
    title: String? = null,
    series: List<ToolkitMultilineSeriesDTO>,
) {
    val activeSeries = remember(series) { series.filter { it.items.isNotEmpty() } }
    if (activeSeries.isEmpty()) return

    val longestSeries = remember(activeSeries) { activeSeries.maxBy { it.items.size } }
    val maxPointCount = longestSeries.items.size
    val maxValue = remember(activeSeries) {
        activeSeries.maxOf { line -> line.items.maxOf { it.value } }.coerceAtLeast(1f)
    }

    val axisPaint = remember {
        Paint().apply {
            color = android.graphics.Color.GRAY
            textSize = 30f
            isAntiAlias = true
        }
    }
    val valuePaint = remember {
        Paint().apply {
            color = android.graphics.Color.LTGRAY
            textSize = 28f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = ToolkitSpacingMd)
    ) {
        title?.let {
            ToolkitText(text = it, style = ToolkitTextStyle.TitleMedium)
        }

        ChartLegend(series = activeSeries)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            val chartWidthDp = (maxPointCount * 80).dp.coerceAtLeast(400.dp)

            Canvas(
                modifier = Modifier
                    .width(chartWidthDp)
                    .height(300.dp)
                    .padding(ToolkitSpacingMd)
            ) {
                val left = 80f
                val right = size.width - 100f
                val top = 56f
                val bottom = size.height - 60f
                val plotWidth = (right - left).coerceAtLeast(1f)
                val plotHeight = (bottom - top).coerceAtLeast(1f)
                val stepX = plotWidth / (maxPointCount - 1).coerceAtLeast(1)

                // Eixo X base e grade horizontal (5 intervalos)
                drawLine(
                    color = Color.LightGray,
                    start = Offset(left, bottom),
                    end = Offset(right, bottom),
                    strokeWidth = 2f
                )

                val canvas = drawContext.canvas.nativeCanvas
                for (i in 0..5) {
                    val fraction = i / 5f
                    val y = bottom - (fraction * plotHeight)
                    axisPaint.textAlign = Paint.Align.RIGHT
                    canvas.drawText(formatChartValue(maxValue * fraction), left - 20f, y + 10f, axisPaint)
                }

                // Rótulos do eixo X
                axisPaint.textAlign = Paint.Align.CENTER
                longestSeries.items.forEachIndexed { index, item ->
                    canvas.drawText(item.label, left + index * stepX, size.height - 10f, axisPaint)
                }

                // Séries: linhas, pontos e valores
                activeSeries.forEach { line ->
                    val points = line.items.mapIndexed { index, item ->
                        val x = left + index * stepX
                        val y = bottom - ((item.value / maxValue).coerceIn(0f, 1f) * plotHeight)
                        Offset(x, y) to item.value
                    }

                    for (i in 0 until points.lastIndex) {
                        drawLine(
                            color = line.color,
                            start = points[i].first,
                            end = points[i + 1].first,
                            strokeWidth = 4f
                        )
                    }

                    points.forEach { (point, value) ->
                        drawCircle(color = line.color, radius = 6f, center = point)
                        val labelY = (point.y - 16f).coerceAtLeast(valuePaint.textSize)
                        canvas.drawText(formatChartValue(value), point.x, labelY, valuePaint)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartLegend(series: List<ToolkitMultilineSeriesDTO>) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = ToolkitSpacingSm, bottom = ToolkitSpacingXs),
        horizontalArrangement = Arrangement.spacedBy(ToolkitSpacingMd),
        verticalArrangement = Arrangement.spacedBy(ToolkitSpacingSm)
    ) {
        series.forEach { line ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(color = line.color, shape = CircleShape)
                )
                ToolkitText(text = line.label, style = ToolkitTextStyle.BodySmall)
            }
        }
    }
}

@ThemePreviews
@Composable
private fun Preview() {
    ToolkitPreviewContainer(modifier = Modifier.size(500.dp, 300.dp)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(ToolkitSpacingMd),
            contentAlignment = Alignment.Center
        ) {
            ToolkitMultilineChart(
                title = "Comparativo Mensal",
                series = listOf(
                    ToolkitMultilineSeriesDTO(
                        label = "Meta",
                        color = Color(0xFF4A90E2),
                        items = listOf(
                            ItemChartDTO(700f, "Jan"),
                            ItemChartDTO(450f, "Fev"),
                            ItemChartDTO(300f, "Mar"),
                            ItemChartDTO(400f, "Abr"),
                            ItemChartDTO(200f, "Mai"),
                            ItemChartDTO(600f, "Jun"),
                            ItemChartDTO(700f, "Jul"),
                            ItemChartDTO(800f, "Ago"),
                        )
                    ),
                    ToolkitMultilineSeriesDTO(
                        label = "Realizado",
                        color = Color(0xFFFF9800),
                        items = listOf(
                            ItemChartDTO(520f, "Jan"),
                            ItemChartDTO(480f, "Fev"),
                            ItemChartDTO(390f, "Mar"),
                            ItemChartDTO(410f, "Abr"),
                            ItemChartDTO(260f, "Mai"),
                            ItemChartDTO(580f, "Jun"),
                            ItemChartDTO(640f, "Jul"),
                            ItemChartDTO(750f, "Ago"),
                        )
                    )
                )
            )
        }
    }
}