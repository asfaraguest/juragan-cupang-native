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
 * Aquarist Cabinet & Sunlit Aquarium Studio Design System.
 * Grounds the live 3D OpenGL ES tank with a tactile Teak/Brass aquarium stand,
 * subtle translucent corner HUD pills, and crisp daylight catalog surfaces for
 * Storefront, Findex Encyclopedia, and Breeding Lab modals.
 */
object StudioColors {
    // 1. Translucent Water-HUD & Expedition Dark Slate Tokens
    val HudPill = Color(0xCC0A1C24)
    val HudPillBorder = Color(0x5485C7D9)
    val GlassDeep = Color(0xE80A1D26)
    val GlassSurface = Color(0xD80F2936)
    val GlassCard = Color(0xE8133240)
    val GlassCardLight = Color(0xF2194254)
    val GlassBorder = Color(0x4D78C2D4)
    val GlassBorderBright = Color(0x8CA7DCE8)

    // 2. Tactile Teak & Brass Aquarium Stand Cabinet
    val CabinetTop = Color(0xFF422A1C)
    val CabinetMid = Color(0xFF2D1C13)
    val CabinetBot = Color(0xFF1B100A)
    val Brass = Color(0xFFC99648)
    val BrassSoft = Color(0x66C99648)

    // 3. Harmonized Teak & Brass Aquarist Storefront & Specimen Logbook (Modals & Inspector)
    val CatalogBg = Color(0xFF281911)
    val CatalogSoft = Color(0xFF1D110B)
    val CatalogCard = Color(0xFF362217)
    val CatalogBorder = Color(0x80C99648)
    val CatalogInk = Color(0xFFFFF5E4)
    val CatalogMuted = Color(0xFFD2BEA3)
    // Rich deep-lagoon aqua backdrop for fish specimen thumbnails so iridescent & red/blue fins pop cleanly
    val JarLightTop = Color(0xFF1A6B82)
    val JarLightMid = Color(0xFF114B5E)
    val JarLightBot = Color(0xFF0A2E3B)

    // Back-compat aliases (kept for ExpeditionScreen & shared components)
    val WoodDark = Color(0xFF1B110B)
    val WoodBar = Color(0xFF2E1D14)
    val WoodMid = Color(0xFF5A3E2C)
    val WoodLight = Color(0xFF8A6347)
    val Paper = Color(0xFFF2F6F5)
    val PaperSoft = Color(0xFFE3ECEA)
    val PaperCard = Color(0xFFFFFFFF)
    val Ink = Color(0xFFF4FAFC)
    val Muted = Color(0xFFA0C2CE)

    // Game Semantic Accents
    val Honey = Color(0xFFF5B638)
    val HoneyDark = Color(0xFFC88012)
    val Leaf = Color(0xFF22B565)
    val LeafDark = Color(0xFF157D43)
    val Sky = Color(0xFF22BCE0)
    val SkyDark = Color(0xFF027EB5)
    val Coral = Color(0xFFE6465B)
    val CoralDark = Color(0xFFB31936)
    val TankDeep = Color(0xFF071923)

    // Aquarium Jar Interior (Dark HUD / Soliter)
    val JarWaterTop = Color(0xFF2485A1)
    val JarWaterMid = Color(0xFF155B73)
    val JarWaterBot = Color(0xFF0A3445)
    val JarRim = Color(0xFF6CD2E3)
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
    HONEY(Color(0xFFFFD15C), Color(0xFFF0A824), Color(0xFFB7740E), Color(0xFF8A5408), Color(0xFF261603)),
    LEAF(Color(0xFF3AD181), Color(0xFF1BA35A), Color(0xFF106F3C), Color(0xFF0C522B), Color(0xFF032311)),
    SKY(Color(0xFF42C4F0), Color(0xFF0A8BC4), Color(0xFF065E8A), Color(0xFF08486B), Color(0xFFFFFFFF)),
    CORAL(Color(0xFFF6657A), Color(0xFFD62745), Color(0xFF96152B), Color(0xFF6E0D1F), Color(0xFFFFFFFF)),
    WOOD(Color(0xFF4B3222), Color(0xFF332016), Color(0xFF1B100A), StudioColors.Brass, Color(0xFFFFF5E4)),
    PAPER(Color(0xFF1C3A48), Color(0xFF122833), Color(0xFF09171E), Color(0x5885C7D9), Color(0xFFF1F8FA)),
    CATALOG(Color(0xFF472F21), Color(0xFF311F15), Color(0xFF1B100A), StudioColors.BrassSoft, Color(0xFFFFF5E4))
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
    minHeight: Dp = 42.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    leading: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val lipHeight by animateDpAsState(targetValue = if (pressed && enabled) 1.dp else 2.5.dp, animationSpec = tween(durationMillis = 45), label = "btnLip")
    val scale by animateFloatAsState(targetValue = if (pressed && enabled) 0.965f else 1f, animationSpec = tween(durationMillis = 45), label = "btnScale")

