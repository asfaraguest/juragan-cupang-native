package id.bict.juragancupang.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Unified Mahogany Wood Header Plank
            TopStatusBar(vm)

            // 2. Slim Dismissible Tutorial Tip (only on first run)
            if (!st.tutorialDone) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CraftCard(
                        modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth(),
                        bgColor = Color(0xFFFFFAE8),
                        borderColor = StudioColors.HoneyDark,
                        cornerRadius = 12.dp,
                        elevationLip = 2.5.dp,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Panduan: Ketuk ikan untuk rawat & cermin · Habitat untuk Wild Betta · Kios untuk jual.",
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                color = StudioColors.Ink,
                                modifier = Modifier.weight(1f)
                            )
                            CraftButton(
                                text = "Mengerti",
                                tone = CraftTone.HONEY,
                                fontSize = 11.sp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                onClick = {
                                    vm.audio.playSfx("click")
                                    st.tutorialDone = true
                                    vm.saveRepo.save(st)
                                    vm.notifyUiChanged()
                                }
                            )
                        }
                    }
                }
            }

            // 3. Center Viewport / Soliter Board
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (st.activeTankId == "soliter_rack") {
                    SoliterRackGrid(vm)
                } else {
                    TankContextBanner(
                        vm = vm,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }

                // Visual Novel Kios NPC Overlay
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

                // Slide-in / Bottom-Sheet Inspector Panel
                if (vm.inspVisible) {
                    val fish = vm.selectedFish()
                    if (fish != null) {
                        InspectorPanel(
                            vm = vm,
                            fish = fish,
                            modifier = if (isLandscape) {
                                Modifier
                                    .align(Alignment.CenterEnd)
                                    .widthIn(max = 360.dp)
                                    .fillMaxHeight()
                                    .padding(8.dp)
                            } else {
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .heightIn(max = 400.dp)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            }
                        )
                    }
                }

                // Contextual Popover Menu
                if (vm.activePopover != ActivePopover.NONE) {
                    PopoverMenuOverlay(
                        vm = vm,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Floating Toast Pill Anchored Above Bottom Rail (never shifts top layout)
                vm.toastMsg?.let { msg ->
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        CraftCard(
                            bgColor = StudioColors.PaperCard,
                            cornerRadius = 10.dp,
                            elevationLip = 2.5.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(msg, color = StudioColors.Ink, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 4. Grounded Craft Action Rail Dock
            BottomActionDock(vm)
        }
    }
}

@Composable
private fun TopStatusBar(vm: GameViewModel) {
    val st = vm.state
    val lvl = GameSimulation.getJuraganLevel(st)
    val coinsTxt = if (st.betaUnlimitedCoins) "∞" else "${st.coins}"

    WoodPlankBar(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 5.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CraftButton(
                text = "||",
                tone = CraftTone.WOOD,
                fontSize = 12.sp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                onClick = {
                    vm.audio.playSfx("click")
                    vm.pauseGame()
                }
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF3D2213))
                    .border(1.5.dp, Color(0xFF8C5C3D), RoundedCornerShape(8.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Text("Lv.$lvl Juragan", color = Color(0xFFF6E2B8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CraftPill(bgColor = StudioColors.PaperCard, borderColor = StudioColors.WoodDark) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(StudioColors.Honey)
                        .border(1.5.dp, StudioColors.HoneyDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("K", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.Ink)
                }
                Text(
                    coinsTxt,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = StudioColors.Ink,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
            CraftButton(
                text = "${st.speedMultiplier}x",
                tone = CraftTone.PAPER,
                fontSize = 11.5.sp,
                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 6.dp),
                onClick = { vm.toggleSpeed() }
            )
            CraftButton(
                text = "Toko",
                tone = CraftTone.HONEY,
                fontSize = 11.5.sp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                onClick = {
                    vm.audio.playSfx("click")
                    vm.openModal(ActiveModal.SHOP)
                }
            )
        }
    }
}

@Composable
private fun SoliterRackGrid(vm: GameViewModel) {
    val st = vm.state
    val solTank = st.tanks["soliter_rack"]
    val cap = solTank?.capacity ?: 6
    val solTemp = solTank?.temp ?: 27.0f
    val solFishes = st.fishes.filter { it.tankId == "soliter_rack" }
    val hasDivider = "soliter_divider" in st.ownedItems
    val hasHeater = "soliter_heater" in st.ownedItems
    val cols = if (LocalConfiguration.current.screenWidthDp > 640) 3 else 2

    // Opaque studio wood backdrop so aquascape never leaks awkwardly behind Soliter board
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF3A2214), Color(0xFF23140B))))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        CraftCard(
            modifier = Modifier.fillMaxSize(),
            bgColor = StudioColors.Paper,
            cornerRadius = 15.dp,
            elevationLip = 4.dp,
            contentPadding = PaddingValues(8.dp)
        ) {
            // Parchment Gear Status Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFFFAEC))
                    .border(1.5.dp, Color(0xFFBFA27A), RoundedCornerShape(10.dp))
                    .padding(horizontal = 9.dp, vertical = 6.dp)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Rak Soliter (${solFishes.size}/$cap)",
                    fontFamily = AveriaDisplayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = StudioColors.Ink
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (hasDivider) Color(0xFFDCFCE7) else StudioColors.PaperSoft)
                        .border(1.dp, if (hasDivider) StudioColors.Leaf else Color(0xFFBFA27A), RoundedCornerShape(999.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        if (hasDivider) "Sekat Aktif" else "Tanpa Sekat",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (hasDivider) Color(0xFF14532D) else StudioColors.Muted
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (hasHeater) Color(0xFFFEF3C7) else StudioColors.PaperSoft)
                        .border(1.dp, if (hasHeater) StudioColors.HoneyDark else Color(0xFFBFA27A), RoundedCornerShape(999.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        if (hasHeater) "Heater ${String.format("%.1f", solTemp)}°C" else "Suhu ${String.format("%.1f", solTemp)}°C",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (hasHeater) Color(0xFF78350F) else StudioColors.Ink
                    )
                }
            }

            Spacer(Modifier.height(7.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(cols),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 6.dp)
            ) {
                items(cap) { slotIdx ->
                    val f = solFishes.find { it.slot == slotIdx }
                        ?: solFishes.getOrNull(slotIdx)?.takeIf { solFishes.none { it.slot == slotIdx } }
                    val isSelected = f != null && f.id == st.selectedFishId
                    val rarityId = f?.let { SpeciesCatalog.computeFishRarity(it) } ?: "COMMON"
                    val rarDef = SpeciesCatalog.getRarityDef(rarityId)
                    val borderTint = when {
                        isSelected -> StudioColors.HoneyDark
                        f != null && rarityId in listOf("RARE", "EPIC", "LEGENDARY") -> parseHexColor(rarDef.colorHex)
                        else -> Color(0xFFCBB38F)
                    }
                    val cardBg = if (f != null && rarityId == "LEGENDARY") Color(0xFFFFF8DD) else StudioColors.PaperCard

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(212.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(cardBg)
                            .border(if (isSelected) 2.5.dp else 2.dp, borderTint, RoundedCornerShape(13.dp))
                            .clickable {
                                if (f != null) vm.selectFish(f.id, openInspector = true)
                                else {
                                    vm.audio.playSfx("click")
                                    vm.openModal(ActiveModal.SHOP)
                                }
                            }
                            .padding(7.dp)
                    ) {
                        if (f != null) {
                            val eval = GradingEngine.evaluateFishGrade(f)
                            val bmp = vm.getFishBitmap(f)
                            val favSpec = GameSimulation.FOOD_SPECS[f.favoriteFood] ?: GameSimulation.FOOD_SPECS.getValue("PELLET")

                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                // Sunlit Aqua Jar Window (.jar-water)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(StudioColors.JarWaterTop, StudioColors.JarWaterMid, StudioColors.JarWaterBot)
                                            )
                                        )
                                        .border(2.dp, StudioColors.JarRim, RoundedCornerShape(10.dp))
                                ) {
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = f.name,
                                            modifier = Modifier.fillMaxSize().padding(6.dp),
                                            contentScale = ContentScale.Fit
                                        )
                                    }
                                    // Top-left Rarity Pill
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(4.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(Color(0xDC1F1209))
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    ) {
                                        Text(rarDef.label, color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                    // Top-right Grade + Disease Pills
                                    Row(
                                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        f.disease?.let { disId ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(StudioColors.Coral)
                                                    .border(1.dp, StudioColors.WoodDark, RoundedCornerShape(999.dp))
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            ) {
                                                Text(ShopCatalog.getDiseaseDef(disId)?.tag ?: disId, color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(StudioColors.Honey)
                                                .border(1.dp, StudioColors.WoodDark, RoundedCornerShape(999.dp))
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        ) {
                                            Text(eval.grade, color = StudioColors.Ink, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                    // Bottom-left Mutation tag if mutant/fictional
                                    if (f.isFictional || f.isMutantColor || f.isMutantTail || f.isMutantFin) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(4.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(if (f.isFictional) Color(0xFF6D28D9) else Color(0xFFB45309))
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        ) {
                                            Text(if (f.isFictional) "FIKSI" else "MUT", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }

                                // Name + Preference
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        f.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StudioColors.Ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "Suka: ${favSpec.label} · ${String.format("%.1f", solTemp)}°C",
                                        fontSize = 9.5.sp,
                                        color = StudioColors.Muted,
                                        maxLines = 1
                                    )
                                }

                                // Dual Clear Progress Bars (HP & Lapar)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    LabeledMicroBar(
                                        label = "HP ${f.health.roundToInt()}%",
                                        progress = f.health / 100f,
                                        color = if (f.health < 45f) StudioColors.Coral else StudioColors.Leaf,
                                        modifier = Modifier.weight(1f)
                                    )
                                    LabeledMicroBar(
                                        label = "Lpr ${f.hunger.roundToInt()}%",
                                        progress = f.hunger / 100f,
                                        color = StudioColors.HoneyDark,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                // Full-width Jar Feed Button
                                CraftButton(
                                    text = "Beri Pakan",
                                    tone = CraftTone.SKY,
                                    fontSize = 11.sp,
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        vm.sim.state.selectedFishId = f.id
                                        vm.runAndToast({ vm.sim.feedDirect(f, st.selectedFoodType) }, "splash")
                                    }
                                )
                            }
                        } else {
                            // Empty Jar Slot matching .jar-water.empty
                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Brush.verticalGradient(listOf(Color(0xFFE7F3F6), Color(0xFFCDE4EB))))
                                        .padding(2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawRoundRect(
                                            color = Color(0xFF7CA4B0),
                                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                                            style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
                                        )
                                    }
                                    Text("Toples Kosong", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioColors.JarRim)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    Text("Toples #${slotIdx + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink)
                                    Text("Ketuk untuk isi dari Toko", fontSize = 10.sp, color = StudioColors.Muted)
                                }
                                CraftButton(
                                    text = "Buka Toko",
                                    tone = CraftTone.PAPER,
                                    fontSize = 11.sp,
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        vm.audio.playSfx("click")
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
}

@Composable
private fun LabeledMicroBar(label: String, progress: Float, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            label,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            color = StudioColors.Muted,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFFE5D8BF))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0.04f, 1f))
                    .clip(RoundedCornerShape(999.dp))
                    .background(color)
            )
        }
    }
}

