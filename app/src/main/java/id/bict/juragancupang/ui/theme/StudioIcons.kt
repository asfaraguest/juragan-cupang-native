package id.bict.juragancupang.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Crisp hand-tuned Compose Canvas vector icon kit for native game HUD & navigation. */
object StudioIcons {

    @Composable
    fun Pause(color: Color = StudioColors.Ink, size: Dp = 16.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            drawRoundRect(color, Offset(w * 0.22f, h * 0.18f), Size(w * 0.20f, h * 0.64f))
            drawRoundRect(color, Offset(w * 0.58f, h * 0.18f), Size(w * 0.20f, h * 0.64f))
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
    fun Feed(color: Color = StudioColors.Ink, size: Dp = 18.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            drawCircle(color, radius = w * 0.13f, center = Offset(w * 0.34f, h * 0.34f))
            drawCircle(color, radius = w * 0.14f, center = Offset(w * 0.66f, h * 0.36f))
            drawCircle(color, radius = w * 0.15f, center = Offset(w * 0.50f, h * 0.68f))
            drawCircle(color.copy(alpha = 0.5f), radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.18f))
        }
    }

    @Composable
    fun WaterDrop(color: Color = StudioColors.Sky, size: Dp = 18.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            val p = Path().apply {
                moveTo(w * 0.50f, h * 0.12f)
                cubicTo(w * 0.78f, h * 0.44f, w * 0.82f, h * 0.78f, w * 0.50f, h * 0.86f)
                cubicTo(w * 0.18f, h * 0.78f, w * 0.22f, h * 0.44f, w * 0.50f, h * 0.12f)
                close()
            }
            drawPath(p, color)
            drawCircle(Color.White.copy(alpha = 0.55f), radius = w * 0.07f, center = Offset(w * 0.42f, h * 0.60f))
        }
    }

    @Composable
    fun Shop(color: Color = StudioColors.WoodDark, size: Dp = 18.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            drawRect(color, Offset(w * 0.18f, h * 0.42f), Size(w * 0.64f, h * 0.44f), style = Stroke(width = w * 0.10f))
            val awning = Path().apply {
                moveTo(w * 0.12f, h * 0.42f)
                lineTo(w * 0.24f, h * 0.16f)
                lineTo(w * 0.76f, h * 0.16f)
                lineTo(w * 0.88f, h * 0.42f)
                close()
            }
            drawPath(awning, color)
        }
    }

    @Composable
    fun Compass(color: Color = StudioColors.Ink, size: Dp = 18.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            drawCircle(color, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = w * 0.10f))
            val needle = Path().apply {
                moveTo(w * 0.68f, h * 0.30f)
                lineTo(w * 0.44f, h * 0.44f)
                lineTo(w * 0.32f, h * 0.70f)
                lineTo(w * 0.56f, h * 0.56f)
                close()
            }
            drawPath(needle, color)
        }
    }

    @Composable
    fun MenuGrid(color: Color = StudioColors.Ink, size: Dp = 18.dp) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width; val h = this.size.height
            val s = w * 0.28f
            drawRect(color, Offset(w * 0.17f, h * 0.17f), Size(s, s))
            drawRect(color, Offset(w * 0.55f, h * 0.17f), Size(s, s))
            drawRect(color, Offset(w * 0.17f, h * 0.55f), Size(s, s))
            drawRect(color, Offset(w * 0.55f, h * 0.55f), Size(s, s))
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
            drawPath(tail, color.copy(alpha = 0.85f))
            drawPath(body, color)
            drawCircle(Color(0xFF081923), radius = w * 0.055f, center = Offset(w * 0.72f, h * 0.46f))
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
            drawLine(color, Offset(w * 0.22f, h * 0.22f), Offset(w * 0.78f, h * 0.78f), strokeWidth = sw, cap = StrokeCap.Round, )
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
