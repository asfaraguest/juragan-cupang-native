package id.bict.juragancupang.ui.theme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.bict.juragancupang.R

object StudioColors {
    val WoodDark = Color(0xFF23140B)
    val WoodBar = Color(0xFF4D2E1B)
    val WoodMid = Color(0xFF75462B)
    val WoodLight = Color(0xFF96613E)
    val Paper = Color(0xFFF6EFE0)
    val PaperSoft = Color(0xFFECDFC5)
    val PaperCard = Color(0xFFFCF8EE)
    val Ink = Color(0xFF1F1209)
    val Muted = Color(0xFF5A402B)
    val Honey = Color(0xFFF1B83E)
    val HoneyDark = Color(0xFFC28412)
    val Leaf = Color(0xFF3F8B2C)
    val LeafDark = Color(0xFF275B1A)
    val Sky = Color(0xFF287FA8)
    val SkyDark = Color(0xFF185370)
    val Coral = Color(0xFFCC4635)
    val CoralDark = Color(0xFF91281C)
    val TankDeep = Color(0xFF173A4A)
    val JarWaterTop = Color(0xFF9DD9E6)
    val JarWaterMid = Color(0xFF62B6CB)
    val JarWaterBot = Color(0xFF4496AD)
    val JarRim = Color(0xFF2B687B)
}

val AveriaDisplayFont = FontFamily(
    Font(R.font.averia_sans_libre_regular, FontWeight.Normal),
    Font(R.font.averia_sans_libre_bold, FontWeight.Bold)
)

enum class CraftTone(val bg: Color, val bgBottom: Color, val borderBottom: Color, val fg: Color) {
    HONEY(Color(0xFFF7C654), StudioColors.Honey, StudioColors.HoneyDark, StudioColors.Ink),
    LEAF(Color(0xFF4CA137), StudioColors.Leaf, StudioColors.LeafDark, Color.White),
    SKY(Color(0xFF3390BD), StudioColors.Sky, StudioColors.SkyDark, Color.White),
    CORAL(Color(0xFFD95544), StudioColors.Coral, StudioColors.CoralDark, Color.White),
    WOOD(StudioColors.WoodLight, StudioColors.WoodMid, Color(0xFF4F2F1C), StudioColors.PaperCard),
    PAPER(Color(0xFFFFFCF5), StudioColors.PaperCard, Color(0xFFD9C7A3), StudioColors.Ink)
}

@Composable
fun JuraganCupangTheme(content: @Composable () -> Unit) {
    val typo = Typography(
        headlineMedium = TextStyle(fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = StudioColors.Ink),
        titleLarge = TextStyle(fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = StudioColors.Ink),
        titleMedium = TextStyle(fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioColors.Ink),
        bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 13.sp, color = StudioColors.Ink),
        labelLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 13.sp)
    )
    MaterialTheme(typography = typo, content = content)
}

@Composable
fun CraftButton(
    text: String,
    modifier: Modifier = Modifier,
    tone: CraftTone = CraftTone.PAPER,
    enabled: Boolean = true,
    fontSize: TextUnit = 13.sp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    leading: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val lipHeight by animateDpAsState(targetValue = if (pressed && enabled) 1.dp else 2.5.dp, label = "btnLip")
    val topPad by animateDpAsState(targetValue = if (pressed && enabled) 1.5.dp else 0.dp, label = "btnPressPad")

    val bgTop = if (enabled) tone.bg else Color(0xFFE3DAC6)
    val bgBot = if (enabled) tone.bgBottom else Color(0xFFD4C9B2)
    val innerLip = if (enabled) tone.borderBottom else Color(0xFFB5A58A)
    val fg = if (enabled) tone.fg else Color(0xFF6B5946)
    val outerBorder = if (enabled) StudioColors.WoodDark else Color(0xFF7C6752)
    val shape = RoundedCornerShape(10.dp)

    // Solid bottom wood lip wrapper matching HTML craft button bevel
    Box(
        modifier = modifier
            .padding(top = topPad)
            .clip(shape)
            .background(outerBorder)
            .padding(bottom = lipHeight),
        propagateMinConstraints = true
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .background(Brush.verticalGradient(listOf(bgTop, bgBot)))
                .drawBehind {
                    val h = 2.5.dp.toPx()
                    drawRect(
                        color = innerLip,
                        topLeft = Offset(0f, size.height - h),
                        size = Size(size.width, h)
                    )
                }
                .border(1.8.dp, outerBorder, shape)
                .clickable(enabled = enabled, interactionSource = interaction, indication = null, onClick = onClick)
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (leading != null) leading()
                Text(
                    text = text,
                    color = fg,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CraftCard(
    modifier: Modifier = Modifier,
    bgColor: Color = StudioColors.PaperCard,
    borderColor: Color = StudioColors.WoodDark,
    cornerRadius: Dp = 14.dp,
    elevationLip: Dp = 3.5.dp,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(borderColor)
            .padding(bottom = elevationLip),
        propagateMinConstraints = true
    ) {
        Column(
            modifier = Modifier
                .clip(shape)
                .background(bgColor)
                .border(2.dp, borderColor, shape)
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun WoodPlankBar(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 13.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 9.dp, vertical = 7.dp),
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(StudioColors.WoodDark)
            .padding(bottom = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Brush.verticalGradient(listOf(Color(0xFF633B24), Color(0xFF492A18))))
                .drawBehind {
                    // Subtle top grain rim highlight
                    drawLine(
                        color = Color(0x40F4D7A8),
                        start = Offset(0f, 1.5.dp.toPx()),
                        end = Offset(size.width, 1.5.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                .border(2.dp, StudioColors.WoodDark, shape)
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            content = content
        )
    }
}

@Composable
fun CraftPill(
    modifier: Modifier = Modifier,
    bgColor: Color = StudioColors.Paper,
    borderColor: Color = StudioColors.WoodDark,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(bgColor)
            .border(1.8.dp, borderColor, RoundedCornerShape(9.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        content = content
    )
}

@Composable
fun StatBar(
    label: String,
    value: Float,
    maxVal: Float = 100f,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val pct = (value / maxVal).coerceIn(0f, 1f)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StudioColors.Muted)
            Text("${value.toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink, style = TextStyle(fontFeatureSettings = "tnum"))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFFE5D8BF))
                .border(1.dp, StudioColors.WoodDark.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(pct)
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(barColor)
            )
        }
    }
}

fun parseHexColor(hex: String, fallback: Color = StudioColors.Sky): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}
