package id.bict.juragancupang.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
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

    // Game Semantic Accents (100% Deep Ocean Blue & Luminous Sea Glass)
    val CyanIce = Color(0xFFBAE6FD)
    val OceanAccent = Color(0xFF38BDF8)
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
                    val cr = 10.dp.toPx()
                    val inset = 2.dp.toPx()
                    // Inner abyssal groove matching Deep Ocean Medallion rim
                    drawRoundRect(
                        color = Color(0x66031326),
                        topLeft = Offset(inset, inset),
                        size = Size((size.width - inset * 2f).coerceAtLeast(1f), (size.height - inset * 2f).coerceAtLeast(1f)),
                        cornerRadius = CornerRadius((cr - 1.5.dp.toPx()).coerceAtLeast(2f)),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    // Specular upper glass catchlight
                    drawLine(
                        Color(0x6BE0F2FE),
                        Offset(cr * 0.65f, 1.dp.toPx()),
                        Offset(size.width - cr * 0.65f, 1.dp.toPx()),
                        strokeWidth = 1.2.dp.toPx()
                    )
                    if (enabled) {
                        drawOceanStarGlint(Offset(cr * 0.72f, 3.5.dp.toPx()), armLen = 3.2.dp.toPx(), alpha = 0.78f)
                    }
                }
                .border(1.1.dp, Brush.verticalGradient(listOf(Color(0xD9E0F2FE), borderCol)), shape)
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
    val frostRim = Brush.verticalGradient(listOf(Color(0xDDE0F2FE), Color(0xAA38BDF8), borderColor.copy(alpha = 0.85f)))
    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor),
        propagateMinConstraints = true
    ) {
        // Midnight Abyssal Sapphire core glow + mist diffusion (keeps text/icons crisp)
        Box(
            modifier = Modifier
                .matchParentSize()
                .blur(20.dp)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0x4D0D4170), Color(0x28082D52), Color(0x38041428))
                    )
                )
        )
        Column(
            modifier = Modifier
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x30E0F2FE), Color(0x140D4170), Color(0x33041428))
                    )
                )
                .drawBehind {
                    drawOceanMedallionBezel(
                        cornerRadiusPx = cornerRadius.toPx(),
                        accentColor = borderColor,
                        showGlints = true
                    )
                }
                .border(1.15.dp, frostRim, shape)
                .padding(contentPadding),
            content = content
        )
    }
}

private fun DrawScope.drawOceanStarGlint(center: Offset, armLen: Float, alpha: Float = 0.92f) {
    if (armLen <= 0.5f) return
    val coreW = armLen * 0.24f
    val starPath = Path().apply {
        moveTo(center.x, center.y - armLen)
        lineTo(center.x + coreW, center.y - coreW)
        lineTo(center.x + armLen, center.y)
        lineTo(center.x + coreW, center.y + coreW)
        lineTo(center.x, center.y + armLen)
        lineTo(center.x - coreW, center.y + coreW)
        lineTo(center.x - armLen, center.y)
        lineTo(center.x - coreW, center.y - coreW)
        close()
    }
    drawCircle(Color(0xFF7DD3FC).copy(alpha = alpha * 0.35f), radius = armLen * 0.72f, center = center)
    drawPath(starPath, Color.White.copy(alpha = alpha))
}

