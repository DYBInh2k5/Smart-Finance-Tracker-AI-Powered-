package com.example.myapplication.finance

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class SpendingData(val category: String, val amount: Float, val color: Color)

@Composable
fun SimpleBarChart(data: List<SpendingData>) {
    val maxAmount = data.maxOfOrNull { it.amount } ?: 1f

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(16.dp)
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val barWidth = canvasWidth / (data.size * 2f)

        data.forEachIndexed { index, spending ->
            val barHeight = (spending.amount / maxAmount) * canvasHeight
            val xOffset = (index * 2f + 0.5f) * barWidth
            val yOffset = canvasHeight - barHeight

            drawRect(
                color = spending.color,
                topLeft = Offset(xOffset, yOffset),
                size = Size(barWidth, barHeight)
            )
        }
        
        // Draw baseline
        drawLine(
            color = Color.Black,
            start = Offset(0f, canvasHeight),
            end = Offset(canvasWidth, canvasHeight),
            strokeWidth = 2f
        )
    }
}
