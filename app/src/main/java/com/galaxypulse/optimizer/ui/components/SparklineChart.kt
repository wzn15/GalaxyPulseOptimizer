package com.galaxypulse.optimizer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxypulse.optimizer.ui.theme.pulseCardBorder
import com.galaxypulse.optimizer.ui.theme.pulseCardColors

@Composable
fun SparklineMetricCard(
    title: String,
    valueText: String,
    samples: List<Float>,
    color: Color,
    minValue: Float? = null,
    maxValue: Float? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = pulseCardColors(),
        border = pulseCardBorder()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(title, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(valueText, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = color)
            }
            Spacer(Modifier.height(6.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
            ) {
                if (samples.size < 2) {
                    drawLine(
                        color = color.copy(alpha = 0.45f),
                        start = Offset(0f, size.height / 2f),
                        end = Offset(size.width, size.height / 2f),
                        strokeWidth = 3f
                    )
                    return@Canvas
                }
                val lo = minValue ?: (samples.minOrNull() ?: 0f)
                val hi = maxValue ?: (samples.maxOrNull() ?: 1f)
                val span = (hi - lo).takeIf { it > 0.001f } ?: 1f

                val linePath = Path()
                val fillPath = Path()
                samples.forEachIndexed { idx, v ->
                    val x = idx.toFloat() / (samples.size - 1).toFloat() * size.width
                    val norm = ((v - lo) / span).coerceIn(0f, 1f)
                    val y = size.height - (norm * (size.height - 6f)) - 3f
                    if (idx == 0) {
                        linePath.moveTo(x, y)
                        fillPath.moveTo(x, size.height)
                        fillPath.lineTo(x, y)
                    } else {
                        linePath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                }
                fillPath.lineTo(size.width, size.height)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(color.copy(alpha = 0.32f), color.copy(alpha = 0.02f))
                    )
                )
                drawPath(
                    path = linePath,
                    color = color,
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                )
            }
        }
    }
}
