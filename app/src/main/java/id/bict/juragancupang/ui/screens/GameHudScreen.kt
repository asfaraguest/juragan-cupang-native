package id.bict.juragancupang.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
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
import id.bict.juragancupang.ui.theme.parseHexColor
import kotlin.math.ceil
import kotlin.math.roundToInt

@Composable
fun GameHudScreen(vm: GameViewModel) {
    val _tick = vm.uiTick
    val st = vm.state
    val isLandscape = LocalConfiguration.current.screenWidthDp > LocalConfiguration.current.screenHeightDp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Compact Top Bar (<= 5 items)
            TopStatusBar(vm)

            // Non-intrusive Toast Banner
            vm.toastMsg?.let { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(StudioColors.WoodDark.copy(alpha = 0.92f))
                            .border(1.5.dp, StudioColors.Honey, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(msg, color = StudioColors.PaperCard, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // First-Play Tutorial Banner
            if (!st.tutorialDone) {
                CraftCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    bgColor = StudioColors.Paper.copy(alpha = 0.95f),
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Panduan Studio: 1) Ketuk ikan untuk rawat/latih cermin · 2) Ke Habitat untuk tangkap Cupang Wild · 3) Kawinkan di Breeding lalu jual di Kios.",
                            fontSize = 11.sp,
                            color = StudioColors.Ink,
                            modifier = Modifier.weight(1f)
                        )
                        CraftButton(
                            text = "Mengerti",
                            tone = CraftTone.HONEY,
                            fontSize = 11.sp,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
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

            // 2. Center Playable Area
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
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                // Visual Novel Kios NPC Overlay
                if (st.activeTankId == "sell_tank" && !vm.inspVisible) {
                    val activeCust = st.shopCustomers.find { it.id == vm.activeCustomerId }
                        ?: st.shopCustomers.firstOrNull()
                    if (activeCust != null) {
                        KiosVnOverlay(
                            vm = vm,
                            cust = activeCust,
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
                            isLandscape = isLandscape,
                            modifier = if (isLandscape) {
                                Modifier
                                    .align(Alignment.CenterEnd)
                                    .widthIn(max = 350.dp)
                                    .fillMaxHeight()
                                    .padding(8.dp)
                            } else {
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .heightIn(max = 380.dp)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            }
                        )
                    }
                }

                // Contextual Popover Menus
                if (vm.activePopover != ActivePopover.NONE) {
                    PopoverMenuOverlay(
                        vm = vm,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // 3. Bottom Unified Single-Row Dock
            BottomActionDock(vm)
        }
    }
}

@Composable
private fun TopStatusBar(vm: GameViewModel) {
    val st = vm.state
    val lvl = GameSimulation.getJuraganLevel(st)
    val coinsTxt = if (st.betaUnlimitedCoins) "∞" else "${st.coins}"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CraftButton(
                text = "|| Jeda",
                tone = CraftTone.WOOD,
                fontSize = 12.sp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                onClick = {
                    vm.audio.playSfx("click")
                    vm.pauseGame()
                }
            )
            CraftPill(bgColor = StudioColors.WoodBar, borderColor = StudioColors.WoodDark) {
                Text("Lv.$lvl Juragan", color = StudioColors.PaperCard, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CraftPill(bgColor = StudioColors.PaperCard) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(StudioColors.Honey)
                        .border(1.dp, StudioColors.WoodDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("K", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.Ink)
                }
                Text(coinsTxt, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.Ink, style = TextStyle(fontFeatureSettings = "tnum"))
            }
            CraftButton(
                text = "${st.speedMultiplier}x",
                tone = CraftTone.PAPER,
                fontSize = 12.sp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                onClick = { vm.toggleSpeed() }
            )
            CraftButton(
                text = "Toko",
                tone = CraftTone.HONEY,
                fontSize = 12.sp,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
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
    val cap = st.tanks["soliter_rack"]?.capacity ?: 6
    val solFishes = st.fishes.filter { it.tankId == "soliter_rack" }
    val cols = if (LocalConfiguration.current.screenWidthDp > 640) 4 else 2

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xD6362113), Color(0xDF23140B))
                )
            )
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(cols),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(cap) { slotIdx ->
                val f = solFishes.find { it.slot == slotIdx } ?: solFishes.getOrNull(slotIdx)?.takeIf { fCand -> solFishes.none { it.slot == slotIdx } }
                val isSelected = f != null && f.id == st.selectedFishId
                CraftCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp)
                        .clickable {
                            if (f != null) {
                                vm.selectFish(f.id, openInspector = true)
                            } else {
                                vm.audio.playSfx("click")
                                vm.openModal(ActiveModal.SHOP)
                            }
                        },
                    bgColor = if (isSelected) Color(0xFFFFF4D6) else StudioColors.PaperCard.copy(alpha = 0.94f),
                    cornerRadius = 12.dp,
                    contentPadding = PaddingValues(8.dp)
                ) {
                    if (f != null) {
                        val eval = GradingEngine.evaluateFishGrade(f)
                        val rarDef = SpeciesCatalog.getRarityDef(SpeciesCatalog.computeFishRarity(f))
                        val bmp = vm.getFishBitmap(f)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                f.name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = StudioColors.Ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(parseHexColor(eval.gradeDef.colorHex))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(eval.grade, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF194557)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = f.name,
                                    modifier = Modifier.fillMaxSize().padding(2.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                            f.disease?.let { disId ->
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(3.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(StudioColors.Coral)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(ShopCatalog.getDiseaseDef(disId)?.tag ?: disId, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(rarDef.label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = parseHexColor(rarDef.colorHex))
                            Text(
                                "HP ${f.health.toInt()}% · Lpr ${f.hunger.toInt()}%",
                                fontSize = 10.sp,
                                color = StudioColors.Muted,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Toples #${slotIdx + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = StudioColors.Muted)
                                Spacer(Modifier.height(4.dp))
                                Text("Kosong · Ketuk ke Toko", fontSize = 10.sp, color = StudioColors.Sky)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TankContextBanner(vm: GameViewModel, modifier: Modifier = Modifier) {
    val st = vm.state
    val tankId = st.activeTankId
    val tank = st.tanks[tankId] ?: return

    CraftCard(
        modifier = modifier.widthIn(max = 520.dp),
        bgColor = StudioColors.Paper.copy(alpha = 0.90f),
        cornerRadius = 12.dp,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)
    ) {
        when (tankId) {
            "breeding_tank" -> {
                val bFishes = st.fishes.filter { it.tankId == "breeding_tank" }
                val adults = bFishes.filter { it.stage == "ADULT" }
                val fryCount = bFishes.count { it.stage == "FRY" || it.stage == "JUVENILE" }
                val phaseLabel = when (tank.breedingPhase) {
                    "SEPARATED_CHIMNEY" -> "Kaca Pengenalan (Sarang ${tank.nestSize.toInt()}%)"
                    "READY_TO_RELEASE" -> "Siap Lepas Sekat!"
                    "SPAWNING_EMBRACE" -> "Pelukan Pemijahan..."
                    "INCUBATING" -> "Penjagaan Telur (${ceil(tank.phaseTimer).toInt()}s)"
                    "FRY_FREE_SWIM" -> "Burayak Berenang ($fryCount ekor)"
                    else -> "Kosong"
                }
                Text("Tank Pemijahan · $phaseLabel", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink)
                Spacer(Modifier.height(5.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CraftButton("Pasangkan", tone = CraftTone.SKY, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                        vm.openModal(ActiveModal.QUICK_PAIR)
                    }
                    if (adults.size == 2) {
                        CraftButton("Prediksi F1", tone = CraftTone.PAPER, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                            vm.openModal(ActiveModal.BREEDING_PREDICT)
                        }
                        if (tank.breedingPhase == "SEPARATED_CHIMNEY" || tank.breedingPhase == "READY_TO_RELEASE") {
                            CraftButton("Lepas Sekat (-45K)", tone = CraftTone.HONEY, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                                vm.runAndToast({ vm.sim.releaseBarrierAndSpawn() }, "splash")
                            }
                        }
                    }
                    if (tank.breedingPhase == "INCUBATING" && !tank.femalePulledSafely) {
                        CraftButton("Angkat Betina", tone = CraftTone.LEAF, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                            vm.runAndToast({ vm.sim.pullFemaleAfterSpawn() }, "click")
                        }
                    }
                    if (bFishes.size > adults.size) {
                        CraftButton("Pilah Anakan ($fryCount)", tone = CraftTone.LEAF, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                            vm.runAndToast({ vm.sim.graduateBreedingOffspring() }, "coin")
                        }
                    }
                }
            }
            "sell_tank" -> {
                val trend = ShopCatalog.getMarketTrendDef(st.marketTrend)
                val count = st.fishes.count { it.tankId == "sell_tank" }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Kios Etalase ($count/${tank.capacity} ikan) · Rep ${st.shopReputation}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Tren: ${trend.label} (+${trend.bonusPct}%)", fontSize = 10.sp, color = StudioColors.LeafDark, fontWeight = FontWeight.SemiBold)
                    }
                    CraftButton("Pajang Ikan", tone = CraftTone.HONEY, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                        vm.openModal(ActiveModal.STOCK_ETALASE)
                    }
                }
            }
            else -> {
                val count = st.fishes.count { it.tankId == "display_tank" }
                val flora = st.ownedPlants.size
                Text("Aquascape Pajangan · $count/${tank.capacity} Ikan · $flora Tanaman", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink)
            }
        }
    }
}

@Composable
private fun InspectorPanel(
    vm: GameViewModel,
    fish: FishEntity,
    isLandscape: Boolean,
    modifier: Modifier = Modifier
) {
    val st = vm.state
    val tankFishes = st.fishes.filter { it.tankId == st.activeTankId }.ifEmpty { st.fishes }
    val posIdx = tankFishes.indexOfFirst { it.id == fish.id }.coerceAtLeast(0) + 1
    val eval = GradingEngine.evaluateFishGrade(fish)
    val rarDef = SpeciesCatalog.getRarityDef(SpeciesCatalog.computeFishRarity(fish))
    val sp = SpeciesCatalog.getSpecies(fish.speciesId)
    val bmp = vm.getFishBitmap(fish)
    val quickPrice = GameSimulation.getQuickSellPrice(fish)

    CraftCard(
        modifier = modifier,
        bgColor = StudioColors.PaperCard.copy(alpha = 0.97f),
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(10.dp)
    ) {
        // Header + Close
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(fish.name, fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = StudioColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${sp.sci} · ${if (fish.sex == "MALE") "Jantan" else "Betina"} · ${fish.stage}", fontSize = 11.sp, color = StudioColors.Muted)
                Text(GameSimulation.getAiLabel(fish.aiState), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StudioColors.Sky)
            }
            CraftButton("Tutup", tone = CraftTone.PAPER, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
                vm.inspVisible = false
            }
        }

        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CraftButton("<", tone = CraftTone.PAPER, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp)) {
                vm.cycleSelectedFish(-1)
            }
            Text("$posIdx / ${tankFishes.size}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioColors.Muted)
            CraftButton(">", tone = CraftTone.PAPER, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp)) {
                vm.cycleSelectedFish(1)
            }
        }

        Spacer(Modifier.height(6.dp))
        // Preview Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF173D4D))
                .border(1.5.dp, StudioColors.WoodDark, RoundedCornerShape(10.dp))
        ) {
            if (bmp != null) {
                Image(bitmap = bmp.asImageBitmap(), contentDescription = fish.name, modifier = Modifier.fillMaxSize().padding(4.dp), contentScale = ContentScale.Fit)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(parseHexColor(rarDef.bgHex))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(rarDef.label, color = parseHexColor(rarDef.colorHex), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(parseHexColor(eval.gradeDef.colorHex))
                    .clickable { vm.openModal(ActiveModal.APPRAISAL, fish.id) }
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text("Grade ${eval.grade} (${eval.score})", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CraftButton(
                "Rawat & Latih",
                tone = if (vm.inspTab == "care") CraftTone.HONEY else CraftTone.PAPER,
                fontSize = 11.sp,
                contentPadding = PaddingValues(vertical = 5.dp),
                modifier = Modifier.weight(1f)
            ) { vm.inspTab = "care" }
            CraftButton(
                "Pindah & Jual",
                tone = if (vm.inspTab == "move") CraftTone.HONEY else CraftTone.PAPER,
                fontSize = 11.sp,
                contentPadding = PaddingValues(vertical = 5.dp),
                modifier = Modifier.weight(1f)
            ) { vm.inspTab = "move" }
        }

        Spacer(Modifier.height(6.dp))
        Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            if (vm.inspTab == "care") {
                StatBar("Kesehatan", fish.health, barColor = StudioColors.Leaf)
                StatBar("Kenyang", fish.hunger, barColor = StudioColors.Honey)
                StatBar("Mental Flare", fish.mental, barColor = StudioColors.Sky)
                StatBar("Stres", fish.stress, barColor = StudioColors.Coral)
                StatBar("Saturasi Warna", fish.colorIntensity, barColor = Color(0xFF9333EA))

                fish.disease?.let { disId ->
                    val dis = ShopCatalog.getDiseaseDef(disId)
                    val med = dis?.let { ShopCatalog.getMedicineItem(it.cureMedId) }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFEE2E2))
                            .border(1.dp, StudioColors.Coral, RoundedCornerShape(8.dp))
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
                                ) {
                                    vm.runAndToast({ vm.sim.treatFish(fish, med.id) }, "fanfare")
                                }
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    for ((type, label) in listOf("PELLET" to "Pelet", "MOSQUITO" to "Jentik", "WORMS" to "Cacing")) {
                        val stock = st.foodStock[type] ?: 0
                        CraftButton(
                            "$label ($stock)",
                            tone = CraftTone.PAPER,
                            fontSize = 10.sp,
                            contentPadding = PaddingValues(vertical = 5.dp),
                            modifier = Modifier.weight(1f)
                        ) { vm.runAndToast({ vm.sim.feedDirect(fish, type) }, "splash") }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CraftButton(
                        if (fish.mirrorCooldown > 0f) "Cermin (${ceil(fish.mirrorCooldown).toInt()}s)" else "Latih Cermin",
                        tone = CraftTone.LEAF,
                        fontSize = 11.sp,
                        modifier = Modifier.weight(1f)
                    ) { vm.runAndToast({ vm.sim.trainMirror(fish) }, "splash") }
                    CraftButton(
                        "Ikut Kontes",
                        tone = CraftTone.HONEY,
                        fontSize = 11.sp,
                        modifier = Modifier.weight(1f)
                    ) { vm.openModal(ActiveModal.CONTEST) }
                }
            } else {
                Text("Genotipe: ${GeneticsEngine.formatGenotype(fish.genome)}", fontSize = 10.sp, color = StudioColors.Muted)
                fish.scienceNote?.let { Text(it, fontSize = 10.sp, color = StudioColors.Ink) }
                CraftButton("Audit Nilai & Grade IBC", tone = CraftTone.PAPER, fontSize = 11.sp, modifier = Modifier.fillMaxWidth()) {
                    vm.openModal(ActiveModal.APPRAISAL, fish.id)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CraftButton("Ke Aquascape", tone = CraftTone.SKY, fontSize = 11.sp, modifier = Modifier.weight(1f)) {
                        vm.runAndToast({ vm.sim.moveFish(fish, "display_tank") })
                    }
                    CraftButton("Ke Breeding", tone = CraftTone.HONEY, fontSize = 11.sp, modifier = Modifier.weight(1f)) {
                        vm.runAndToast({ vm.sim.moveFish(fish, "breeding_tank") })
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CraftButton("Ke Kios", tone = CraftTone.LEAF, fontSize = 11.sp, modifier = Modifier.weight(1f)) {
                        vm.runAndToast({ vm.sim.moveFish(fish, "sell_tank") })
                    }
                    CraftButton("Ke Soliter", tone = CraftTone.PAPER, fontSize = 11.sp, modifier = Modifier.weight(1f)) {
                        vm.runAndToast({ vm.sim.moveFish(fish, "soliter_rack") })
                    }
                }
                CraftButton(
                    "Jual Cepat 72% (+$quickPrice K)",
                    tone = CraftTone.CORAL,
                    fontSize = 11.sp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    vm.runAndToast({ vm.sim.sellFish(fish) }, "coin")
                }
            }
        }
    }
}

@Composable
private fun KiosVnOverlay(vm: GameViewModel, cust: ShopCustomer, modifier: Modifier = Modifier) {
    val avatarFile = when (cust.mood) {
        "HAPPY_DEAL", "SOLD_PACK" -> cust.avatarPath.replace(".png", "_happy.png")
        "COUNTER" -> cust.avatarPath.replace(".png", "_counter.png")
        "ANNOYED", "WALKOUT" -> cust.avatarPath.replace(".png", "_annoyed.png")
        else -> cust.avatarPath
    }
    val bmp = vm.getAssetBitmap(avatarFile) ?: vm.getAssetBitmap(cust.avatarPath)

    CraftCard(
        modifier = modifier.widthIn(max = 560.dp).fillMaxWidth(),
        bgColor = StudioColors.PaperCard.copy(alpha = 0.96f),
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = cust.npcName,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(StudioColors.PaperSoft)
                        .border(1.5.dp, StudioColors.WoodDark, RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(cust.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StudioColors.Ink)
                    Text("Sabar: ${cust.patience}/${cust.maxPatience}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioColors.Coral)
                }
                Text(cust.speech, fontSize = 12.sp, color = StudioColors.Ink)
                Text("Tawaran: ${cust.offer} Koin · ${cust.fishName} (Grade ${cust.grade})", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.LeafDark)
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CraftButton("Terima +${cust.offer}K", tone = CraftTone.LEAF, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                vm.runAndToast({ vm.sim.acceptCustomerOffer(cust.id) }, "coin")
            }
            CraftButton("Tawar Standar", tone = CraftTone.HONEY, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                vm.runAndToast({ vm.sim.negotiateCustomerOffer(cust.id, strategy = "STANDARD") }, "click")
            }
            CraftButton("Rayu Halus", tone = CraftTone.SKY, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                vm.runAndToast({ vm.sim.negotiateCustomerOffer(cust.id, strategy = "GENTLE") }, "click")
            }
            CraftButton("Nego Keras", tone = CraftTone.PAPER, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                vm.runAndToast({ vm.sim.negotiateCustomerOffer(cust.id, strategy = "BOLD") }, "click")
            }
            CraftButton("Tolak", tone = CraftTone.CORAL, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                vm.runAndToast({ vm.sim.dismissCustomer(cust.id) }, "click")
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
    val foodStock = st.foodStock[st.selectedFoodType] ?: 0
    val missionBadge = vm.sim.getClaimableMissionCount()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, StudioColors.WoodDark.copy(alpha = 0.86f))
                )
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            CraftButton(tankLabel, tone = CraftTone.HONEY, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
                vm.audio.playSfx("click")
                vm.activePopover = if (vm.activePopover == ActivePopover.TANK_SWITCH) ActivePopover.NONE else ActivePopover.TANK_SWITCH
            }
            CraftButton("Ikan", tone = CraftTone.LEAF, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
                vm.audio.playSfx("click")
                vm.inspVisible = !vm.inspVisible
                vm.activePopover = ActivePopover.NONE
            }
            CraftButton("Pakan ($foodStock)", tone = CraftTone.SKY, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
                if (st.activeTankId == "soliter_rack") {
                    vm.selectedFish()?.let { vm.runAndToast({ vm.sim.feedDirect(it, st.selectedFoodType) }, "splash") }
                        ?: vm.showToast("Pilih ikan di Soliter dulu.")
                } else {
                    vm.runAndToast({ vm.sim.dropFood(st.activeTankId, st.selectedFoodType) }, "splash")
                }
            }
            CraftButton("Rawat", tone = CraftTone.WOOD, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
                vm.audio.playSfx("click")
                vm.activePopover = if (vm.activePopover == ActivePopover.WATER_CARE) ActivePopover.NONE else ActivePopover.WATER_CARE
            }
            CraftButton("Habitat", tone = CraftTone.CORAL, fontSize = 11.sp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
                vm.audio.playSfx("click")
                vm.openExpeditionMap()
            }
            CraftButton(
                if (missionBadge > 0) "Menu ($missionBadge)" else "Menu",
                tone = CraftTone.HONEY,
                fontSize = 11.sp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
            ) {
                vm.audio.playSfx("click")
                vm.activePopover = if (vm.activePopover == ActivePopover.FEATURES) ActivePopover.NONE else ActivePopover.FEATURES
            }
        }
        Spacer(Modifier.height(4.dp))
        CraftPill(bgColor = StudioColors.WoodBar, borderColor = StudioColors.WoodDark) {
            val wq = activeTank?.waterQuality?.roundToInt() ?: 92
            val ket = activeTank?.ketapang?.roundToInt() ?: 30
            Text("Air $wq% · Ketapang $ket%", color = StudioColors.PaperCard, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, style = TextStyle(fontFeatureSettings = "tnum"))
        }
    }
}

@Composable
private fun PopoverMenuOverlay(vm: GameViewModel, modifier: Modifier = Modifier) {
    val st = vm.state
    CraftCard(
        modifier = modifier.widthIn(max = 360.dp).fillMaxWidth(),
        bgColor = StudioColors.PaperCard,
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(10.dp)
    ) {
        when (vm.activePopover) {
            ActivePopover.TANK_SWITCH -> {
                Text("Pindah Ruangan Studio", fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(6.dp))
                val rooms = listOf(
                    "soliter_rack" to "Rak Soliter (${st.fishes.count { it.tankId == "soliter_rack" }})",
                    "display_tank" to "Aquascape Pajangan (${st.fishes.count { it.tankId == "display_tank" }})",
                    "breeding_tank" to "Tank Pemijahan (${st.fishes.count { it.tankId == "breeding_tank" }})",
                    "sell_tank" to "Kios Etalase (${st.fishes.count { it.tankId == "sell_tank" }})"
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
            ActivePopover.WATER_CARE -> {
                Text("Perawatan Air & Pakan", fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 15.sp)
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
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        for ((fid, lbl) in listOf("PELLET" to "Pelet", "MOSQUITO" to "Jentik", "WORMS" to "Cacing")) {
                            CraftButton(
                                lbl,
                                tone = if (st.selectedFoodType == fid) CraftTone.HONEY else CraftTone.PAPER,
                                fontSize = 11.sp,
                                modifier = Modifier.weight(1f)
                            ) {
                                st.selectedFoodType = fid
                                vm.audio.playSfx("click")
                                vm.notifyUiChanged()
                            }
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
