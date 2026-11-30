package id.bict.juragancupang.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.bict.juragancupang.domain.catalog.ShopCatalog
import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.genetics.GeneticsEngine
import id.bict.juragancupang.domain.grading.GradingEngine
import id.bict.juragancupang.domain.model.FishEntity
import id.bict.juragancupang.domain.model.ShopCustomer
import id.bict.juragancupang.domain.sim.GameSimulation
import id.bict.juragancupang.ui.ActiveModal
import id.bict.juragancupang.ui.ActivePopover
import id.bict.juragancupang.ui.GameViewModel
import id.bict.juragancupang.ui.theme.AveriaDisplayFont
import id.bict.juragancupang.ui.theme.CraftButton
import id.bict.juragancupang.ui.theme.CraftCard
import id.bict.juragancupang.ui.theme.CraftPill
import id.bict.juragancupang.ui.theme.CraftTone
import id.bict.juragancupang.ui.theme.StatBar
import id.bict.juragancupang.ui.theme.StudioColors
import id.bict.juragancupang.ui.theme.StudioIcons
import id.bict.juragancupang.ui.theme.WoodPlankBar
import id.bict.juragancupang.ui.theme.parseHexColor
import kotlin.math.ceil
import kotlin.math.roundToInt

@Composable
fun GameHudScreen(vm: GameViewModel) {
    val _tick = vm.uiTick
    val st = vm.state
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.screenWidthDp > cfg.screenHeightDp
    val isSoliter = st.activeTankId == "soliter_rack"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (isSoliter) {
                    Modifier.background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF041018), Color(0xFF082130), Color(0xFF04131D))
                        )
                    )
                } else {
                    Modifier
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // 1. Slim Ocean-Glass Header Bar
            TopStatusBar(vm)

            // 2. Intuitive 4-Room Studio Flow Switcher (always visible -> zero navigation confusion)
            RoomSwitcherRail(vm)

            // 3. Slim Guided Tip on First Run
            AnimatedVisibility(visible = !st.tutorialDone) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CraftCard(
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        bgColor = Color(0xEB0E3044),
                        borderColor = StudioColors.Honey.copy(alpha = 0.65f),
                        cornerRadius = 12.dp,
                        elevationLip = 2.dp,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Alur Main: Rawat ikan di Soliter/Aquascape · Kawinkan di Breeding · Jual ke pembeli di Kios · Berburu di Habitat.",
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                color = StudioColors.Ink,
                                modifier = Modifier.weight(1f)
                            )
                            CraftButton(
                                text = "Siap",
                                tone = CraftTone.HONEY,
                                fontSize = 11.sp,
                                minHeight = 36.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                onClick = {
                                    vm.audio.playSfx("click")
                                    st.tutorialDone = true
                                    vm.requestSave()
                                    vm.notifyUiChanged()
                                }
                            )
                        }
                    }
                }
            }

            // 4. Main Center Stage (75%+ Open 3D Tank or Soliter Gallery)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (isSoliter) {
                    SoliterRackGrid(vm)
                } else {
                    TankContextBanner(
                        vm = vm,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }

                // Kios VN Buyer Stage
                if (st.activeTankId == "sell_tank" && !vm.inspVisible) {
                    val departingMatch = vm.departingNpcs.find { it.cust.id == vm.activeCustomerId }
                        ?: vm.departingNpcs.lastOrNull()
                    val liveMatch = st.shopCustomers.find { it.id == vm.activeCustomerId }
                        ?: st.shopCustomers.firstOrNull()
                    val displayCust = departingMatch?.cust ?: liveMatch
                    if (displayCust != null) {
                        KiosVnOverlay(
                            vm = vm,
                            cust = displayCust,
                            isDeparting = departingMatch != null,
                            departPop = departingMatch?.popText,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                // Inspector Glass Drawer (generous bottom sheet on portrait, right panel on landscape)
                androidx.compose.animation.AnimatedVisibility(
                    visible = vm.inspVisible && vm.selectedFish() != null,
                    enter = fadeIn() + slideInVertically { it / 3 },
                    exit = fadeOut() + slideOutVertically { it / 3 },
                    modifier = if (isLandscape) {
                        Modifier
                            .align(Alignment.CenterEnd)
                            .widthIn(min = 360.dp, max = 420.dp)
                            .fillMaxHeight()
                            .padding(8.dp)
                    } else {
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .fillMaxHeight(0.76f)
                            .heightIn(min = 380.dp, max = 600.dp)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    }
                ) {
                    vm.selectedFish()?.let { fish ->
                        InspectorPanel(vm = vm, fish = fish, modifier = Modifier.fillMaxSize())
                    }
                }

                // Tap outside open popover to dismiss cleanly without leaking tap to 3D tank
                if (vm.activePopover != ActivePopover.NONE) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { vm.activePopover = ActivePopover.NONE }
                    )
                }

                // Contextual Drawer / Popover
                androidx.compose.animation.AnimatedVisibility(
                    visible = vm.activePopover != ActivePopover.NONE,
                    enter = fadeIn() + slideInVertically { it / 3 },
                    exit = fadeOut() + slideOutVertically { it / 3 },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    PopoverMenuOverlay(vm = vm)
                }
            }

            // 5. Ergonomic 5-Slot Floating Game Action Dock
            BottomActionDock(vm)
        }
    }
}

@Composable
private fun TopStatusBar(vm: GameViewModel) {
    val _hud = vm.hudTick
    val st = vm.state
    val lvl = GameSimulation.getJuraganLevel(st)
    val coinsTxt = if (st.betaUnlimitedCoins) "∞" else "${st.coins}"
    val missionBadge = vm.sim.getClaimableMissionCount()
    val activeTank = st.tanks[st.activeTankId]
    val wq = activeTank?.waterQuality?.roundToInt() ?: 92

    WoodPlankBar(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CraftButton(
                text = "",
                tone = CraftTone.WOOD,
                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 7.dp),
                leading = { StudioIcons.Pause(StudioColors.Ink, 14.dp) },
                onClick = {
                    vm.audio.playSfx("click")
                    vm.pauseGame()
                }
            )
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    "Lv.$lvl Juragan",
                    color = StudioColors.Ink,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "Air $wq% · ${String.format("%.1f", activeTank?.temp ?: 27.0f)}°C",
                    color = if (wq < 55) StudioColors.Coral else StudioColors.Sky,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CraftPill(bgColor = Color(0xFF0A212E), borderColor = StudioColors.Honey.copy(alpha = 0.65f)) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(StudioColors.Honey),
                    contentAlignment = Alignment.Center
                ) {
                    Text("K", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.WoodDark)
                }
                Text(
                    coinsTxt,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = StudioColors.Honey,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
            CraftButton(
                text = "${st.speedMultiplier}x",
                tone = if (st.speedMultiplier > 1) CraftTone.SKY else CraftTone.PAPER,
                fontSize = 11.5.sp,
                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 6.dp),
                onClick = { vm.toggleSpeed() }
            )
            CraftButton(
                text = if (missionBadge > 0) "Misi ($missionBadge)" else "Misi",
                tone = if (missionBadge > 0) CraftTone.HONEY else CraftTone.WOOD,
                fontSize = 11.5.sp,
                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 6.dp),
                onClick = {
                    vm.audio.playSfx("click")
                    vm.openModal(ActiveModal.MISSIONS)
                }
            )
        }
    }
}

