package com.code4galaxy.splitvise.presentation.view.feature.groupdetailsscreen.PieChart

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke

data class PieSlice(val label: String, val value: Double, val color: Color)

@Composable
fun PieChart(
    slices: List<PieSlice>,
    modifier: Modifier = Modifier,
    strokeWidth: Float = 0f   // 0f = filled pie; set >0 for donut
) {
    val total = slices.sumOf { it.value }.coerceAtLeast(0.0001) // avoid div-by-zero
    Canvas(modifier) {
        val diameter = size.minDimension
        val radius = diameter / 2f
        val topLeft = (size.width - diameter) / 2f
        val rect = Rect(topLeft, (size.height - diameter) / 2f, topLeft + diameter, (size.height - diameter) / 2f + diameter)

        var startAngle = -90f
        slices.forEach { s ->
            val sweep = (s.value / total * 360f).toFloat()
            drawArc(
                color = s.color,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = strokeWidth == 0f,
                topLeft = rect.topLeft,
                size = rect.size,
                style = if (strokeWidth == 0f) Fill else Stroke(width = strokeWidth)
            )
            startAngle += sweep
        }
    }
}

@Composable
fun defaultSliceColors(): List<Color> = listOf(
    MaterialTheme.colorScheme.primary,
    MaterialTheme.colorScheme.tertiary,
    MaterialTheme.colorScheme.secondary,
    MaterialTheme.colorScheme.error,
    MaterialTheme.colorScheme.primaryContainer,
    MaterialTheme.colorScheme.secondaryContainer,
    MaterialTheme.colorScheme.tertiaryContainer,
)
