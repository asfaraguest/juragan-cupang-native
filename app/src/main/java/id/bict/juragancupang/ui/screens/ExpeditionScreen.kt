package id.bict.juragancupang.ui.screens

import id.bict.juragancupang.domain.model.CurrencyFmt
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.bict.juragancupang.domain.catalog.HabitatCatalog
import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.grading.GradingEngine
import id.bict.juragancupang.domain.sim.ExpeditionFoodLoot
import id.bict.juragancupang.ui.GameViewModel
import id.bict.juragancupang.ui.theme.AveriaDisplayFont
import id.bict.juragancupang.ui.theme.CraftButton
import id.bict.juragancupang.ui.theme.CraftCard
import id.bict.juragancupang.ui.theme.CraftPill
import id.bict.juragancupang.ui.theme.CraftTone
import id.bict.juragancupang.ui.theme.StudioColors
import id.bict.juragancupang.ui.theme.StudioIcons
import id.bict.juragancupang.ui.theme.WoodPlankBar
import id.bict.juragancupang.ui.theme.parseHexColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.abs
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
            .background(Brush.verticalGradient(listOf(Color(0xFF120C08), Color(0xFF1D140E), Color(0xFF0A202B))))
            .safeDrawingPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            WoodPlankBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 6.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    CraftButton(
                        text = if (vm.expSubView == "play") "Peta" else "Studio",
                        tone = CraftTone.WOOD,
                        fontSize = 11.5.sp,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        leading = { StudioIcons.BackArrow(StudioColors.Ink, 14.dp) }
                    ) {
                        vm.audio.playSfx("click")
                        if (vm.expSubView == "play") {
                            vm.expSubView = "map"
                            vm.syncSceneBgm()
                        } else {
                            vm.enterGame()
                        }
                    }
                    Column {
                        Text(
                            if (vm.expSubView == "play" && vm.expSpeciesId != null) {
                                HabitatCatalog.getHabitatInfo(vm.expSpeciesId!!).biome.label
                            } else "Ekspedisi Habitat Nusantara",
                            fontFamily = AveriaDisplayFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = StudioColors.Ink
                        )
                        if (vm.expSubView == "play" && vm.expSpeciesId != null) {
                            val hi = HabitatCatalog.getHabitatInfo(vm.expSpeciesId!!)
                            Text("${hi.species.name} · ${hi.ph}", fontSize = 10.sp, color = StudioColors.Sky)
                        }
                    }
                }
                CraftPill(bgColor = StudioColors.HudPill, borderColor = StudioColors.BrassSoft) {
                    StudioIcons.Coin(StudioColors.Honey, 15.dp)
                    Text(
                        if (st.betaUnlimitedCoins) "∞" else CurrencyFmt.full(st.coins),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = StudioColors.Honey,
                        style = TextStyle(fontFeatureSettings = "tnum")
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
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 3-Step Onboarding Strip
        CraftCard(
            bgColor = StudioColors.CabinetMid,
            borderColor = StudioColors.Brass,
            cornerRadius = 14.dp,
            contentPadding = PaddingValues(11.dp)
        ) {
            Text("Cara Menangkap Wild Betta & Pakan Hidup", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = StudioColors.Honey)
            Spacer(Modifier.height(4.dp))
            Text(
                "1. Pilih spesies bioma  ·  2. Arahkan & ketuk siluet Wild Betta atau jentik/cacing  ·  3. Hindari lintah merah perusak serok!",
                fontSize = 11.sp,
                color = StudioColors.Ink
            )
        }

        // 4-Biome Nusantara Filter & Collection Progress Strip
        val wildAll = remember(tiers) { tiers.flatMap { it.list } }
        val biomeEntries = remember(wildAll, st.expeditionsWon.size) {
            listOf(
                "ALL" to "Semua Bioma",
                "PADDY_MARSH" to "Sawah",
                "NIPA_BRACKISH" to "Nipah",
                "BLACKWATER_PEAT" to "Gambut",
                "FOREST_STREAM_KARST" to "Karst"
            ).map { (bId, bShort) ->
                val list = if (bId == "ALL") wildAll else wildAll.filter { HabitatCatalog.getHabitatInfo(it.id).biome.id == bId }
                val cleared = list.count { HabitatCatalog.isExpeditionWon(it.id, st) }
                Triple(bId, "$bShort $cleared/${list.size}", list.size)
            }
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for ((bId, bLabel, _) in biomeEntries) {
                CraftButton(
                    bLabel,
                    tone = if (vm.expBiomeFilter == bId) CraftTone.LEAF else CraftTone.CATALOG,
                    fontSize = 10.5.sp,
                    minHeight = 34.dp
                ) {
                    vm.expBiomeFilter = bId
                    vm.notifyUiChanged()
                }
            }
        }

        // Interactive Tier Progress & Filter Strip (merged to eliminate duplicate badge rows)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CraftButton("Semua Tier", tone = if (vm.expTierFilter == "ALL") CraftTone.HONEY else CraftTone.WOOD, fontSize = 11.sp, minHeight = 38.dp) {
                vm.expTierFilter = "ALL"
                vm.notifyUiChanged()
            }
            for (row in tiers) {
                val lbl = "${row.def.label} ${row.cleared}/${row.total}${if (!row.unlocked) " (Kunci)" else ""}"
                CraftButton(
                    lbl,
                    tone = if (vm.expTierFilter == row.tier) CraftTone.HONEY else CraftTone.WOOD,
                    fontSize = 11.sp,
                    minHeight = 38.dp
                ) {
                    vm.expTierFilter = row.tier
                    vm.notifyUiChanged()
                }
            }
        }

        for (row in tiers) {
            if (vm.expTierFilter != "ALL" && vm.expTierFilter != row.tier) continue
            val filteredSpecies = if (vm.expBiomeFilter == "ALL") row.list else row.list.filter {
                HabitatCatalog.getHabitatInfo(it.id).biome.id == vm.expBiomeFilter
            }
            if (filteredSpecies.isEmpty()) continue
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(StudioColors.CabinetBot)
                    .border(1.2.dp, parseHexColor(row.def.colorHex), RoundedCornerShape(11.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Tier ${row.def.label} (${row.cleared}/${row.total})",
                            fontFamily = AveriaDisplayFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = StudioColors.Ink
                        )
                        Text(
                            if (row.unlocked) "TERBUKA" else "SELESAIKAN TIER SEBELUMNYA",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (row.unlocked) StudioColors.Leaf else StudioColors.Coral
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFF06131B))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((row.cleared.toFloat() / max(1, row.total)).coerceIn(0f, 1f))
                                .clip(RoundedCornerShape(999.dp))
                                .background(parseHexColor(row.def.colorHex))
                        )
                    }
                }
            }

            for (sp in filteredSpecies) {
                val info = HabitatCatalog.getHabitatInfo(sp.id)
                val won = HabitatCatalog.isExpeditionWon(sp.id, st)
                val spBmp = vm.getAssetImageBitmap("game/bettas/${sp.id}.png")
                CraftCard(
                    bgColor = if (row.unlocked) StudioColors.CabinetMid else StudioColors.CabinetBot,
                    borderColor = if (won) StudioColors.Leaf.copy(alpha = 0.75f) else StudioColors.BrassSoft,
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(Brush.verticalGradient(listOf(StudioColors.JarWaterTop, StudioColors.JarWaterBot)))
                                .border(1.dp, StudioColors.JarRim.copy(alpha = 0.7f), RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (spBmp != null) {
                                Image(
                                    bitmap = spBmp,
                                    contentDescription = sp.name,
                                    modifier = Modifier.fillMaxSize().padding(4.dp).alpha(if (row.unlocked) 1f else 0.45f),
                                    contentScale = ContentScale.Fit,
                                    colorFilter = if (row.unlocked) null else grayFilter
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(sp.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.Ink)
                                if (won) {
                                    Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFF14532D)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                                        Text("TERTANGKAP", fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF86EFAC))
                                    }
                                } else if (row.unlocked) {
                                    Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFF0C4A6E)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                                        Text("TARGET BARU", fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.Honey)
                                    }
                                }
                            }
                            Text("${sp.sci} · ${sp.origin}", fontSize = 10.sp, color = StudioColors.Muted)
                            Text("${info.biome.label} · ${info.ph} · ${info.diff.diffLabel} · ${info.diff.netDurability}x Serok", fontSize = 10.sp, color = StudioColors.Sky, fontWeight = FontWeight.Bold)
                            Text(info.note, fontSize = 10.sp, color = StudioColors.Ink.copy(alpha = 0.9f))
                        }
                        CraftButton(
                            if (row.unlocked) "Jelajah ${CurrencyFmt.compact(info.diff.fee)}" else "Kunci",
                            tone = if (row.unlocked) CraftTone.LEAF else CraftTone.WOOD,
                            enabled = row.unlocked,
                            fontSize = 11.sp,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp)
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
    var dashTimer: Float,
    var flareTimer: Float = 0f,
    var flareCooldown: Float = 2.6f + Random.nextFloat() * 2.4f,
    var spookTimer: Float = 0f
)

