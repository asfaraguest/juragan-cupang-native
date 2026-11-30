package id.bict.juragancupang.ui.screens

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.bict.juragancupang.domain.catalog.HabitatCatalog
import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.sim.ExpeditionFoodLoot
import id.bict.juragancupang.ui.GameViewModel
import id.bict.juragancupang.ui.theme.AveriaDisplayFont
import id.bict.juragancupang.ui.theme.CraftButton
import id.bict.juragancupang.ui.theme.CraftCard
import id.bict.juragancupang.ui.theme.CraftPill
import id.bict.juragancupang.ui.theme.CraftTone
import id.bict.juragancupang.ui.theme.StudioColors
import id.bict.juragancupang.ui.theme.parseHexColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ExpeditionScreen(vm: GameViewModel) {
    val _tick = vm.uiTick
    val st = vm.state

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioColors.TankDeep)
            .safeDrawingPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioColors.WoodBar)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    CraftButton("<- Studio", tone = CraftTone.WOOD, fontSize = 12.sp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                        vm.audio.playSfx("click")
                        if (vm.expSubView == "play") {
                            vm.expSubView = "map"
                            vm.syncSceneBgm()
                        } else {
                            vm.enterGame()
                        }
                    }
                    Text(
                        if (vm.expSubView == "play" && vm.expSpeciesId != null) {
                            HabitatCatalog.getHabitatInfo(vm.expSpeciesId!!).biome.label
                        } else "Peta Ekspedisi Habitat Nusantara",
                        fontFamily = AveriaDisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = StudioColors.PaperCard
                    )
                }
                CraftPill(bgColor = StudioColors.PaperCard) {
                    Text(
                        if (st.betaUnlimitedCoins) "K ∞" else "${st.coins} K",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = StudioColors.Ink
                    )
                }
            }

            if (vm.expSubView == "map") {
                ExpeditionMapBody(vm)
            } else if (vm.expSpeciesId != null) {
                ExpeditionPlayView(vm, vm.expSpeciesId!!)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpeditionMapBody(vm: GameViewModel) {
    val st = vm.state
    val tiers = HabitatCatalog.getRarityTierProgress(st)
    val grayFilter = remember { ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CraftCard(bgColor = Color(0xFFFEF3C7), contentPadding = PaddingValues(11.dp)) {
            Text("Ekspedisi Tangkap Wild Betta Nusantara & Pakan Hidup", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = StudioColors.Ink)
            Spacer(Modifier.height(3.dp))
            Text(
                "Selesaikan seluruh spesies di satu tingkat kelangkaan untuk membuka ekspedisi ke habitat yang lebih langka. Setiap serokan kolam juga berpeluang membawa pulang Jentik Nyamuk & Cacing Sutra gratis!",
                fontSize = 11.sp,
                color = StudioColors.Muted
            )
        }

        // Tier Overview Progress Chips
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (row in tiers) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (row.unlocked) parseHexColor(row.def.bgHex) else StudioColors.WoodDark.copy(alpha = 0.55f))
                        .border(1.5.dp, if (row.unlocked) parseHexColor(row.def.colorHex) else StudioColors.WoodMid, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        "${row.def.label}: ${row.cleared}/${row.total}${if (!row.unlocked) " (Kunci)" else ""}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (row.unlocked) parseHexColor(row.def.colorHex) else StudioColors.PaperSoft
                    )
                }
            }
        }

        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CraftButton("Semua Tier", tone = if (vm.expTierFilter == "ALL") CraftTone.HONEY else CraftTone.PAPER, fontSize = 11.sp) {
                vm.expTierFilter = "ALL"
                vm.notifyUiChanged()
            }
            for (row in tiers) {
                CraftButton(
                    "${row.def.label} (${row.cleared}/${row.total})",
                    tone = if (vm.expTierFilter == row.tier) CraftTone.HONEY else CraftTone.PAPER,
                    fontSize = 11.sp
                ) {
                    vm.expTierFilter = row.tier
                    vm.notifyUiChanged()
                }
            }
        }

        for (row in tiers) {
            if (vm.expTierFilter != "ALL" && vm.expTierFilter != row.tier) continue
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudioColors.WoodBar.copy(alpha = 0.90f))
                    .border(1.5.dp, parseHexColor(row.def.colorHex), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Tier ${row.def.label} (${row.cleared}/${row.total})",
                        fontFamily = AveriaDisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = StudioColors.PaperCard
                    )
                    Text(
                        if (row.unlocked) "TERBUKA" else "SELESAIKAN TIER SEBELUMNYA",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (row.unlocked) StudioColors.Honey else StudioColors.Coral
                    )
                }
            }

            for (sp in row.list) {
                val info = HabitatCatalog.getHabitatInfo(sp.id)
                val won = HabitatCatalog.isExpeditionWon(sp.id, st)
                val spBmp = vm.getAssetBitmap("game/bettas/${sp.id}.png")
                CraftCard(
                    bgColor = if (row.unlocked) StudioColors.PaperCard else StudioColors.PaperSoft,
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)).background(StudioColors.JarWaterMid),
                            contentAlignment = Alignment.Center
                        ) {
                            if (spBmp != null) {
                                Image(
                                    bitmap = spBmp.asImageBitmap(),
                                    contentDescription = sp.name,
                                    modifier = Modifier.fillMaxSize().padding(3.dp).alpha(if (row.unlocked) 1f else 0.55f),
                                    contentScale = ContentScale.Fit,
                                    colorFilter = if (row.unlocked) null else grayFilter
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(sp.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.Ink)
                                if (won) {
                                    Box(modifier = Modifier.clip(RoundedCornerShape(5.dp)).background(Color(0xFFDCFCE7)).padding(horizontal = 5.dp, vertical = 1.dp)) {
                                        Text("TERTANGKAP", fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF166534))
                                    }
                                }
                            }
                            Text("${sp.sci} · Asal: ${sp.origin}", fontSize = 10.sp, color = StudioColors.Muted)
                            Text("${info.biome.label} · ${info.ph} · ${info.diff.diffLabel} · Serok ${info.diff.netDurability}x", fontSize = 10.sp, color = StudioColors.Sky, fontWeight = FontWeight.Bold)
                            Text(info.note, fontSize = 10.sp, color = StudioColors.Ink)
                        }
                        CraftButton(
                            if (row.unlocked) "Jelajah\n${info.diff.fee}K" else "Terkunci",
                            tone = if (row.unlocked) CraftTone.LEAF else CraftTone.PAPER,
                            enabled = row.unlocked,
                            fontSize = 11.sp
                        ) {
                            vm.launchExpedition(sp.id)
                        }
                    }
                }
            }
        }
    }
}

