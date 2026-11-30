package id.bict.juragancupang.ui.theme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.graphics.graphicsLayer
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

/**
 * Bioluminescent Ocean-Glass Aquarist Studio Design System.
 * Replaces heavy paper/wood panels with sleek dark-slate glass capsules
 * that harmonize directly with the live 3D OpenGL ES aquascape.
 */
object StudioColors {
    // Core Glass & Ocean Slate Surfaces
    val GlassDeep = Color(0xEB081923)
    val GlassSurface = Color(0xDF0E2736)
    val GlassCard = Color(0xEB123244)
    val GlassCardLight = Color(0xF0173E54)
    val GlassBorder = Color(0x584DD4E8)
    val GlassBorderBright = Color(0xAA6AE6F7)

    // Warm Back-Compat & Accent Aliases (remapped cleanly to cohesive Ocean-Glass palette)
    val WoodDark = Color(0xFF06131B)
    val WoodBar = Color(0xEB0A202D)
    val WoodMid = Color(0xFF1A465D)
    val WoodLight = Color(0xFF265F7D)
    val Paper = Color(0xEC0D2432)
    val PaperSoft = Color(0xE8133142)
    val PaperCard = Color(0xF0112D3E)
    val Ink = Color(0xFFF3FAFD)
    val Muted = Color(0xFF9AC2D3)

    // Game Semantic Accents
    val Honey = Color(0xFFFFBE3D)
    val HoneyDark = Color(0xFFD98714)
    val Leaf = Color(0xFF22C55E)
    val LeafDark = Color(0xFF15803D)
    val Sky = Color(0xFF22D3EE)
    val SkyDark = Color(0xFF0284C7)
    val Coral = Color(0xFFF43F5E)
    val CoralDark = Color(0xFFBE123C)
    val TankDeep = Color(0xFF071923)

    // Sunlit Aquarium Jar Interior
    val JarWaterTop = Color(0xFF207E99)
    val JarWaterMid = Color(0xFF13556B)
    val JarWaterBot = Color(0xFF0A3242)
    val JarRim = Color(0xFF56CFE1)
}

val AveriaDisplayFont = FontFamily(
    Font(R.font.averia_sans_libre_regular, FontWeight.Normal),
    Font(R.font.averia_sans_libre_bold, FontWeight.Bold)
)

enum class CraftTone(
    val bgTop: Color,
    val bgBottom: Color,
    val lipColor: Color,
    val borderColor: Color,
    val fg: Color
) {
    HONEY(Color(0xFFFFCF5C), StudioColors.Honey, Color(0xFFC47A0D), Color(0xFF7C4A05), Color(0xFF1F1205)),
    LEAF(Color(0xFF34D399), Color(0xFF16A34A), Color(0xFF0F6D31), Color(0xFF0B4621), Color(0xFF031F0E)),
    SKY(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF035E8F), Color(0xFF093E5C), Color(0xFFF8FDFF)),
    CORAL(Color(0xFFFB7185), Color(0xFFE11D48), Color(0xFF9F1239), Color(0xFF6B0B25), Color(0xFFFFF7F8)),
    WOOD(Color(0xFF1D4961), Color(0xFF123244), Color(0xFF091E29), StudioColors.GlassBorderBright, StudioColors.Ink),
    PAPER(Color(0xFF163A4E), Color(0xFF0F2938), Color(0xFF081A24), StudioColors.GlassBorder, StudioColors.Ink)
}

@Composable
fun JuraganCupangTheme(content: @Composable () -> Unit) {
    val colors = darkColorScheme(
        primary = StudioColors.Sky,
        onPrimary = Color(0xFF04131B),
        secondary = StudioColors.Honey,
        onSecondary = Color(0xFF1F1205),
        tertiary = StudioColors.Leaf,
        onTertiary = Color(0xFF031F0E),
        background = StudioColors.GlassDeep,
        onBackground = StudioColors.Ink,
        surface = StudioColors.GlassSurface,
        onSurface = StudioColors.Ink,
        surfaceVariant = StudioColors.GlassCard,
        onSurfaceVariant = StudioColors.Muted,
        error = StudioColors.Coral,
        onError = Color.White,
        outline = StudioColors.GlassBorder
    )
    val typo = Typography(
        headlineMedium = TextStyle(fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = StudioColors.Ink),
        titleLarge = TextStyle(fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = StudioColors.Ink),
        titleMedium = TextStyle(fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioColors.Ink),
        bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 13.sp, color = StudioColors.Ink),
        labelLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.Ink)
    )
    MaterialTheme(colorScheme = colors, typography = typo) {
        CompositionLocalProvider(LocalContentColor provides StudioColors.Ink, content = content)
    }
}