@Composable
private fun RoomSwitcherRail(vm: GameViewModel) {
    val _hud = vm.hudTick
    val st = vm.state
    val breedPhase = st.tanks["breeding_tank"]?.breedingPhase ?: "NONE"
    val breedReady = breedPhase in listOf("READY_TO_RELEASE", "FRY_FREE_SWIM")
    val kiosCount = st.shopCustomers.size

    val rooms = listOf(
        Triple("soliter_rack", "Soliter", st.fishes.count { it.tankId == "soliter_rack" }),
        Triple("display_tank", "Aquascape", st.fishes.count { it.tankId == "display_tank" }),
        Triple("breeding_tank", "Breeding", st.fishes.count { it.tankId == "breeding_tank" }),
        Triple("sell_tank", "Kios", st.fishes.count { it.tankId == "sell_tank" })
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(StudioColors.GlassDeep)
            .border(1.2.dp, StudioColors.GlassBorder, RoundedCornerShape(13.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        for ((tid, name, count) in rooms) {
            val active = st.activeTankId == tid
            val hasAlert = (tid == "breeding_tank" && breedReady && !active) ||
                (tid == "sell_tank" && kiosCount > 0 && !active)
            val alertText = when {
                tid == "sell_tank" && kiosCount > 0 -> " •$kiosCount"
                tid == "breeding_tank" && breedReady -> " •!"
                else -> ""
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        if (active) Brush.verticalGradient(listOf(Color(0xFFFFCF5C), StudioColors.Honey))
                        else if (hasAlert) Brush.verticalGradient(listOf(Color(0xFF282112), Color(0xFF1A160B)))
                        else Brush.verticalGradient(listOf(Color(0x55123244), Color(0x550C2230)))
                    )
                    .border(
                        width = if (active) 1.5.dp else 1.dp,
                        color = when {
                            active -> Color(0xFFFFE7A3)
                            hasAlert -> StudioColors.Honey.copy(alpha = 0.75f)
                            else -> StudioColors.GlassBorder.copy(alpha = 0.45f)
                        },
                        shape = RoundedCornerShape(9.dp)
                    )
                    .clickable {
                        vm.audio.playSfx("click")
                        vm.switchTank(tid)
                    }
                    .padding(vertical = 6.dp, horizontal = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "$name ($count)$alertText",
                    fontSize = 10.5.sp,
                    fontWeight = if (active || hasAlert) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = when {
                        active -> Color(0xFF1F1205)
                        hasAlert -> StudioColors.Honey
                        else -> StudioColors.Ink.copy(alpha = 0.80f)
                    },
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SoliterRackGrid(vm: GameViewModel) {
    val _hud = vm.hudTick
    val st = vm.state
    val solTank = st.tanks["soliter_rack"]
    val cap = solTank?.capacity ?: 6
    val solTemp = solTank?.temp ?: 27.0f
    val solFishes = st.fishes.filter { it.tankId == "soliter_rack" }
    val slotMap = linkedMapOf<Int, FishEntity>()
    val unassigned = mutableListOf<FishEntity>()
    for (fish in solFishes) {
        if (fish.slot in 0 until cap && fish.slot !in slotMap) {
            slotMap[fish.slot] = fish
        } else {
            unassigned.add(fish)
        }
    }
    var nextFree = 0
    for (fish in unassigned) {
        while (nextFree < cap && nextFree in slotMap) nextFree++
        if (nextFree < cap) {
            fish.slot = nextFree
            slotMap[nextFree] = fish
            nextFree++
        }
    }
    val hasDivider = "soliter_divider" in st.ownedItems
    val hasHeater = "soliter_heater" in st.ownedItems
    val cols = if (LocalConfiguration.current.screenWidthDp > 640) 3 else 2

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // Sleek Soliter Equipment Strip (tap missing gear to open Shop Items)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(StudioColors.GlassSurface)
                .border(1.dp, StudioColors.GlassBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "Toples Karantina (${solFishes.size}/$cap)",
                fontFamily = AveriaDisplayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = StudioColors.Ink,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (hasDivider) Color(0xFF14532D) else Color(0xFF133345))
                    .border(1.dp, if (hasDivider) StudioColors.Leaf else StudioColors.Sky.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                    .clickable(enabled = !hasDivider) {
                        vm.shopTab = "ITEMS"
                        vm.openModal(ActiveModal.SHOP)
                    }
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    if (hasDivider) "Sekat Anti-Stres" else "+ Sekat (Toko)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (hasDivider) Color(0xFF86EFAC) else StudioColors.Sky
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (hasHeater) Color(0xFF452A0A) else Color(0xFF133345))
                    .border(1.dp, if (hasHeater) StudioColors.Honey else StudioColors.GlassBorder, RoundedCornerShape(999.dp))
                    .clickable(enabled = !hasHeater) {
                        vm.shopTab = "ITEMS"
                        vm.openModal(ActiveModal.SHOP)
                    }
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    if (hasHeater) "Heater ${String.format("%.1f", solTemp)}°C" else "Suhu ${String.format("%.1f", solTemp)}°C (+Heater)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (hasHeater) StudioColors.Honey else StudioColors.Muted,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(cols),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(cap) { slotIdx ->
                val f = slotMap[slotIdx]
                val isSelected = f != null && f.id == st.selectedFishId
                val rarityId = f?.let { SpeciesCatalog.computeFishRarity(it) } ?: "COMMON"
                val rarDef = SpeciesCatalog.getRarityDef(rarityId)
                val rarAccent = parseHexColor(rarDef.colorHex)
                val borderTint = when {
                    isSelected -> StudioColors.Honey
                    f?.disease != null -> StudioColors.Coral
                    f != null && rarityId in listOf("RARE", "EPIC", "LEGENDARY") -> rarAccent
                    else -> StudioColors.GlassBorder
                }

                CraftCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 232.dp)
                        .clickable {
                            if (f != null) vm.selectFish(f.id, openInspector = true)
                            else {
                                vm.audio.playSfx("click")
                                vm.shopTab = "FISH"
                                vm.openModal(ActiveModal.SHOP)
                            }
                        },
                    bgColor = if (isSelected) StudioColors.GlassCardLight else StudioColors.GlassCard,
                    borderColor = borderTint,
                    cornerRadius = 14.dp,
                    elevationLip = 2.5.dp,
                    contentPadding = PaddingValues(8.dp)
                ) {
                    if (f != null) {
                        val eval = GradingEngine.evaluateFishGrade(f)
                        val imgBmp = vm.getFishImageBitmap(f)
                        val favSpec = GameSimulation.FOOD_SPECS[f.favoriteFood] ?: GameSimulation.FOOD_SPECS.getValue("PELLET")
                        val gradeAccent = parseHexColor(eval.gradeDef.colorHex, StudioColors.Honey)

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Clean Aqua Jar Viewport (only Grade + Pathogen Alert if sick)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(94.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.verticalGradient(listOf(StudioColors.JarWaterTop, StudioColors.JarWaterMid, StudioColors.JarWaterBot)))
                                    .border(1.2.dp, if (f.disease != null) StudioColors.Coral else StudioColors.JarRim.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                            ) {
                                if (imgBmp != null) {
                                    Image(bitmap = imgBmp, contentDescription = f.name, modifier = Modifier.fillMaxSize().padding(6.dp), contentScale = ContentScale.Fit)
                                }
                                f.disease?.let { disId ->
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(5.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(StudioColors.Coral)
                                            .border(1.dp, Color(0xFFFFCBD5), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(ShopCatalog.getDiseaseDef(disId)?.tag ?: disId, color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(5.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xE6071822))
                                        .border(1.dp, gradeAccent, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        eval.grade,
                                        color = gradeAccent,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(f.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(rarAccent.copy(alpha = 0.24f))
                                            .border(1.dp, rarAccent.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 1.5.dp)
                                    ) {
                                        Text(rarDef.label, color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                    if (f.isFictional || f.isMutantColor || f.isMutantTail || f.isMutantFin) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (f.isFictional) Color(0xFF7C3AED) else Color(0xFFD97706))
                                                .padding(horizontal = 6.dp, vertical = 1.5.dp)
                                        ) {
                                            Text(if (f.isFictional) "FIKSI" else "MUT", color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                                Text("Suka: ★${favSpec.label}", fontSize = 9.5.sp, color = StudioColors.Sky, maxLines = 1)
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                LabeledMicroBar("HP ${f.health.roundToInt()}%", f.health / 100f, if (f.health < 45f) StudioColors.Coral else StudioColors.Leaf, Modifier.weight(1f))
                                LabeledMicroBar("Lpr ${f.hunger.roundToInt()}%", f.hunger / 100f, StudioColors.Honey, Modifier.weight(1f))
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                CraftButton(
                                    text = if (f.disease != null) "Obati" else "Rawat",
                                    tone = if (f.disease != null) CraftTone.CORAL else CraftTone.WOOD,
                                    fontSize = 10.5.sp,
                                    minHeight = 38.dp,
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f),
                                    onClick = { vm.selectFish(f.id, openInspector = true) }
                                )
                                CraftButton(
                                    text = "Pakan",
                                    tone = CraftTone.SKY,
                                    fontSize = 10.5.sp,
                                    minHeight = 38.dp,
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        vm.sim.state.selectedFishId = f.id
                                        vm.runAndToast({ vm.sim.feedDirect(f, st.selectedFoodType) }, "splash")
                                    }
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(94.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF0A2432)),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
                                    drawRoundRect(
                                        color = Color(0x664DD4E8),
                                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                                        style = Stroke(width = 1.6.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
                                    )
                                }
                                Text("Toples #${slotIdx + 1}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.Muted)
                            }
                            Text("Kosong", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink, modifier = Modifier.align(Alignment.CenterHorizontally))
                            CraftButton(
                                text = "+ Isi Cupang",
                                tone = CraftTone.PAPER,
                                fontSize = 11.sp,
                                minHeight = 40.dp,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 7.dp),
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    vm.audio.playSfx("click")
                                    vm.shopTab = "FISH"
                                    vm.openModal(ActiveModal.SHOP)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LabeledMicroBar(label: String, progress: Float, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.Muted, style = TextStyle(fontFeatureSettings = "tnum"))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFF06131B))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                    .clip(RoundedCornerShape(999.dp))
                    .background(color)
            )
        }
    }
}

@Composable
private fun TankContextBanner(vm: GameViewModel, modifier: Modifier = Modifier) {
    val _hud = vm.hudTick
    val st = vm.state
    val tankId = st.activeTankId
    val tank = st.tanks[tankId] ?: return
    val fishesInTank = st.fishes.filter { it.tankId == tankId }

    // Slim non-intrusive context capsule pinned below room rail (keeps >= 75% tank open)
    Column(
        modifier = modifier.widthIn(max = 640.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        when (tankId) {
            "breeding_tank" -> {
                val adults = fishesInTank.filter { it.stage == "ADULT" }
                val fryCount = fishesInTank.count { it.stage == "FRY" || it.stage == "JUVENILE" }
                val stratTag = if (tank.breedingStrategy == "MOUTHBROODER") "Mouthbrooder" else "Sarang ${tank.nestSize.toInt()}%"
                val phaseLabel = when (tank.breedingPhase) {
                    "SEPARATED_CHIMNEY" -> "Sekat ($stratTag)"
                    "READY_TO_RELEASE" -> "Siap Kawinkan!"
                    "SPAWNING_EMBRACE" -> "Memijah..."
                    "INCUBATING" -> if (tank.breedingStrategy == "MOUTHBROODER") "Pengeraman (${ceil(tank.phaseTimer).toInt()}s)" else "Telur (${ceil(tank.phaseTimer).toInt()}s)"
                    "FRY_FREE_SWIM" -> "Burayak ($fryCount)"
                    else -> "Pilih Indukan"
                }
                val catActive = st.useLabCatalyst && st.labCatalystStock > 0
                CraftCard(
                    modifier = Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
                    bgColor = StudioColors.GlassDeep,
                    cornerRadius = 12.dp,
                    elevationLip = 2.dp,
                    contentPadding = PaddingValues(8.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Pemijahan · $phaseLabel", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink, modifier = Modifier.weight(1f))
                        CraftButton(
                            text = if (catActive) "Katalis ON" else "Katalis (${st.labCatalystStock})",
                            tone = if (catActive) CraftTone.HONEY else CraftTone.PAPER,
                            fontSize = 10.sp,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            onClick = {
                                if (st.labCatalystStock <= 0) vm.showToast("Stok Katalis habis — beli di Toko!")
                                else {
                                    st.useLabCatalyst = !st.useLabCatalyst
                                    vm.audio.playSfx("click")
                                    vm.showToast(if (st.useLabCatalyst) "Katalis Bio-Lab aktif!" else "Katalis dimatikan.")
                                    vm.notifyUiChanged()
                                }
                            }
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        CraftButton("Pasangkan", tone = CraftTone.SKY, fontSize = 10.5.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) { vm.openModal(ActiveModal.QUICK_PAIR) }
                        if (adults.size == 2) {
                            CraftButton("Prediksi F1", tone = CraftTone.PAPER, fontSize = 10.5.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) { vm.openModal(ActiveModal.BREEDING_PREDICT) }
                            if (tank.breedingPhase == "SEPARATED_CHIMNEY" || tank.breedingPhase == "READY_TO_RELEASE") {
                                CraftButton(if (catActive) "Lepas Sekat (Katalis)" else "Lepas Sekat (-45K)", tone = CraftTone.HONEY, fontSize = 10.5.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                                    vm.runAndToast({ vm.sim.releaseBarrierAndSpawn() }, "splash")
                                }
                            }
                        }
                        if (tank.breedingPhase == "INCUBATING" && !tank.femalePulledSafely) {
                            CraftButton("Angkat Betina", tone = CraftTone.LEAF, fontSize = 10.5.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) { vm.runAndToast({ vm.sim.pullFemaleAfterSpawn() }, "click") }
                        }
                        if (fishesInTank.size > adults.size) {
                            CraftButton("Pilah Anakan ($fryCount)", tone = CraftTone.LEAF, fontSize = 10.5.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) { vm.runAndToast({ vm.sim.graduateBreedingOffspring() }, "coin") }
                        }
                    }
                }
            }
            "sell_tank" -> {
                val trend = ShopCatalog.getMarketTrendDef(st.marketTrend)
                CraftCard(
                    modifier = Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
                    bgColor = StudioColors.GlassDeep,
                    cornerRadius = 12.dp,
                    elevationLip = 2.dp,
                    contentPadding = PaddingValues(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Kios Etalase (${fishesInTank.size}/${tank.capacity}) · Rep ${st.shopReputation}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink)
                            Text(
                                if (fishesInTank.isEmpty()) "Etalase kosong — klik Pajang untuk mulai menjual"
                                else "Tren: ${trend.label} (+${trend.bonusPct}%)",
                                fontSize = 10.sp,
                                color = if (fishesInTank.isEmpty()) StudioColors.Honey else StudioColors.Leaf,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        CraftButton("Pajang", tone = CraftTone.HONEY, fontSize = 10.5.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) { vm.openModal(ActiveModal.STOCK_ETALASE) }
                    }
                    Spacer(Modifier.height(5.dp))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        CraftButton("Panggil Pembeli", tone = CraftTone.SKY, fontSize = 10.5.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                            val res = vm.sim.summonKiosBuyer()
                            if (res.ok && res.cust != null) {
                                vm.activeCustomerId = res.cust.id
                                vm.audio.playSfx("click")
                            }
                            vm.showToast(res.msg)
                            vm.notifyUiChanged()
                        }
                        if (fishesInTank.isNotEmpty()) {
                            CraftButton("Grosir 72%", tone = CraftTone.CORAL, fontSize = 10.5.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) { vm.runAndToast({ vm.sim.sellAllKiosWholesale() }, "coin") }
                        }
                    }
                    val queueList = st.shopCustomers
                    if (queueList.size > 1) {
                        Spacer(Modifier.height(5.dp))
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            for (c in queueList) {
                                val isActive = c.id == vm.activeCustomerId
                                val bmp = vm.getAssetImageBitmap(c.avatarPath)
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (isActive) StudioColors.Honey else StudioColors.GlassCard)
                                        .border(1.dp, if (isActive) StudioColors.WoodDark else StudioColors.GlassBorder, RoundedCornerShape(999.dp))
                                        .clickable {
                                            vm.audio.playSfx("click")
                                            vm.activeCustomerId = c.id
                                            vm.notifyUiChanged()
                                        }
                                        .padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (bmp != null) Image(bitmap = bmp, contentDescription = c.npcName, modifier = Modifier.size(18.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                                    Text("${c.npcName} · ${c.offer}K", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isActive) StudioColors.WoodDark else StudioColors.Ink)
                                }
                            }
                        }
                    }
                }
            }
            else -> Unit
        }

        // Floating Fish Selection Pill Strip (cleanly lets user inspect or tap fish directly)
        if (fishesInTank.isNotEmpty()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (f in fishesInTank) {
                    val selected = f.id == st.selectedFishId
                    val eval = GradingEngine.evaluateFishGrade(f)
                    val colDef = SpeciesCatalog.COLORS[f.pri]
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) Color(0xEB103A52) else Color(0xC8081B26))
                            .border(1.2.dp, if (selected) StudioColors.Honey else StudioColors.GlassBorder, RoundedCornerShape(999.dp))
                            .clickable { vm.selectFish(f.id, openInspector = true) }
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(colDef?.hex ?: "#22D3EE"))
                        )
                        Text(f.name, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink, maxLines = 1)
                        Text(eval.grade, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.Honey)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InspectorPanel(
    vm: GameViewModel,
    fish: FishEntity,
    modifier: Modifier = Modifier
) {
    val _hud = vm.hudTick
    val st = vm.state
    val tankFishes = st.fishes.filter { it.tankId == st.activeTankId }.ifEmpty { st.fishes }
    val posIdx = tankFishes.indexOfFirst { it.id == fish.id }.coerceAtLeast(0) + 1
    val eval = GradingEngine.evaluateFishGrade(fish)
    val valuation = GradingEngine.getFishValuationBreakdown(fish)
    val rarityId = SpeciesCatalog.computeFishRarity(fish)
    val rarDef = SpeciesCatalog.getRarityDef(rarityId)
    val rarAccent = parseHexColor(rarDef.colorHex)
    val sp = SpeciesCatalog.getSpecies(fish.speciesId)
    val imgBmp = vm.getFishImageBitmap(fish)
    val quickPrice = GameSimulation.getQuickSellPrice(fish)
    val tank = st.tanks[fish.tankId]
    val bonuses = ShopCatalog.computeEcosystemBonuses(st)
    val healthFactors = GameSimulation.computeHealthFactors(fish, tank, bonuses)
    val favSpec = GameSimulation.FOOD_SPECS[fish.favoriteFood] ?: GameSimulation.FOOD_SPECS.getValue("PELLET")
    val disSpec = GameSimulation.FOOD_SPECS[fish.dislikedFood] ?: GameSimulation.FOOD_SPECS.getValue("MOSQUITO")
    val locLabel = when (fish.tankId) {
        "soliter_rack" -> "Soliter"
        "display_tank" -> "Aquascape"
        "breeding_tank" -> "Breeding"
        "sell_tank" -> "Kios"
        else -> fish.tankId
    }

    CraftCard(
        modifier = modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        bgColor = StudioColors.GlassDeep,
        borderColor = if (fish.disease != null) StudioColors.Coral else StudioColors.GlassBorderBright,
        cornerRadius = 20.dp,
        elevationLip = 3.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        // Compact Side-by-Side Hero Header (keeps stats & actions immediately visible)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.verticalGradient(listOf(StudioColors.JarWaterTop, StudioColors.JarWaterMid, StudioColors.JarWaterBot)))
                    .border(1.4.dp, if (fish.disease != null) StudioColors.Coral else StudioColors.JarRim, RoundedCornerShape(12.dp))
            ) {
                if (imgBmp != null) {
                    Image(bitmap = imgBmp, contentDescription = fish.name, modifier = Modifier.fillMaxSize().padding(5.dp), contentScale = ContentScale.Fit)
                }
                if (fish.immuneTimer > 0f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(StudioColors.Leaf)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text("Kebal ${ceil(fish.immuneTimer).toInt()}s", color = Color(0xFF031F0E), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                    }
                } else if (fish.disease != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(StudioColors.Coral)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text("Sakit", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                        Text(fish.name, fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = StudioColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${sp.sci} · ${if (fish.sex == "MALE") "Jantan" else "Betina"} · ${fish.stage}", fontSize = 10.5.sp, color = StudioColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    CraftButton(
                        text = "",
                        tone = CraftTone.PAPER,
                        minHeight = 34.dp,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        leading = { StudioIcons.CloseX(StudioColors.Ink, 13.dp) },
                        onClick = { vm.inspVisible = false }
                    )
                }

                Text(GameSimulation.getAiLabel(fish.aiState), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StudioColors.Sky, maxLines = 1, overflow = TextOverflow.Ellipsis)

                FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(rarAccent.copy(alpha = 0.28f))
                            .border(1.dp, rarAccent, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(rarDef.label, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(StudioColors.Honey)
                            .clickable { vm.openModal(ActiveModal.APPRAISAL, fish.id) }
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text("Grade ${eval.grade} (${eval.score}) · Audit", color = StudioColors.WoodDark, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, style = TextStyle(fontFeatureSettings = "tnum"))
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(StudioColors.GlassSurface)
                            .border(1.dp, StudioColors.GlassBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("Di $locLabel", color = StudioColors.Muted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(7.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(StudioColors.GlassSurface)
                .border(1.dp, StudioColors.GlassBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 5.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CraftButton("<", tone = CraftTone.PAPER, fontSize = 12.sp, minHeight = 34.dp, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) { vm.cycleSelectedFish(-1) }
            Text("$posIdx/${tankFishes.size} · ★${favSpec.label} · ✕${disSpec.label}", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink, style = TextStyle(fontFeatureSettings = "tnum"), maxLines = 1, overflow = TextOverflow.Ellipsis)
            CraftButton(">", tone = CraftTone.PAPER, fontSize = 12.sp, minHeight = 34.dp, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) { vm.cycleSelectedFish(1) }
        }

        Spacer(Modifier.height(7.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            CraftButton("Rawat & Latih", tone = if (vm.inspTab == "care") CraftTone.HONEY else CraftTone.PAPER, fontSize = 12.sp, minHeight = 40.dp, contentPadding = PaddingValues(vertical = 7.dp), modifier = Modifier.weight(1f)) { vm.inspTab = "care" }
            CraftButton("Genetik & Pindah", tone = if (vm.inspTab == "move") CraftTone.HONEY else CraftTone.PAPER, fontSize = 12.sp, minHeight = 40.dp, contentPadding = PaddingValues(vertical = 7.dp), modifier = Modifier.weight(1f)) { vm.inspTab = "move" }
        }

        Spacer(Modifier.height(7.dp))
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (vm.inspTab == "care") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBar("Kesehatan", fish.health, barColor = StudioColors.Leaf, modifier = Modifier.weight(1f))
                    StatBar("Kenyang", fish.hunger, barColor = StudioColors.Honey, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBar("Mental Flare", fish.mental, barColor = StudioColors.Sky, modifier = Modifier.weight(1f))
                    StatBar("Stres", fish.stress, barColor = StudioColors.Coral, modifier = Modifier.weight(1f))
                }
                StatBar("Saturasi Warna", fish.colorIntensity, barColor = Color(0xFFC084FC))

                // Sick Diagnosis + 1-Tap Treat OR Buy-and-Treat directly
                fish.disease?.let { disId ->
                    val dis = ShopCatalog.getDiseaseDef(disId)
                    val med = dis?.let { ShopCatalog.getMedicineItem(it.cureMedId) }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF4C0F1D))
                            .border(1.2.dp, StudioColors.Coral, RoundedCornerShape(10.dp))
                            .padding(9.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Diagnosa Sakit: ${dis?.name ?: disId}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFDA4AF))
                            if (med != null) {
                                val stock = st.medStock[med.id] ?: 0
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (stock > 0) {
                                        CraftButton("Obati Sekarang (${med.name} · Stok $stock)", tone = CraftTone.LEAF, fontSize = 11.5.sp, minHeight = 44.dp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp), modifier = Modifier.weight(1f)) {
                                            vm.runAndToast({ vm.sim.treatFish(fish, med.id) }, "fanfare")
                                        }
                                    } else {
                                        CraftButton("Beli & Obati (${med.name} · ${med.price}K)", tone = CraftTone.HONEY, fontSize = 11.5.sp, minHeight = 44.dp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp), modifier = Modifier.weight(1f)) {
                                            vm.buyAndTreatFish(fish, med.id)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Direct Food Row (feeds if in stock, or 1-tap Buy+5 & Feed if empty!)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for ((type, label) in listOf("PELLET" to "Pelet", "MOSQUITO" to "Jentik", "WORMS" to "Cacing")) {
                        val spec = GameSimulation.FOOD_SPECS.getValue(type)
                        val stock = st.foodStock[type] ?: 0
                        val aff = GameSimulation.getFoodAffinity(fish, type)
                        val affTag = when (aff.tier) {
                            "FAVORITE" -> "★ "
                            "DISLIKED" -> "✕ "
                            else -> ""
                        }
                        val tone = when {
                            stock <= 0 -> CraftTone.WOOD
                            aff.tier == "FAVORITE" -> CraftTone.LEAF
                            aff.tier == "DISLIKED" -> CraftTone.CORAL
                            else -> CraftTone.PAPER
                        }
                        val btnText = if (stock > 0) "$affTag$label ($stock)" else "$affTag+$label (${spec.cost}K)"
                        CraftButton(btnText, tone = tone, fontSize = 10.5.sp, minHeight = 44.dp, contentPadding = PaddingValues(horizontal = 5.dp, vertical = 8.dp), modifier = Modifier.weight(1f)) {
                            if (stock > 0) vm.runAndToast({ vm.sim.feedDirect(fish, type) }, "splash")
                            else vm.buyAndFeedFish(fish, type)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    CraftButton(if (fish.mirrorCooldown > 0f) "Cermin (${ceil(fish.mirrorCooldown).toInt()}s)" else "Latih Cermin", tone = CraftTone.LEAF, fontSize = 12.sp, minHeight = 44.dp, modifier = Modifier.weight(1f)) {
                        vm.runAndToast({ vm.sim.trainMirror(fish) }, "splash")
                    }
                    CraftButton("Ikut Kontes", tone = CraftTone.HONEY, fontSize = 12.sp, minHeight = 44.dp, modifier = Modifier.weight(1f)) {
                        vm.openModal(ActiveModal.CONTEST)
                    }
                }

                // Water & Ketapang quick-fix strip when environment hurts the fish
                val needsWaterClean = tank != null && tank.waterQuality < 65f
                val needsKetapang = tank != null && tank.ketapang < 20f
                if (needsWaterClean || needsKetapang) {
                    val cleanCost = if (fish.tankId == "soliter_rack") 20 else 35
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (needsWaterClean) {
                            CraftButton("Kuras Air (-${cleanCost}K)", tone = CraftTone.SKY, fontSize = 11.sp, minHeight = 40.dp, modifier = Modifier.weight(1f)) {
                                vm.runAndToast({ vm.sim.cleanWater(fish.tankId) }, "splash")
                            }
                        }
                        if (needsKetapang) {
                            CraftButton("+Ketapang (-30K)", tone = CraftTone.LEAF, fontSize = 11.sp, minHeight = 40.dp, modifier = Modifier.weight(1f)) {
                                vm.runAndToast({ vm.sim.addKetapang(fish.tankId) }, "splash")
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(StudioColors.GlassSurface)
                        .border(1.dp, StudioColors.GlassBorder, RoundedCornerShape(10.dp))
                        .clickable { vm.openModal(ActiveModal.APPRAISAL, fish.id) }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("IBC: F ${eval.pillars.form.roundToInt()} · S ${eval.pillars.finnage.roundToInt()} · W ${eval.pillars.color.roundToInt()} · M ${eval.pillars.deportment.roundToInt()}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink, style = TextStyle(fontFeatureSettings = "tnum"))
                        Text("${valuation.finalPrice}K · Audit →", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.Honey, style = TextStyle(fontFeatureSettings = "tnum"))
                    }
                }

                if (healthFactors.items.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        for (hf in healthFactors.items) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(if (hf.ok) Color(0xFF14532D) else Color(0xFF7F1D1D))
                                    .border(1.dp, if (hf.ok) StudioColors.Leaf else StudioColors.Coral, RoundedCornerShape(7.dp))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text("${hf.label} (${hf.delta})", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(StudioColors.GlassSurface)
                        .border(1.dp, StudioColors.GlassBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(rarAccent.copy(alpha = 0.28f)).border(1.dp, rarAccent, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 3.dp)) {
                                Text("${rarDef.label} · x${rarDef.priceMult} (+${rarDef.contestBonus} pt)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            if (fish.isFictional) {
                                Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF7C3AED)).padding(horizontal = 8.dp, vertical = 3.dp)) {
                                    Text("Fiksi Eksotis", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                            if (fish.isMutantColor || fish.isMutantTail || fish.isMutantFin) {
                                Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(StudioColors.SkyDark).padding(horizontal = 8.dp, vertical = 3.dp)) {
                                    Text("Mutasi Aktif", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                        if (fish.stage != "ADULT") {
                            Text("Potensi Dewasa: Grade ${eval.potentialAdultGrade} (~${eval.potentialAdultScore} pt)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.Honey)
                        }
                        val tailLabel = SpeciesCatalog.TAILS[fish.tail]?.label ?: fish.tail
                        val priLabel = SpeciesCatalog.COLORS[fish.pri]?.label ?: fish.pri
                        val originLabel = if (fish.geneticQuality.source == "WILD_CATCH") "Wild Catch Habitat" else "Galur (${fish.geneticQuality.inheritanceMode})"
                        Text("Asal: $originLabel · Piala: ${fish.trophies}", fontSize = 11.sp, color = StudioColors.Ink)
                        Text("Ekor: $tailLabel · Sirip: ${fish.pec}", fontSize = 11.sp, color = StudioColors.Ink)
                        Text("Warna: $priLabel · Irid: ${(sp.irid * 100).roundToInt()}%", fontSize = 11.sp, color = StudioColors.Ink)
                        Text("Genotipe: ${GeneticsEngine.formatGenotype(fish.genome)}", fontSize = 11.sp, color = StudioColors.Sky)
                        fish.scienceNote?.let { Text(it, fontSize = 10.5.sp, color = StudioColors.Muted) }
                    }
                }

                val dispCnt = st.fishes.count { it.tankId == "display_tank" }
                val dispCap = st.tanks["display_tank"]?.capacity ?: 8
                val breedCnt = st.fishes.count { it.tankId == "breeding_tank" }
                val breedCap = st.tanks["breeding_tank"]?.capacity ?: 2
                val sellCnt = st.fishes.count { it.tankId == "sell_tank" }
                val sellCap = st.tanks["sell_tank"]?.capacity ?: 6
                val solCnt = st.fishes.count { it.tankId == "soliter_rack" }
                val solCap = st.tanks["soliter_rack"]?.capacity ?: 6

                CraftButton("Bedah Justifikasi Harga (${valuation.finalPrice}K)", tone = CraftTone.PAPER, fontSize = 12.sp, minHeight = 44.dp, modifier = Modifier.fillMaxWidth()) { vm.openModal(ActiveModal.APPRAISAL, fish.id) }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    CraftButton(if (fish.tankId == "display_tank") "Di Aquascape ($dispCnt/$dispCap)" else "Ke Aquascape ($dispCnt/$dispCap)", tone = CraftTone.SKY, enabled = fish.tankId != "display_tank", fontSize = 11.sp, minHeight = 44.dp, modifier = Modifier.weight(1f)) { vm.runAndToast({ vm.sim.moveFish(fish, "display_tank") }) }
                    CraftButton(if (fish.tankId == "breeding_tank") "Di Breeding ($breedCnt/$breedCap)" else "Ke Breeding ($breedCnt/$breedCap)", tone = CraftTone.HONEY, enabled = fish.tankId != "breeding_tank", fontSize = 11.sp, minHeight = 44.dp, modifier = Modifier.weight(1f)) { vm.runAndToast({ vm.sim.moveFish(fish, "breeding_tank") }) }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    CraftButton(if (fish.tankId == "sell_tank") "Di Kios ($sellCnt/$sellCap)" else "Ke Kios ($sellCnt/$sellCap)", tone = CraftTone.LEAF, enabled = fish.tankId != "sell_tank", fontSize = 11.sp, minHeight = 44.dp, modifier = Modifier.weight(1f)) { vm.runAndToast({ vm.sim.moveFish(fish, "sell_tank") }) }
                    CraftButton(if (fish.tankId == "soliter_rack") "Di Soliter ($solCnt/$solCap)" else if (fish.disease != null) "Karantina Soliter ($solCnt/$solCap)" else "Ke Soliter ($solCnt/$solCap)", tone = if (fish.disease != null && fish.tankId != "soliter_rack") CraftTone.CORAL else CraftTone.PAPER, enabled = fish.tankId != "soliter_rack", fontSize = 11.sp, minHeight = 44.dp, modifier = Modifier.weight(1f)) { vm.runAndToast({ vm.sim.moveFish(fish, "soliter_rack") }) }
                }
                CraftButton("Jual Cepat 72% (+$quickPrice K)", tone = CraftTone.CORAL, fontSize = 12.sp, minHeight = 44.dp, modifier = Modifier.fillMaxWidth()) { vm.runAndToast({ vm.sim.sellFish(fish) }, "coin") }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KiosVnOverlay(
    vm: GameViewModel,
    cust: ShopCustomer,
    isDeparting: Boolean = false,
    departPop: String? = null,
    modifier: Modifier = Modifier
) {
    val _hud = vm.hudTick
    val avatarFile = when (cust.mood) {
        "HAPPY_DEAL", "SOLD_PACK" -> cust.avatarPath.replace(".png", "_happy.png")
        "COUNTER" -> cust.avatarPath.replace(".png", "_counter.png")
        "ANNOYED", "WALKOUT" -> cust.avatarPath.replace(".png", "_annoyed.png")
        else -> cust.avatarPath
    }
    val bmp = vm.getAssetImageBitmap(avatarFile) ?: vm.getAssetImageBitmap(cust.avatarPath)
    val fish = vm.state.fishes.find { it.id == cust.fishId }
    val fishBmp = fish?.let { vm.getFishImageBitmap(it) }
    val feedback = vm.npcFeedbackMap[cust.id]
    val popBadge = departPop ?: feedback?.popText
    val hearts = buildString {
        val total = cust.maxPatience.coerceAtLeast(1)
        val left = cust.patience.coerceIn(0, total)
        repeat(left) { append("♥") }
        repeat(total - left) { append("♡") }
    }

    CraftCard(
        modifier = modifier
            .widthIn(max = 580.dp)
            .fillMaxWidth()
            .alpha(if (isDeparting) 0.76f else 1f)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        bgColor = StudioColors.GlassDeep,
        borderColor = StudioColors.GlassBorderBright,
        cornerRadius = 18.dp,
        elevationLip = 3.dp,
        contentPadding = PaddingValues(10.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = cust.npcName,
                            modifier = Modifier
                                .size(70.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.verticalGradient(listOf(StudioColors.JarWaterTop, StudioColors.JarWaterBot)))
                                .border(1.5.dp, StudioColors.GlassBorderBright, RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(StudioColors.SkyDark).padding(horizontal = 8.dp, vertical = 2.dp)) {
                                Text(cust.title, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.White)
                            }
                            Text(hearts, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = StudioColors.Coral)
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            if (cust.trustLevel > 0) {
                                Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFF1E3A8A)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                                    Text("Langganan Lv.${cust.trustLevel}", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBFDBFE))
                                }
                            }
                            if (cust.trendMatch) {
                                Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFF14532D)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                                    Text("Tren Pasar!", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBBF7D0))
                                }
                            }
                            if (cust.isPreferred) {
                                Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFF78350F)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                                    Text("Incaran Pas!", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFEF08A))
                                }
                            }
                            if (cust.disease != null) {
                                Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFF881337)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                                    Text("Waspada Sakit", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFECDD3))
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(9.dp))
                                .background(StudioColors.GlassSurface)
                                .border(1.dp, StudioColors.GlassBorder, RoundedCornerShape(9.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(cust.speech, fontSize = 11.sp, color = StudioColors.Ink, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(StudioColors.GlassSurface)
                        .border(1.dp, StudioColors.GlassBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (fishBmp != null) {
                        Image(
                            bitmap = fishBmp,
                            contentDescription = cust.fishName,
                            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(7.dp)).background(StudioColors.JarWaterMid),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${cust.fishName} · Grade ${cust.grade} (${cust.gradeScore})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink)
                        Text("Kelangkaan: ${SpeciesCatalog.getRarityDef(cust.rarity).label}", fontSize = 9.5.sp, color = StudioColors.Muted)
                    }
                    Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(StudioColors.Honey).padding(horizontal = 9.dp, vertical = 3.dp)) {
                        Text("${cust.offer} K", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.WoodDark)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    CraftButton("Terima +${cust.offer}K", tone = CraftTone.LEAF, fontSize = 11.sp, enabled = !isDeparting, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp), modifier = Modifier.weight(1f)) {
                        vm.customerAct(cust.id, "accept")
                    }
                    CraftButton("Tolak", tone = CraftTone.CORAL, fontSize = 11.sp, enabled = !isDeparting, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                        vm.customerAct(cust.id, "reject")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    CraftButton("Rayu Halus", tone = CraftTone.SKY, fontSize = 10.5.sp, enabled = !isDeparting, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp), modifier = Modifier.weight(1f)) { vm.customerAct(cust.id, "nego", "GENTLE") }
                    CraftButton("Standar", tone = CraftTone.HONEY, fontSize = 10.5.sp, enabled = !isDeparting, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp), modifier = Modifier.weight(1f)) { vm.customerAct(cust.id, "nego", "STANDARD") }
                    CraftButton("Nego Keras", tone = CraftTone.PAPER, fontSize = 10.5.sp, enabled = !isDeparting, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp), modifier = Modifier.weight(1f)) { vm.customerAct(cust.id, "nego", "BOLD") }
                }
            }

            if (popBadge != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if ("+" in popBadge) StudioColors.Leaf else StudioColors.Coral)
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(popBadge, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun BottomActionDock(vm: GameViewModel) {
    val _hud = vm.hudTick
    val st = vm.state
    val foodStock = st.foodStock[st.selectedFoodType] ?: 0
    val lowFood = foodStock <= 3
    val missionBadge = vm.sim.getClaimableMissionCount()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        CraftCard(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
            bgColor = StudioColors.GlassDeep,
            borderColor = StudioColors.GlassBorderBright,
            cornerRadius = 16.dp,
            elevationLip = 2.5.dp,
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                DockTabButton(
                    label = "Pakan ($foodStock)",
                    active = vm.activePopover == ActivePopover.FOOD,
                    alert = lowFood,
                    modifier = Modifier.weight(1f),
                    icon = { StudioIcons.Feed(if (lowFood) StudioColors.Coral else StudioColors.Honey, 17.dp) },
                    onClick = {
                        vm.audio.playSfx("click")
                        vm.activePopover = if (vm.activePopover == ActivePopover.FOOD) ActivePopover.NONE else ActivePopover.FOOD
                    }
                )
                DockTabButton(
                    label = "Rawat",
                    active = vm.activePopover == ActivePopover.WATER_CARE,
                    modifier = Modifier.weight(1f),
                    icon = { StudioIcons.WaterDrop(StudioColors.Sky, 17.dp) },
                    onClick = {
                        vm.audio.playSfx("click")
                        vm.activePopover = if (vm.activePopover == ActivePopover.WATER_CARE) ActivePopover.NONE else ActivePopover.WATER_CARE
                    }
                )
                DockTabButton(
                    label = "Toko",
                    active = false,
                    modifier = Modifier.weight(1f),
                    icon = { StudioIcons.Shop(StudioColors.Honey, 17.dp) },
                    onClick = {
                        vm.audio.playSfx("click")
                        vm.openModal(ActiveModal.SHOP)
                    }
                )
                DockTabButton(
                    label = "Habitat",
                    active = false,
                    modifier = Modifier.weight(1f),
                    icon = { StudioIcons.Compass(StudioColors.Leaf, 17.dp) },
                    onClick = {
                        vm.audio.playSfx("click")
                        vm.openExpeditionMap()
                    }
                )
                DockTabButton(
                    label = if (missionBadge > 0) "Studio ($missionBadge)" else "Studio",
                    active = vm.activePopover == ActivePopover.FEATURES,
                    alert = missionBadge > 0,
                    modifier = Modifier.weight(1f),
                    icon = { StudioIcons.MenuGrid(StudioColors.Ink, 17.dp) },
                    onClick = {
                        vm.audio.playSfx("click")
                        vm.activePopover = if (vm.activePopover == ActivePopover.FEATURES) ActivePopover.NONE else ActivePopover.FEATURES
                    }
                )
            }
        }
    }
}

@Composable
private fun DockTabButton(
    label: String,
    active: Boolean,
    alert: Boolean = false,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(if (active) StudioColors.GlassCardLight else StudioColors.GlassSurface)
            .border(
                width = 1.dp,
                color = when {
                    active -> StudioColors.Sky
                    alert -> StudioColors.Honey
                    else -> StudioColors.GlassBorder
                },
                shape = RoundedCornerShape(11.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp, horizontal = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        icon()
        Text(
            label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) StudioColors.Sky else if (alert) StudioColors.Honey else StudioColors.Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PopoverMenuOverlay(vm: GameViewModel, modifier: Modifier = Modifier) {
    val st = vm.state
    CraftCard(
        modifier = modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        bgColor = StudioColors.GlassDeep,
        borderColor = StudioColors.GlassBorderBright,
        cornerRadius = 18.dp,
        elevationLip = 3.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        when (vm.activePopover) {
            ActivePopover.FOOD -> {
                val targetFish = vm.selectedFish()
                Text(targetFish?.let { "Pilih & Tebar Pakan (${it.name})" } ?: "Pilih & Tebar Pakan", fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioColors.Ink)
                Spacer(Modifier.height(7.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for ((fid, spec) in GameSimulation.FOOD_SPECS) {
                        val stock = st.foodStock[fid] ?: 0
                        val aff = GameSimulation.getFoodAffinity(targetFish, fid)
                        val affSuffix = when (aff.tier) {
                            "FAVORITE" -> " · ★ Favorit"
                            "DISLIKED" -> " · ✕ Kurang"
                            else -> ""
                        }
                        val isDef = st.selectedFoodType == fid
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CraftButton(
                                "${if (isDef) "✓ " else ""}${spec.label} ($stock)$affSuffix",
                                tone = if (isDef) CraftTone.HONEY else if (aff.tier == "FAVORITE") CraftTone.LEAF else CraftTone.PAPER,
                                fontSize = 11.5.sp,
                                modifier = Modifier.weight(1f)
                            ) {
                                st.selectedFoodType = fid
                                vm.audio.playSfx("click")
                                vm.notifyUiChanged()
                            }
                            CraftButton(
                                if (st.activeTankId == "soliter_rack") "Suapi" else "Tebar",
                                tone = CraftTone.SKY,
                                fontSize = 11.5.sp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                st.selectedFoodType = fid
                                if (st.activeTankId == "soliter_rack") {
                                    targetFish?.let { vm.runAndToast({ vm.sim.feedDirect(it, fid) }, "splash") } ?: vm.showToast("Pilih ikan di Soliter dulu.")
                                } else {
                                    vm.runAndToast({ vm.sim.dropFood(st.activeTankId, fid) }, "splash")
                                }
                                vm.activePopover = ActivePopover.NONE
                            }
                        }
                    }

                    val totalFood = st.foodStock.values.sum()
                    if (!st.betaUnlimitedCoins && st.coins < 25 && totalFood <= 0) {
                        CraftButton("Bantuan Darurat (+8 Pelet & +45K)", tone = CraftTone.LEAF, modifier = Modifier.fillMaxWidth()) {
                            vm.runAndToast({ vm.sim.claimEmergencyAid() }, "coin")
                            vm.activePopover = ActivePopover.NONE
                        }
                    }
                    CraftButton("Beli Stok Pakan di Toko", tone = CraftTone.WOOD, modifier = Modifier.fillMaxWidth()) {
                        vm.shopTab = "FOOD"
                        vm.openModal(ActiveModal.SHOP)
                    }
                }
            }
            ActivePopover.WATER_CARE -> {
                Text("Perawatan Air & Cermin", fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioColors.Ink)
                Spacer(Modifier.height(7.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val cleanCost = if (st.activeTankId == "soliter_rack") 20 else 35
                    CraftButton("Kuras Air 100% (-$cleanCost K)", tone = CraftTone.SKY, modifier = Modifier.fillMaxWidth()) { vm.runAndToast({ vm.sim.cleanWater(st.activeTankId) }, "splash") }
                    CraftButton("Beri Daun Ketapang (-30 K)", tone = CraftTone.LEAF, modifier = Modifier.fillMaxWidth()) { vm.runAndToast({ vm.sim.addKetapang(st.activeTankId) }, "splash") }
                    if (st.activeTankId != "soliter_rack") {
                        CraftButton(
                            if (st.mirrorActive) "Tutup Cermin Aquascape" else "Pasang Cermin (Ngedok)",
                            tone = CraftTone.HONEY,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            st.mirrorActive = !st.mirrorActive
                            vm.audio.playSfx("click")
                            vm.activePopover = ActivePopover.NONE
                            vm.notifyUiChanged()
                        }
                    }
                }
            }
            ActivePopover.FEATURES -> {
                val claimCnt = vm.sim.getClaimableMissionCount()
                Text("Hub Fitur Studio", fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioColors.Ink)
                Spacer(Modifier.height(7.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CraftButton("Karir${if (claimCnt > 0) " ($claimCnt)" else ""}", tone = if (claimCnt > 0) CraftTone.HONEY else CraftTone.LEAF, modifier = Modifier.weight(1f)) { vm.openModal(ActiveModal.MISSIONS) }
                        CraftButton("Kontes IBCA", tone = CraftTone.CORAL, modifier = Modifier.weight(1f)) { vm.openModal(ActiveModal.CONTEST) }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CraftButton("Ensiklopedia", tone = CraftTone.SKY, modifier = Modifier.weight(1f)) { vm.openModal(ActiveModal.ENCYCLOPEDIA) }
                        CraftButton("Panduan", tone = CraftTone.PAPER, modifier = Modifier.weight(1f)) { vm.openModal(ActiveModal.GUIDE) }
                    }
                    CraftButton("Pengaturan Studio", tone = CraftTone.WOOD, modifier = Modifier.fillMaxWidth()) { vm.openModal(ActiveModal.SETTINGS) }
                }
            }
            ActivePopover.TANK_SWITCH, ActivePopover.NONE -> Unit
        }
    }
}