private data class BiomePalette(
    val skyTop: Color,
    val skyBot: Color,
    val sun: Color,
    val hill1: Color,
    val hill2: Color,
    val bankDark: Color,
    val bankRim: Color,
    val earthDark: Color,
    val earthLight: Color,
    val riverTop: Color,
    val riverBot: Color,
    val reed: Color,
    val wood: Color,
    val waterTop: Color,
    val waterBot: Color,
    val mudTop: Color,
    val mudBot: Color
)

private fun resolveBiomePalette(biomeId: String): BiomePalette = when (biomeId) {
    "PEAT" -> BiomePalette(
        skyTop = Color(0xFFF6D9A6), skyBot = Color(0xFFFEEED0), sun = Color(0xFFFFD87E),
        hill1 = Color(0xFF3E6950), hill2 = Color(0xFF284838),
        bankDark = Color(0xFF233A27), bankRim = Color(0xFF385738),
        earthDark = Color(0xFF3B2415), earthLight = Color(0xFF5D3A22),
        riverTop = Color(0xFF7B4820), riverBot = Color(0xFF3B1E0D),
        reed = Color(0xFF426A3D), wood = Color(0xFF4B2B17),
        waterTop = Color(0xBA7E4315), waterBot = Color(0xEB2F1507),
        mudTop = Color(0xFF4D2E18), mudBot = Color(0xFF221208)
    )
    "KARST" -> BiomePalette(
        skyTop = Color(0xFFBAE6FD), skyBot = Color(0xFFEFF6FF), sun = Color(0xFFFEF08A),
        hill1 = Color(0xFF527266), hill2 = Color(0xFF374E4A),
        bankDark = Color(0xFF42545A), bankRim = Color(0xFF6B817D),
        earthDark = Color(0xFF3C474C), earthLight = Color(0xFF64747C),
        riverTop = Color(0xFF0E7490), riverBot = Color(0xFF063443),
        reed = Color(0xFF3D7D69), wood = Color(0xFF5A4E3F),
        waterTop = Color(0x9E0E8DA6), waterBot = Color(0xDB063444),
        mudTop = Color(0xFF4B565C), mudBot = Color(0xFF1F272B)
    )
    "PADDY" -> BiomePalette(
        skyTop = Color(0xFF93D5FF), skyBot = Color(0xFFFEF9C3), sun = Color(0xFFFDE047),
        hill1 = Color(0xFF659E49), hill2 = Color(0xFF407335),
        bankDark = Color(0xFF416B2D), bankRim = Color(0xFF6CA146),
        earthDark = Color(0xFF5A3F23), earthLight = Color(0xFF83623A),
        riverTop = Color(0xFF228868), riverBot = Color(0xFF114D3B),
        reed = Color(0xFF71B344), wood = Color(0xFF63482B),
        waterTop = Color(0xA629886A), waterBot = Color(0xE0134232),
        mudTop = Color(0xFF6B4F30), mudBot = Color(0xFF342412)
    )
    else -> BiomePalette(
        skyTop = Color(0xFFA7DFD6), skyBot = Color(0xFFEDF7EB), sun = Color(0xFFFDE68A),
        hill1 = Color(0xFF3E7755), hill2 = Color(0xFF234B35),
        bankDark = Color(0xFF28482F), bankRim = Color(0xFF457445),
        earthDark = Color(0xFF423120), earthLight = Color(0xFF6C543A),
        riverTop = Color(0xFF1E7166), riverBot = Color(0xFF0E3C37),
        reed = Color(0xFF3F7E4B), wood = Color(0xFF573B23),
        waterTop = Color(0xAA1F7668), waterBot = Color(0xE30B3530),
        mudTop = Color(0xFF4F412D), mudBot = Color(0xFF221C12)
    )
}

private data class PondSpot(
    val kind: String,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var phase: Float,
    val silIdx: Int,
    var dashTimer: Float
)

private data class DitherMinnow(
    var x: Float,
    val y: Float,
    var vx: Float,
    val phase: Float,
    val size: Float
)

private data class PondParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float,
    val color: Color,
    var life: Float,
    val maxLife: Float
)

private data class PondRipple(
    val x: Float,
    val y: Float,
    var life: Float,
    val maxLife: Float
)

private data class PondFloatText(
    val text: String,
    val x: Float,
    val y: Float,
    val color: Color,
    var life: Float = 0f,
    val maxLife: Float = 1.15f
)

private data class ScoopAnim(
    val x: Float,
    val y: Float,
    var t: Float,
    val dur: Float,
    var evaluated: Boolean = false
)

private data class CaughtPopAnim(
    val startX: Float,
    val startY: Float,
    var t: Float = 0f,
    val dur: Float = 0.68f
)

