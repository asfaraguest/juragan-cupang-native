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
import androidx.compose.ui.draw.blur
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
    // 1. Deep Ocean Blue Frosted Glass & Luminous Ice-Blue Rims
    val HudPill = Color(0x7D082D52)
    val HudPillBorder = Color(0xB87DD3FC)
    val GlassDeep = Color(0x94051D38)
    val GlassSurface = Color(0x85092F54)
    val GlassCard = Color(0x8A0B3661)
    val GlassCardLight = Color(0xA6124B82)
    val GlassBorder = Color(0x8C60C5FA)
    val GlassBorderBright = Color(0xCCE0F2FE)

    // 2. Deep Ocean Blue Glass Dock & Header Tokens
    val CabinetTop = Color(0x870B3866)
    val CabinetMid = Color(0x99062445)
    val CabinetBot = Color(0x85041A33)
    val Brass = Color(0xAD7DD3FC)
    val BrassSoft = Color(0x6E38BDF8)

    // 3. Unified Deep Ocean Blue Glass Modals & Inspector Surfaces
    val CatalogBg = Color(0xAD06213D)
    val CatalogSoft = Color(0x8A04182E)
    val CatalogCard = Color(0x800B3661)
    val CatalogBorder = Color(0x887DD3FC)
    val CatalogInk = Color(0xFFF0F8FF)
    val CatalogMuted = Color(0xFFA5D8FA)
    // Rich deep-lagoon aqua backdrop for fish specimen thumbnails
    val JarLightTop = Color(0xCC16669E)
    val JarLightMid = Color(0xCC0D4673)
    val JarLightBot = Color(0xCC062845)

    // Back-compat aliases (mapped to Deep Ocean Blue Glass)
    val WoodDark = Color(0xFF04182E)
    val WoodBar = Color(0x99062445)
    val WoodMid = Color(0x8C0D3E6E)
    val WoodLight = Color(0xA614528C)
    val Paper = Color(0xFFF0F8FF)
    val PaperSoft = Color(0xFFE0F2FE)
    val PaperCard = Color(0xFFFFFFFF)
    val Ink = Color(0xFFF0F8FF)
    val Muted = Color(0xFFA5D8FA)

    // Game Semantic Accents (Ocean Blue, Sea Glass & Signature Metallic Gold)
    val Gold = Color(0xFFE8C57B)
    val GoldBright = Color(0xFFF6D992)
    val CyanIce = Color(0xFF93E2FD)
    val Honey = Color(0xFF7DD3FC)
    val HoneyDark = Color(0xFF0284C7)
    val Leaf = Color(0xFF2ED489)
    val LeafDark = Color(0xFF158A56)
    val Sky = Color(0xFF60C5FA)
    val SkyDark = Color(0xFF0284C7)
    val Coral = Color(0xFFFB5875)
    val CoralDark = Color(0xFFBE123C)
    val TankDeep = Color(0xFF031426)

    // Aquarium Jar Interior (Dark HUD / Soliter)
    val JarWaterTop = Color(0xCC1872AD)
    val JarWaterMid = Color(0xCC0E4D7A)
    val JarWaterBot = Color(0xCC062A47)
    val JarRim = Color(0xCC93C5FD)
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
    HONEY(Color(0xFF7DD3FC), Color(0xFF38BDF8), Color(0xFF075985), Color(0xCCBAE6FD), Color(0xFF041B29)),
    LEAF(Color(0xFF34D399), Color(0xFF10B981), Color(0xFF047857), Color(0x886EE7B7), Color(0xFF032316)),
    SKY(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0369A1), Color(0x997DD3FC), Color(0xFFFFFFFF)),
    CORAL(Color(0xFFFB7185), Color(0xFFE11D48), Color(0xFF9F1239), Color(0x88FDA4AF), Color(0xFFFFFFFF)),
    WOOD(Color(0x9410497A), Color(0xA6082C4F), Color(0x6604182E), Color(0xB37DD3FC), Color(0xFFF0F8FF)),
    PAPER(Color(0x8F124D80), Color(0x9E092F54), Color(0x6604182E), Color(0x887DD3FC), Color(0xFFF0F8FF)),
    CATALOG(Color(0x8C0E4373), Color(0x9E07284A), Color(0x6604182E), Color(0x887DD3FC), Color(0xFFF0F8FF))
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
    tone: CraftTone = CraftTone.WOOD,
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

    val bgTop = if (enabled) tone.bgTop else Color(0xFF10283B)
    val bgBot = if (enabled) tone.bgBottom else Color(0xFF0A1B29)
    val lip = if (enabled) tone.lipColor else Color(0xFF06111A)
    val borderCol = if (enabled) tone.borderColor else Color(0x334CC9F0)
    val fg = if (enabled) tone.fg else Color(0xFF6A8CA3)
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
    bgColor: Color = StudioColors.CabinetMid,
    borderColor: Color = StudioColors.BrassSoft,
    cornerRadius: Dp = 14.dp,
    elevationLip: Dp = 2.dp,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val frostRim = Brush.verticalGradient(listOf(Color(0xCCECFEFF), borderColor.copy(alpha = 0.72f)))
    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor),
        propagateMinConstraints = true
    ) {
        // Internal blurred deep ocean-blue mist diffusion layer (keeps foreground text/icons crisp)
        Box(
            modifier = Modifier
                .matchParentSize()
                .blur(24.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x4238BDF8), Color(0x180284C7), Color(0x2E075985))
                    )
                )
        )
        Column(
            modifier = Modifier
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x2CE0F2FE), Color(0x0A38BDF8), Color(0x1C041A33))
                    )
                )
                .border(1.1.dp, frostRim, shape)
                .padding(contentPadding),
            content = content
        )
    }
}

/** Frosted Sea Glass Header Bar used for Modal Headers. */
@Composable
fun WoodPlankBar(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0x9E195D70), Color(0xAD0D3B4A))))
            .drawBehind {
                drawLine(Color(0x55FFFFFF), Offset(0f, 1.dp.toPx()), Offset(size.width, 1.dp.toPx()), strokeWidth = 1.dp.toPx())
            }
            .border(1.1.dp, Brush.verticalGradient(listOf(Color(0xCCECFEFF), Color(0x665EEAD4))), shape)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        content = content
    )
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
            .background(
                Brush.verticalGradient(
                    listOf(bgColor.copy(alpha = (bgColor.alpha * 0.92f).coerceIn(0.35f, 0.85f)), bgColor)
                )
            )
            .drawBehind {
                drawLine(Color(0x45FFFFFF), Offset(size.width * 0.15f, 1.dp.toPx()), Offset(size.width * 0.85f, 1.dp.toPx()), strokeWidth = 1.dp.toPx())
            }
            .border(1.dp, Brush.verticalGradient(listOf(Color(0xCCECFEFF), borderColor)), RoundedCornerShape(999.dp))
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
