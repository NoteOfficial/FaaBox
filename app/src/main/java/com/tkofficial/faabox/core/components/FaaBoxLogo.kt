package com.tkofficial.faabox.core.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tkofficial.faabox.core.theme.FaaBoxThemeTokens

@Composable
fun FaaBoxLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val palette = FaaBoxThemeTokens.palette
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val grad = Brush.linearGradient(
            colors = listOf(palette.accent, palette.accentSecondary),
            start = Offset.Zero,
            end = Offset(w, h)
        )
        // Outer rounded cinema box frame
        drawRoundRect(
            brush = grad,
            topLeft = Offset(w * 0.08f, h * 0.08f),
            size = Size(w * 0.84f, h * 0.84f),
            cornerRadius = CornerRadius(w * 0.26f, w * 0.26f),
            style = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
        )
        // Inner soft glass fill
        drawRoundRect(
            color = palette.accent.copy(alpha = 0.14f),
            topLeft = Offset(w * 0.14f, h * 0.14f),
            size = Size(w * 0.72f, h * 0.72f),
            cornerRadius = CornerRadius(w * 0.2f, w * 0.2f)
        )
        // Play triangle
        val playPath = Path().apply {
            moveTo(w * 0.39f, h * 0.31f)
            lineTo(w * 0.72f, h * 0.50f)
            lineTo(w * 0.39f, h * 0.69f)
            close()
        }
        drawPath(path = playPath, brush = grad)
    }
}

@Composable
fun FaaBoxWordmark(
    modifier: Modifier = Modifier,
    markSize: Dp = 30.dp,
    fontSizeSp: Float = 20f
) {
    val palette = FaaBoxThemeTokens.palette
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FaaBoxLogoMark(size = markSize)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Faa",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = fontSizeSp.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                ),
                color = palette.textPrimary
            )
            Text(
                text = "Box",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = fontSizeSp.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                ),
                color = palette.accent
            )
        }
    }
}