@Composable
private fun ExpeditionPlayView(vm: GameViewModel, speciesId: String) {
    val info = remember(speciesId) { HabitatCatalog.getHabitatInfo(speciesId) }
    val pal = remember(info.biome.id) { resolveBiomePalette(info.biome.id) }
    val biomeBmp = remember(info.biome.pondBg) { vm.getAssetBitmap(info.biome.pondBg) }
    val speciesBmp = remember(speciesId) { vm.getAssetBitmap("game/bettas/$speciesId.png") }
    val boatIdle = remember { vm.getAssetBitmap("game/expedition/boat_idle.png") }
    val boatPaddle = remember { vm.getAssetBitmap("game/expedition/boat_paddle.png") }
    val boatNet = remember { vm.getAssetBitmap("game/expedition/boat_net.png") }
    val fxFoam = remember { vm.getAssetBitmap("game/expedition/fx_foam.png") }
    val fxRipple = remember { vm.getAssetBitmap("game/expedition/fx_ripple.png") }
    val fxBubbles = remember { vm.getAssetBitmap("game/expedition/fx_bubbles.png") }
    val fxSplash = remember { vm.getAssetBitmap("game/expedition/fx_splash.png") }
    val silBmps = remember { (0..3).map { vm.getAssetBitmap("game/expedition/sil_betta_$it.png") } }
    val silFlippedBmps = remember {
        silBmps.map { bmp ->
            bmp?.let {
                val m = Matrix().apply { postScale(-1f, 1f) }
                Bitmap.createBitmap(it, 0, 0, it.width, it.height, m, false)
            }
        }
    }

    var phase by remember(speciesId) { mutableStateOf("TRAVEL") }
    var travelElapsed by remember(speciesId) { mutableFloatStateOf(0f) }
    val travelDuration = 3.2f
    var brokenElapsed by remember(speciesId) { mutableFloatStateOf(0f) }
    var netDurability by remember(speciesId) { mutableIntStateOf(info.diff.netDurability) }
    var bettasCaught by remember(speciesId) { mutableIntStateOf(0) }
    var mosqCaught by remember(speciesId) { mutableIntStateOf(0) }
    var wormsCaught by remember(speciesId) { mutableIntStateOf(0) }
    var boatX by remember(speciesId) { mutableFloatStateOf(0.14f) }
    var aimX by remember(speciesId) { mutableFloatStateOf(0.52f) }
    var aimY by remember(speciesId) { mutableFloatStateOf(0.66f) }
    var hintText by remember(speciesId) { mutableStateOf("Menuju ${info.biome.label} (${info.ph}) dengan perahu...") }
    var elapsedSec by remember { mutableFloatStateOf(0f) }

    val waterTop = info.biome.waterlineRatio

    fun makeSpot(kind: String, idxHint: Int): PondSpot {
        val wt = waterTop + 0.08f
        val wb = 0.85f
        val x = 0.14f + Random.nextFloat() * 0.72f
        val y = when (kind) {
            "MOSQUITO" -> wt + Random.nextFloat() * 0.09f
            "WORMS" -> (wt + 0.18f + Random.nextFloat() * 0.15f).coerceAtMost(wb)
            else -> wt + 0.04f + Random.nextFloat() * (wb - wt - 0.06f)
        }
        val baseSpd = when (kind) {
            "BETTA" -> 0.14f * info.diff.targetSpeed
            "LEECH" -> 0.075f
            else -> 0.032f
        }
        val ang = Random.nextFloat() * PI.toFloat() * 2f
        return PondSpot(kind, x, y, cos(ang) * baseSpd, sin(ang) * baseSpd * 0.45f, Random.nextFloat() * 6.28f, idxHint % 4, if (kind == "BETTA") info.diff.dashInterval else 0f)
    }

    val spots = remember(speciesId) {
        mutableStateListOf<PondSpot>().apply {
            repeat(info.diff.bettaCount) { add(makeSpot("BETTA", it * 2)) }
            add(makeSpot("MOSQUITO", 1))
            add(makeSpot("WORMS", 2))
            repeat(info.diff.leechCount) { add(makeSpot("LEECH", 3 - it)) }
        }
    }
    val ditherFish = remember(speciesId) {
        mutableStateListOf<DitherMinnow>().apply {
            repeat(4) { i ->
                add(DitherMinnow(0.15f + i * 0.22f, waterTop + 0.12f + i * 0.08f, if (i % 2 == 0) 0.065f else -0.055f, i * 1.3f, 8f + (i % 2) * 3f))
            }
        }
    }
    val particles = remember(speciesId) { mutableStateListOf<PondParticle>() }
    val ripples = remember(speciesId) { mutableStateListOf<PondRipple>() }
    val floatTexts = remember(speciesId) { mutableStateListOf<PondFloatText>() }
    var scoopAnim by remember(speciesId) { mutableStateOf<ScoopAnim?>(null) }
    var caughtPop by remember(speciesId) { mutableStateOf<CaughtPopAnim?>(null) }

    val strokeTextPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = android.graphics.Color.rgb(25, 16, 10)
        }
    }
    val fillTextPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
            style = Paint.Style.FILL
        }
    }

    fun spawnBurst(x: Float, y: Float, col: Color, cnt: Int) {
        repeat(cnt) { i ->
            val ang = (i.toFloat() / cnt) * PI.toFloat() * 2f + Random.nextFloat() * 0.4f
            val spd = 0.07f + Random.nextFloat() * 0.22f
            particles.add(PondParticle(x, y, cos(ang) * spd, sin(ang) * spd - 0.04f, 5f + Random.nextFloat() * 5f, col, 0f, 0.48f + Random.nextFloat() * 0.25f))
        }
    }

    fun triggerSerok(nx: Float, ny: Float) {
        if (phase != "POND" || scoopAnim != null || netDurability <= 0) return
        val sx = nx.coerceIn(0.09f, 0.91f)
        val sy = ny.coerceIn(waterTop + 0.04f, 0.87f)
        aimX = sx; aimY = sy
        scoopAnim = ScoopAnim(sx, sy, 0f, 0.46f)
        ripples.add(PondRipple(sx, sy, 0f, 0.58f))
        vm.audio.playSfx("splash")
    }

    fun evaluateScoop(sx: Float, sy: Float) {
        var hitSpot: PondSpot? = null
        var bestDist = info.diff.hitRadius
        for (sp in spots) {
            val d = hypot((sp.x - sx) * 0.9f, (sp.y - sy) * 1.15f)
            if (d <= bestDist) {
                bestDist = d
                hitSpot = sp
            }
        }
        val kind = hitSpot?.kind ?: "OPEN"
        val outcome = HabitatCatalog.resolvePondScoopOutcome(speciesId, kind)
        netDurability = (netDurability - outcome.durabilityCost).coerceAtLeast(0)
        hintText = outcome.msg

        if (hitSpot != null) {
            spots.remove(hitSpot)
            val nextKind = when (kind) {
                "BETTA" -> "BETTA"
                "LEECH" -> if (Random.nextFloat() < 0.6f) "LEECH" else "WORMS"
                else -> kind
            }
            spots.add(makeSpot(nextKind, Random.nextInt(4)))
        }

        when (outcome.kind) {
            "BETTA" -> {
                bettasCaught++
                caughtPop = CaughtPopAnim(sx, sy)
                floatTexts.add(PondFloatText("+1 Wild Betta!", sx, sy - 0.04f, Color(0xFFFDE047)))
                spawnBurst(sx, sy, Color(0xFFFDE047), 18)
                vm.audio.playSfx("fanfare")
            }
            "MOSQUITO" -> {
                mosqCaught += outcome.qty
                floatTexts.add(PondFloatText("+${outcome.qty} Jentik", sx, sy - 0.04f, Color(0xFF93C5FD)))
                spawnBurst(sx, sy, Color(0xFF93C5FD), 10)
                vm.audio.playSfx("coin")
            }
            "WORMS" -> {
                wormsCaught += outcome.qty
                floatTexts.add(PondFloatText("+${outcome.qty} Cacing", sx, sy - 0.04f, Color(0xFFFCA5A5)))
                spawnBurst(sx, sy, Color(0xFFFCA5A5), 10)
                vm.audio.playSfx("coin")
            }
            "LEECH" -> {
                floatTexts.add(PondFloatText("Lintah! Jaring -${outcome.durabilityCost}", sx, sy - 0.04f, Color(0xFFF87171)))
                spawnBurst(sx, sy, Color(0xFFF87171), 14)
                vm.audio.playSfx("click")
            }
            else -> {
                floatTexts.add(PondFloatText("Kosong", sx, sy - 0.04f, Color(0xFFA7F3D0)))
                spawnBurst(sx, sy, Color(0xFFA7F3D0), 8)
            }
        }

        if (netDurability <= 0 && phase == "POND") {
            if (bettasCaught > 0) {
                phase = "DONE"
                vm.expPhase = "DONE"
                vm.finishExpeditionSuccess(ExpeditionFoodLoot(mosqCaught, wormsCaught))
            } else {
                phase = "BROKEN"
                brokenElapsed = 0f
                hintText = "Jaring serok putus di tengah rawa!"
            }
        }
    }

    LaunchedEffect(speciesId) {
        var lastNs = System.nanoTime()
        while (isActive) {
            val nowNs = System.nanoTime()
            val dt = ((nowNs - lastNs) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.05f)
            lastNs = nowNs
            elapsedSec += dt

            val pIt = particles.iterator()
            while (pIt.hasNext()) {
                val p = pIt.next()
                p.life += dt
                p.x += p.vx * dt
                p.y += p.vy * dt
                p.vy += 0.14f * dt
                if (p.life >= p.maxLife) pIt.remove()
            }
            val rIt = ripples.iterator()
            while (rIt.hasNext()) {
                val rp = rIt.next()
                rp.life += dt
                if (rp.life >= rp.maxLife) rIt.remove()
            }
            val ftIt = floatTexts.iterator()
            while (ftIt.hasNext()) {
                val ft = ftIt.next()
                ft.life += dt
                if (ft.life >= ft.maxLife) ftIt.remove()
            }
            caughtPop?.let { cp ->
                cp.t += dt
                if (cp.t >= cp.dur) caughtPop = null
            }

            if (phase == "TRAVEL") {
                travelElapsed += dt
                boatX = 0.10f + (travelElapsed / travelDuration).coerceIn(0f, 1f) * 0.66f
                if (travelElapsed >= travelDuration) {
                    phase = "POND"
                    vm.expPhase = "POND"
                    vm.syncSceneBgm()
                    boatX = 0.50f
                    hintText = "Seret / ketuk kolam untuk menyerok ${info.species.name}!"
                    vm.audio.playSfx("splash")
                }
            } else if (phase == "POND") {
                boatX += (aimX.coerceIn(0.16f, 0.84f) - boatX) * (dt * 4.5f).coerceAtMost(1f)
                val wt = waterTop + 0.05f
                val wb = 0.86f
                for (df in ditherFish) {
                    df.x += df.vx * dt
                    if (df.x < 0.08f || df.x > 0.92f) df.vx = -df.vx
                }
                for (sp in spots) {
                    if (sp.kind == "BETTA" && info.diff.dashInterval > 0f) {
                        sp.dashTimer -= dt
                        val aimNear = hypot(sp.x - aimX, sp.y - aimY) < info.diff.hitRadius * 1.15f
                        if (sp.dashTimer <= 0f || (aimNear && sp.dashTimer < info.diff.dashInterval * 0.55f)) {
                            val spd = 0.16f * info.diff.targetSpeed
                            val ang = if (aimNear) atan2(sp.y - aimY, sp.x - aimX) + (Random.nextFloat() - 0.5f) * 0.7f else Random.nextFloat() * 6.28f
                            sp.vx = cos(ang) * spd
                            sp.vy = sin(ang) * spd * 0.55f
                            sp.dashTimer = info.diff.dashInterval * (0.75f + Random.nextFloat() * 0.5f)
                            ripples.add(PondRipple(sp.x, sp.y, 0f, 0.45f))
                        }
                    }
                    sp.x += sp.vx * dt
                    sp.y += sp.vy * dt
                    sp.phase += dt * 5.2f
                    if (sp.x < 0.08f || sp.x > 0.92f) sp.vx = -sp.vx
                    if (sp.y < wt || sp.y > wb) sp.vy = -sp.vy
                    sp.x = sp.x.coerceIn(0.08f, 0.92f)
                    sp.y = sp.y.coerceIn(wt, wb)
                }
                scoopAnim?.let { sc ->
                    sc.t += dt
                    if (!sc.evaluated && sc.t >= sc.dur * 0.52f) {
                        sc.evaluated = true
                        evaluateScoop(sc.x, sc.y)
                    }
                    if (sc.t >= sc.dur) scoopAnim = null
                }
            } else if (phase == "BROKEN") {
                brokenElapsed += dt
                if (brokenElapsed >= 0.85f) {
                    phase = "DONE"
                    vm.expPhase = "DONE"
                    vm.finishExpeditionFail(ExpeditionFoodLoot(mosqCaught, wormsCaught))
                }
            }
            delay(16L)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(speciesId, phase) {
                    detectTapGestures { offset ->
                        val nx = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val ny = (offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                        if (phase == "TRAVEL" && travelElapsed > 0.45f) {
                            phase = "POND"
                            vm.expPhase = "POND"
                            vm.syncSceneBgm()
                            boatX = 0.50f
                            hintText = "Seret / ketuk kolam untuk menyerok ${info.species.name}!"
                        } else if (phase == "POND") {
                            triggerSerok(nx, ny)
                        }
                    }
                }
                .pointerInput(speciesId, phase) {
                    detectDragGestures { change, _ ->
                        if (phase == "POND") {
                            aimX = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0.09f, 0.91f)
                            aimY = (change.position.y / size.height.coerceAtLeast(1)).coerceIn(waterTop + 0.04f, 0.87f)
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            val t = elapsedSec
            val shakeX = if (phase == "BROKEN") (sin(t * 68f) * 9f) else 0f
            val shakeY = if (phase == "BROKEN") (cos(t * 82f) * 7f) else 0f

            withTransform({ translate(shakeX, shakeY) }) {
                if (phase == "TRAVEL") {
                    renderTravelStage(
                        w = w, h = h, t = t, progress = (travelElapsed / travelDuration).coerceIn(0f, 1f),
                        boatX = boatX, pal = pal, biomeLabel = info.biome.label, ph = info.ph,
                        boatIdle = boatIdle, boatPaddle = boatPaddle, fxFoam = fxFoam, fxRipple = fxRipple,
                        strokePaint = strokeTextPaint, fillPaint = fillTextPaint
                    )
                } else {
                    renderPondCutaway(
                        w = w, h = h, t = t, waterTop = waterTop, pal = pal, biomeId = info.biome.id,
                        biomeBmp = biomeBmp
                    )

                    // Dither minnows
                    for (df in ditherFish) {
                        val dx = df.x * w
                        val dy = df.y * h + sin(t * 4f + df.phase) * 3f
                        val dir = if (df.vx >= 0f) 1f else -1f
                        drawOval(Color(0x66CBD5E1), topLeft = Offset(dx - df.size, dy - df.size * 0.35f), size = Size(df.size * 2f, df.size * 0.7f))
                        drawCircle(Color(0x88F8FAFC), radius = 2f, center = Offset(dx + dir * df.size * 0.55f, dy))
                    }

                    // Active spots
                    for (sp in spots) {
                        drawPondCreature(
                            sp = sp, w = w, h = h, t = t,
                            silBmps = silBmps, silFlipped = silFlippedBmps, fxBubbles = fxBubbles
                        )
                    }

                    // Aim Reticle
                    if (phase == "POND") {
                        val ax = w * aimX; val ay = h * aimY
                        drawCircle(
                            color = Color(0xCCFDE047),
                            radius = w * info.diff.hitRadius * 0.5f,
                            center = Offset(ax, ay),
                            style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
                        )
                        drawCircle(color = Color(0x88FDE047), radius = 5f, center = Offset(ax, ay))
                    }

                    val wtPx = h * waterTop
                    val bw = (w * 0.25f).coerceIn(130f, 230f)
                    val bh = bw * 0.72f
                    val boatCenterX = w * boatX
                    val boatTopY = wtPx - bh * 0.74f + sin(t * 2.6f) * 4f

                    // Hull Ripple
                    if (fxRipple != null) {
                        val rw = bw * (0.95f + sin(t * 3.1f) * 0.06f)
                        val rh = bh * 0.28f
                        drawImage(
                            fxRipple.asImageBitmap(),
                            dstOffset = IntOffset((boatCenterX - rw * 0.5f).roundToInt(), (wtPx - rh * 0.4f).roundToInt()),
                            dstSize = IntSize(rw.roundToInt(), rh.roundToInt()),
                            alpha = 0.55f
                        )
                    }

                    // Bamboo Serok Hoop & Handle
                    scoopAnim?.let { sc ->
                        val scProg = (sc.t / sc.dur).coerceIn(0f, 1f)
                        val plunge = sin(scProg * PI.toFloat())
                        val handX = boatCenterX + (if (sc.x >= boatX) 18f else -18f)
                        val handY = boatTopY + bh * 0.36f
                        val netX = sc.x * w
                        val netY = wtPx + (sc.y * h - wtPx) * plunge
                        drawLine(
                            color = Color(0xFF925E28),
                            start = Offset(handX, handY),
                            end = Offset(netX, netY),
                            strokeWidth = 7f,
                            cap = StrokeCap.Round
                        )
                        drawOval(
                            color = Color(0x99F8FAFC),
                            topLeft = Offset(netX - 28f, netY - 14f),
                            size = Size(56f, 28f)
                        )
                        drawOval(
                            color = Color(0xFFD97706),
                            topLeft = Offset(netX - 28f, netY - 14f),
                            size = Size(56f, 28f),
                            style = Stroke(width = 4.5f)
                        )
                        if (fxSplash != null && plunge > 0.25f) {
                            val spSize = (56f + plunge * 44f).roundToInt()
                            drawImage(
                                fxSplash.asImageBitmap(),
                                dstOffset = IntOffset((netX - spSize * 0.5f).roundToInt(), (wtPx - spSize * 0.65f).roundToInt()),
                                dstSize = IntSize(spSize, spSize),
                                alpha = (1f - scProg).coerceIn(0.2f, 0.9f)
                            )
                        }
                    }

                    // Boat
                    val activeBoat = if (scoopAnim != null && boatNet != null) boatNet else boatIdle
                    if (activeBoat != null) {
                        drawImage(
                            activeBoat.asImageBitmap(),
                            dstOffset = IntOffset((boatCenterX - bw * 0.5f).roundToInt(), boatTopY.roundToInt()),
                            dstSize = IntSize(bw.roundToInt(), bh.roundToInt())
                        )
                    }

                    // Flying caught Betta to boat
                    caughtPop?.let { cp ->
                        val p = (cp.t / cp.dur).coerceIn(0f, 1f)
                        val arcY = -sin(p * PI.toFloat()) * h * 0.20f
                        val cx = w * (cp.startX + (boatX - cp.startX) * p)
                        val cy = h * (cp.startY + (waterTop - cp.startY) * p) + arcY
                        drawCircle(Color(0x99FDE047), radius = 34f * (1f - p * 0.35f), center = Offset(cx, cy))
                        if (speciesBmp != null) {
                            val s = (66f * (1f - p * 0.2f)).roundToInt()
                            drawImage(speciesBmp.asImageBitmap(), dstOffset = IntOffset((cx - s * 0.5f).roundToInt(), (cy - s * 0.5f).roundToInt()), dstSize = IntSize(s, s))
                        }
                    }

                    // Ripples & Particles
                    for (rp in ripples) {
                        val rt = rp.life / rp.maxLife
                        drawCircle(Color.White.copy(alpha = (1f - rt) * 0.72f), radius = 10f + rt * 56f, center = Offset(w * rp.x, h * rp.y), style = Stroke(2.5f))
                    }
                    for (pt in particles) {
                        val ptRatio = pt.life / pt.maxLife
                        drawCircle(pt.color.copy(alpha = 1f - ptRatio), radius = pt.radius, center = Offset(w * pt.x, h * pt.y))
                    }

                    // Floating Stroked Texts
                    for (ft in floatTexts) {
                        val ratio = (ft.life / ft.maxLife).coerceIn(0f, 1f)
                        val fx = w * ft.x
                        val fy = h * ft.y - ratio * 48f
                        drawStrokedCanvasText(ft.text, fx, fy, ft.color, 30f, 1f - ratio, strokeTextPaint, fillTextPaint)
                    }

                    // BROKEN dramatic overlay
                    if (phase == "BROKEN") {
                        drawRect(Color(0x667F1D1D))
                        drawStrokedCanvasText("JARING PUTUS!", w * 0.5f, h * 0.45f, Color(0xFFFCA5A5), 52f, 1f, strokeTextPaint, fillTextPaint)
                    }
                }
            }
        }

        // HUD Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CraftPill(bgColor = StudioColors.PaperCard) {
                Text("${info.species.name} (${info.rarityDef.label})", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
            CraftPill(bgColor = StudioColors.PaperCard) {
                Text("Serok: $netDurability/${info.diff.netDurability} · Ikan $bettasCaught · Jentik $mosqCaught · Cacing $wormsCaught", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }

        // Bottom Controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CraftPill(bgColor = StudioColors.WoodDark.copy(alpha = 0.88f), borderColor = StudioColors.Honey) {
                Text(hintText, color = StudioColors.PaperCard, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (phase == "TRAVEL") {
                    CraftButton("Lewati Perjalanan", tone = CraftTone.PAPER) {
                        phase = "POND"
                        vm.expPhase = "POND"
                        vm.syncSceneBgm()
                        boatX = 0.50f
                        hintText = "Seret / ketuk kolam untuk menyerok ${info.species.name}!"
                    }
                } else if (phase == "POND") {
                    CraftButton("SEROK KOLAM", tone = CraftTone.LEAF, fontSize = 14.sp) {
                        triggerSerok(aimX, aimY)
                    }
                    if (bettasCaught > 0) {
                        CraftButton("Bawa Pulang ($bettasCaught)", tone = CraftTone.HONEY, fontSize = 14.sp) {
                            phase = "DONE"
                            vm.expPhase = "DONE"
                            vm.finishExpeditionSuccess(ExpeditionFoodLoot(mosqCaught, wormsCaught))
                        }
                    }
                }
            }
        }

        // Result Overlay
        val res = vm.expResult
        val fail = vm.expFailReason
        if (res != null || fail != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xA60E1F29))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                CraftCard(modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                    Text(if (res != null) "Ekspedisi Berhasil!" else "Jaring Serok Putus!", fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(res?.msg ?: fail ?: "", fontSize = 13.sp, color = StudioColors.Ink)
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CraftButton("Ke Peta Habitat", tone = CraftTone.SKY, modifier = Modifier.weight(1f)) {
                            vm.openExpeditionMap()
                        }
                        CraftButton("Kembali ke Studio", tone = CraftTone.HONEY, modifier = Modifier.weight(1f)) {
                            vm.enterGame()
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.renderTravelStage(
    w: Float,
    h: Float,
    t: Float,
    progress: Float,
    boatX: Float,
    pal: BiomePalette,
    biomeLabel: String,
    ph: String,
    boatIdle: Bitmap?,
    boatPaddle: Bitmap?,
    fxFoam: Bitmap?,
    fxRipple: Bitmap?,
    strokePaint: Paint,
    fillPaint: Paint
) {
    drawRect(Brush.verticalGradient(listOf(pal.skyTop, pal.skyBot)))
    val sunC = Offset(w * 0.78f, h * 0.21f)
    drawCircle(pal.sun.copy(alpha = 0.25f), radius = minOf(w, h) * 0.16f, center = sunC)
    drawCircle(pal.sun, radius = minOf(w, h) * 0.08f, center = sunC)

    val riverY = h * 0.56f
    // Parallax Hills Layer 1 & 2
    val hill1Path = Path().apply {
        moveTo(0f, riverY)
        var x = 0f
        while (x <= w + 40f) {
            val y = riverY - 46f - sin((x + t * 48f) * 0.008f) * 24f - cos((x + t * 24f) * 0.015f) * 14f
            lineTo(x, y)
            x += 36f
        }
        lineTo(w, riverY); close()
    }
    drawPath(hill1Path, pal.hill1)

    val hill2Path = Path().apply {
        moveTo(0f, riverY)
        var x = 0f
        while (x <= w + 40f) {
            val y = riverY - 26f - sin((x + t * 96f) * 0.012f + 1.2f) * 18f
            lineTo(x, y)
            x += 30f
        }
        lineTo(w, riverY); close()
    }
    drawPath(hill2Path, pal.hill2)

    // Scrolling foliage & embankment
    val bermTop = riverY - 12f
    drawRect(pal.bankDark, topLeft = Offset(0f, bermTop), size = Size(w, 16f))
    val propSpacing = 140f
    val scrollOff = (t * 165f) % propSpacing
    var px = -scrollOff
    while (px < w + propSpacing) {
        drawOval(pal.reed, topLeft = Offset(px, bermTop - 26f), size = Size(34f, 36f))
        drawOval(pal.bankRim, topLeft = Offset(px + 48f, bermTop - 16f), size = Size(42f, 24f))
        px += propSpacing
    }

    // River body & wave shimmer
    drawRect(Brush.verticalGradient(listOf(pal.riverTop, pal.riverBot), startY = riverY, endY = h), topLeft = Offset(0f, riverY), size = Size(w, h - riverY))
    for (i in 0..8) {
        val wy = riverY + (h - riverY) * (0.10f + i * 0.10f)
        val wx = ((w + 220f) - ((t * (140f + i * 24f) + i * 180f) % (w + 220f))) - 90f
        drawLine(Color.White.copy(alpha = 0.22f), start = Offset(wx, wy), end = Offset(wx + 76f, wy), strokeWidth = 3f, cap = StrokeCap.Round)
    }

    // Boat & Wake
    val bw = (w * 0.25f).coerceIn(135f, 235f)
    val bh = bw * 0.72f
    val bx = w * boatX
    val by = riverY + (h - riverY) * 0.28f - bh * 0.6f + sin(t * 4.5f) * 4.5f
    if (fxFoam != null) {
        val fw = bw * 0.65f
        val fh = fw * 0.45f
        drawImage(fxFoam.asImageBitmap(), dstOffset = IntOffset((bx - bw * 0.85f).roundToInt(), (by + bh * 0.62f).roundToInt()), dstSize = IntSize(fw.roundToInt(), fh.roundToInt()), alpha = 0.78f)
    }
    if (fxRipple != null) {
        drawImage(fxRipple.asImageBitmap(), dstOffset = IntOffset((bx - bw * 0.5f).roundToInt(), (by + bh * 0.75f).roundToInt()), dstSize = IntSize(bw.roundToInt(), (bh * 0.26f).roundToInt()), alpha = 0.52f)
    }
    val activeBoat = if (((t * 7f).toInt() % 2 == 0) && boatPaddle != null) boatPaddle else boatIdle
    if (activeBoat != null) {
        rotate(degrees = sin(t * 4f) * 2.5f, pivot = Offset(bx, by + bh * 0.6f)) {
            drawImage(activeBoat.asImageBitmap(), dstOffset = IntOffset((bx - bw * 0.5f).roundToInt(), by.roundToInt()), dstSize = IntSize(bw.roundToInt(), bh.roundToInt()))
        }
    }

    // Wooden arrival signboard sliding from right
    if (progress > 0.42f) {
        val signSlide = ((progress - 0.42f) / 0.25f).coerceIn(0f, 1f)
        val sx = w - signSlide * minOf(w * 0.48f, 340f)
        val sy = riverY - 78f
        drawRect(pal.wood, topLeft = Offset(sx + 18f, sy + 42f), size = Size(12f, 44f))
        drawRoundRect(Color(0xFF78350F), topLeft = Offset(sx, sy), size = Size(240f, 46f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f))
        drawRoundRect(Color(0xFFFDE68A), topLeft = Offset(sx, sy), size = Size(240f, 46f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f), style = Stroke(2.5f))
        drawStrokedCanvasText("$biomeLabel · $ph", sx + 120f, sy + 30f, Color(0xFFFEF3C7), 20f, 1f, strokePaint, fillPaint)
    }
}

private fun DrawScope.renderPondCutaway(
    w: Float,
    h: Float,
    t: Float,
    waterTop: Float,
    pal: BiomePalette,
    biomeId: String,
    biomeBmp: Bitmap?
) {
    val wtPx = h * waterTop
    drawRect(Brush.verticalGradient(listOf(pal.skyTop, pal.skyBot), startY = 0f, endY = wtPx))
    drawCircle(pal.sun.copy(alpha = 0.28f), radius = minOf(w, h) * 0.14f, center = Offset(w * 0.80f, wtPx * 0.35f))

    // Hills silhouette above shoreline
    val hPath = Path().apply {
        moveTo(0f, wtPx)
        lineTo(0f, wtPx * 0.72f)
        quadraticBezierTo(w * 0.25f, wtPx * 0.45f, w * 0.50f, wtPx * 0.72f)
        quadraticBezierTo(w * 0.75f, wtPx * 0.48f, w, wtPx * 0.68f)
        lineTo(w, wtPx); close()
    }
    drawPath(hPath, pal.hill1)

    // Back canopy bushes
    val bushCount = if (biomeId == "PADDY") 9 else 6
    for (i in 0 until bushCount) {
        val bx = w * (i.toFloat() / max(1, bushCount - 1))
        val br = if (biomeId == "PADDY") 46f else 74f
        drawCircle(pal.hill2.copy(alpha = 0.88f), radius = br, center = Offset(bx, wtPx - br * 0.2f))
    }

    // Soft textured biome image blend
    if (biomeBmp != null) {
        drawImage(biomeBmp.asImageBitmap(), dstOffset = IntOffset.Zero, dstSize = IntSize(w.toInt(), h.toInt()), alpha = 0.26f)
    }

    // Cutaway Underwater Body
    drawRect(
        brush = Brush.verticalGradient(listOf(pal.waterTop, pal.waterBot), startY = wtPx, endY = h),
        topLeft = Offset(0f, wtPx),
        size = Size(w, h - wtPx)
    )

    // Diagonal Sunbeams underwater
    for (b in 0..2) {
        val bx = w * (0.24f + b * 0.24f) + sin(t * 0.6f + b) * 14f
        val beam = Path().apply {
            moveTo(bx - 28f, wtPx)
            lineTo(bx + 28f, wtPx)
            lineTo(bx + 110f, h * 0.90f)
            lineTo(bx + 20f, h * 0.90f)
            close()
        }
        drawPath(beam, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.13f), Color.Transparent), startY = wtPx, endY = h * 0.90f))
    }

    // Riverbed Mud & Curves
    val bedY = h * 0.88f
    val bedPath = Path().apply {
        moveTo(0f, bedY + 10f)
        quadraticBezierTo(w * 0.30f, bedY - 18f, w * 0.55f, bedY + 4f)
        quadraticBezierTo(w * 0.80f, bedY - 14f, w, bedY + 6f)
        lineTo(w, h); lineTo(0f, h); close()
    }
    drawPath(bedPath, Brush.verticalGradient(listOf(pal.mudTop, pal.mudBot), startY = bedY - 18f, endY = h))

    // Submerged swaying reeds
    for (i in 0..7) {
        val rx = w * (0.10f + i * 0.115f)
        val sway = sin(t * 1.8f + i * 0.9f) * 14f
        val reedPath = Path().apply {
            moveTo(rx, bedY + 6f)
            quadraticBezierTo(rx + sway * 0.5f, bedY - 48f, rx + sway, bedY - 92f - (i % 3) * 22f)
        }
        drawPath(reedPath, pal.reed.copy(alpha = 0.72f), style = Stroke(width = 7f, cap = StrokeCap.Round))
    }

    // Left & Right Curved Cutaway Banks
    val leftBank = Path().apply {
        moveTo(0f, wtPx - 24f)
        quadraticBezierTo(w * 0.09f, wtPx + 20f, w * 0.055f, h * 0.88f)
        lineTo(0f, h); close()
    }
    drawPath(leftBank, pal.earthDark)

    val rightBank = Path().apply {
        moveTo(w, wtPx - 24f)
        quadraticBezierTo(w * 0.91f, wtPx + 20f, w * 0.945f, h * 0.88f)
        lineTo(w, h); close()
    }
    drawPath(rightBank, pal.earthDark)

    // Floating Lily Pads + Lotus at Water Surface
    for (lxRatio in listOf(0.16f, 0.82f)) {
        val lx = w * lxRatio
        drawOval(Color(0xFF228B4E), topLeft = Offset(lx - 26f, wtPx - 6f), size = Size(52f, 12f))
    }
    drawCircle(Color(0xFFF472B6), radius = 8f, center = Offset(w * 0.82f, wtPx - 8f))
    drawLine(Color(0x99E0F7FA), start = Offset(0f, wtPx), end = Offset(w, wtPx), strokeWidth = 3f)
}

private fun DrawScope.drawPondCreature(
    sp: PondSpot,
    w: Float,
    h: Float,
    t: Float,
    silBmps: List<Bitmap?>,
    silFlipped: List<Bitmap?>,
    fxBubbles: Bitmap?
) {
    val px = w * sp.x
    val py = h * sp.y
    when (sp.kind) {
        "BETTA" -> {
            val bobY = py + sin(sp.phase) * 3f
            drawCircle(Color(0x4DFDE047), radius = 26f + sin(t * 4f + sp.phase) * 3f, center = Offset(px, bobY), style = Stroke(2f))
            val bmp = if (sp.vx < 0f) silFlipped[sp.silIdx] ?: silBmps[sp.silIdx] else silBmps[sp.silIdx]
            if (bmp != null) {
                val sw = 82; val sh = 58
                drawImage(bmp.asImageBitmap(), dstOffset = IntOffset((px - sw / 2).roundToInt(), (bobY - sh / 2).roundToInt()), dstSize = IntSize(sw, sh))
            } else {
                drawCircle(Color(0xFF0F2C38), radius = 18f, center = Offset(px, bobY))
            }
            if (fxBubbles != null && sin(sp.phase) > 0.35f) {
                drawImage(fxBubbles.asImageBitmap(), dstOffset = IntOffset((px + (if (sp.vx >= 0) 20f else -36f)).roundToInt(), (bobY - 34f).roundToInt()), dstSize = IntSize(20, 20), alpha = 0.72f)
            }
        }
        "MOSQUITO" -> {
            val wag = sin(sp.phase * 2.2f) * 6f
            val path = Path().apply {
                moveTo(px - 6f, py - 8f)
                quadraticBezierTo(px + wag, py, px + 5f, py + 9f)
            }
            drawPath(path, Color(0xFF93C5FD), style = Stroke(width = 5f, cap = StrokeCap.Round))
            drawCircle(Color(0xFFDBEAFE), radius = 3.5f, center = Offset(px - 6f, py - 8f))
        }
        "WORMS" -> {
            for (k in -1..1) {
                val wag = sin(sp.phase * 1.8f + k * 1.5f) * 6f
                val path = Path().apply {
                    moveTo(px - 10f, py + k * 3f)
                    quadraticBezierTo(px, py + k * 3f + wag, px + 10f, py + k * 3f - wag * 0.5f)
                }
                drawPath(path, Color(0xFFFCA5A5), style = Stroke(width = 4f, cap = StrokeCap.Round))
            }
        }
        "LEECH" -> {
            val wag1 = sin(sp.phase * 2.5f) * 8f
            val wag2 = cos(sp.phase * 2.5f) * 7f
            val body = Path().apply {
                moveTo(px - 18f, py + wag1 * 0.4f)
                quadraticBezierTo(px - 6f, py - wag1, px + 6f, py + wag2)
                quadraticBezierTo(px + 14f, py - wag2 * 0.4f, px + 18f, py)
            }
            drawPath(body, Color(0xFF1F2937), style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(body, Color(0xFFDC2626), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
            drawCircle(Color(0x66EF4444), radius = 22f + sin(t * 6f) * 2.5f, center = Offset(px, py), style = Stroke(2f))
        }
    }
}

private fun DrawScope.drawStrokedCanvasText(
    text: String,
    x: Float,
    y: Float,
    fillColor: Color,
    textSizePx: Float,
    alpha: Float,
    strokePaint: Paint,
    fillPaint: Paint
) {
    val a = (alpha.coerceIn(0f, 1f) * 255).roundToInt()
    strokePaint.textSize = textSizePx
    strokePaint.alpha = a
    fillPaint.textSize = textSizePx
    fillPaint.color = fillColor.copy(alpha = alpha.coerceIn(0f, 1f)).toArgb()
    drawContext.canvas.nativeCanvas.drawText(text, x, y, strokePaint)
    drawContext.canvas.nativeCanvas.drawText(text, x, y, fillPaint)
}
