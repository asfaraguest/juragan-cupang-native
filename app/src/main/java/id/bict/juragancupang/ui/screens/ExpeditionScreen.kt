package id.bict.juragancupang.ui.screens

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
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
            // Expedition Topbar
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
                        } else "Peta Ekspedisi Habitat",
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

@Composable
private fun ExpeditionMapBody(vm: GameViewModel) {
    val st = vm.state
    val tiers = HabitatCatalog.getRarityTierProgress(st)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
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
            Text(
                "${row.def.label} — ${if (row.unlocked) "Terbuka" else "Terkunci (Selesaikan tier sebelumnya)"}",
                fontFamily = AveriaDisplayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = StudioColors.PaperCard
            )
            for (sp in row.list) {
                val info = HabitatCatalog.getHabitatInfo(sp.id)
                val won = HabitatCatalog.isExpeditionWon(sp.id, st)
                val spBmp = vm.getAssetBitmap("game/bettas/${sp.id}.png")
                CraftCard(bgColor = StudioColors.PaperCard, contentPadding = PaddingValues(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(60.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF173D4D)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (spBmp != null) Image(bitmap = spBmp.asImageBitmap(), contentDescription = sp.name, modifier = Modifier.fillMaxSize().padding(3.dp), contentScale = ContentScale.Fit)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${sp.name}${if (won) " [Tertangkap]" else ""}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${info.biome.label} · ${info.ph} · ${info.diff.diffLabel}", fontSize = 11.sp, color = StudioColors.Muted)
                            Text(info.note, fontSize = 10.sp, color = StudioColors.Ink)
                        }
                        CraftButton(
                            if (row.unlocked) "Jelajah ${info.diff.fee}K" else "Terkunci",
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

private data class PondSpot(
    val kind: String,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var phase: Float,
    val silIdx: Int,
    var dashTimer: Float,
    var ttl: Float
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

private data class ScoopAnim(
    val x: Float,
    val y: Float,
    var t: Float,
    val dur: Float,
    var evaluated: Boolean = false
)

@Composable
private fun ExpeditionPlayView(vm: GameViewModel, speciesId: String) {
    val info = remember(speciesId) { HabitatCatalog.getHabitatInfo(speciesId) }
    val biomeBmp = remember(info.biome.pondBg) { vm.getAssetBitmap(info.biome.pondBg) }
    val boatIdle = remember { vm.getAssetBitmap("game/expedition/boat_idle.png") }
    val boatPaddle = remember { vm.getAssetBitmap("game/expedition/boat_paddle.png") }
    val boatNet = remember { vm.getAssetBitmap("game/expedition/boat_net.png") }
    val silBmps = remember { (0..3).map { vm.getAssetBitmap("game/expedition/sil_betta_$it.png") } }

    var phase by remember(speciesId) { mutableStateOf("TRAVEL") }
    var travelElapsed by remember(speciesId) { mutableFloatStateOf(0f) }
    val travelDuration = 3.2f
    var netDurability by remember(speciesId) { mutableIntStateOf(info.diff.netDurability) }
    var bettasCaught by remember(speciesId) { mutableIntStateOf(0) }
    var mosqCaught by remember(speciesId) { mutableIntStateOf(0) }
    var wormsCaught by remember(speciesId) { mutableIntStateOf(0) }
    var boatX by remember(speciesId) { mutableFloatStateOf(0.14f) }
    var aimX by remember(speciesId) { mutableFloatStateOf(0.52f) }
    var aimY by remember(speciesId) { mutableFloatStateOf(0.66f) }
    var hintText by remember(speciesId) { mutableStateOf("Menuju ${info.biome.label} dengan perahu...") }
    var tickCount by remember { mutableIntStateOf(0) }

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
        return PondSpot(kind, x, y, cos(ang) * baseSpd, sin(ang) * baseSpd * 0.45f, Random.nextFloat() * 6.28f, idxHint % 4, if (kind == "BETTA") info.diff.dashInterval else 0f, 8.5f)
    }

    val spots = remember(speciesId) {
        mutableStateListOf<PondSpot>().apply {
            repeat(info.diff.bettaCount) { add(makeSpot("BETTA", it * 2)) }
            add(makeSpot("MOSQUITO", 1))
            add(makeSpot("WORMS", 2))
            repeat(info.diff.leechCount) { add(makeSpot("LEECH", 3 - it)) }
        }
    }
    val particles = remember(speciesId) { mutableStateListOf<PondParticle>() }
    val ripples = remember(speciesId) { mutableStateListOf<PondRipple>() }
    var scoopAnim by remember(speciesId) { mutableStateOf<ScoopAnim?>(null) }

    fun spawnBurst(x: Float, y: Float, col: Color, cnt: Int) {
        repeat(cnt) { i ->
            val ang = (i.toFloat() / cnt) * PI.toFloat() * 2f + Random.nextFloat() * 0.4f
            val spd = 0.07f + Random.nextFloat() * 0.22f
            particles.add(PondParticle(x, y, cos(ang) * spd, sin(ang) * spd - 0.04f, 5f + Random.nextFloat() * 5f, col, 0f, 0.45f + Random.nextFloat() * 0.25f))
        }
    }

    fun triggerSerok(nx: Float, ny: Float) {
        if (phase != "POND" || scoopAnim != null || netDurability <= 0) return
        val sx = nx.coerceIn(0.09f, 0.91f)
        val sy = ny.coerceIn(waterTop + 0.04f, 0.87f)
        aimX = sx; aimY = sy
        scoopAnim = ScoopAnim(sx, sy, 0f, 0.44f)
        ripples.add(PondRipple(sx, sy, 0f, 0.55f))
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
                spawnBurst(sx, sy, Color(0xFFFDE047), 18)
                vm.audio.playSfx("fanfare")
            }
            "MOSQUITO" -> {
                mosqCaught += outcome.qty
                spawnBurst(sx, sy, Color(0xFF93C5FD), 10)
                vm.audio.playSfx("coin")
            }
            "WORMS" -> {
                wormsCaught += outcome.qty
                spawnBurst(sx, sy, Color(0xFFFCA5A5), 10)
                vm.audio.playSfx("coin")
            }
            "LEECH" -> {
                spawnBurst(sx, sy, Color(0xFFF87171), 14)
                vm.audio.playSfx("click")
            }
            else -> spawnBurst(sx, sy, Color(0xFFA7F3D0), 8)
        }

        if (netDurability <= 0 && phase == "POND") {
            phase = "DONE"
            vm.expPhase = "DONE"
            val loot = ExpeditionFoodLoot(mosqCaught, wormsCaught)
            if (bettasCaught > 0) vm.finishExpeditionSuccess(loot)
            else vm.finishExpeditionFail(loot)
        }
    }

    LaunchedEffect(speciesId) {
        var lastNs = System.nanoTime()
        while (isActive) {
            val nowNs = System.nanoTime()
            val dt = ((nowNs - lastNs) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.05f)
            lastNs = nowNs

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
                    sp.phase += dt * 4f
                    if (sp.x < 0.08f || sp.x > 0.92f) sp.vx = -sp.vx
                    if (sp.y < wt || sp.y > wb) sp.vy = -sp.vy
                    sp.x = sp.x.coerceIn(0.08f, 0.92f)
                    sp.y = sp.y.coerceIn(wt, wb)
                }
                scoopAnim?.let { sc ->
                    sc.t += dt
                    if (!sc.evaluated && sc.t >= sc.dur * 0.55f) {
                        sc.evaluated = true
                        evaluateScoop(sc.x, sc.y)
                    }
                    if (sc.t >= sc.dur) scoopAnim = null
                }
            }
            tickCount++
            delay(16L)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val _t = tickCount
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
            if (biomeBmp != null) {
                drawImage(biomeBmp.asImageBitmap(), dstOffset = IntOffset.Zero, dstSize = IntSize(w.toInt(), h.toInt()))
            }

            // Cutaway water tint
            val wtPx = h * waterTop
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        parseHexColor(info.biome.waterTopHex).copy(alpha = 0.72f),
                        parseHexColor(info.biome.waterBotHex).copy(alpha = 0.88f)
                    ),
                    startY = wtPx,
                    endY = h
                ),
                topLeft = Offset(0f, wtPx),
                size = androidx.compose.ui.geometry.Size(w, h - wtPx)
            )

            // Boat
            val activeBoat = when {
                scoopAnim != null && boatNet != null -> boatNet
                phase == "TRAVEL" && ((travelElapsed * 6).toInt() % 2 == 0) && boatPaddle != null -> boatPaddle
                else -> boatIdle
            }
            if (activeBoat != null) {
                val bw = (w * 0.24f).coerceIn(120f, 220f)
                val bh = bw * 0.75f
                val bx = w * boatX - bw * 0.5f
                val by = wtPx - bh * 0.78f + sin(tickCount * 0.08f) * 4f
                drawImage(activeBoat.asImageBitmap(), dstOffset = IntOffset(bx.roundToInt(), by.roundToInt()), dstSize = IntSize(bw.roundToInt(), bh.roundToInt()))
            }

            if (phase == "POND") {
                for (sp in spots) {
                    val px = w * sp.x
                    val py = h * sp.y
                    when (sp.kind) {
                        "BETTA" -> {
                            val sil = silBmps[sp.silIdx]
                            if (sil != null) {
                                val sw = 76; val sh = 56
                                drawImage(sil.asImageBitmap(), dstOffset = IntOffset((px - sw / 2).roundToInt(), (py - sh / 2).roundToInt()), dstSize = IntSize(sw, sh))
                            } else {
                                drawCircle(Color(0xFF0F2C38), radius = 18f, center = Offset(px, py))
                            }
                        }
                        "MOSQUITO" -> drawCircle(Color(0xFF93C5FD), radius = 9f, center = Offset(px, py))
                        "WORMS" -> drawCircle(Color(0xFFFCA5A5), radius = 10f, center = Offset(px, py))
                        "LEECH" -> drawCircle(Color(0xFFDC2626), radius = 13f, center = Offset(px, py))
                    }
                }

                // Aim Reticle
                val ax = w * aimX; val ay = h * aimY
                drawCircle(
                    color = Color(0xFFFDE047),
                    radius = w * info.diff.hitRadius * 0.5f,
                    center = Offset(ax, ay),
                    style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
                )
            }

            for (rp in ripples) {
                val t = rp.life / rp.maxLife
                drawCircle(Color.White.copy(alpha = (1f - t) * 0.65f), radius = 10f + t * 54f, center = Offset(w * rp.x, h * rp.y), style = Stroke(2.5f))
            }
            for (pt in particles) {
                val t = pt.life / pt.maxLife
                drawCircle(pt.color.copy(alpha = 1f - t), radius = pt.radius, center = Offset(w * pt.x, h * pt.y))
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
                Text("Jaring: $netDurability/${info.diff.netDurability} · Ikan $bettasCaught · Jentik $mosqCaught · Cacing $wormsCaught", fontWeight = FontWeight.Bold, fontSize = 11.sp)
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