@Composable
private fun TankContextBanner(vm: GameViewModel, modifier: Modifier = Modifier) {
    val st = vm.state
    val tankId = st.activeTankId
    val tank = st.tanks[tankId] ?: return
    val fishesInTank = st.fishes.filter { it.tankId == tankId }

    CraftCard(
        modifier = modifier.widthIn(max = 580.dp).fillMaxWidth(),
        bgColor = StudioColors.Paper.copy(alpha = 0.94f),
        cornerRadius = 12.dp,
        elevationLip = 3.dp,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)
    ) {
        when (tankId) {
            "breeding_tank" -> {
                val adults = fishesInTank.filter { it.stage == "ADULT" }
                val fryCount = fishesInTank.count { it.stage == "FRY" || it.stage == "JUVENILE" }
                val stratTag = if (tank.breedingStrategy == "MOUTHBROODER") "Oral Mouthbrooder" else "Sarang ${tank.nestSize.toInt()}%"
                val phaseLabel = when (tank.breedingPhase) {
                    "SEPARATED_CHIMNEY" -> "Kaca Pengenalan ($stratTag)"
                    "READY_TO_RELEASE" -> "Siap Lepas Sekat!"
                    "SPAWNING_EMBRACE" -> "Pelukan Pemijahan..."
                    "INCUBATING" -> if (tank.breedingStrategy == "MOUTHBROODER") "Pengeraman Oral (${ceil(tank.phaseTimer).toInt()}s)" else "Penjagaan Telur (${ceil(tank.phaseTimer).toInt()}s)"
                    "FRY_FREE_SWIM" -> "Burayak Berenang ($fryCount)"
                    else -> "Kosong"
                }
                val catActive = st.useLabCatalyst && st.labCatalystStock > 0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Breeding · $phaseLabel", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink, modifier = Modifier.weight(1f))
                    CraftButton(
                        text = if (catActive) "Katalis ON (${st.labCatalystStock})" else "Katalis (${st.labCatalystStock})",
                        tone = if (catActive) CraftTone.HONEY else CraftTone.PAPER,
                        fontSize = 10.sp,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        onClick = {
                            if (st.labCatalystStock <= 0) {
                                vm.audio.playSfx("click")
                                vm.showToast("Stok Katalis habis — beli di Toko Bio-Lab!")
                            } else {
                                st.useLabCatalyst = !st.useLabCatalyst
                                vm.audio.playSfx("click")
                                vm.showToast(if (st.useLabCatalyst) "Katalis Bio-Lab diaktifkan untuk pijah berikutnya!" else "Katalis Bio-Lab dinonaktifkan.")
                                vm.notifyUiChanged()
                            }
                        }
                    )
                }
                Spacer(Modifier.height(5.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CraftButton("Pasangkan", tone = CraftTone.SKY, fontSize = 10.5.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                        vm.openModal(ActiveModal.QUICK_PAIR)
                    }
                    if (adults.size == 2) {
                        CraftButton("Prediksi F1", tone = CraftTone.PAPER, fontSize = 10.5.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                            vm.openModal(ActiveModal.BREEDING_PREDICT)
                        }
                        if (tank.breedingPhase == "SEPARATED_CHIMNEY" || tank.breedingPhase == "READY_TO_RELEASE") {
                            CraftButton(if (catActive) "Lepas Sekat (Katalis)" else "Lepas Sekat (-45K)", tone = CraftTone.HONEY, fontSize = 10.5.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                                vm.runAndToast({ vm.sim.releaseBarrierAndSpawn() }, "splash")
                            }
                        }
                    }
                    if (tank.breedingPhase == "INCUBATING" && !tank.femalePulledSafely) {
                        CraftButton("Angkat Betina", tone = CraftTone.LEAF, fontSize = 10.5.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                            vm.runAndToast({ vm.sim.pullFemaleAfterSpawn() }, "click")
                        }
                    }
                    if (fishesInTank.size > adults.size) {
                        CraftButton("Pilah Anakan ($fryCount)", tone = CraftTone.LEAF, fontSize = 10.5.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                            vm.runAndToast({ vm.sim.graduateBreedingOffspring() }, "coin")
                        }
                    }
                }
            }
            "sell_tank" -> {
                val trend = ShopCatalog.getMarketTrendDef(st.marketTrend)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Kios Etalase (${fishesInTank.size}/${tank.capacity}) · Rep ${st.shopReputation}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        Text("Tren: ${trend.label} (+${trend.bonusPct}%)", fontSize = 10.sp, color = StudioColors.LeafDark, fontWeight = FontWeight.Bold)
                    }
                    CraftButton("Pajang", tone = CraftTone.HONEY, fontSize = 10.5.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                        vm.openModal(ActiveModal.STOCK_ETALASE)
                    }
                }
                Spacer(Modifier.height(5.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                        CraftButton("Jual Grosir 72%", tone = CraftTone.CORAL, fontSize = 10.5.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                            vm.runAndToast({ vm.sim.sellAllKiosWholesale() }, "coin")
                        }
                    }
                }
                val queueList = st.shopCustomers
                if (queueList.size > 1) {
                    Spacer(Modifier.height(5.dp))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (c in queueList) {
                            val isActive = c.id == vm.activeCustomerId
                            val bmp = vm.getAssetBitmap(c.avatarPath)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (isActive) StudioColors.Honey else StudioColors.PaperSoft)
                                    .border(1.5.dp, if (isActive) StudioColors.WoodDark else Color(0xFFBFA27A), RoundedCornerShape(999.dp))
                                    .clickable {
                                        vm.audio.playSfx("click")
                                        vm.activeCustomerId = c.id
                                        vm.notifyUiChanged()
                                    }
                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (bmp != null) {
                                    Image(bitmap = bmp.asImageBitmap(), contentDescription = c.npcName, modifier = Modifier.size(18.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                                }
                                Text("${c.npcName} · ${c.offer}K", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink)
                            }
                        }
                    }
                }
            }
            else -> {
                val flora = st.ownedPlants.size
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Aquascape Pajangan",
                        fontFamily = AveriaDisplayFont,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = StudioColors.Ink
                    )
                    Text(
                        "${fishesInTank.size}/${tank.capacity} Ikan · $flora Tanaman",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = StudioColors.Muted
                    )
                }
            }
        }

        if (fishesInTank.isNotEmpty()) {
            Spacer(Modifier.height(5.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (f in fishesInTank) {
                    val selected = f.id == st.selectedFishId
                    val eval = GradingEngine.evaluateFishGrade(f)
                    val colDef = SpeciesCatalog.COLORS[f.pri]
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) StudioColors.Honey else StudioColors.PaperCard)
                            .border(1.5.dp, if (selected) StudioColors.WoodDark else Color(0xFF967751), RoundedCornerShape(8.dp))
                            .clickable { vm.selectFish(f.id, openInspector = true) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(colDef?.hex ?: "#286fe0"))
                                .border(0.8.dp, StudioColors.WoodDark, CircleShape)
                        )
                        Text(f.name, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink, maxLines = 1)
                        Text(eval.grade, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = parseHexColor(eval.gradeDef.colorHex))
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
    val st = vm.state
    val tankFishes = st.fishes.filter { it.tankId == st.activeTankId }.ifEmpty { st.fishes }
    val posIdx = tankFishes.indexOfFirst { it.id == fish.id }.coerceAtLeast(0) + 1
    val eval = GradingEngine.evaluateFishGrade(fish)
    val valuation = GradingEngine.getFishValuationBreakdown(fish)
    val rarityId = SpeciesCatalog.computeFishRarity(fish)
    val rarDef = SpeciesCatalog.getRarityDef(rarityId)
    val sp = SpeciesCatalog.getSpecies(fish.speciesId)
    val bmp = vm.getFishBitmap(fish)
    val quickPrice = GameSimulation.getQuickSellPrice(fish)
    val tank = st.tanks[fish.tankId]
    val bonuses = ShopCatalog.computeEcosystemBonuses(st)
    val healthFactors = GameSimulation.computeHealthFactors(fish, tank, bonuses)
    val favSpec = GameSimulation.FOOD_SPECS[fish.favoriteFood] ?: GameSimulation.FOOD_SPECS.getValue("PELLET")
    val disSpec = GameSimulation.FOOD_SPECS[fish.dislikedFood] ?: GameSimulation.FOOD_SPECS.getValue("MOSQUITO")

    CraftCard(
        modifier = modifier,
        bgColor = StudioColors.Paper,
        cornerRadius = 15.dp,
        elevationLip = 4.dp,
        contentPadding = PaddingValues(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(fish.name, fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = StudioColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${sp.sci} · ${if (fish.sex == "MALE") "Jantan" else "Betina"} · ${fish.stage}", fontSize = 11.sp, color = StudioColors.Muted)
                Text(GameSimulation.getAiLabel(fish.aiState), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB5650C))
            }
            CraftButton("Tutup", tone = CraftTone.PAPER, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp)) {
                vm.inspVisible = false
            }
        }

        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(9.dp))
                .background(StudioColors.PaperSoft)
                .border(1.5.dp, Color(0xFFD4BE9D), RoundedCornerShape(9.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CraftButton("<", tone = CraftTone.PAPER, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 3.dp)) {
                vm.cycleSelectedFish(-1)
            }
            Text("$posIdx/${tankFishes.size} · ★${favSpec.label} / ✕${disSpec.label}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StudioColors.WoodDark)
            CraftButton(">", tone = CraftTone.PAPER, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 3.dp)) {
                vm.cycleSelectedFish(1)
            }
        }

        Spacer(Modifier.height(6.dp))
        // Sunlit Inspector Preview (.insp-preview)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Brush.verticalGradient(listOf(StudioColors.JarWaterTop, Color(0xFF56ABC2))))
                .border(2.dp, StudioColors.JarRim, RoundedCornerShape(11.dp))
        ) {
            if (bmp != null) {
                Image(bitmap = bmp.asImageBitmap(), contentDescription = fish.name, modifier = Modifier.fillMaxSize().padding(4.dp), contentScale = ContentScale.Fit)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(parseHexColor(rarDef.bgHex))
                    .border(1.dp, parseHexColor(rarDef.colorHex), RoundedCornerShape(999.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(rarDef.label, color = parseHexColor(rarDef.colorHex), fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
            }
            if (fish.immuneTimer > 0f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFFDCFCE7))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("Kebal ${ceil(fish.immuneTimer).toInt()}s", color = Color(0xFF166534), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(StudioColors.Honey)
                    .border(1.5.dp, StudioColors.WoodDark, RoundedCornerShape(999.dp))
                    .clickable { vm.openModal(ActiveModal.APPRAISAL, fish.id) }
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text("Grade ${eval.grade} (${eval.score}) · Audit", color = StudioColors.Ink, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CraftButton("Rawat & Latih", tone = if (vm.inspTab == "care") CraftTone.LEAF else CraftTone.PAPER, fontSize = 11.sp, contentPadding = PaddingValues(vertical = 5.dp), modifier = Modifier.weight(1f)) { vm.inspTab = "care" }
            CraftButton("Genetik & Pindah", tone = if (vm.inspTab == "move") CraftTone.LEAF else CraftTone.PAPER, fontSize = 11.sp, contentPadding = PaddingValues(vertical = 5.dp), modifier = Modifier.weight(1f)) { vm.inspTab = "move" }
        }

        Spacer(Modifier.height(6.dp))
        Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (vm.inspTab == "care") {
                StatBar("Kesehatan", fish.health, barColor = StudioColors.Leaf)
                StatBar("Kenyang", fish.hunger, barColor = StudioColors.HoneyDark)
                StatBar("Mental Flare", fish.mental, barColor = StudioColors.Sky)
                StatBar("Stres", fish.stress, barColor = StudioColors.Coral)
                StatBar("Saturasi Warna", fish.colorIntensity, barColor = Color(0xFF9333EA))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(StudioColors.PaperSoft)
                        .border(1.5.dp, Color(0xFFBFA27A), RoundedCornerShape(8.dp))
                        .clickable { vm.openModal(ActiveModal.APPRAISAL, fish.id) }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "IBC: F ${eval.pillars.form.roundToInt()} · S ${eval.pillars.finnage.roundToInt()} · W ${eval.pillars.color.roundToInt()} · M ${eval.pillars.deportment.roundToInt()}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = StudioColors.Ink
                        )
                        Text("${valuation.finalPrice}K", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.LeafDark)
                    }
                }

                if (healthFactors.items.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (hf in healthFactors.items) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (hf.ok) Color(0xFFDCFCE7) else Color(0xFFFEE2E2))
                                    .border(1.dp, if (hf.ok) Color(0xFF86EFAC) else Color(0xFFFCA5A5), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("${hf.label} (${hf.delta})", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (hf.ok) Color(0xFF166534) else Color(0xFF991B1B))
                            }
                        }
                    }
                }

                fish.disease?.let { disId ->
                    val dis = ShopCatalog.getDiseaseDef(disId)
                    val med = dis?.let { ShopCatalog.getMedicineItem(it.cureMedId) }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFEE2E2))
                            .border(1.5.dp, StudioColors.Coral, RoundedCornerShape(8.dp))
                            .padding(7.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Sakit: ${dis?.name ?: disId}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioColors.CoralDark)
                            if (med != null) {
                                val stock = st.medStock[med.id] ?: 0
                                CraftButton(
                                    text = "Obati (${med.name} · Stok $stock)",
                                    tone = CraftTone.LEAF,
                                    fontSize = 11.sp,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) { vm.runAndToast({ vm.sim.treatFish(fish, med.id) }, "fanfare") }
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    for ((type, label) in listOf("PELLET" to "Pelet", "MOSQUITO" to "Jentik", "WORMS" to "Cacing")) {
                        val stock = st.foodStock[type] ?: 0
                        val aff = GameSimulation.getFoodAffinity(fish, type)
                        val affTag = when (aff.tier) {
                            "FAVORITE" -> "★ "
                            "DISLIKED" -> "✕ "
                            else -> ""
                        }
                        val tone = when (aff.tier) {
                            "FAVORITE" -> CraftTone.LEAF
                            "DISLIKED" -> CraftTone.CORAL
                            else -> CraftTone.PAPER
                        }
                        CraftButton("$affTag$label ($stock)", tone = tone, fontSize = 10.sp, contentPadding = PaddingValues(vertical = 5.dp), modifier = Modifier.weight(1f)) {
                            vm.runAndToast({ vm.sim.feedDirect(fish, type) }, "splash")
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CraftButton(if (fish.mirrorCooldown > 0f) "Cermin (${ceil(fish.mirrorCooldown).toInt()}s)" else "Latih Cermin", tone = CraftTone.LEAF, fontSize = 11.sp, modifier = Modifier.weight(1f)) {
                        vm.runAndToast({ vm.sim.trainMirror(fish) }, "splash")
                    }
                    CraftButton("Ikut Kontes", tone = CraftTone.HONEY, fontSize = 11.sp, modifier = Modifier.weight(1f)) {
                        vm.openModal(ActiveModal.CONTEST)
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(StudioColors.PaperSoft)
                        .border(1.5.dp, Color(0xFFBFA27A), RoundedCornerShape(10.dp))
                        .padding(8.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(parseHexColor(rarDef.bgHex)).padding(horizontal = 7.dp, vertical = 2.dp)) {
                                Text("${rarDef.label} · x${rarDef.priceMult} (+${rarDef.contestBonus} pt)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = parseHexColor(rarDef.colorHex))
                            }
                            if (fish.isFictional) {
                                Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFF6D28D9)).padding(horizontal = 7.dp, vertical = 2.dp)) {
                                    Text("Fiksi Eksotis", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                            if (fish.isMutantColor || fish.isMutantTail || fish.isMutantFin) {
                                Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFF0284C7)).padding(horizontal = 7.dp, vertical = 2.dp)) {
                                    Text("Mutasi Aktif", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                        if (fish.stage != "ADULT") {
                            Text("Potensi Dewasa: Grade ${eval.potentialAdultGrade} (~${eval.potentialAdultScore} pt)", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF6D28D9))
                        }
                        val tailLabel = SpeciesCatalog.TAILS[fish.tail]?.label ?: fish.tail
                        val priLabel = SpeciesCatalog.COLORS[fish.pri]?.label ?: fish.pri
                        val originLabel = if (fish.geneticQuality.source == "WILD_CATCH") "Wild Catch Habitat" else "Galur (${fish.geneticQuality.inheritanceMode})"
                        Text("Asal: $originLabel · Piala: ${fish.trophies}", fontSize = 10.sp, color = StudioColors.Ink)
                        Text("Ekor: $tailLabel · Sirip: ${fish.pec}", fontSize = 10.sp, color = StudioColors.Ink)
                        Text("Warna: $priLabel · Kilau Irid: ${(sp.irid * 100).roundToInt()}%", fontSize = 10.sp, color = StudioColors.Ink)
                        Text("Genotipe: ${GeneticsEngine.formatGenotype(fish.genome)}", fontSize = 10.sp, color = StudioColors.Muted)
                        fish.scienceNote?.let { Text(it, fontSize = 10.sp, color = StudioColors.Ink) }
                    }
                }

                CraftButton("Bedah Justifikasi Harga & Grade (${valuation.finalPrice}K)", tone = CraftTone.PAPER, fontSize = 11.sp, modifier = Modifier.fillMaxWidth()) {
                    vm.openModal(ActiveModal.APPRAISAL, fish.id)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CraftButton("Ke Aquascape", tone = CraftTone.SKY, fontSize = 11.sp, modifier = Modifier.weight(1f)) { vm.runAndToast({ vm.sim.moveFish(fish, "display_tank") }) }
                    CraftButton("Ke Breeding", tone = CraftTone.HONEY, fontSize = 11.sp, modifier = Modifier.weight(1f)) { vm.runAndToast({ vm.sim.moveFish(fish, "breeding_tank") }) }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CraftButton("Ke Kios", tone = CraftTone.LEAF, fontSize = 11.sp, modifier = Modifier.weight(1f)) { vm.runAndToast({ vm.sim.moveFish(fish, "sell_tank") }) }
                    CraftButton("Ke Soliter", tone = CraftTone.PAPER, fontSize = 11.sp, modifier = Modifier.weight(1f)) { vm.runAndToast({ vm.sim.moveFish(fish, "soliter_rack") }) }
                }
                CraftButton("Jual Cepat 72% (+$quickPrice K)", tone = CraftTone.CORAL, fontSize = 11.sp, modifier = Modifier.fillMaxWidth()) {
                    vm.runAndToast({ vm.sim.sellFish(fish) }, "coin")
                }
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
    val avatarFile = when (cust.mood) {
        "HAPPY_DEAL", "SOLD_PACK" -> cust.avatarPath.replace(".png", "_happy.png")
        "COUNTER" -> cust.avatarPath.replace(".png", "_counter.png")
        "ANNOYED", "WALKOUT" -> cust.avatarPath.replace(".png", "_annoyed.png")
        else -> cust.avatarPath
    }
    val bmp = vm.getAssetBitmap(avatarFile) ?: vm.getAssetBitmap(cust.avatarPath)
    val fish = vm.state.fishes.find { it.id == cust.fishId }
    val fishBmp = fish?.let { vm.getFishBitmap(it) }
    val feedback = vm.npcFeedbackMap[cust.id]
    val popBadge = departPop ?: feedback?.popText
    val hearts = buildString {
        val total = cust.maxPatience.coerceAtLeast(1)
        val left = cust.patience.coerceIn(0, total)
        repeat(left) { append("♥") }
        repeat(total - left) { append("♡") }
    }

    CraftCard(
        modifier = modifier.widthIn(max = 580.dp).fillMaxWidth().alpha(if (isDeparting) 0.78f else 1f),
        bgColor = StudioColors.PaperCard.copy(alpha = 0.96f),
        cornerRadius = 15.dp,
        elevationLip = 4.dp,
        contentPadding = PaddingValues(10.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = cust.npcName,
                            modifier = Modifier
                                .size(70.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFFD7F1F7), Color(0xFF8CD0E3), Color(0xFFA86C3B))))
                                .border(2.dp, StudioColors.WoodDark, RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(StudioColors.WoodDark).padding(horizontal = 8.dp, vertical = 2.dp)) {
                                Text(cust.title, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFFFFF8EA))
                            }
                            Text(hearts, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            if (cust.trustLevel > 0) {
                                Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFFDBEAFE)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                                    Text("Langganan Lv.${cust.trustLevel}", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D4ED8))
                                }
                            }
                            if (cust.trendMatch) {
                                Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFFDCFCE7)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                                    Text("Tren Pasar!", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                                }
                            }
                            if (cust.isPreferred) {
                                Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFFFEF3C7)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                                    Text("Incaran Pas!", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7C3F08))
                                }
                            }
                            if (cust.disease != null) {
                                Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFFFEE2E2)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                                    Text("Waspada Sakit", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C))
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color.White)
                                .border(1.5.dp, Color(0xFFD9C5A6), RoundedCornerShape(9.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(cust.speech, fontSize = 11.sp, color = StudioColors.Ink, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(StudioColors.PaperSoft)
                        .border(1.5.dp, Color(0xFFD4BE9D), RoundedCornerShape(9.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (fishBmp != null) {
                        Image(
                            bitmap = fishBmp.asImageBitmap(),
                            contentDescription = cust.fishName,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(Brush.verticalGradient(listOf(StudioColors.JarWaterTop, Color(0xFF5BB2C7))))
                                .border(1.5.dp, StudioColors.JarRim, RoundedCornerShape(7.dp)),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${cust.fishName} · Grade ${cust.grade} (${cust.gradeScore})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink)
                        Text("Kelangkaan: ${SpeciesCatalog.getRarityDef(cust.rarity).label}", fontSize = 9.5.sp, color = StudioColors.Muted)
                    }
                    Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFFFEF3C7)).border(1.5.dp, StudioColors.HoneyDark, RoundedCornerShape(999.dp)).padding(horizontal = 8.dp, vertical = 2.dp)) {
                        Text("${cust.offer} K", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF7C3F08))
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
                    CraftButton("Rayu Halus", tone = CraftTone.SKY, fontSize = 10.5.sp, enabled = !isDeparting, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp), modifier = Modifier.weight(1f)) {
                        vm.customerAct(cust.id, "nego", "GENTLE")
                    }
                    CraftButton("Standar", tone = CraftTone.HONEY, fontSize = 10.5.sp, enabled = !isDeparting, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp), modifier = Modifier.weight(1f)) {
                        vm.customerAct(cust.id, "nego", "STANDARD")
                    }
                    CraftButton("Nego Keras", tone = CraftTone.PAPER, fontSize = 10.5.sp, enabled = !isDeparting, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp), modifier = Modifier.weight(1f)) {
                        vm.customerAct(cust.id, "nego", "BOLD")
                    }
                }
            }

            if (popBadge != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if ("+" in popBadge) Color(0xFFDCFCE7) else Color(0xFFFEE2E2))
                        .border(2.dp, StudioColors.WoodDark, RoundedCornerShape(999.dp))
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(popBadge, color = if ("+" in popBadge) Color(0xFF14532D) else Color(0xFF7F1D1D), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun BottomActionDock(vm: GameViewModel) {
    val st = vm.state
    val activeTank = st.tanks[st.activeTankId]
    val tankLabel = when (st.activeTankId) {
        "soliter_rack" -> "Soliter (${st.fishes.count { it.tankId == "soliter_rack" }})"
        "display_tank" -> "Aquascape"
        "breeding_tank" -> "Breeding"
        else -> "Kios"
    }
    val hasTankAlert = (st.shopCustomers.isNotEmpty() && st.activeTankId != "sell_tank") ||
        (st.tanks["breeding_tank"]?.breedingPhase in listOf("READY_TO_RELEASE", "FRY_FREE_SWIM") && st.activeTankId != "breeding_tank")
    val foodStock = st.foodStock[st.selectedFoodType] ?: 0
    val lowFood = foodStock <= 3
    val missionBadge = vm.sim.getClaimableMissionCount()
    val wide = LocalConfiguration.current.screenWidthDp >= 580

    val wq = activeTank?.waterQuality?.roundToInt() ?: 92
    val ket = activeTank?.ketapang?.roundToInt() ?: 30
    val temp = activeTank?.temp ?: 27.0f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        CraftCard(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            bgColor = StudioColors.Paper,
            cornerRadius = 14.dp,
            elevationLip = 3.5.dp,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 7.dp)
        ) {
            // Integrated Slim Telemetry Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp)
                    .padding(bottom = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Air $wq% · Ketapang $ket% · ${String.format("%.1f", temp)}°C",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (wq < 50) StudioColors.CoralDark else StudioColors.Muted,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Text(
                    if (st.activeTankId == "soliter_rack") "Mode Rak" else "3D Tank Aktif",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioColors.SkyDark
                )
            }

            val bTankText = if (hasTankAlert) "$tankLabel (!)" else tankLabel
            val bTankTone = if (hasTankAlert) CraftTone.CORAL else CraftTone.HONEY
            val bFoodText = "Pakan ($foodStock)"
            val bFoodTone = if (lowFood) CraftTone.CORAL else CraftTone.SKY
            val bMenuText = if (missionBadge > 0) "Menu ($missionBadge)" else "Menu"

            if (wide) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CraftButton(bTankText, tone = bTankTone, fontSize = 11.5.sp, contentPadding = PaddingValues(vertical = 8.dp), modifier = Modifier.weight(1f)) {
                        vm.audio.playSfx("click")
                        vm.activePopover = if (vm.activePopover == ActivePopover.TANK_SWITCH) ActivePopover.NONE else ActivePopover.TANK_SWITCH
                    }
                    CraftButton("Ikan", tone = CraftTone.LEAF, fontSize = 11.5.sp, contentPadding = PaddingValues(vertical = 8.dp), modifier = Modifier.weight(1f)) {
                        vm.audio.playSfx("click")
                        vm.inspVisible = !vm.inspVisible
                        vm.activePopover = ActivePopover.NONE
                    }
                    CraftButton(bFoodText, tone = bFoodTone, fontSize = 11.5.sp, contentPadding = PaddingValues(vertical = 8.dp), modifier = Modifier.weight(1f)) {
                        vm.audio.playSfx("click")
                        vm.activePopover = if (vm.activePopover == ActivePopover.FOOD) ActivePopover.NONE else ActivePopover.FOOD
                    }
                    CraftButton("Rawat", tone = CraftTone.WOOD, fontSize = 11.5.sp, contentPadding = PaddingValues(vertical = 8.dp), modifier = Modifier.weight(1f)) {
                        vm.audio.playSfx("click")
                        vm.activePopover = if (vm.activePopover == ActivePopover.WATER_CARE) ActivePopover.NONE else ActivePopover.WATER_CARE
                    }
                    CraftButton("Habitat", tone = CraftTone.CORAL, fontSize = 11.5.sp, contentPadding = PaddingValues(vertical = 8.dp), modifier = Modifier.weight(1f)) {
                        vm.audio.playSfx("click")
                        vm.openExpeditionMap()
                    }
                    CraftButton(bMenuText, tone = CraftTone.HONEY, fontSize = 11.5.sp, contentPadding = PaddingValues(vertical = 8.dp), modifier = Modifier.weight(1f)) {
                        vm.audio.playSfx("click")
                        vm.activePopover = if (vm.activePopover == ActivePopover.FEATURES) ActivePopover.NONE else ActivePopover.FEATURES
                    }
                }
            } else {
                // Balanced 2x3 Touch Grid for Mobile Portrait (zero cramping, spacious labels)
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CraftButton(bTankText, tone = bTankTone, fontSize = 11.5.sp, contentPadding = PaddingValues(vertical = 8.dp), modifier = Modifier.weight(1f)) {
                            vm.audio.playSfx("click")
                            vm.activePopover = if (vm.activePopover == ActivePopover.TANK_SWITCH) ActivePopover.NONE else ActivePopover.TANK_SWITCH
                        }
                        CraftButton("Ikan", tone = CraftTone.LEAF, fontSize = 11.5.sp, contentPadding = PaddingValues(vertical = 8.dp), modifier = Modifier.weight(1f)) {
                            vm.audio.playSfx("click")
                            vm.inspVisible = !vm.inspVisible
                            vm.activePopover = ActivePopover.NONE
                        }
                        CraftButton(bFoodText, tone = bFoodTone, fontSize = 11.5.sp, contentPadding = PaddingValues(vertical = 8.dp), modifier = Modifier.weight(1f)) {
                            vm.audio.playSfx("click")
                            vm.activePopover = if (vm.activePopover == ActivePopover.FOOD) ActivePopover.NONE else ActivePopover.FOOD
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CraftButton("Rawat", tone = CraftTone.WOOD, fontSize = 11.5.sp, contentPadding = PaddingValues(vertical = 8.dp), modifier = Modifier.weight(1f)) {
                            vm.audio.playSfx("click")
                            vm.activePopover = if (vm.activePopover == ActivePopover.WATER_CARE) ActivePopover.NONE else ActivePopover.WATER_CARE
                        }
                        CraftButton("Habitat", tone = CraftTone.CORAL, fontSize = 11.5.sp, contentPadding = PaddingValues(vertical = 8.dp), modifier = Modifier.weight(1f)) {
                            vm.audio.playSfx("click")
                            vm.openExpeditionMap()
                        }
                        CraftButton(bMenuText, tone = CraftTone.HONEY, fontSize = 11.5.sp, contentPadding = PaddingValues(vertical = 8.dp), modifier = Modifier.weight(1f)) {
                            vm.audio.playSfx("click")
                            vm.activePopover = if (vm.activePopover == ActivePopover.FEATURES) ActivePopover.NONE else ActivePopover.FEATURES
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PopoverMenuOverlay(vm: GameViewModel, modifier: Modifier = Modifier) {
    val st = vm.state
    CraftCard(
        modifier = modifier.widthIn(max = 380.dp).fillMaxWidth(),
        bgColor = StudioColors.PaperCard,
        cornerRadius = 15.dp,
        elevationLip = 4.dp,
        contentPadding = PaddingValues(11.dp)
    ) {
        when (vm.activePopover) {
            ActivePopover.TANK_SWITCH -> {
                Text("Pindah Ruangan Studio", fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(6.dp))
                val breedPhase = st.tanks["breeding_tank"]?.breedingPhase ?: "NONE"
                val kiosWait = st.shopCustomers.size
                val rooms = listOf(
                    "soliter_rack" to "Rak Soliter (${st.fishes.count { it.tankId == "soliter_rack" }})",
                    "display_tank" to "Aquascape Pajangan (${st.fishes.count { it.tankId == "display_tank" }})",
                    "breeding_tank" to "Breeding (${st.fishes.count { it.tankId == "breeding_tank" }})${if (breedPhase == "FRY_FREE_SWIM") " · Burayak!" else ""}",
                    "sell_tank" to "Kios Etalase (${st.fishes.count { it.tankId == "sell_tank" }})${if (kiosWait > 0) " · $kiosWait Pembeli!" else ""}"
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for ((tid, label) in rooms) {
                        CraftButton(
                            label,
                            tone = if (st.activeTankId == tid) CraftTone.HONEY else CraftTone.PAPER,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            vm.audio.playSfx("click")
                            vm.switchTank(tid)
                        }
                    }
                }
            }
            ActivePopover.FOOD -> {
                val targetFish = vm.selectedFish()
                Text(
                    targetFish?.let { "Pilih Pakan (${it.name})" } ?: "Pilih & Tebar Pakan",
                    fontFamily = AveriaDisplayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for ((fid, spec) in GameSimulation.FOOD_SPECS) {
                        val stock = st.foodStock[fid] ?: 0
                        val aff = GameSimulation.getFoodAffinity(targetFish, fid)
                        val affSuffix = when (aff.tier) {
                            "FAVORITE" -> " · ★ Favorit!"
                            "DISLIKED" -> " · ✕ Kurang Suka"
                            else -> ""
                        }
                        CraftButton(
                            "${spec.label} ($stock)$affSuffix",
                            tone = if (st.selectedFoodType == fid) CraftTone.HONEY else if (aff.tier == "FAVORITE") CraftTone.LEAF else CraftTone.PAPER,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            st.selectedFoodType = fid
                            vm.audio.playSfx("click")
                            vm.notifyUiChanged()
                        }
                    }

                    CraftButton(
                        if (st.activeTankId == "soliter_rack") "Suapi Ikan Terpilih" else "Tebar ${GameSimulation.FOOD_SPECS[st.selectedFoodType]?.label ?: "Pakan"} ke Tank",
                        tone = CraftTone.SKY,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (st.activeTankId == "soliter_rack") {
                            targetFish?.let { vm.runAndToast({ vm.sim.feedDirect(it, st.selectedFoodType) }, "splash") }
                                ?: vm.showToast("Pilih ikan di Soliter dulu.")
                        } else {
                            vm.runAndToast({ vm.sim.dropFood(st.activeTankId, st.selectedFoodType) }, "splash")
                        }
                        vm.activePopover = ActivePopover.NONE
                    }

                    val totalFood = st.foodStock.values.sum()
                    if (!st.betaUnlimitedCoins && st.coins < 25 && totalFood <= 0) {
                        CraftButton("Bantuan Darurat (+8 Pelet & +45K)", tone = CraftTone.LEAF, modifier = Modifier.fillMaxWidth()) {
                            vm.runAndToast({ vm.sim.claimEmergencyAid() }, "coin")
                            vm.activePopover = ActivePopover.NONE
                        }
                    }
                    CraftButton("Beli Stok Pakan di Toko", tone = CraftTone.PAPER, modifier = Modifier.fillMaxWidth()) {
                        vm.shopTab = "FOOD"
                        vm.openModal(ActiveModal.SHOP)
                    }
                }
            }
            ActivePopover.WATER_CARE -> {
                Text("Perawatan Air & Cermin", fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val cleanCost = if (st.activeTankId == "soliter_rack") 20 else 35
                    CraftButton("Kuras Air 100% (-$cleanCost K)", tone = CraftTone.SKY, modifier = Modifier.fillMaxWidth()) {
                        vm.runAndToast({ vm.sim.cleanWater(st.activeTankId) }, "splash")
                    }
                    CraftButton("Beri Daun Ketapang (-30 K)", tone = CraftTone.LEAF, modifier = Modifier.fillMaxWidth()) {
                        vm.runAndToast({ vm.sim.addKetapang(st.activeTankId) }, "splash")
                    }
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
                Text("Menu Fitur Studio", fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CraftButton("Karir (6 Bab) & Kontrak${if (claimCnt > 0) " [$claimCnt]" else ""}", tone = if (claimCnt > 0) CraftTone.HONEY else CraftTone.LEAF, modifier = Modifier.fillMaxWidth()) {
                        vm.openModal(ActiveModal.MISSIONS)
                    }
                    CraftButton("Arena Kontes IBCA", tone = CraftTone.CORAL, modifier = Modifier.fillMaxWidth()) {
                        vm.openModal(ActiveModal.CONTEST)
                    }
                    CraftButton("Ensiklopedia (${SpeciesCatalog.SPECIES_LIST.size} Spesies)", tone = CraftTone.SKY, modifier = Modifier.fillMaxWidth()) {
                        vm.openModal(ActiveModal.ENCYCLOPEDIA)
                    }
                    CraftButton("Panduan Genetika & Alien", tone = CraftTone.PAPER, modifier = Modifier.fillMaxWidth()) {
                        vm.openModal(ActiveModal.GUIDE)
                    }
                    CraftButton("Pengaturan", tone = CraftTone.WOOD, modifier = Modifier.fillMaxWidth()) {
                        vm.openModal(ActiveModal.SETTINGS)
                    }
                }
            }
            ActivePopover.NONE -> Unit
        }
    }
}