fun DrawScope.drawOceanMedallionBezel(
    cornerRadiusPx: Float,
    accentColor: Color = Color(0xFF7DD3FC),
    showGlints: Boolean = true
) {
    val w = size.width
    val h = size.height
    if (w <= 4f || h <= 4f) return
    val inset = 2.2.dp.toPx()
    val innerCr = (cornerRadiusPx - 2.dp.toPx()).coerceAtLeast(2f)
    // Inner dark abyssal groove between outer cyan bevel & sapphire core
    drawRoundRect(
        color = Color(0x88031326),
        topLeft = Offset(inset, inset),
        size = Size((w - inset * 2f).coerceAtLeast(1f), (h - inset * 2f).coerceAtLeast(1f)),
        cornerRadius = CornerRadius(innerCr),
        style = Stroke(width = 1.1.dp.toPx())
    )
    // Subtle inner aqua caustic rim highlight
    drawLine(
        color = accentColor.copy(alpha = 0.28f),
        start = Offset(cornerRadiusPx.coerceAtLeast(8.dp.toPx()), 1.4.dp.toPx()),
        end = Offset((w - cornerRadiusPx.coerceAtLeast(8.dp.toPx())).coerceAtLeast(0f), 1.4.dp.toPx()),
        strokeWidth = 1.dp.toPx()
    )
    if (showGlints && w >= 42f && h >= 28f) {
        val off = (cornerRadiusPx * 0.42f).coerceIn(5.dp.toPx(), 10.dp.toPx())
        drawOceanStarGlint(Offset(off, off), armLen = 3.8.dp.toPx(), alpha = 0.85f)
        drawOceanStarGlint(Offset(w - off, h - off), armLen = 3.2.dp.toPx(), alpha = 0.68f)
    }
}

@Composable
fun OceanCircleMedallion(
    size: Dp,
    modifier: Modifier = Modifier,
    accentColor: Color = StudioColors.CyanIce,
    innerBg: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.93f else 1f,
        animationSpec = tween(durationMillis = 45),
        label = "medallionScale"
    )
    val clickMod = if (onClick != null) {
        Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
    } else Modifier

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { scaleX = pressScale; scaleY = pressScale }
            .clip(CircleShape)
            .then(clickMod),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = minOf(this.size.width, this.size.height) * 0.5f
            if (r <= 2f) return@Canvas
            val strokeOuter = (r * 0.13f).coerceIn(1.6.dp.toPx(), 3.2.dp.toPx())
            val strokeGroove = (r * 0.08f).coerceIn(1.dp.toPx(), 2.dp.toPx())
            val coreR = (r - strokeOuter - strokeGroove * 0.7f).coerceAtLeast(2f)

            // 1. Midnight Abyssal Sapphire Radial Core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        innerBg ?: Color(0xFF0E4B80),
                        Color(0xFF072B50),
                        Color(0xFF041428)
                    ),
                    center = Offset(center.x, center.y - r * 0.14f),
                    radius = r
                ),
                radius = coreR,
                center = center
            )

            // 2. Subtle water caustic highlight arc inside top hemisphere
            drawArc(
                color = Color(0x3DBAE6FD),
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(center.x - coreR * 0.78f, center.y - coreR * 0.78f),
                size = Size(coreR * 1.56f, coreR * 1.56f),
                style = Stroke(width = 1.1.dp.toPx())
            )

            // 3. Dark abyssal groove separating sapphire core & outer metallic rim
            drawCircle(
                color = Color(0xEB031326),
                radius = coreR + strokeGroove * 0.5f,
                center = center,
                style = Stroke(width = strokeGroove)
            )

            // 4. Outer luminous ice-cyan metallic bezel
            drawCircle(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFF0F9FF), accentColor, Color(0xFF0284C7), Color(0xFF075985))
                ),
                radius = r - strokeOuter * 0.5f,
                center = center,
                style = Stroke(width = strokeOuter)
            )

            // 5. Corner specular star glints (top-left & bottom-right)
            val diag = r * 0.67f
            drawOceanStarGlint(Offset(center.x - diag, center.y - diag), armLen = (r * 0.22f).coerceIn(2.6.dp.toPx(), 5.dp.toPx()), alpha = 0.94f)
            drawOceanStarGlint(Offset(center.x + diag, center.y + diag), armLen = (r * 0.16f).coerceIn(2.dp.toPx(), 4.dp.toPx()), alpha = 0.76f)
        }
        content()
    }
}

