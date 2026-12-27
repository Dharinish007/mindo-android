package com.mindo.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mindo.app.data.AppKey

/**
 * Crisp cut-paper vector app icons matching the approved Mindo prototype.
 */
@Composable
fun AppBrandIcon(
    key: AppKey,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val s = this.size.minDimension / 48f
        when (key) {
            AppKey.YT_LONG -> {
                drawRoundRect(
                    color = Color(0xFFB81D18),
                    topLeft = Offset(4f * s, 12f * s),
                    size = Size(40f * s, 27f * s),
                    cornerRadius = CornerRadius(9f * s, 9f * s),
                )
                drawRoundRect(
                    color = Color(0xFFE52D27),
                    topLeft = Offset(4f * s, 9f * s),
                    size = Size(40f * s, 27f * s),
                    cornerRadius = CornerRadius(9f * s, 9f * s),
                )
                val tri = Path().apply {
                    moveTo(20f * s, 17f * s)
                    lineTo(31f * s, 22.5f * s)
                    lineTo(20f * s, 28f * s)
                    close()
                }
                drawPath(tri, Color.White)
            }

            AppKey.YT_SHORTS -> {
                drawRoundRect(
                    color = Color(0xFFC43A1A),
                    topLeft = Offset(9f * s, 8f * s),
                    size = Size(30f * s, 35f * s),
                    cornerRadius = CornerRadius(10f * s, 10f * s),
                )
                drawRoundRect(
                    color = Color(0xFFFF5E3A),
                    topLeft = Offset(9f * s, 5f * s),
                    size = Size(30f * s, 35f * s),
                    cornerRadius = CornerRadius(10f * s, 10f * s),
                )
                val bolt = Path().apply {
                    moveTo(27f * s, 12f * s)
                    lineTo(17f * s, 24f * s)
                    lineTo(24f * s, 24f * s)
                    lineTo(21f * s, 33f * s)
                    lineTo(31f * s, 21f * s)
                    lineTo(24f * s, 21f * s)
                    close()
                }
                drawPath(bolt, Color(0xFFFFE169))
            }

            AppKey.INSTAGRAM -> {
                drawRoundRect(
                    color = Color(0xFFB01E51),
                    topLeft = Offset(7f * s, 9f * s),
                    size = Size(34f * s, 33f * s),
                    cornerRadius = CornerRadius(10f * s, 10f * s),
                )
                drawRoundRect(
                    color = Color(0xFFE1306C),
                    topLeft = Offset(7f * s, 6f * s),
                    size = Size(34f * s, 33f * s),
                    cornerRadius = CornerRadius(10f * s, 10f * s),
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(14f * s, 13f * s),
                    size = Size(20f * s, 20f * s),
                    cornerRadius = CornerRadius(6f * s, 6f * s),
                    style = Stroke(width = 3f * s),
                )
                drawCircle(
                    color = Color.White,
                    radius = 4.5f * s,
                    center = Offset(24f * s, 23f * s),
                    style = Stroke(width = 3f * s),
                )
                drawCircle(
                    color = Color.White,
                    radius = 1.9f * s,
                    center = Offset(30f * s, 17f * s),
                )
            }

            AppKey.TIKTOK -> {
                drawRoundRect(
                    color = Color(0xFF008C99),
                    topLeft = Offset(7f * s, 9f * s),
                    size = Size(34f * s, 33f * s),
                    cornerRadius = CornerRadius(10f * s, 10f * s),
                )
                drawRoundRect(
                    color = Color(0xFF12141C),
                    topLeft = Offset(7f * s, 6f * s),
                    size = Size(34f * s, 33f * s),
                    cornerRadius = CornerRadius(10f * s, 10f * s),
                )
                fun drawNote(color: Color, ox: Float, oy: Float) {
                    drawCircle(
                        color = color,
                        radius = 4.6f * s,
                        center = Offset((21f + ox) * s, (27f + oy) * s),
                        style = Stroke(width = 3.2f * s, cap = StrokeCap.Round),
                    )
                    val stem = Path().apply {
                        moveTo((25.5f + ox) * s, (27f + oy) * s)
                        lineTo((25.5f + ox) * s, (14f + oy) * s)
                        quadraticTo((26.5f + ox) * s, (18f + oy) * s, (32f + ox) * s, (19.5f + oy) * s)
                    }
                    drawPath(
                        stem,
                        color = color,
                        style = Stroke(width = 3.2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
                drawNote(Color(0xFF25F4EE), -1.4f, 1.0f)
                drawNote(Color(0xFFFE2C55), 1.4f, -0.5f)
                drawNote(Color.White, 0f, 0f)
            }
        }
    }
}