private data class DitherMinnow(var x: Float, val y: Float, var vx: Float, val phase: Float, val size: Float)
private data class PondParticle(var x: Float, var y: Float, var vx: Float, var vy: Float, val radius: Float, val color: Color, var life: Float, val maxLife: Float)
private data class PondRipple(val x: Float, val y: Float, var life: Float, val maxLife: Float)
private data class PondFloatText(val text: String, val x: Float, val y: Float, val color: Color, var life: Float = 0f, val maxLife: Float = 1.15f)
private data class ScoopAnim(val x: Float, val y: Float, var t: Float, val dur: Float, var evaluated: Boolean = false)
private data class CaughtPopAnim(val startX: Float, val startY: Float, var t: Float = 0f, val dur: Float = 0.68f)

@Composable
private fun ExpeditionPlayView(vm: GameViewModel, speciesId: String) {
    val info = remember(speciesId) { HabitatCatalog.getHabitatInfo(speciesId) }
    val pal = remember(info.biome.id) { resolveBiomePalette(info.biome.id) }
    val biomeImg = remember(info.biome.pondBg) { vm.getAssetBitmap(info.biome.pondBg)?.asImageBitmap() }
    val speciesImg = remember(speciesId) { vm.getAssetBitmap("game/bettas/$speciesId.png")?.asImageBitmap() }
    val boatIdleImg = remember { vm.getAssetBitmap("game/expedition/boat_idle.png")?.asImageBitmap() }
    val boatPaddleImg = remember { vm.getAssetBitmap("game/expedition/boat_paddle.png")?.asImageBitmap() }
    val boatNetImg = remember { vm.getAssetBitmap("game/expedition/boat_net.png")?.asImageBitmap() }
    val fxFoamImg = remember { vm.getAssetBitmap("game/expedition/fx_foam.png")?.asImageBitmap() }
    val fxRippleImg = remember { vm.getAssetBitmap("game/expedition/fx_ripple.png")?.asImageBitmap() }
    val fxBubblesImg = remember { vm.getAssetBitmap("game/expedition/fx_bubbles.png")?.asImageBitmap() }
    val fxSplashImg = remember { vm.getAssetBitmap("game/expedition/fx_splash.png")?.asImageBitmap() }
    val silBmps = remember { (0..3).map { vm.getAssetBitmap("game/expedition/sil_betta_$it.png") } }
    val silImgs = remember(silBmps) { silBmps.map { it?.asImageBitmap() } }
    val silFlippedImgs = remember(silBmps) {
        silBmps.map { bmp ->
            bmp?.let {
                val m = Matrix().apply { postScale(-1f, 1f) }
                Bitmap.createBitmap(it, 0, 0, it.width, it.height, m, false).asImageBitmap()
            }
        }
    }

    var pondW by remember { mutableFloatStateOf(1080f) }
    var pondH by remember { mutableFloatStateOf(1600f) }
    var phase by remember(speciesId) { mutableStateOf("TRAVEL") }
    var travelElapsed by remember(speciesId) { mutableFloatStateOf(0f) }
    val travelDuration = 2.8f
    var brokenElapsed by remember(speciesId) { mutableFloatStateOf(0f) }
    var netDurability by remember(speciesId) { mutableIntStateOf(info.diff.netDurability) }
    var bettasCaught by remember(speciesId) { mutableIntStateOf(0) }
    var mosqCaught by remember(speciesId) { mutableIntStateOf(0) }
    var wormsCaught by remember(speciesId) { mutableIntStateOf(0) }
    var ketapangCaught by remember(speciesId) { mutableIntStateOf(0) }
    var medLoot by remember(speciesId) { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var activeEvent by remember(speciesId) { mutableStateOf<String?>(null) }
    var eventTimer by remember(speciesId) { mutableFloatStateOf(0f) }
    var nextEventCooldown by remember(speciesId) { mutableFloatStateOf(5.0f) }
    var comboCount by remember(speciesId) { mutableIntStateOf(0) }
    var maxCombo by remember(speciesId) { mutableIntStateOf(0) }
    var perfectCount by remember(speciesId) { mutableIntStateOf(0) }
    var bonusCoins by remember(speciesId) { mutableIntStateOf(0) }
    var shakeIntensity by remember(speciesId) { mutableFloatStateOf(0f) }
    var lootSpawnTimer by remember(speciesId) { mutableFloatStateOf(4.2f) }
    var boatX by remember(speciesId) { mutableFloatStateOf(0.14f) }
    var aimX by remember(speciesId) { mutableFloatStateOf(0.52f) }
    var aimY by remember(speciesId) { mutableFloatStateOf(0.66f) }
    var hintText by remember(speciesId) { mutableStateOf("Menuju ${info.biome.label}...") }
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
            "LOOT" -> 0.022f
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
            repeat(4) { i -> add(DitherMinnow(0.15f + i * 0.22f, waterTop + 0.12f + i * 0.08f, if (i % 2 == 0) 0.065f else -0.055f, i * 1.3f, 8f + (i % 2) * 3f)) }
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
            color = android.graphics.Color.rgb(8, 20, 28)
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
        scoopAnim = ScoopAnim(sx, sy, 0f, 0.44f)
        ripples.add(PondRipple(sx, sy, 0f, 0.58f))
        vm.audio.playSfx("splash")
    }

    fun evaluateScoop(sx: Float, sy: Float) {
        var hitSpot: PondSpot? = null
        val hitRadiusPx = minOf(pondW, pondH) * info.diff.hitRadius * 0.92f
        var bestDist = hitRadiusPx
        for (sp in spots) {
            val d = hypot((sp.x - sx) * pondW, (sp.y - sy) * pondH)
            if (d <= bestDist) {
                bestDist = d
                hitSpot = sp
            }
        }
        val kind = hitSpot?.kind ?: "OPEN"
        val isPerfect = hitSpot?.kind == "BETTA" && hitSpot.flareTimer > 0f
        val outcome = HabitatCatalog.resolvePondScoopOutcome(speciesId, kind, perfectCatch = isPerfect)
        netDurability = (netDurability - outcome.durabilityCost).coerceAtLeast(0)
        hintText = outcome.msg

        if (hitSpot != null) {
            spots.remove(hitSpot)
            if (kind != "LOOT") {
                val nextKind = when (kind) {
                    "BETTA" -> "BETTA"
                    "LEECH" -> if (Random.nextFloat() < 0.6f) "LEECH" else "WORMS"
                    else -> kind
                }
                spots.add(makeSpot(nextKind, Random.nextInt(4)))
            }
        } else {
            // Empty splash spooks nearby Bettas!
            for (sp in spots) {
                if (sp.kind == "BETTA") {
                    val d = hypot(sp.x - sx, sp.y - sy)
                    if (d < 0.28f) {
                        sp.spookTimer = 1.0f
                        sp.flareTimer = 0f
                        val awayAng = atan2(sp.y - sy, sp.x - sx)
                        val dashSpd = 0.34f * info.diff.targetSpeed
                        sp.vx = cos(awayAng) * dashSpd
                        sp.vy = sin(awayAng) * dashSpd * 0.65f
                        floatTexts.add(PondFloatText("!", sp.x, sp.y - 0.05f, Color(0xFFFCA5A5)))
                    }
                }
            }
        }

        val comboBonusFood = if (comboCount >= 2) 1 else 0
        when (outcome.kind) {
            "BETTA" -> {
                bettasCaught++
                comboCount += if (isPerfect) 2 else 1
                if (comboCount > maxCombo) maxCombo = comboCount
                if (isPerfect) {
                    perfectCount++
                    bonusCoins += 10
                    shakeIntensity = 6f
                    vm.triggerHaptic(strong = true)
                    floatTexts.add(PondFloatText("PERFECT! +${CurrencyFmt.compact(10)}", sx, sy - 0.05f, Color(0xFF22D3EE)))
                } else {
                    vm.triggerHaptic(strong = false)
                    floatTexts.add(PondFloatText("+1 Wild Betta!", sx, sy - 0.04f, Color(0xFFFDE047)))
                }
                caughtPop = CaughtPopAnim(sx, sy)
                spawnBurst(sx, sy, if (isPerfect) Color(0xFF22D3EE) else Color(0xFFFDE047), if (isPerfect) 24 else 18)
                vm.audio.playSfx("fanfare")
            }
            "LOOT_COINS" -> {
                comboCount++
                if (comboCount > maxCombo) maxCombo = comboCount
                bonusCoins += outcome.qty
                vm.triggerHaptic(strong = true)
                floatTexts.add(PondFloatText("+${CurrencyFmt.compact(outcome.qty)} Harta!", sx, sy - 0.04f, Color(0xFFFDE047)))
                spawnBurst(sx, sy, Color(0xFFFDE047), 16)
                vm.audio.playSfx("coin")
            }
            "LOOT_REPAIR" -> {
                comboCount++
                if (comboCount > maxCombo) maxCombo = comboCount
                netDurability = (netDurability + 1).coerceAtMost(info.diff.netDurability + 1)
                vm.triggerHaptic(strong = false)
                floatTexts.add(PondFloatText("+1 Serok!", sx, sy - 0.04f, Color(0xFF86EFAC)))
                spawnBurst(sx, sy, Color(0xFF86EFAC), 14)
                vm.audio.playSfx("fanfare")
            }
            "LOOT_KETAPANG" -> {
                comboCount++
                if (comboCount > maxCombo) maxCombo = comboCount
                ketapangCaught += outcome.qty
                vm.triggerHaptic(strong = false)
                floatTexts.add(PondFloatText("+1 Ketapang Liar!", sx, sy - 0.04f, Color(0xFFFBBF24)))
                spawnBurst(sx, sy, Color(0xFFFBBF24), 14)
                vm.audio.playSfx("coin")
            }
            "LOOT_MED" -> {
                comboCount++
                if (comboCount > maxCombo) maxCombo = comboCount
                outcome.itemId?.let { mId ->
                    medLoot = medLoot + (mId to (medLoot[mId] ?: 0) + outcome.qty)
                }
                vm.triggerHaptic(strong = true)
                floatTexts.add(PondFloatText(outcome.label, sx, sy - 0.04f, Color(0xFF67E8F9)))
                spawnBurst(sx, sy, Color(0xFF67E8F9), 14)
                vm.audio.playSfx("fanfare")
            }
            "MOSQUITO" -> {
                comboCount++
                if (comboCount > maxCombo) maxCombo = comboCount
                val qty = outcome.qty + comboBonusFood
                mosqCaught += qty
                vm.triggerHaptic(strong = false)
                val tag = if (comboBonusFood > 0) "+$qty Jentik (${comboCount}x!)" else "+$qty Jentik"
                floatTexts.add(PondFloatText(tag, sx, sy - 0.04f, Color(0xFF93C5FD)))
                spawnBurst(sx, sy, Color(0xFF93C5FD), 10)
                vm.audio.playSfx("coin")
            }
            "WORMS" -> {
                comboCount++
                if (comboCount > maxCombo) maxCombo = comboCount
                val qty = outcome.qty + comboBonusFood
                wormsCaught += qty
                vm.triggerHaptic(strong = false)
                val tag = if (comboBonusFood > 0) "+$qty Cacing (${comboCount}x!)" else "+$qty Cacing"
                floatTexts.add(PondFloatText(tag, sx, sy - 0.04f, Color(0xFFFCA5A5)))
                spawnBurst(sx, sy, Color(0xFFFCA5A5), 10)
                vm.audio.playSfx("coin")
            }
            "LEECH" -> {
                comboCount = 0
                shakeIntensity = 14f
                vm.triggerHaptic(strong = true)
                floatTexts.add(PondFloatText("Lintah! -${outcome.durabilityCost}", sx, sy - 0.04f, Color(0xFFF87171)))
                spawnBurst(sx, sy, Color(0xFFF87171), 14)
                vm.audio.playSfx("click")
            }
            else -> {
                comboCount = 0
                floatTexts.add(PondFloatText("Kosong", sx, sy - 0.04f, Color(0xFFA7F3D0)))
                spawnBurst(sx, sy, Color(0xFFA7F3D0), 8)
            }
        }

        if (netDurability <= 0 && phase == "POND") {
            if (bettasCaught > 0) {
                phase = "DONE"
                vm.expPhase = "DONE"
                vm.finishExpeditionSuccess(ExpeditionFoodLoot(mosqCaught, wormsCaught, ketapangCaught, medLoot), bonusCoins, maxCombo, perfectCount)
            } else {
                phase = "BROKEN"
                brokenElapsed = 0f
                shakeIntensity = 16f
                hintText = "Jaring serok putus!"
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
                p.life += dt; p.x += p.vx * dt; p.y += p.vy * dt; p.vy += 0.14f * dt
                if (p.life >= p.maxLife) pIt.remove()
            }
            val rIt = ripples.iterator()
            while (rIt.hasNext()) {
                val rp = rIt.next(); rp.life += dt
                if (rp.life >= rp.maxLife) rIt.remove()
            }
            val ftIt = floatTexts.iterator()
            while (ftIt.hasNext()) {
                val ft = ftIt.next(); ft.life += dt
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
                    hintText = "Ketuk ikan atau seret & lepas untuk menyerok ${info.species.name}!"
                    vm.audio.playSfx("splash")
                }
            } else if (phase == "POND") {
                boatX += (aimX.coerceIn(0.16f, 0.84f) - boatX) * (dt * 4.5f).coerceAtMost(1f)
                if (shakeIntensity > 0.1f) shakeIntensity *= (1f - dt * 8f).coerceAtLeast(0f) else shakeIntensity = 0f

                lootSpawnTimer -= dt * (if (activeEvent == "ARUS_DERAS") 1.65f else 1f)
                if (lootSpawnTimer <= 0f) {
                    lootSpawnTimer = 6.5f + Random.nextFloat() * 4.5f
                    if (spots.none { it.kind == "LOOT" }) {
                        spots.add(makeSpot("LOOT", 0))
                    }
                }

                // Dynamic Weather & Current Event Cycle
                if (activeEvent != null) {
                    eventTimer -= dt
                    if (eventTimer <= 0f) {
                        activeEvent = null
                        nextEventCooldown = 7.5f + Random.nextFloat() * 3.5f
                    }
                } else {
                    nextEventCooldown -= dt
                    if (nextEventCooldown <= 0f) {
                        val ev = listOf("HUJAN_JENTIK", "ARUS_DERAS", "GOLDEN_HOUR").random()
                        activeEvent = ev
                        eventTimer = 6.5f
                        when (ev) {
                            "HUJAN_JENTIK" -> {
                                hintText = "Hujan Jentik! Banyak jentik muncul di permukaan!"
                                repeat(2) {
                                    if (spots.count { it.kind == "MOSQUITO" } < 4) {
                                        spots.add(makeSpot("MOSQUITO", it))
                                    }
                                }
                            }
                            "ARUS_DERAS" -> hintText = "Arus Deras! Harta rawa lebih sering hanyut!"
                            "GOLDEN_HOUR" -> hintText = "Golden Hour! Wild Betta sering flare — peluang Perfect Catch!"
                        }
                    }
                }

                val wt = waterTop + 0.05f
                val wb = 0.86f
                val baseDrift = if (info.biome.id == "FOREST_STREAM_KARST" || info.biome.id == "NIPA_BRACKISH") sin(elapsedSec * 0.7f) * 0.018f else 0f
                val streamDrift = baseDrift + if (activeEvent == "ARUS_DERAS") 0.042f else 0f
                for (df in ditherFish) {
                    df.x += df.vx * dt
                    if (df.x < 0.08f || df.x > 0.92f) df.vx = -df.vx
                }
                for (sp in spots) {
                    if (sp.kind == "BETTA") {
                        if (sp.spookTimer > 0f) {
                            sp.spookTimer -= dt
                            if (sp.spookTimer <= 0f) {
                                val spd = 0.14f * info.diff.targetSpeed
                                val ang = Random.nextFloat() * 6.28f
                                sp.vx = cos(ang) * spd; sp.vy = sin(ang) * spd * 0.45f
                            }
                        } else if (sp.flareTimer > 0f) {
                            sp.flareTimer -= dt
                        } else {
                            sp.flareCooldown -= dt * (if (activeEvent == "GOLDEN_HOUR") 1.75f else 1f)
                            if (sp.flareCooldown <= 0f) {
                                sp.flareTimer = if (activeEvent == "GOLDEN_HOUR") 2.25f else 1.45f
                                sp.flareCooldown = 3.2f + Random.nextFloat() * 2.5f
                                ripples.add(PondRipple(sp.x, sp.y, 0f, 0.55f))
                            } else if (info.diff.dashInterval > 0f) {
                                sp.dashTimer -= dt
                                if (sp.dashTimer <= 0f) {
                                    val spd = 0.145f * info.diff.targetSpeed
                                    val ang = Random.nextFloat() * 6.28f
                                    sp.vx = cos(ang) * spd; sp.vy = sin(ang) * spd * 0.55f
                                    sp.dashTimer = info.diff.dashInterval * (0.85f + Random.nextFloat() * 0.45f)
                                    ripples.add(PondRipple(sp.x, sp.y, 0f, 0.45f))
                                }
                            }
                        }
                    }
                    val moveScale = if (sp.flareTimer > 0f) 0.18f else 1f
                    sp.x += (sp.vx * moveScale + streamDrift) * dt
                    sp.y += (sp.vy * moveScale) * dt
                    sp.phase += dt * (if (sp.flareTimer > 0f) 9.5f else 5.2f)
                    if (sp.x < 0.08f || sp.x > 0.92f) sp.vx = -sp.vx
                    if (sp.y < wt || sp.y > wb) sp.vy = -sp.vy
                    sp.x = sp.x.coerceIn(0.08f, 0.92f)
                    sp.y = sp.y.coerceIn(wt, wb)
                }
                scoopAnim?.let { sc ->
                    sc.t += dt
                    if (!sc.evaluated && sc.t >= sc.dur * 0.50f) {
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
                    vm.finishExpeditionFail(ExpeditionFoodLoot(mosqCaught, wormsCaught, ketapangCaught, medLoot))
                }
            }
            delay(16L)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (shakeIntensity > 0.2f) {
                        translationX = sin(elapsedSec * 52f) * shakeIntensity
                        translationY = cos(elapsedSec * 46f) * shakeIntensity * 0.6f
                    }
                }
                .pointerInput(speciesId, phase) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val wPx = size.width.coerceAtLeast(1).toFloat()
                        val hPx = size.height.coerceAtLeast(1).toFloat()
                        if (phase == "TRAVEL" && travelElapsed > 0.25f) {
                            down.consume()
                            phase = "POND"
                            vm.expPhase = "POND"
                            vm.syncSceneBgm()
                            boatX = 0.50f
                            hintText = "Ketuk ikan atau seret & lepas untuk menyerok ${info.species.name}!"
                            return@awaitEachGesture
                        }
                        if (phase != "POND") return@awaitEachGesture

                        val startPos = down.position
                        var movedPastSlop = false
                        var lastPos = startPos
                        val slop = viewConfiguration.touchSlop
                        aimX = (startPos.x / wPx).coerceIn(0.09f, 0.91f)
                        aimY = (startPos.y / hPx).coerceIn(waterTop + 0.04f, 0.87f)

                        while (true) {
                            val ev = awaitPointerEvent()
                            val change = ev.changes.firstOrNull() ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                            lastPos = change.position
                            if (!movedPastSlop && (lastPos - startPos).getDistance() > slop) {
                                movedPastSlop = true
                            }
                            if (movedPastSlop) {
                                aimX = (lastPos.x / wPx).coerceIn(0.09f, 0.91f)
                                aimY = ((lastPos.y / hPx) - 0.035f).coerceIn(waterTop + 0.04f, 0.87f)
                            }
                            change.consume()
                        }

                        if (!movedPastSlop) {
                            val tapX = (lastPos.x / wPx).coerceIn(0.09f, 0.91f)
                            val tapY = (lastPos.y / hPx).coerceIn(waterTop + 0.04f, 0.87f)
                            triggerSerok(tapX, tapY)
                        } else {
                            triggerSerok(aimX, aimY)
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            pondW = w
            pondH = h
            val t = elapsedSec
            val shakeX = if (phase == "BROKEN") (sin(t * 68f) * 9f) else 0f
            val shakeY = if (phase == "BROKEN") (cos(t * 82f) * 7f) else 0f

            withTransform({ translate(shakeX, shakeY) }) {
                if (phase == "TRAVEL") {
                    renderTravelStage(
                        w = w, h = h, t = t, progress = (travelElapsed / travelDuration).coerceIn(0f, 1f),
                        boatX = boatX, pal = pal, biomeLabel = info.biome.label, ph = info.ph,
                        boatIdle = boatIdleImg, boatPaddle = boatPaddleImg, fxFoam = fxFoamImg, fxRipple = fxRippleImg,
                        strokePaint = strokeTextPaint, fillPaint = fillTextPaint
                    )
                } else {
                    renderPondCutaway(w = w, h = h, t = t, waterTop = waterTop, pal = pal, biomeId = info.biome.id, biomeBmp = biomeImg)

                    for (df in ditherFish) {
                        val dx = df.x * w
                        val dy = df.y * h + sin(t * 4f + df.phase) * 3f
                        val dir = if (df.vx >= 0f) 1f else -1f
                        drawOval(Color(0x66CBD5E1), topLeft = Offset(dx - df.size, dy - df.size * 0.35f), size = Size(df.size * 2f, df.size * 0.7f))
                        drawCircle(Color(0x88F8FAFC), radius = 2f, center = Offset(dx + dir * df.size * 0.55f, dy))
                    }

                    for (sp in spots) {
                        drawPondCreature(sp = sp, w = w, h = h, t = t, highlightPulse = netDurability <= 2, silBmps = silImgs, silFlipped = silFlippedImgs, fxBubbles = fxBubblesImg)
                    }

                    if (phase == "POND") {
                        val ax = w * aimX; val ay = h * aimY
                        val hitR = minOf(w, h) * info.diff.hitRadius * 0.92f
                        drawCircle(color = Color(0x3022D3EE), radius = hitR, center = Offset(ax, ay))
                        drawCircle(
                            color = Color(0xDDFDE047),
                            radius = hitR,
                            center = Offset(ax, ay),
                            style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
                        )
                        drawCircle(color = Color(0xBBFDE047), radius = 5f, center = Offset(ax, ay))
                    }

                    val wtPx = h * waterTop
                    val bw = (w * 0.24f).coerceIn(124f, 210f)
                    val bh = bw * 0.72f
                    val boatCenterX = w * boatX
                    val boatTopY = wtPx - bh * 0.56f + sin(t * 2.6f) * 3f

                    // Soft water-contact reflection shadow under hull
                    drawOval(
                        color = Color(0x4804121A),
                        topLeft = Offset(boatCenterX - bw * 0.42f, wtPx - 4f),
                        size = Size(bw * 0.84f, 16f)
                    )
                    if (fxRippleImg != null) {
                        val rw = bw * (0.95f + sin(t * 3.1f) * 0.06f)
                        val rh = bh * 0.28f
                        drawImage(fxRippleImg, dstOffset = IntOffset((boatCenterX - rw * 0.5f).roundToInt(), (wtPx - rh * 0.35f).roundToInt()), dstSize = IntSize(rw.roundToInt(), rh.roundToInt()), alpha = 0.60f)
                    }

                    scoopAnim?.let { sc ->
                        val scProg = (sc.t / sc.dur).coerceIn(0f, 1f)
                        val plunge = sin(scProg * PI.toFloat())
                        val handX = boatCenterX + (if (sc.x >= boatX) 18f else -18f)
                        val handY = boatTopY + bh * 0.36f
                        val netX = sc.x * w
                        val netY = wtPx + (sc.y * h - wtPx) * plunge
                        drawLine(color = Color(0xFF925E28), start = Offset(handX, handY), end = Offset(netX, netY), strokeWidth = 7f, cap = StrokeCap.Round)
                        drawOval(color = Color(0x99F8FAFC), topLeft = Offset(netX - 28f, netY - 14f), size = Size(56f, 28f))
                        drawOval(color = Color(0xFFD97706), topLeft = Offset(netX - 28f, netY - 14f), size = Size(56f, 28f), style = Stroke(width = 4.5f))
                        if (fxSplashImg != null && plunge > 0.25f) {
                            val spSize = (56f + plunge * 44f).roundToInt()
                            drawImage(fxSplashImg, dstOffset = IntOffset((netX - spSize * 0.5f).roundToInt(), (wtPx - spSize * 0.65f).roundToInt()), dstSize = IntSize(spSize, spSize), alpha = (1f - scProg).coerceIn(0.2f, 0.9f))
                        }
                    }

                    val activeBoat = if (scoopAnim != null && boatNetImg != null) boatNetImg else boatIdleImg
                    if (activeBoat != null) {
                        drawImage(activeBoat, dstOffset = IntOffset((boatCenterX - bw * 0.5f).roundToInt(), boatTopY.roundToInt()), dstSize = IntSize(bw.roundToInt(), bh.roundToInt()))
                    }

                    caughtPop?.let { cp ->
                        val p = (cp.t / cp.dur).coerceIn(0f, 1f)
                        val arcY = -sin(p * PI.toFloat()) * h * 0.20f
                        val cx = w * (cp.startX + (boatX - cp.startX) * p)
                        val cy = h * (cp.startY + (waterTop - cp.startY) * p) + arcY
                        drawCircle(Color(0x99FDE047), radius = 34f * (1f - p * 0.35f), center = Offset(cx, cy))
                        if (speciesImg != null) {
                            val s = (66f * (1f - p * 0.2f)).roundToInt()
                            drawImage(speciesImg, dstOffset = IntOffset((cx - s * 0.5f).roundToInt(), (cy - s * 0.5f).roundToInt()), dstSize = IntSize(s, s))
                        }
                    }

                    for (rp in ripples) {
                        val rt = rp.life / rp.maxLife
                        drawCircle(Color.White.copy(alpha = (1f - rt) * 0.72f), radius = 10f + rt * 56f, center = Offset(w * rp.x, h * rp.y), style = Stroke(2.5f))
                    }
                    for (pt in particles) {
                        val ptRatio = pt.life / pt.maxLife
                        drawCircle(pt.color.copy(alpha = 1f - ptRatio), radius = pt.radius, center = Offset(w * pt.x, h * pt.y))
                    }
                    for (ft in floatTexts) {
                        val ratio = (ft.life / ft.maxLife).coerceIn(0f, 1f)
                        drawStrokedCanvasText(ft.text, w * ft.x, h * ft.y - ratio * 48f, ft.color, 30f, 1f - ratio, strokeTextPaint, fillTextPaint)
                    }

                    if (phase == "BROKEN") {
                        drawRect(Color(0x667F1D1D))
                        drawStrokedCanvasText("JARING PUTUS!", w * 0.5f, h * 0.45f, Color(0xFFFCA5A5), 52f, 1f, strokeTextPaint, fillTextPaint)
                    }
                }
            }
        }

        // Top Floating Tactical HUD Bar (uniform Teak & Brass cards with equal height)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CraftCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                bgColor = StudioColors.CabinetMid,
                borderColor = StudioColors.BrassSoft,
                cornerRadius = 12.dp,
                elevationLip = 2.dp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Text(info.species.name, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = StudioColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(
                    buildString {
                        append("${info.rarityDef.label} · Target: $bettasCaught")
                        if (comboCount >= 2) append(" · Combo ${comboCount}x")
                        if (bonusCoins > 0) append(" · +${CurrencyFmt.compact(bonusCoins)}")
                    },
                    fontSize = 10.sp,
                    color = if (comboCount >= 2) Color(0xFF22D3EE) else StudioColors.Honey,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CraftCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                bgColor = StudioColors.CabinetMid,
                borderColor = StudioColors.BrassSoft,
                cornerRadius = 12.dp,
                elevationLip = 2.dp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)
            ) {
                val durRatio = (netDurability.toFloat() / max(1, info.diff.netDurability)).coerceIn(0f, 1f)
                val barCol = when {
                    netDurability <= 1 -> StudioColors.Coral
                    netDurability <= 2 -> StudioColors.Honey
                    else -> StudioColors.Leaf
                }
                Text("Serok $netDurability/${info.diff.netDurability} · Jentik $mosqCaught · Cacing $wormsCaught", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(5.dp))
                Box(modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp)).background(StudioColors.CabinetBot)) {
                    Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(durRatio).clip(RoundedCornerShape(999.dp)).background(barCol))
                }
            }
        }

        // Bottom Tactile Controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CraftPill(bgColor = StudioColors.HudPill, borderColor = StudioColors.BrassSoft) {
                Text(hintText, color = StudioColors.Ink, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            }
            activeEvent?.let { ev ->
                val (evLabel, evCol) = when (ev) {
                    "HUJAN_JENTIK" -> "🌧 Hujan Jentik (${eventTimer.roundToInt()}s)" to StudioColors.Sky
                    "ARUS_DERAS" -> "🌊 Arus Deras · Loot++ (${eventTimer.roundToInt()}s)" to StudioColors.Leaf
                    else -> "✨ Golden Hour · Flare++ (${eventTimer.roundToInt()}s)" to StudioColors.Honey
                }
                CraftPill(bgColor = Color(0xE6142634), borderColor = evCol) {
                    Text(evLabel, color = evCol, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (phase == "TRAVEL") {
                    val pct = ((travelElapsed / travelDuration).coerceIn(0f, 1f) * 100).roundToInt()
                    CraftButton("Lewati ($pct%)", tone = CraftTone.WOOD) {
                        phase = "POND"
                        vm.expPhase = "POND"
                        vm.syncSceneBgm()
                        boatX = 0.50f
                        hintText = "Ketuk ikan atau seret & lepas untuk menyerok ${info.species.name}!"
                    }
                } else if (phase == "POND") {
                    CraftButton("SEROK KOLAM", tone = CraftTone.LEAF, fontSize = 14.sp) { triggerSerok(aimX, aimY) }
                    if (bettasCaught > 0) {
                        CraftButton("Bawa Pulang ($bettasCaught)", tone = CraftTone.HONEY, fontSize = 14.sp) {
                            phase = "DONE"
                            vm.expPhase = "DONE"
                            vm.finishExpeditionSuccess(ExpeditionFoodLoot(mosqCaught, wormsCaught, ketapangCaught, medLoot), bonusCoins, maxCombo, perfectCount)
                        }
                    }
                }
            }
        }

        // Polished Specimen Showcase Result Modal
        val res = vm.expResult
        val fail = vm.expFailReason
        if (res != null || fail != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xBC051118))
                    .padding(18.dp),
                contentAlignment = Alignment.Center
            ) {
                CraftCard(
                    modifier = Modifier.widthIn(max = 430.dp).fillMaxWidth(),
                    bgColor = StudioColors.CabinetMid,
                    borderColor = if (res != null) StudioColors.Honey else StudioColors.Coral,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        if (res != null) "Ekspedisi Berhasil!" else "Jaring Serok Putus!",
                        fontFamily = AveriaDisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = if (res != null) StudioColors.Honey else StudioColors.Coral
                    )
                    Spacer(Modifier.height(10.dp))

                    res?.caughtFish?.let { fish ->
                        val eval = GradingEngine.evaluateFishGrade(fish)
                        val rar = SpeciesCatalog.getRarityDef(fish.rarity)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(StudioColors.CabinetBot)
                                .border(1.dp, StudioColors.BrassSoft, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.verticalGradient(listOf(StudioColors.JarWaterTop, StudioColors.JarWaterBot)))
                            ) {
                                speciesImg?.let {
                                    Image(bitmap = it, contentDescription = fish.name, modifier = Modifier.fillMaxSize().padding(4.dp), contentScale = ContentScale.Fit)
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(fish.name, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = StudioColors.Ink)
                                Text("Grade ${eval.grade} (${eval.score}) · ${rar.label}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioColors.Sky)
                                fish.disease?.let { dis ->
                                    Text("Waspada Carrier: $dis — karantina di Soliter!", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StudioColors.Coral)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    Text(res?.msg ?: fail ?: "", fontSize = 12.5.sp, color = StudioColors.Ink)
                    Spacer(Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CraftButton("Berburu Lagi", tone = CraftTone.WOOD, modifier = Modifier.weight(1f)) { vm.openExpeditionMap() }
                        CraftButton("Ke Studio", tone = CraftTone.HONEY, modifier = Modifier.weight(1f)) { vm.enterGame() }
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
    boatIdle: ImageBitmap?,
    boatPaddle: ImageBitmap?,
    fxFoam: ImageBitmap?,
    fxRipple: ImageBitmap?,
    strokePaint: Paint,
    fillPaint: Paint
) {
    drawRect(Brush.verticalGradient(listOf(pal.skyTop, pal.skyBot)))
    val sunC = Offset(w * 0.78f, h * 0.21f)
    drawCircle(pal.sun.copy(alpha = 0.25f), radius = minOf(w, h) * 0.16f, center = sunC)
    drawCircle(pal.sun, radius = minOf(w, h) * 0.08f, center = sunC)

    // Drifting Horizon Birds
    for (b in 0..2) {
        val bx = (w * (0.2f + b * 0.18f) + t * (28f + b * 8f)) % (w + 40f) - 20f
        val by = h * (0.16f + b * 0.04f) + sin(t * 5f + b) * 4f
        val flap = sin(t * 9f + b * 2f) * 5f
        val wing = Path().apply {
            moveTo(bx - 9f, by - flap)
            quadraticTo(bx - 4f, by - 4f, bx, by)
            quadraticTo(bx + 4f, by - 4f, bx + 9f, by - flap)
        }
        drawPath(wing, Color(0xAA1E293B), style = Stroke(width = 2.2f, cap = StrokeCap.Round))
    }

    val riverY = h * 0.56f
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

    drawRect(Brush.verticalGradient(listOf(pal.riverTop, pal.riverBot), startY = riverY, endY = h), topLeft = Offset(0f, riverY), size = Size(w, h - riverY))
    for (i in 0..8) {
        val wy = riverY + (h - riverY) * (0.10f + i * 0.10f)
        val wx = ((w + 220f) - ((t * (140f + i * 24f) + i * 180f) % (w + 220f))) - 90f
        drawLine(Color.White.copy(alpha = 0.22f), start = Offset(wx, wy), end = Offset(wx + 76f, wy), strokeWidth = 3f, cap = StrokeCap.Round)
    }

    val bw = (w * 0.25f).coerceIn(135f, 235f)
    val bh = bw * 0.72f
    val bx = w * boatX
    val by = riverY + (h - riverY) * 0.28f - bh * 0.6f + sin(t * 4.5f) * 4.5f
    if (fxFoam != null) {
        val fw = bw * 0.65f; val fh = fw * 0.45f
        drawImage(fxFoam, dstOffset = IntOffset((bx - bw * 0.85f).roundToInt(), (by + bh * 0.62f).roundToInt()), dstSize = IntSize(fw.roundToInt(), fh.roundToInt()), alpha = 0.78f)
    }
    if (fxRipple != null) {
        drawImage(fxRipple, dstOffset = IntOffset((bx - bw * 0.5f).roundToInt(), (by + bh * 0.75f).roundToInt()), dstSize = IntSize(bw.roundToInt(), (bh * 0.26f).roundToInt()), alpha = 0.52f)
    }
    val activeBoat = if (((t * 7f).toInt() % 2 == 0) && boatPaddle != null) boatPaddle else boatIdle
    if (activeBoat != null) {
        rotate(degrees = sin(t * 4f) * 2.5f, pivot = Offset(bx, by + bh * 0.6f)) {
            drawImage(activeBoat, dstOffset = IntOffset((bx - bw * 0.5f).roundToInt(), by.roundToInt()), dstSize = IntSize(bw.roundToInt(), bh.roundToInt()))
        }
    }

    if (progress > 0.40f) {
        val signSlide = ((progress - 0.40f) / 0.25f).coerceIn(0f, 1f)
        val sx = w - signSlide * minOf(w * 0.48f, 340f)
        val sy = riverY - 78f
        drawRect(pal.wood, topLeft = Offset(sx + 18f, sy + 42f), size = Size(12f, 44f))
        drawRoundRect(Color(0xEB0A202D), topLeft = Offset(sx, sy), size = Size(240f, 46f), cornerRadius = CornerRadius(12f, 12f))
        drawRoundRect(StudioColors.Sky, topLeft = Offset(sx, sy), size = Size(240f, 46f), cornerRadius = CornerRadius(12f, 12f), style = Stroke(2.5f))
        drawStrokedCanvasText("$biomeLabel · $ph", sx + 120f, sy + 30f, StudioColors.Ink, 20f, 1f, strokePaint, fillPaint)
    }
}

private fun DrawScope.renderPondCutaway(
    w: Float,
    h: Float,
    t: Float,
    waterTop: Float,
    pal: BiomePalette,
    biomeId: String,
    biomeBmp: ImageBitmap?
) {
    val wtPx = h * waterTop
    if (biomeBmp != null) {
        // Aspect-fill (crop) HD biome illustration at full clarity, aligned to waterline
        val bw = biomeBmp.width.toFloat().coerceAtLeast(1f)
        val bh = biomeBmp.height.toFloat().coerceAtLeast(1f)
        val scale = max(w / bw, h / bh)
        val dstW = (bw * scale).roundToInt()
        val dstH = (bh * scale).roundToInt()
        val offX = ((w - dstW) * 0.5f).roundToInt()
        val offY = (wtPx - dstH * waterTop).roundToInt().coerceIn((h - dstH).roundToInt().coerceAtMost(0), 0)
        drawImage(biomeBmp, dstOffset = IntOffset(offX, offY), dstSize = IntSize(dstW, dstH), alpha = 1.0f)

        // Subtle animated underwater sunbeams (keeps HD art crisp without washing it out)
        for (b in 0..2) {
            val bx = w * (0.24f + b * 0.25f) + sin(t * 0.6f + b) * 14f
            val beam = Path().apply {
                moveTo(bx - 24f, wtPx); lineTo(bx + 24f, wtPx)
                lineTo(bx + 92f, h * 0.90f); lineTo(bx + 18f, h * 0.90f); close()
            }
            drawPath(beam, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.Transparent), startY = wtPx, endY = h * 0.90f))
        }
        // Soft bottom contrast vignette for tactile controls
        drawRect(
            brush = Brush.verticalGradient(listOf(Color.Transparent, Color(0x8806121A)), startY = h * 0.78f, endY = h),
            topLeft = Offset(0f, h * 0.78f),
            size = Size(w, h * 0.22f)
        )
        return
    }

    drawRect(Brush.verticalGradient(listOf(pal.skyTop, pal.skyBot), startY = 0f, endY = wtPx))
    drawCircle(pal.sun.copy(alpha = 0.28f), radius = minOf(w, h) * 0.14f, center = Offset(w * 0.80f, wtPx * 0.35f))
    drawRect(brush = Brush.verticalGradient(listOf(pal.waterTop, pal.waterBot), startY = wtPx, endY = h), topLeft = Offset(0f, wtPx), size = Size(w, h - wtPx))
    drawLine(Color(0x99E0F7FA), start = Offset(0f, wtPx), end = Offset(w, wtPx), strokeWidth = 3f)
}

private fun DrawScope.drawPondCreature(
    sp: PondSpot,
    w: Float,
    h: Float,
    t: Float,
    highlightPulse: Boolean,
    silBmps: List<ImageBitmap?>,
    silFlipped: List<ImageBitmap?>,
    fxBubbles: ImageBitmap?
) {
    val px = w * sp.x
    val py = h * sp.y
    when (sp.kind) {
        "BETTA" -> {
            val bobY = py + sin(sp.phase) * 3.5f
            val isFlaring = sp.flareTimer > 0f
            val sonarR = (if (isFlaring) 34f else 27f) + sin(t * (if (isFlaring) 9f else 4.5f) + sp.phase) * (if (highlightPulse || isFlaring) 6f else 3f)
            val ringCol = when {
                isFlaring -> Color(0xFF22D3EE)
                highlightPulse -> Color(0x88FDE047)
                else -> Color(0x55FDE047)
            }
            drawCircle(ringCol, radius = sonarR, center = Offset(px, bobY), style = Stroke(if (isFlaring || highlightPulse) 3.5f else 2f))
            if (isFlaring) {
                drawCircle(Color(0x44FDE047), radius = sonarR * 0.72f, center = Offset(px, bobY))
            }
            val bmp = if (sp.vx < 0f) silFlipped[sp.silIdx] ?: silBmps[sp.silIdx] else silBmps[sp.silIdx]
            val tiltDeg = (atan2(sp.vy, max(0.04f, abs(sp.vx))) * 22f) * (if (sp.vx >= 0f) 1f else -1f)
            if (bmp != null) {
                val sw = if (isFlaring) 92 else 84; val sh = if (isFlaring) 66 else 60
                rotate(degrees = tiltDeg, pivot = Offset(px, bobY)) {
                    drawImage(bmp, dstOffset = IntOffset((px - sw / 2).roundToInt(), (bobY - sh / 2).roundToInt()), dstSize = IntSize(sw, sh))
                }
            } else {
                drawCircle(Color(0xFF0F2C38), radius = 18f, center = Offset(px, bobY))
            }
            if (fxBubbles != null && sin(sp.phase) > 0.35f) {
                drawImage(fxBubbles, dstOffset = IntOffset((px + (if (sp.vx >= 0) 20f else -36f)).roundToInt(), (bobY - 34f).roundToInt()), dstSize = IntSize(20, 20), alpha = 0.72f)
            }
        }
        "LOOT" -> {
            val bobY = py + sin(sp.phase * 0.9f) * 3f
            drawCircle(Color(0x55FDE047), radius = 22f + sin(t * 5f) * 3f, center = Offset(px, bobY))
            drawRoundRect(
                color = Color(0xFF854D0E),
                topLeft = Offset(px - 14f, bobY - 10f),
                size = Size(28f, 20f),
                cornerRadius = CornerRadius(5f, 5f)
            )
            drawRoundRect(
                color = Color(0xFFFDE047),
                topLeft = Offset(px - 14f, bobY - 10f),
                size = Size(28f, 20f),
                cornerRadius = CornerRadius(5f, 5f),
                style = Stroke(width = 2.5f)
            )
            drawLine(Color(0xFFFDE047), Offset(px - 14f, bobY), Offset(px + 14f, bobY), strokeWidth = 2.5f)
        }
        "MOSQUITO" -> {
            val wag = sin(sp.phase * 2.2f) * 6f
            val path = Path().apply {
                moveTo(px - 6f, py - 8f)
                quadraticTo(px + wag, py, px + 5f, py + 9f)
            }
            drawPath(path, Color(0xFF93C5FD), style = Stroke(width = 5f, cap = StrokeCap.Round))
            drawCircle(Color(0xFFDBEAFE), radius = 3.8f, center = Offset(px - 6f, py - 8f))
        }
        "WORMS" -> {
            for (k in -1..1) {
                val wag = sin(sp.phase * 1.8f + k * 1.5f) * 6f
                val path = Path().apply {
                    moveTo(px - 10f, py + k * 3f)
                    quadraticTo(px, py + k * 3f + wag, px + 10f, py + k * 3f - wag * 0.5f)
                }
                drawPath(path, Color(0xFFFCA5A5), style = Stroke(width = 4f, cap = StrokeCap.Round))
            }
        }
        "LEECH" -> {
            val wag1 = sin(sp.phase * 2.5f) * 8f
            val wag2 = cos(sp.phase * 2.5f) * 7f
            val body = Path().apply {
                moveTo(px - 18f, py + wag1 * 0.4f)
                quadraticTo(px - 6f, py - wag1, px + 6f, py + wag2)
                quadraticTo(px + 14f, py - wag2 * 0.4f, px + 18f, py)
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