@Composable
fun OceanMedallionActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minHeight: Dp = 54.dp,
    fontSize: TextUnit = 15.5.sp,
    leading: (@Composable () -> Unit)? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.955f else 1f,
        animationSpec = tween(durationMillis = 55),
        label = "medallionActionScale"
    )
    val shape = RoundedCornerShape(999.dp)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = minHeight)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF0F4C81), Color(0xFF072B50), Color(0xFF041428))
                )
            )
            .drawBehind {
                val w = size.width
                val h = size.height
                if (w <= 4f || h <= 4f) return@drawBehind
                val r = h * 0.5f
                val inset = 2.6.dp.toPx()

                // Subtle water caustic highlights across upper medallion face
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color(0x4DE0F2FE), Color(0x667DD3FC), Color(0x4DE0F2FE), Color.Transparent)
                    ),
                    start = Offset(r * 0.65f, 3.6.dp.toPx()),
                    end = Offset((w - r * 0.65f).coerceAtLeast(r * 0.65f), 3.6.dp.toPx()),
                    strokeWidth = 1.6.dp.toPx()
                )

                // Dark abyssal recessed groove inside outer ice-cyan metallic rim
                drawRoundRect(
                    color = Color(0xEB031326),
                    topLeft = Offset(inset, inset),
                    size = Size((w - inset * 2f).coerceAtLeast(1f), (h - inset * 2f).coerceAtLeast(1f)),
                    cornerRadius = CornerRadius((r - inset).coerceAtLeast(4f)),
                    style = Stroke(width = 1.6.dp.toPx())
                )

                // Corner specular star glints matching the 4 HUD side icons
                drawOceanStarGlint(Offset(r * 0.48f, h * 0.25f), armLen = 4.8.dp.toPx(), alpha = 0.95f)
                drawOceanStarGlint(Offset(w - r * 0.46f, h * 0.76f), armLen = 4.0.dp.toPx(), alpha = 0.82f)
            }
            .border(
                width = 1.8.dp,
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFF0F9FF), StudioColors.CyanIce, Color(0xFF0284C7), Color(0xFF075985))
                ),
                shape = shape
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (leading != null) leading()
            Text(
                text = text,
                fontFamily = AveriaDisplayFont,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                color = StudioColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun OceanSegmentTab(
    text: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 11.5.sp,
    activeAccentTop: Color = StudioColors.CyanIce,
    activeAccentBot: Color = StudioColors.OceanAccent,
    activeFg: Color = StudioColors.WoodDark
) {
    val shape = RoundedCornerShape(9.dp)
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(shape)
            .background(
                if (active) Brush.verticalGradient(listOf(activeAccentTop, activeAccentBot))
                else Brush.verticalGradient(listOf(Color(0xCC061C34), Color(0xE6041426)))
            )
            .drawBehind {
                if (active) {
                    drawLine(
                        Color(0x88FFFFFF),
                        Offset(6.dp.toPx(), 1.dp.toPx()),
                        Offset(size.width - 6.dp.toPx(), 1.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
            .border(
                width = if (active) 1.2.dp else 1.dp,
                brush = if (active) {
                    Brush.verticalGradient(listOf(Color(0xFFF0F9FF), Color(0xCC7DD3FC)))
                } else {
                    Brush.verticalGradient(listOf(Color(0x557DD3FC), Color(0x2838BDF8)))
                },
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (active) activeFg else StudioColors.CatalogMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Deep Ocean Medallion Header Bar used for Modal Headers. */
fun mythicAuraElementKey(mutationId: String?): String? = when (mutationId) {
    "mythic_leviathan" -> "abyssal"
    "mythic_celestial" -> "celestial"
    "mythic_obsidian" -> "kronos"
    else -> null
}

@Composable
fun MythicAuraSpriteBackdrop(
    mutationId: String?,
    loadAsset: (String) -> androidx.compose.ui.graphics.ImageBitmap?,
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
    animated: Boolean = true
) {
    val elemKey = mythicAuraElementKey(mutationId) ?: return
    val glowBmp = remember(elemKey) { loadAsset("game/aura/aura_${elemKey}_glow.png") }
    val uniqueBmp = remember(elemKey) { loadAsset("game/aura/aura_${elemKey}_unique.png") }
    val rotDeg = if (animated) {
        val inf = rememberInfiniteTransition(label = "mythic_2d_$elemKey")
        val deg by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 10000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "mythic_2d_rot"
        )
        deg
    } else 0f

    androidx.compose.foundation.Canvas(modifier = modifier.fillMaxSize()) {
        val cw = size.width
        val ch = size.height
        if (cw <= 1f || ch <= 1f) return@Canvas
        val minDim = minOf(cw, ch)
        if (glowBmp != null) {
            val gW = (minDim * 0.96f).toInt().coerceAtLeast(1)
            val gH = ((gW * glowBmp.height) / glowBmp.width.coerceAtLeast(1)).coerceAtLeast(1)
            val gx = ((cw - gW) * 0.5f).toInt()
            val gy = ((ch - gH) * 0.5f).toInt()
            drawImage(
                image = glowBmp,
                dstOffset = androidx.compose.ui.unit.IntOffset(gx, gy),
                dstSize = androidx.compose.ui.unit.IntSize(gW, gH),
                alpha = (0.13f * alpha).coerceIn(0f, 1f)
            )
        }
        if (uniqueBmp != null) {
            val uScale = minDim * 0.70f / maxOf(uniqueBmp.width, uniqueBmp.height).coerceAtLeast(1)
            val uW = (uniqueBmp.width * uScale).toInt().coerceAtLeast(1)
            val uH = (uniqueBmp.height * uScale).toInt().coerceAtLeast(1)
            val ux = ((cw - uW) * 0.5f).toInt()
            val uy = ((ch - uH) * 0.5f).toInt()
            drawContext.canvas.save()
            drawContext.transform.rotate(rotDeg, pivot = center)
            drawImage(
                image = uniqueBmp,
                dstOffset = androidx.compose.ui.unit.IntOffset(ux, uy),
                dstSize = androidx.compose.ui.unit.IntSize(uW, uH),
                alpha = (0.10f * alpha).coerceIn(0f, 1f)
            )
            drawContext.canvas.restore()
        }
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xE60E4578), Color(0xF0051F3B))))
            .drawBehind {
                drawOceanMedallionBezel(
                    cornerRadiusPx = cornerRadius.toPx(),
                    accentColor = StudioColors.CyanIce,
                    showGlints = true
                )
                drawLine(Color(0x70E0F2FE), Offset(10.dp.toPx(), 1.dp.toPx()), Offset(size.width - 10.dp.toPx(), 1.dp.toPx()), strokeWidth = 1.2.dp.toPx())
            }
            .border(1.2.dp, Brush.verticalGradient(listOf(Color(0xE6E0F2FE), Color(0x9938BDF8), Color(0x880284C7))), shape)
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
                    listOf(bgColor.copy(alpha = (bgColor.alpha * 0.96f).coerceIn(0.45f, 0.92f)), Color(0xD904182E))
                )
            )
            .drawBehind {
                val inset = 2.dp.toPx()
                drawRoundRect(
                    color = Color(0x73031326),
                    topLeft = Offset(inset, inset),
                    size = Size((size.width - inset * 2f).coerceAtLeast(1f), (size.height - inset * 2f).coerceAtLeast(1f)),
                    cornerRadius = CornerRadius(size.height * 0.5f),
                    style = Stroke(width = 1.dp.toPx())
                )
                drawLine(Color(0x66E0F2FE), Offset(size.width * 0.14f, 1.dp.toPx()), Offset(size.width * 0.86f, 1.dp.toPx()), strokeWidth = 1.1.dp.toPx())
            }
            .border(1.1.dp, Brush.verticalGradient(listOf(Color(0xE0E0F2FE), borderColor)), RoundedCornerShape(999.dp))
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
    val trackCol = Color(0xFF041524)
    val trackBorder = Color(0x667DD3FC)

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
