package id.bict.juragancupang.ui.theme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
    val Muted = Color(0xFF4A3423)
    val Honey = Color(0xFFEEB53A)
    val HoneyDark = Color(0xFFB87F12)
    val Leaf = Color(0xFF3B8229)
    val LeafDark = Color(0xFF255718)
    val Sky = Color(0xFF26769E)
    val SkyDark = Color(0xFF184F6B)
    val Coral = Color(0xFFC44232)
    val CoralDark = Color(0xFF8C261B)
    val TankDeep = Color(0xFF173A4A)
}

val AveriaDisplayFont = FontFamily(
    Font(R.font.averia_sans_libre_regular, FontWeight.Normal),
    Font(R.font.averia_sans_libre_bold, FontWeight.Bold)
)

enum class CraftTone(val bg: Color, val borderBottom: Color, val fg: Color) {
    HONEY(StudioColors.Honey, StudioColors.HoneyDark, StudioColors.Ink),
    LEAF(StudioColors.Leaf, StudioColors.LeafDark, Color.White),
    SKY(StudioColors.Sky, StudioColors.SkyDark, Color.White),
    CORAL(StudioColors.Coral, StudioColors.CoralDark, Color.White),
    WOOD(StudioColors.WoodMid, StudioColors.WoodDark, StudioColors.PaperCard),
    PAPER(StudioColors.PaperCard, StudioColors.PaperSoft, StudioColors.Ink)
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
    val yOffset by animateDpAsState(targetValue = if (pressed && enabled) 2.dp else 0.dp, label = "btnPress")
    val bg = if (enabled) tone.bg else Color(0xFFDED6C4)
    val fg = if (enabled) tone.fg else Color(0xFF4F3E2F)

    Box(
        modifier = modifier
            .offset(y = yOffset)
            .shadow(if (pressed || !enabled) 1.dp else 3.dp, RoundedCornerShape(10.dp), ambientColor = StudioColors.WoodDark)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(2.dp, StudioColors.WoodDark, RoundedCornerShape(10.dp))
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

@Composable
fun CraftCard(
    modifier: Modifier = Modifier,
    bgColor: Color = StudioColors.PaperCard,
    cornerRadius: Dp = 14.dp,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.border(2.dp, StudioColors.WoodDark, RoundedCornerShape(cornerRadius)),
        shape = RoundedCornerShape(cornerRadius),
        color = bgColor,
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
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
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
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
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(StudioColors.PaperSoft)
                .border(1.dp, StudioColors.WoodDark.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(pct)
                    .height(7.dp)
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
