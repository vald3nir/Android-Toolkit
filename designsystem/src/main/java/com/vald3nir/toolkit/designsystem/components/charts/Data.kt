package com.vald3nir.toolkit.designsystem.components.charts

import androidx.compose.ui.graphics.Color
import java.util.Locale

fun formatChartValue(value: Number): String {
    val floatVal = value.toFloat()
    return when {
        floatVal >= 1_000_000f -> String.format(Locale.getDefault(), "%.0fM", floatVal / 1_000_000f)
        floatVal >= 1_000f -> String.format(Locale.getDefault(), "%.0fK", floatVal / 1_000f)
        else -> String.format(Locale.getDefault(), "%.0f", floatVal)
    }
}

data class ProgressChartColorThresholdDTO(
    val upToPercentage: Int,
    val color: Color
)

data class ItemChartDTO(
    val value: Float,
    val label: String,
    val color: Color? = null
)

fun List<ItemChartDTO>.sum(): Float = sumOf { it.value.toDouble() }.toFloat()

data class ToolkitMultilineSeriesDTO(
    val label: String,
    val color: Color,
    val items: List<ItemChartDTO>
)