    val isLightDisabled = !enabled && tone == CraftTone.CATALOG
    val bgTop = when {
        enabled -> tone.bgTop
        isLightDisabled -> Color(0xFFDCE5E4)
        else -> Color(0xFF1F323D)
    }
    val bgBot = when {
        enabled -> tone.bgBottom
        isLightDisabled -> Color(0xFFCFDAD8)
        else -> Color(0xFF16252E)
    }
    val lip = when {
        enabled -> tone.lipColor
        isLightDisabled -> Color(0xFFB3C3C0)
        else -> Color(0xFF0E181F)
    }
    val borderCol = when {
        enabled -> tone.borderColor
        isLightDisabled -> Color(0xFFB9C9C7)
        else -> Color(0xFF2B4350)
    }
    val fg = when {
        enabled -> tone.fg
        isLightDisabled -> Color(0xFF6B8188)
        else -> Color(0xFF718E9C)
    }
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(lip)
            .padding(bottom = lipHeight),
        propagateMinConstraints = true
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = minHeight)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(bgTop, bgBot)))
                .drawBehind {
                    drawLine(Color(0x3DFFFFFF), Offset(0f, 1.dp.toPx()), Offset(size.width, 1.dp.toPx()), strokeWidth = 1.dp.toPx())
                }
                .border(1.dp, borderCol, shape)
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
    cornerRadius: Dp = 14.dp,
    elevationLip: Dp = 2.dp,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val isLight = (bgColor.red + bgColor.green + bgColor.blue) > 1.8f
    val shadowLip = if (isLight) Color(0xFFBCCBC8) else Color(0xFF061117)
    Box(
        modifier = modifier
            .clip(shape)
            .background(shadowLip)
            .padding(bottom = elevationLip),
        propagateMinConstraints = true
    ) {
        Column(
            modifier = Modifier
                .clip(shape)
                .background(bgColor)
                .drawBehind {
                    drawLine(
                        color = if (isLight) Color(0x99FFFFFF) else Color(0x20FFFFFF),
                        start = Offset(0f, 1.dp.toPx()),
                        end = Offset(size.width, 1.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                .border(1.1.dp, borderColor, shape)
                .padding(contentPadding),
            content = content
        )
    }
}

/** Tactile Teak & Brass Aquarium Stand Bar used for Cabinet Docks and Modal Headers. */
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
            .background(Color(0xFF100905))
            .padding(bottom = 2.5.dp),
        propagateMinConstraints = true
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Brush.verticalGradient(listOf(StudioColors.CabinetTop, StudioColors.CabinetMid, StudioColors.CabinetBot)))
                .drawBehind {
                    drawLine(Color(0x45FFDCA6), Offset(0f, 1.dp.toPx()), Offset(size.width, 1.dp.toPx()), strokeWidth = 1.dp.toPx())
                }
                .border(1.1.dp, StudioColors.BrassSoft, shape)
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
    bgColor: Color = StudioColors.HudPill,
    borderColor: Color = StudioColors.HudPillBorder,
    minHeight: Dp = 36.dp,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = minHeight)
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(999.dp))
            .padding(horizontal = 11.dp, vertical = 6.dp),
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
    modifier: Modifier = Modifier,
    lightSurface: Boolean = false
) {
    val pct by animateFloatAsState(targetValue = (value / maxVal).coerceIn(0f, 1f), animationSpec = tween(durationMillis = 110), label = "statPct")
    val labelCol = if (lightSurface) StudioColors.CatalogMuted else StudioColors.Muted
    val valCol = if (lightSurface) StudioColors.CatalogInk else StudioColors.Ink
    val trackCol = if (lightSurface) Color(0xFFD7E3E1) else Color(0xFF071620)
    val trackBorder = if (lightSurface) Color(0xFFBCCDC9) else Color(0x3885C7D9)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = labelCol)
            Text("${value.toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = valCol, style = TextStyle(fontFeatureSettings = "tnum"))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(trackCol)
                .border(0.8.dp, trackBorder, RoundedCornerShape(999.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(pct)
                    .height(7.dp)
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