@Composable
fun CraftButton(
    text: String,
    modifier: Modifier = Modifier,
    tone: CraftTone = CraftTone.PAPER,
    enabled: Boolean = true,
    fontSize: TextUnit = 12.5.sp,
    minHeight: Dp = 38.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
    leading: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val lipHeight by animateDpAsState(targetValue = if (pressed && enabled) 1.dp else 3.dp, animationSpec = tween(durationMillis = 45), label = "btnLip")
    val scale by animateFloatAsState(targetValue = if (pressed && enabled) 0.96f else 1f, animationSpec = tween(durationMillis = 45), label = "btnScale")

    val bgTop = if (enabled) tone.bgTop else Color(0xFF1B303D)
    val bgBot = if (enabled) tone.bgBottom else Color(0xFF13242E)
    val lip = if (enabled) tone.lipColor else Color(0xFF0C1820)
    val borderCol = if (enabled) tone.borderColor else Color(0xFF284150)
    val fg = if (enabled) tone.fg else Color(0xFF6B8A9B)
    val shape = RoundedCornerShape(11.dp)

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(Color(0xFF040D13))
            .padding(bottom = lipHeight),
        propagateMinConstraints = true
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = minHeight)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(bgTop, bgBot)))
                .drawBehind {
                    val h = 2.dp.toPx()
                    drawRect(lip, Offset(0f, size.height - h), Size(size.width, h))
                    drawLine(Color(0x38FFFFFF), Offset(0f, 1.dp.toPx()), Offset(size.width, 1.dp.toPx()), strokeWidth = 1.dp.toPx())
                }
                .border(1.2.dp, borderCol, shape)
                .clickable(enabled = enabled, interactionSource = interaction, indication = null, onClick = onClick)
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (leading != null) leading()
                if (text.isNotEmpty()) {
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
}

@Composable
fun CraftCard(
    modifier: Modifier = Modifier,
    bgColor: Color = StudioColors.GlassCard,
    borderColor: Color = StudioColors.GlassBorder,
    cornerRadius: Dp = 15.dp,
    elevationLip: Dp = 2.5.dp,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF040D13))
            .padding(bottom = elevationLip),
        propagateMinConstraints = true
    ) {
        Column(
            modifier = Modifier
                .clip(shape)
                .background(bgColor)
                .drawBehind {
                    drawLine(
                        color = Color(0x22FFFFFF),
                        start = Offset(0f, 1.dp.toPx()),
                        end = Offset(size.width, 1.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                .border(1.3.dp, borderColor, shape)
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun WoodPlankBar(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF040C12))
            .padding(bottom = 2.dp),
        propagateMinConstraints = true
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Brush.verticalGradient(listOf(Color(0xEB102C3D), Color(0xEB081A25))))
                .drawBehind {
                    drawLine(Color(0x366CE8FA), Offset(0f, 1.dp.toPx()), Offset(size.width, 1.dp.toPx()), strokeWidth = 1.dp.toPx())
                }
                .border(1.3.dp, StudioColors.GlassBorder, shape)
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
    bgColor: Color = StudioColors.GlassSurface,
    borderColor: Color = StudioColors.GlassBorder,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .border(1.2.dp, borderColor, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.5.dp),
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
    val pct by animateFloatAsState(targetValue = (value / maxVal).coerceIn(0f, 1f), animationSpec = tween(durationMillis = 110), label = "statPct")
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
                .background(Color(0xFF071620))
                .border(1.dp, Color(0x404DD4E8), RoundedCornerShape(999.dp))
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
