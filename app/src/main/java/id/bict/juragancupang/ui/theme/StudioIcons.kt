package id.bict.juragancupang.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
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

/** Handcrafted Compose Canvas vector icon kit for Betta Studio 3D. */
object StudioIcons {

    @Composable
    fun Coin(color: Color = StudioColors.Honey, size: Dp = 17.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            val c = Offset(w * 0.50f, h * 0.50f)
            drawCircle(color.copy(alpha = 0.24f), radius = w * 0.43f, center = c)
            drawCircle(color, radius = w * 0.43f, center = c, style = Stroke(width = w * 0.11f))
            drawCircle(color.copy(alpha = 0.65f), radius = w * 0.26f, center = c, style = Stroke(width = w * 0.07f))
            drawLine(color, Offset(w * 0.50f, h * 0.34f), Offset(w * 0.50f, h * 0.66f), strokeWidth = w * 0.11f, cap = StrokeCap.Round)
        }
    }

    @Composable
    fun Star(color: Color = StudioColors.Honey, size: Dp = 14.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            val cx = w * 0.50f; val cy = h * 0.52f
            val rOut = w * 0.44f; val rIn = w * 0.19f
            val p = Path()
            for (i in 0 until 10) {
                val r = if (i % 2 == 0) rOut else rIn
                val ang = Math.toRadians(-90.0 + i * 36.0)
                val px = cx + (kotlin.math.cos(ang) * r).toFloat()
                val py = cy + (kotlin.math.sin(ang) * r).toFloat()
                if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
            }
            p.close()
            drawPath(p, color)
        }
    }

    @Composable
    fun Eye(color: Color = StudioColors.Ink, size: Dp = 16.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            val p = Path().apply {
                moveTo(w * 0.10f, h * 0.50f)
                cubicTo(w * 0.30f, h * 0.20f, w * 0.70f, h * 0.20f, w * 0.90f, h * 0.50f)
                cubicTo(w * 0.70f, h * 0.80f, w * 0.30f, h * 0.80f, w * 0.10f, h * 0.50f)
                close()
            }
            drawPath(p, color, style = Stroke(width = w * 0.11f, join = StrokeJoin.Round))
            drawCircle(color, radius = w * 0.14f, center = Offset(w * 0.50f, h * 0.50f))
        }
    }

    @Composable
    fun Jar(color: Color = StudioColors.Ink, size: Dp = 15.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            drawRoundRect(
                color = color,
                topLeft = Offset(w * 0.24f, h * 0.24f),
                size = Size(w * 0.52f, h * 0.62f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                style = Stroke(width = w * 0.11f)
            )
            drawLine(color, Offset(w * 0.28f, h * 0.16f), Offset(w * 0.72f, h * 0.16f), strokeWidth = w * 0.12f, cap = StrokeCap.Round)
            drawLine(color.copy(alpha = 0.6f), Offset(w * 0.30f, h * 0.44f), Offset(w * 0.70f, h * 0.44f), strokeWidth = w * 0.08f)
        }
    }

    @Composable
    fun Tank(color: Color = StudioColors.Ink, size: Dp = 15.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            drawRoundRect(
                color = color,
                topLeft = Offset(w * 0.12f, h * 0.24f),
                size = Size(w * 0.76f, h * 0.54f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                style = Stroke(width = w * 0.11f)
            )
            drawLine(color.copy(alpha = 0.65f), Offset(w * 0.16f, h * 0.40f), Offset(w * 0.84f, h * 0.40f), strokeWidth = w * 0.08f)
            drawCircle(color, radius = w * 0.07f, center = Offset(w * 0.56f, h * 0.58f))
        }
    }

    @Composable
    fun Heart(color: Color = StudioColors.Ink, size: Dp = 15.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            val p = Path().apply {
                moveTo(w * 0.50f, h * 0.82f)
                cubicTo(w * 0.14f, h * 0.58f, w * 0.14f, h * 0.22f, w * 0.34f, h * 0.22f)
                cubicTo(w * 0.44f, h * 0.22f, w * 0.50f, h * 0.32f, w * 0.50f, h * 0.36f)
                cubicTo(w * 0.50f, h * 0.32f, w * 0.56f, h * 0.22f, w * 0.66f, h * 0.22f)
                cubicTo(w * 0.86f, h * 0.22f, w * 0.86f, h * 0.58f, w * 0.50f, h * 0.82f)
                close()
            }
            drawPath(p, color)
        }
    }

    @Composable
    fun Pause(color: Color = StudioColors.Ink, size: Dp = 16.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            drawRoundRect(color, Offset(w * 0.22f, h * 0.18f), Size(w * 0.20f, h * 0.64f), CornerRadius(w * 0.06f, w * 0.06f))
            drawRoundRect(color, Offset(w * 0.58f, h * 0.18f), Size(w * 0.20f, h * 0.64f), CornerRadius(w * 0.06f, w * 0.06f))
        }
    }

    @Composable
    fun Play(color: Color = StudioColors.WoodDark, size: Dp = 18.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            val p = Path().apply {
                moveTo(w * 0.24f, h * 0.16f)
                lineTo(w * 0.84f, h * 0.50f)
                lineTo(w * 0.24f, h * 0.84f)
                close()
            }
            drawPath(p, color)
        }
    }

    @Composable
    fun Feed(color: Color = StudioColors.Honey, size: Dp = 18.dp, accent: Color = StudioColors.CyanIce) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            drawCircle(color, radius = w * 0.13f, center = Offset(w * 0.34f, h * 0.36f))
            drawCircle(color, radius = w * 0.14f, center = Offset(w * 0.66f, h * 0.38f))
            drawCircle(color, radius = w * 0.15f, center = Offset(w * 0.50f, h * 0.70f))
            drawCircle(accent, radius = w * 0.095f, center = Offset(w * 0.50f, h * 0.18f))
        }
    }

    @Composable
    fun WaterDrop(color: Color = StudioColors.Sky, size: Dp = 18.dp, accent: Color = StudioColors.CyanIce) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            val p = Path().apply {
                moveTo(w * 0.50f, h * 0.12f)
                cubicTo(w * 0.78f, h * 0.44f, w * 0.82f, h * 0.78f, w * 0.50f, h * 0.86f)
                cubicTo(w * 0.18f, h * 0.78f, w * 0.22f, h * 0.44f, w * 0.50f, h * 0.12f)
                close()
            }
            drawPath(p, color)
            drawCircle(accent.copy(alpha = 0.85f), radius = w * 0.085f, center = Offset(w * 0.41f, h * 0.59f))
        }
    }

    @Composable
    fun Shop(color: Color = StudioColors.WoodDark, size: Dp = 18.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            drawRect(color, Offset(w * 0.18f, h * 0.44f), Size(w * 0.64f, h * 0.42f), style = Stroke(width = w * 0.10f))
            val awning = Path().apply {
                moveTo(w * 0.12f, h * 0.44f)
                lineTo(w * 0.24f, h * 0.16f)
                lineTo(w * 0.76f, h * 0.16f)
                lineTo(w * 0.88f, h * 0.44f)
                close()
            }
            drawPath(awning, color)
        }
    }

    @Composable
    fun KiosTag(color: Color = StudioColors.Ink, size: Dp = 15.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            val tag = Path().apply {
                moveTo(w * 0.18f, h * 0.18f)
                lineTo(w * 0.54f, h * 0.18f)
                lineTo(w * 0.86f, h * 0.50f)
                lineTo(w * 0.50f, h * 0.86f)
                lineTo(w * 0.18f, h * 0.54f)
                close()
            }
            drawPath(tag, color, style = Stroke(width = w * 0.11f, join = StrokeJoin.Round))
            drawCircle(color, radius = w * 0.085f, center = Offset(w * 0.36f, h * 0.36f))
        }
    }

    @Composable
    fun Compass(color: Color = StudioColors.Honey, size: Dp = 18.dp, accent: Color = StudioColors.CyanIce) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            drawCircle(color, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = w * 0.105f))
            val northNeedle = Path().apply {
                moveTo(w * 0.69f, h * 0.31f)
                lineTo(w * 0.43f, h * 0.43f)
                lineTo(w * 0.57f, h * 0.57f)
                close()
            }
            val southNeedle = Path().apply {
                moveTo(w * 0.31f, h * 0.69f)
                lineTo(w * 0.43f, h * 0.43f)
                lineTo(w * 0.57f, h * 0.57f)
                close()
            }
            drawPath(northNeedle, accent)
            drawPath(southNeedle, color.copy(alpha = 0.78f))
        }
    }

    @Composable
    fun MenuGrid(color: Color = StudioColors.Honey, size: Dp = 18.dp, accent: Color = StudioColors.CyanIce) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            val s = w * 0.28f
            val r = CornerRadius(w * 0.06f, w * 0.06f)
            drawRoundRect(color, Offset(w * 0.17f, h * 0.17f), Size(s, s), r)
            drawRoundRect(accent, Offset(w * 0.55f, h * 0.17f), Size(s, s), r)
            drawRoundRect(color, Offset(w * 0.17f, h * 0.55f), Size(s, s), r)
            drawRoundRect(color, Offset(w * 0.55f, h * 0.55f), Size(s, s), r)
        }
    }

    @Composable
    fun Fish(color: Color = StudioColors.Sky, size: Dp = 18.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            val body = Path().apply {
                moveTo(w * 0.85f, h * 0.50f)
                cubicTo(w * 0.65f, h * 0.26f, w * 0.40f, h * 0.30f, w * 0.32f, h * 0.50f)
                cubicTo(w * 0.40f, h * 0.70f, w * 0.65f, h * 0.74f, w * 0.85f, h * 0.50f)
                close()
            }
            val tail = Path().apply {
                moveTo(w * 0.36f, h * 0.50f)
                lineTo(w * 0.10f, h * 0.20f)
                lineTo(w * 0.16f, h * 0.50f)
                lineTo(w * 0.10f, h * 0.80f)
                close()
            }
            drawPath(tail, color.copy(alpha = 0.92f))
            drawPath(body, color)
            drawCircle(Color(0xFF04182E), radius = w * 0.055f, center = Offset(w * 0.72f, h * 0.46f))
        }
    }

    @Composable
    fun Settings(color: Color = StudioColors.Ink, size: Dp = 15.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            val cx = w * 0.50f; val cy = h * 0.50f
            drawCircle(color, radius = w * 0.25f, center = Offset(cx, cy), style = Stroke(width = w * 0.13f))
            for (i in 0 until 6) {
                val ang = Math.toRadians(i * 60.0)
                val x1 = cx + (kotlin.math.cos(ang) * w * 0.30f).toFloat()
                val y1 = cy + (kotlin.math.sin(ang) * h * 0.30f).toFloat()
                val x2 = cx + (kotlin.math.cos(ang) * w * 0.43f).toFloat()
                val y2 = cy + (kotlin.math.sin(ang) * h * 0.43f).toFloat()
                drawLine(color, Offset(x1, y1), Offset(x2, y2), strokeWidth = w * 0.13f, cap = StrokeCap.Round)
            }
        }
    }

    @Composable
    fun Trophy(color: Color = StudioColors.Honey, size: Dp = 18.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            val cup = Path().apply {
                moveTo(w * 0.24f, h * 0.18f)
                lineTo(w * 0.76f, h * 0.18f)
                cubicTo(w * 0.74f, h * 0.52f, w * 0.58f, h * 0.60f, w * 0.50f, h * 0.60f)
                cubicTo(w * 0.42f, h * 0.60f, w * 0.26f, h * 0.52f, w * 0.24f, h * 0.18f)
                close()
            }
            drawPath(cup, color)
            drawLine(color, Offset(w * 0.50f, h * 0.60f), Offset(w * 0.50f, h * 0.78f), strokeWidth = w * 0.12f, cap = StrokeCap.Round)
            drawLine(color, Offset(w * 0.32f, h * 0.82f), Offset(w * 0.68f, h * 0.82f), strokeWidth = w * 0.12f, cap = StrokeCap.Round)
        }
    }

    @Composable
    fun CloseX(color: Color = StudioColors.Ink, size: Dp = 15.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            val sw = w * 0.15f
            drawLine(color, Offset(w * 0.22f, h * 0.22f), Offset(w * 0.78f, h * 0.78f), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(color, Offset(w * 0.78f, h * 0.22f), Offset(w * 0.22f, h * 0.78f), strokeWidth = sw, cap = StrokeCap.Round)
        }
    }

    @Composable
    fun BackArrow(color: Color = StudioColors.Ink, size: Dp = 16.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            val p = Path().apply {
                moveTo(w * 0.52f, h * 0.22f)
                lineTo(w * 0.20f, h * 0.50f)
                lineTo(w * 0.52f, h * 0.78f)
            }
            drawPath(p, color, style = Stroke(width = w * 0.14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawLine(color, Offset(w * 0.24f, h * 0.50f), Offset(w * 0.82f, h * 0.50f), strokeWidth = w * 0.14f, cap = StrokeCap.Round)
        }
    }
}
