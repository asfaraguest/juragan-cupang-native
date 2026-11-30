package id.bict.juragancupang.ui.modals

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.bict.juragancupang.domain.catalog.HabitatCatalog
import id.bict.juragancupang.domain.catalog.ShopCatalog
import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.genetics.GeneticsEngine
import id.bict.juragancupang.domain.grading.GradeEvaluation
import id.bict.juragancupang.domain.grading.GradingEngine
import id.bict.juragancupang.domain.model.FishEntity
import id.bict.juragancupang.domain.sim.ContestReport
import id.bict.juragancupang.domain.sim.GameSimulation
import id.bict.juragancupang.ui.ActiveModal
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
import kotlin.math.roundToInt

@Composable
fun PauseOverlay(vm: GameViewModel) {
    val st = vm.state
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA610222C))
            .safeDrawingPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        CraftCard(
            modifier = Modifier
                .widthIn(max = 390.dp)
                .fillMaxWidth()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
            bgColor = StudioColors.Paper,
            cornerRadius = 18.dp,
            elevationLip = 4.dp,
            contentPadding = PaddingValues(14.dp)
        ) {
            WoodPlankBar(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                Text("STUDIO BERHENTI SEJENAK", fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioColors.Ink)
                Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(StudioColors.Honey).padding(horizontal = 7.dp, vertical = 2.dp)) {
                    Text("JEDA", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.WoodDark)
                }
            }
            Spacer(Modifier.height(10.dp))
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudioColors.PaperSoft)
                    .padding(10.dp)
            ) {
                Text(
                    "Koin: ${if (st.betaUnlimitedCoins) "∞" else st.coins} · Cupang: ${st.fishes.size} · Piala: ${st.trophies}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(12.dp))
            CraftButton("Lanjutkan Permainan", tone = CraftTone.LEAF, fontSize = 14.sp, minHeight = 46.dp, modifier = Modifier.fillMaxWidth()) {
                vm.audio.playSfx("click")
                vm.resumeGame()
            }
            Spacer(Modifier.height(8.dp))
            CraftButton("Simpan Progres Sekarang", tone = CraftTone.SKY, minHeight = 44.dp, modifier = Modifier.fillMaxWidth()) {
                vm.audio.playSfx("coin")
                vm.requestSave()
                vm.showToast("Progres studio berhasil disimpan!")
                vm.resumeGame()
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CraftButton("Pengaturan", tone = CraftTone.WOOD, minHeight = 44.dp, modifier = Modifier.weight(1f)) {
                    vm.openModal(ActiveModal.SETTINGS)
                }
                CraftButton("Panduan", tone = CraftTone.PAPER, minHeight = 44.dp, modifier = Modifier.weight(1f)) {
                    vm.openModal(ActiveModal.GUIDE)
                }
            }
            Spacer(Modifier.height(8.dp))
            CraftButton("Simpan & Ke Menu Utama", tone = CraftTone.CORAL, minHeight = 44.dp, modifier = Modifier.fillMaxWidth()) {
                vm.audio.playSfx("click")
                vm.showMenu()
            }
        }
    }
}

@Composable
fun ModalContainer(vm: GameViewModel) {
    if (vm.activeModal == ActiveModal.NONE) return

    val title = when (vm.activeModal) {
        ActiveModal.SHOP -> "Toko Cupang, Perlengkapan & Obat"
        ActiveModal.MISSIONS -> "Karir Juragan (6 Bab) & Kontrak Aktif"
        ActiveModal.ENCYCLOPEDIA -> "Ensiklopedia & Lab Mutasi Genetika"
        ActiveModal.APPRAISAL -> "Audit Grade IBC & Justifikasi Harga"
        ActiveModal.CONTEST -> "Arena Kontes IBCA"
        ActiveModal.QUICK_PAIR -> "Pilih Indukan ke Breeding"
        ActiveModal.BREEDING_PREDICT -> "Analisis Genetika & Prediksi F1"
        ActiveModal.STOCK_ETALASE -> "Pajang Cupang ke Kios Etalase"
        ActiveModal.GUIDE -> "Panduan Genetika, Ethologi & Biosekuriti"
        ActiveModal.SETTINGS -> "Pengaturan Studio"
        ActiveModal.NEW_GAME_CONFIRM -> "Mulai Permainan Baru?"
        ActiveModal.NONE -> ""
    }

    val isTallCatalog = vm.activeModal == ActiveModal.SHOP || vm.activeModal == ActiveModal.ENCYCLOPEDIA
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x990D1F28))
            .clickable(onClick = { vm.closeModal() })
            .safeDrawingPadding()
            .padding(if (isTallCatalog) 10.dp else 14.dp),
        contentAlignment = Alignment.Center
    ) {
        CraftCard(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth()
                .heightIn(max = if (isTallCatalog) 720.dp else 650.dp)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
            bgColor = StudioColors.Paper,
            cornerRadius = 16.dp,
            elevationLip = 4.dp,
            contentPadding = PaddingValues(12.dp)
        ) {
            WoodPlankBar(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp)
            ) {
                Text(
                    title,
                    fontFamily = AveriaDisplayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    color = Color(0xFFFFF6E5),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                CraftButton(
                    text = "",
                    tone = CraftTone.PAPER,
                    contentPadding = PaddingValues(8.dp),
                    leading = { StudioIcons.CloseX(StudioColors.Ink, 13.dp) }
                ) {
                    vm.audio.playSfx("click")
                    vm.closeModal()
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.weight(1f, fill = false)) {
                when (vm.activeModal) {
                    ActiveModal.SHOP -> ShopModalBody(vm)
                    ActiveModal.MISSIONS -> MissionsModalBody(vm)
                    ActiveModal.ENCYCLOPEDIA -> EncyclopediaModalBody(vm)
                    ActiveModal.APPRAISAL -> AppraisalModalBody(vm)
                    ActiveModal.CONTEST -> ContestModalBody(vm)
                    ActiveModal.QUICK_PAIR -> QuickPairModalBody(vm)
                    ActiveModal.BREEDING_PREDICT -> BreedingPredictModalBody(vm)
                    ActiveModal.STOCK_ETALASE -> StockEtalaseModalBody(vm)
                    ActiveModal.GUIDE -> GuideModalBody()
                    ActiveModal.SETTINGS -> SettingsModalBody(vm)
                    ActiveModal.NEW_GAME_CONFIRM -> NewGameConfirmBody(vm)
                    ActiveModal.NONE -> Unit
                }
            }
        }
    }
}

@Composable
private fun ModalProgressBar(progress: Float, barColor: Color = StudioColors.Leaf) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(StudioColors.WoodDark.copy(alpha = 0.16f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .clip(RoundedCornerShape(999.dp))
                .background(barColor)
        )
    }
}

@Composable
private fun ShopModalBody(vm: GameViewModel) {
    val _tick = vm.uiTick
    val st = vm.state
    val grayFilter = remember { ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) }

    val normalizedTab = when (vm.shopTab) {
        "FOOD", "CARE" -> "MEDS"
        else -> vm.shopTab
    }

    val ownedSpeciesCounts = st.fishes.groupingBy { it.speciesId }.eachCount()
    val sickNeedCounts = st.fishes.mapNotNull { it.disease }
        .mapNotNull { disId -> ShopCatalog.getDiseaseDef(disId)?.cureMedId }
        .groupingBy { it }
        .eachCount()
    val totalSickFish = st.fishes.count { it.disease != null }

    val solCnt = st.fishes.count { it.tankId == "soliter_rack" }
    val solCap = st.tanks["soliter_rack"]?.capacity ?: 6
    val dispCnt = st.fishes.count { it.tankId == "display_tank" }
    val dispCap = st.tanks["display_tank"]?.capacity ?: 8

    val filteredSpecies = remember(vm.shopAvailFilter, vm.shopGroupFilter, vm.shopRarityFilter, normalizedTab, st.unlockedSpecies.size, st.betaUnlockAll) {
        if (normalizedTab != "FISH") emptyList()
        else SpeciesCatalog.SPECIES_LIST.filter { sp ->
            val unlocked = vm.sim.isSpeciesUnlocked(sp)
            val isWild = HabitatCatalog.isWildSpecies(sp)
            val availOk = when (vm.shopAvailFilter) {
                "READY" -> unlocked
                "WILD" -> !unlocked && isWild
                "LOCKED" -> !unlocked && !isWild
                else -> true
            }
            val grpOk = vm.shopGroupFilter == "ALL" || sp.group == vm.shopGroupFilter
            val rIdx = SpeciesCatalog.RARITY_ORDER.indexOf(sp.rarity)
            val rarOk = when (vm.shopRarityFilter) {
                "RARE_PLUS" -> rIdx >= 2
                "EPIC_PLUS" -> rIdx >= 3
                "LEGENDARY" -> sp.rarity == "LEGENDARY"
                "ALL" -> true
                else -> sp.rarity == vm.shopRarityFilter
            }
            availOk && grpOk && rarOk
        }.sortedWith(
            compareBy<id.bict.juragancupang.domain.model.SpeciesDef>(
                { sp ->
                    val unlocked = vm.sim.isSpeciesUnlocked(sp)
                    val isWild = HabitatCatalog.isWildSpecies(sp)
                    when {
                        unlocked -> 0
                        isWild -> 1
                        else -> 2
                    }
                },
                { it.price }
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Slim Single-Line Wallet & Tank Space Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(StudioColors.PaperSoft)
                .border(1.dp, StudioColors.GlassBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (st.betaUnlimitedCoins) "Koin: ∞" else "Koin: ${st.coins}K",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = StudioColors.Honey,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            Text(
                "Soliter $solCnt/$solCap · Aquascape $dispCnt/$dispCap",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (solCnt >= solCap && dispCnt >= dispCap) StudioColors.Coral else StudioColors.Sky,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }

        val totalFood = st.foodStock.values.sum()
        if (!st.betaUnlimitedCoins && st.coins < 25 && totalFood <= 0) {
            CraftButton("Klaim Bantuan Darurat (+8 Pelet & +45K)", tone = CraftTone.HONEY, minHeight = 42.dp, modifier = Modifier.fillMaxWidth()) {
                vm.runAndToast({ vm.sim.claimEmergencyAid() }, "coin")
            }
        }

        // 4 Clean Category Tabs
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for ((id, lbl) in listOf(
                "FISH" to "Cupang (50)",
                "MEDS" to if (totalSickFish > 0) "Pakan & Obat ($totalSickFish!)" else "Pakan & Obat",
                "ITEMS" to "Alat & Rak",
                "PLANTS" to "Tanaman Air"
            )) {
                val hasSickAlert = id == "MEDS" && totalSickFish > 0 && normalizedTab != "MEDS"
                CraftButton(
                    lbl,
                    tone = when {
                        normalizedTab == id -> CraftTone.HONEY
                        hasSickAlert -> CraftTone.CORAL
                        else -> CraftTone.PAPER
                    },
                    fontSize = 11.sp,
                    minHeight = 38.dp
                ) {
                    vm.shopTab = id
                }
            }
        }

        // Quick-Jump Banner right after buying a fish
        val lastBought = vm.lastBoughtFishId?.let { bid -> st.fishes.find { it.id == bid } }
        if (lastBought != null && normalizedTab == "FISH") {
            val destLabel = if (lastBought.tankId == "soliter_rack") "Soliter" else "Aquascape"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF103B25))
                    .border(1.2.dp, StudioColors.Leaf, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("✓ ${lastBought.name} masuk ke $destLabel", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBBF7D0), modifier = Modifier.weight(1f))
                CraftButton("Lihat Detail", tone = CraftTone.LEAF, fontSize = 10.5.sp, minHeight = 34.dp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)) {
                    vm.inspectFishAndSwitchTank(lastBought)
                }
            }
        }

        if (normalizedTab == "FISH") {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                for ((af, lbl) in listOf("ALL" to "Semua", "READY" to "Siap Beli", "WILD" to "Wild (Ekspedisi)", "LOCKED" to "Terkunci")) {
                    CraftButton(lbl, tone = if (vm.shopAvailFilter == af) CraftTone.LEAF else CraftTone.PAPER, fontSize = 10.sp, minHeight = 34.dp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)) {
                        vm.shopAvailFilter = af
                    }
                }
            }
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                for (g in SpeciesCatalog.SPECIES_GROUPS) {
                    CraftButton(g.label, tone = if (vm.shopGroupFilter == g.id) CraftTone.HONEY else CraftTone.PAPER, fontSize = 10.sp, minHeight = 34.dp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)) {
                        vm.shopGroupFilter = g.id
                    }
                }
                for ((rf, lbl) in listOf("RARE_PLUS" to "Rare+", "EPIC_PLUS" to "Epic+", "LEGENDARY" to "Legendary")) {
                    CraftButton(lbl, tone = if (vm.shopRarityFilter == rf) CraftTone.SKY else CraftTone.PAPER, fontSize = 10.sp, minHeight = 34.dp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)) {
                        vm.shopRarityFilter = if (vm.shopRarityFilter == rf) "ALL" else rf
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (normalizedTab) {
                "MEDS" -> {
                    item {
                        Text("Pakan Harian (+5 Porsi)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.Honey)
                    }
                    items(GameSimulation.FOOD_SPECS.values.toList(), key = { it.id }) { spec ->
                        val stock = st.foodStock[spec.id] ?: 0
                        CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text("${spec.label} (+5 porsi · Stok: $stock)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Kenyang +${spec.hungerGain.toInt()} · Sehat +${spec.heal.toInt()} · Warna +${spec.colorBoost.toInt()}", fontSize = 11.sp, color = StudioColors.Muted)
                                }
                                CraftButton("Beli ${spec.cost}K", tone = CraftTone.LEAF, fontSize = 11.sp, minHeight = 42.dp) {
                                    vm.runAndToast({ vm.sim.buyFood(spec.id, 5) }, "coin")
                                }
                            }
                        }
                    }
                    item {
                        Text("Obat Karantina Patogen", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.Sky)
                    }
                    items(ShopCatalog.MEDICINE_ITEMS, key = { it.id }) { med ->
                        val stock = st.medStock[med.id] ?: 0
                        val needCnt = sickNeedCounts[med.id] ?: 0
                        CraftCard(
                            bgColor = if (needCnt > 0) Color(0xFF33141E) else StudioColors.Paper,
                            borderColor = if (needCnt > 0) StudioColors.Coral else StudioColors.GlassBorder,
                            contentPadding = PaddingValues(10.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("${med.name} (Stok: $stock)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        if (needCnt > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(StudioColors.Coral)
                                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                                            ) {
                                                Text("Butuh $needCnt ikan!", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                            }
                                        }
                                    }
                                    Text(med.desc, fontSize = 11.sp, color = StudioColors.Muted)
                                }
                                CraftButton("Beli ${med.price}K", tone = if (needCnt > 0) CraftTone.HONEY else CraftTone.SKY, fontSize = 11.sp, minHeight = 42.dp) {
                                    vm.runAndToast({ vm.sim.buyMedicine(med.id) }, "coin")
                                }
                            }
                        }
                    }
                    item {
                        Text("Bio-Lab & Genetika", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFD8B4FE))
                    }
                    item {
                        CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text("Katalis Bio-Lab (Stok: ${st.labCatalystStock})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Melipatgandakan peluang mutasi nyata & 6 varian fiksi saat breeding.", fontSize = 11.sp, color = StudioColors.Muted)
                                }
                                CraftButton("Beli 180K", tone = CraftTone.HONEY, fontSize = 11.sp, minHeight = 42.dp) {
                                    vm.runAndToast({ vm.sim.buyCatalyst() }, "coin")
                                }
                            }
                        }
                    }
                }
                "ITEMS" -> {
                    items(ShopCatalog.SOLITER_ITEMS, key = { it.id }) { item ->
                        val isExpand = item.id == "soliter_rack_expand"
                        val owned = if (isExpand) st.soliterLevel >= item.maxQty else item.id in st.ownedItems
                        val countNote = if (isExpand) " (Lv.${st.soliterLevel}/${item.maxQty})" else ""
                        CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text("${item.name}$countNote", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("${item.desc} · [${item.effectLabel}]", fontSize = 11.sp, color = StudioColors.Muted)
                                }
                                CraftButton(if (owned) "Terpasang" else "Beli ${item.price}K", tone = if (owned) CraftTone.PAPER else CraftTone.HONEY, enabled = !owned, fontSize = 11.sp, minHeight = 42.dp) {
                                    vm.runAndToast({ vm.sim.buySoliterItem(item.id) }, "coin")
                                }
                            }
                        }
                    }
                }
                "PLANTS" -> {
                    items(ShopCatalog.AQUATIC_PLANTS, key = { it.id }) { plant ->
                        val owned = plant.id in st.ownedPlants
                        CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text("${plant.name} (${plant.sci})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("${plant.desc} · [${plant.effectLabel}]", fontSize = 11.sp, color = StudioColors.Muted)
                                }
                                CraftButton(if (owned) "Tumbuh" else "Beli ${plant.price}K", tone = if (owned) CraftTone.PAPER else CraftTone.LEAF, enabled = !owned, fontSize = 11.sp, minHeight = 42.dp) {
                                    vm.runAndToast({ vm.sim.buyAquaticPlant(plant.id) }, "coin")
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (filteredSpecies.isEmpty()) {
                        item {
                            CraftCard(bgColor = StudioColors.PaperSoft, contentPadding = PaddingValues(14.dp)) {
                                Text("Tidak ada spesies yang cocok dengan filter ini. Ubah filter di atas untuk melihat daftar lainnya.", fontSize = 12.sp, color = StudioColors.Muted)
                            }
                        }
                    }
                    items(filteredSpecies, key = { it.id }) { sp ->
                        val unlocked = vm.sim.isSpeciesUnlocked(sp)
                        val isWild = HabitatCatalog.isWildSpecies(sp)
                        val rarDef = SpeciesCatalog.getRarityDef(sp.rarity)
                        val rarAccent = parseHexColor(rarDef.colorHex)
                        val habInfo = if (isWild) HabitatCatalog.getHabitatInfo(sp.id) else null
                        val imgBmp = vm.getAssetImageBitmap("game/bettas/${sp.id}.png")
                        val ownedCnt = ownedSpeciesCounts[sp.id] ?: 0
                        val canAfford = st.betaUnlimitedCoins || st.coins >= sp.price

                        CraftCard(
                            bgColor = if (unlocked) StudioColors.Paper else StudioColors.PaperSoft,
                            contentPadding = PaddingValues(9.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(StudioColors.JarWaterMid),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (imgBmp != null) {
                                        Image(
                                            bitmap = imgBmp,
                                            contentDescription = sp.name,
                                            modifier = Modifier.fillMaxSize().padding(3.dp).alpha(if (unlocked) 1f else 0.55f),
                                            contentScale = ContentScale.Fit,
                                            colorFilter = if (unlocked) null else grayFilter
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(sp.name, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                        if (ownedCnt > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(Color(0xFF14532D))
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            ) {
                                                Text("Punya $ownedCnt", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF86EFAC))
                                            }
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(rarAccent.copy(alpha = 0.25f))
                                                .border(1.dp, rarAccent, RoundedCornerShape(5.dp))
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(rarDef.label, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                        Text("${sp.sci} · ${sp.origin}", fontSize = 9.5.sp, color = StudioColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    if (!unlocked) {
                                        Text(SpeciesCatalog.getSpeciesUnlockHint(sp), fontSize = 10.sp, color = StudioColors.Coral)
                                    }
                                }
                                if (unlocked) {
                                    CraftButton(
                                        "${sp.price}K",
                                        tone = if (canAfford) CraftTone.HONEY else CraftTone.PAPER,
                                        fontSize = 11.sp,
                                        minHeight = 42.dp
                                    ) {
                                        vm.buySpeciesFromShop(sp.id)
                                    }
                                } else if (isWild && habInfo != null) {
                                    CraftButton("Ekspedisi (${habInfo.diff.fee}K)", tone = CraftTone.CORAL, fontSize = 10.sp, minHeight = 42.dp) {
                                        vm.openExpeditionMap(sp.rarity)
                                    }
                                } else {
                                    CraftButton("Terkunci", tone = CraftTone.PAPER, enabled = false, fontSize = 10.sp, minHeight = 42.dp) {}
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MissionsModalBody(vm: GameViewModel) {
    val _tick = vm.uiTick
    val st = vm.state
    val chapters = vm.sim.getMissionChapterStatus()
    val activeCh = chapters.find { it.def.id.equals(vm.activeMissionChapter, ignoreCase = true) }
        ?: chapters.find { ch -> ch.unlocked && ch.claimedCount < ch.totalCount }
        ?: chapters.first()

    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Kontrak Harian Aktif", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        for (c in st.activeContracts) {
            val prog = vm.sim.getContractProgress(c)
            val ready = prog >= c.targetDelta
            val ratio = (prog.toFloat() / c.targetDelta.coerceAtLeast(1)).coerceIn(0f, 1f)
            CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(c.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("${c.desc} ($prog/${c.targetDelta})", fontSize = 11.sp, color = StudioColors.Muted)
                        ModalProgressBar(ratio, if (ready) StudioColors.Honey else StudioColors.Sky)
                    }
                    Spacer(Modifier.size(8.dp))
                    CraftButton(if (ready) "Klaim +${c.reward}K" else "$prog/${c.targetDelta}", tone = if (ready) CraftTone.HONEY else CraftTone.PAPER, enabled = ready, fontSize = 11.sp) {
                        vm.runAndToast({ vm.sim.claimContract(c.id) }, "coin")
                    }
                }
            }
        }

        Text("Karir Juragan (6 Bab)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (ch in chapters) {
                val claimableHere = ch.missions.count { m ->
                    ch.unlocked && m.id !in st.missionsClaimed && vm.sim.getMissionProgress(m) >= m.target
                }
                val isSelected = ch.def.id.equals(activeCh.def.id, ignoreCase = true)
                val statusTag = when {
                    !ch.unlocked -> " [Kunci]"
                    ch.claimedCount >= ch.totalCount -> " ✓"
                    claimableHere > 0 -> " •$claimableHere"
                    else -> ""
                }
                CraftButton(
                    "Bab ${ch.def.chapter}$statusTag",
                    tone = if (isSelected) CraftTone.HONEY else if (claimableHere > 0) CraftTone.LEAF else CraftTone.PAPER,
                    fontSize = 11.sp
                ) {
                    vm.activeMissionChapter = ch.def.id.uppercase()
                }
            }
        }

        // Active Chapter Details Card
        CraftCard(
            bgColor = if (activeCh.unlocked) StudioColors.Paper else StudioColors.PaperSoft,
            contentPadding = PaddingValues(11.dp)
        ) {
            Text(activeCh.def.title, fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(activeCh.def.subtitle, fontSize = 11.sp, color = StudioColors.Muted)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (activeCh.unlocked) "Progres Bab: ${activeCh.claimedCount}/${activeCh.totalCount}" else "Terkunci — selesaikan bab sebelumnya",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (activeCh.unlocked) StudioColors.Ink else StudioColors.Coral
                )
                CraftPill(bgColor = Color(0xFF422A08), borderColor = StudioColors.Honey) {
                    Text("Bonus Tuntas: +${activeCh.def.bonusReward}K", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StudioColors.Honey)
                }
            }
            Spacer(Modifier.height(5.dp))
            ModalProgressBar(activeCh.claimedCount.toFloat() / activeCh.totalCount.coerceAtLeast(1), StudioColors.Leaf)
            Spacer(Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                for (m in activeCh.missions) {
                    val claimed = m.id in st.missionsClaimed
                    val prog = vm.sim.getMissionProgress(m).coerceAtMost(m.target)
                    val ready = activeCh.unlocked && !claimed && prog >= m.target
                    CraftCard(bgColor = StudioColors.PaperCard, contentPadding = PaddingValues(9.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(m.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("${m.desc} ($prog/${m.target})", fontSize = 10.sp, color = StudioColors.Muted)
                                ModalProgressBar(prog.toFloat() / m.target.coerceAtLeast(1), if (claimed || ready) StudioColors.Leaf else StudioColors.Sky)
                            }
                            Spacer(Modifier.size(8.dp))
                            CraftButton(
                                when {
                                    claimed -> "Selesai"
                                    ready -> "Klaim +${m.reward}K"
                                    else -> "+${m.reward}K"
                                },
                                tone = if (ready) CraftTone.HONEY else CraftTone.PAPER,
                                enabled = ready,
                                fontSize = 10.sp,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                vm.runAndToast({ vm.sim.claimMission(m.id) }, "fanfare")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EncyclopediaModalBody(vm: GameViewModel) {
    val _tick = vm.uiTick
    val st = vm.state
    val grayFilter = remember { ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) }
    val filteredList = remember(vm.encyFilter) {
        if (vm.encyFilter == "MUTATIONS") emptyList()
        else SpeciesCatalog.SPECIES_LIST.filter { vm.encyFilter == "ALL" || it.group == vm.encyFilter }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Terbuka: ${st.unlockedSpecies.size}/${SpeciesCatalog.SPECIES_LIST.size} Spesies · Penemuan Mutasi/Fiksi: ${st.discoveredMutations.size}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (g in SpeciesCatalog.SPECIES_GROUPS) {
                CraftButton(g.label, tone = if (vm.encyFilter == g.id) CraftTone.HONEY else CraftTone.PAPER, fontSize = 10.sp, minHeight = 36.dp) {
                    vm.encyFilter = g.id
                }
            }
            CraftButton("Lab Mutasi & Fiksi (${GeneticsEngine.FICTIONAL_VARIANTS.size})", tone = if (vm.encyFilter == "MUTATIONS") CraftTone.HONEY else CraftTone.PAPER, fontSize = 10.sp, minHeight = 36.dp) {
                vm.encyFilter = "MUTATIONS"
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (vm.encyFilter == "MUTATIONS") {
                item {
                    Text("6 Varian Fiksi Ilmiah (Breeding Transgresif & Gacha)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                items(GeneticsEngine.FICTIONAL_VARIANTS, key = { it.id }) { fv ->
                    val found = fv.id in st.discoveredMutations
                    val previewStub = remember(fv.id) {
                        FishEntity(
                            id = "preview_${fv.id}",
                            name = fv.name,
                            speciesId = fv.baseSpriteId,
                            stage = "ADULT",
                            tail = fv.tail,
                            pri = fv.pri,
                            sec = fv.sec,
                            pat = fv.pat,
                            mutationId = fv.id,
                            isFictional = true,
                            isMutantColor = true,
                            isMutantTail = true,
                            rarity = "LEGENDARY"
                        )
                    }
                    val mutatedImg = remember(fv.id) { vm.getFishImageBitmap(previewStub) }
                    CraftCard(bgColor = if (found) Color(0xFF2D210B) else StudioColors.Paper, borderColor = if (found) StudioColors.Honey else StudioColors.GlassBorder, contentPadding = PaddingValues(9.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(62.dp).clip(RoundedCornerShape(8.dp)).background(StudioColors.JarWaterMid),
                                contentAlignment = Alignment.Center
                            ) {
                                if (mutatedImg != null) {
                                    Image(
                                        bitmap = mutatedImg,
                                        contentDescription = fv.name,
                                        modifier = Modifier.fillMaxSize().padding(3.dp).alpha(if (found) 1f else 0.72f),
                                        contentScale = ContentScale.Fit,
                                        colorFilter = if (found) null else grayFilter
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(fv.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(
                                        if (found) "TERUNGKAP" else "TERSEMBUNYI",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (found) StudioColors.Leaf else StudioColors.Coral
                                    )
                                }
                                Text(fv.sci, fontSize = 10.sp, color = StudioColors.Muted)
                                Text("Resep: ${fv.recipeHint}", fontSize = 10.sp, color = StudioColors.Ink)
                                Text(fv.scienceNote, fontSize = 10.sp, color = StudioColors.Muted)
                            }
                        }
                    }
                }
                item {
                    Text("Mutasi Warna & Ekor Nyata", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                items(GeneticsEngine.MUTANT_COLOR_DEFS.values.toList(), key = { "col_${it.id}" }) { c ->
                    CraftCard(bgColor = StudioColors.PaperSoft, contentPadding = PaddingValues(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Kromatofora: ${c.label}", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            Box(modifier = Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).background(parseHexColor(c.hex)).border(1.dp, StudioColors.WoodDark, RoundedCornerShape(4.dp)))
                        }
                    }
                }
                items(GeneticsEngine.MUTANT_TAIL_DEFS.values.toList(), key = { "tail_${it.id}" }) { t ->
                    CraftCard(bgColor = StudioColors.PaperSoft, contentPadding = PaddingValues(8.dp)) {
                        Text("Morfologi Ekor: ${t.label} (Bonus Kontes +${t.contestBonus} · Lebar ${(t.spread * 100).roundToInt()}%)", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                    }
                }
            } else {
                items(filteredList, key = { it.id }) { sp ->
                    val unlocked = vm.sim.isSpeciesUnlocked(sp)
                    val imgBmp = vm.getAssetImageBitmap("game/bettas/${sp.id}.png")
                    val rarDef = SpeciesCatalog.getRarityDef(sp.rarity)
                    CraftCard(bgColor = if (unlocked) StudioColors.Paper else StudioColors.PaperSoft, contentPadding = PaddingValues(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(54.dp).clip(RoundedCornerShape(8.dp)).background(StudioColors.JarWaterMid)) {
                                if (imgBmp != null) {
                                    Image(
                                        bitmap = imgBmp,
                                        contentDescription = sp.name,
                                        modifier = Modifier.fillMaxSize().padding(2.dp).alpha(if (unlocked) 1f else 0.55f),
                                        contentScale = ContentScale.Fit,
                                        colorFilter = if (unlocked) null else grayFilter
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sp.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("${sp.sci} · ${sp.origin}", fontSize = 10.sp, color = StudioColors.Muted)
                                Text(
                                    if (unlocked) "${rarDef.label} · Irid ${(sp.irid * 100).roundToInt()}% · Terbuka" else SpeciesCatalog.getSpeciesUnlockHint(sp),
                                    fontSize = 10.sp,
                                    color = if (unlocked) Color(0xFF4ADE80) else StudioColors.Coral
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
private fun IbcPillarSummary(eval: GradeEvaluation, isNonAdult: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Grade ${eval.grade} · Skor ${eval.score}/100 (${eval.gradeDef.label})",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = parseHexColor(eval.gradeDef.colorHex)
            )
            if (isNonAdult) {
                CraftPill(bgColor = Color(0xFF2E1065), borderColor = Color(0xFFA78BFA)) {
                    Text("Potensi Dewasa: ${eval.potentialAdultGrade} (~${eval.potentialAdultScore})", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDDD6FE))
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for ((lbl, v) in listOf(
                "Form" to eval.pillars.form,
                "Sirip" to eval.pillars.finnage,
                "Warna" to eval.pillars.color,
                "Mental" to eval.pillars.deportment
            )) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(StudioColors.PaperSoft)
                        .border(1.dp, StudioColors.WoodMid.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                        .padding(6.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(lbl, fontSize = 10.sp, color = StudioColors.Muted)
                        Text("${v.roundToInt()}/25", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.Ink)
                        ModalProgressBar(v / 25f, StudioColors.Leaf)
                    }
                }
            }
        }
        if (eval.dqReasons.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF4C0F1D))
                    .border(1.dp, StudioColors.Coral, RoundedCornerShape(8.dp))
                    .padding(7.dp)
            ) {
                Text("Diskualifikasi Juri (DQ): ${eval.dqReasons.joinToString("; ")}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFDA4AF))
            }
        }
        if (eval.faults.isNotEmpty()) {
            Text("Catatan Audit Juri: ${eval.faults.joinToString(" · ")}", fontSize = 11.sp, color = StudioColors.Muted)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppraisalModalBody(vm: GameViewModel) {
    val _tick = vm.uiTick
    val fish = vm.state.fishes.find { it.id == vm.appraisalFishId } ?: vm.selectedFish() ?: return
    val valRes = GradingEngine.getFishValuationBreakdown(fish)
    val eval = valRes.evalRes ?: GradingEngine.evaluateFishGrade(fish)
    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(fish.name, fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        IbcPillarSummary(eval, isNonAdult = fish.stage != "ADULT")

        // IBCA Contest Tier Readiness Chips
        Text("Kesiapan Kelas Kontes IBCA", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (tier in GradingEngine.CONTEST_TIERS.values) {
                val elig = GradingEngine.checkContestEligibility(fish, tier.id)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (elig.eligible) Color(0xFF14532D) else StudioColors.PaperSoft)
                        .border(1.dp, if (elig.eligible) StudioColors.Leaf else StudioColors.GlassBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        "${tier.id}: ${if (elig.eligible) "SIAP" else "Min ${tier.minGrade}"}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (elig.eligible) Color(0xFF86EFAC) else StudioColors.Muted
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0E3F28))
                .border(1.5.dp, StudioColors.Leaf, RoundedCornerShape(10.dp))
                .padding(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Total Taksiran Pasar Adil", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFBBF7D0))
                Text("${valRes.finalPrice} Koin", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = StudioColors.Honey)
            }
        }

        CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(9.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                for (r in valRes.reasons) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(r.label, fontSize = 11.sp, color = StudioColors.Muted, modifier = Modifier.weight(1f))
                        Text(r.value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink)
                    }
                }
            }
        }
    }
}

@Composable
private fun ContestModalBody(vm: GameViewModel) {
    val _tick = vm.uiTick
    val fish = vm.selectedFish() ?: return
    val eval = GradingEngine.evaluateFishGrade(fish)
    val div = GradingEngine.getContestDivision(fish)
    var lastReport by remember { mutableStateOf<ContestReport?>(null) }

    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("${fish.name} · ${div.label}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        IbcPillarSummary(eval, isNonAdult = fish.stage != "ADULT")

        for (tier in GradingEngine.CONTEST_TIERS.values) {
            val elig = GradingEngine.checkContestEligibility(fish, tier.id)
            val runnerUpPrize = (tier.reward * 0.45f).roundToInt()
            CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${tier.label} · Min. Grade ${tier.minGrade} (${tier.minScore}+)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Biaya ${tier.fee}K · Juara #1: ${tier.reward}K · #2: ${runnerUpPrize}K", fontSize = 11.sp, color = StudioColors.Leaf, fontWeight = FontWeight.SemiBold)
                        if (!elig.eligible) {
                            Text(elig.reasons.firstOrNull() ?: "", fontSize = 10.sp, color = StudioColors.Coral)
                        }
                    }
                    CraftButton("Daftar", tone = if (elig.eligible) CraftTone.HONEY else CraftTone.PAPER, enabled = elig.eligible, fontSize = 11.sp) {
                        lastReport = vm.runContestAndReport(fish, tier.id)
                    }
                }
            }
        }

        lastReport?.takeIf { it.ok }?.let { rep ->
            CraftCard(bgColor = Color(0xFF2B2009), borderColor = StudioColors.Honey, contentPadding = PaddingValues(10.dp)) {
                Text("${rep.podiumLabel} — Skor ${rep.playerScore} (${rep.grade})", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = StudioColors.Honey)
                Text(rep.judgeNote, fontSize = 11.sp, color = StudioColors.Ink)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for ((idx, c) in rep.contestants.withIndex()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (c.isPlayer) Color(0xFF14532D) else StudioColors.PaperCard)
                                .border(1.dp, if (c.isPlayer) StudioColors.Leaf else StudioColors.GlassBorder, RoundedCornerShape(7.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "#${idx + 1} ${c.name} (${c.handler})${if (c.isPlayer) " [ANDA]" else ""}",
                                fontSize = 11.sp,
                                fontWeight = if (c.isPlayer) FontWeight.ExtraBold else FontWeight.Medium,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text("${c.score} [${c.grade}]", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickPairModalBody(vm: GameViewModel) {
    val _tick = vm.uiTick
    val adults = vm.state.fishes.filter { it.stage == "ADULT" && it.disease == null }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Pilih 1 Jantan + 1 Betina dewasa sehat untuk dipindahkan ke Tank Breeding:", fontSize = 12.sp, color = StudioColors.Muted)
        if (adults.isEmpty()) {
            Text("Belum ada cupang dewasa sehat tersedia.", fontSize = 12.sp, color = StudioColors.Honey, fontWeight = FontWeight.Bold)
        }
        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(adults, key = { it.id }) { f ->
                val eval = GradingEngine.evaluateFishGrade(f)
                val imgBmp = vm.getFishImageBitmap(f)
                CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)).background(StudioColors.JarWaterMid)) {
                            if (imgBmp != null) Image(bitmap = imgBmp, contentDescription = f.name, modifier = Modifier.fillMaxSize().padding(2.dp), contentScale = ContentScale.Fit)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            val locLabel = when (f.tankId) {
                                "soliter_rack" -> "Soliter"
                                "display_tank" -> "Aquascape"
                                "breeding_tank" -> "Breeding"
                                "sell_tank" -> "Kios"
                                else -> f.tankId
                            }
                            Text("${f.name} (${if (f.sex == "MALE") "Jantan" else "Betina"})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Grade ${eval.grade} (${eval.score}) · Di $locLabel", fontSize = 10.sp, color = StudioColors.Muted)
                        }
                        CraftButton(if (f.tankId == "breeding_tank") "Di Breeding" else "Masukkan", tone = CraftTone.HONEY, enabled = f.tankId != "breeding_tank", fontSize = 11.sp, minHeight = 40.dp) {
                            vm.runAndToast({ vm.sim.moveFish(f, "breeding_tank") }, "click")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BreedingPredictModalBody(vm: GameViewModel) {
    val _tick = vm.uiTick
    val st = vm.state
    val res = vm.sim.getBreedingPrediction()
    if (res == null) {
        Text("Masukkan 1 Jantan + 1 Betina dewasa di Tank Breeding terlebih dulu.", fontSize = 12.sp)
        return
    }
    val (male, female, pred) = res
    val mBmp = vm.getFishImageBitmap(male)
    val fBmp = vm.getFishImageBitmap(female)
    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((parent, bmp, role) in listOf(Triple(male, mBmp, "Jantan"), Triple(female, fBmp, "Betina"))) {
                CraftCard(modifier = Modifier.weight(1f), bgColor = StudioColors.Paper, contentPadding = PaddingValues(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(7.dp)).background(StudioColors.JarWaterMid)) {
                            if (bmp != null) Image(bitmap = bmp, contentDescription = parent.name, modifier = Modifier.fillMaxSize().padding(2.dp), contentScale = ContentScale.Fit)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(role, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = StudioColors.Sky)
                            Text(parent.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(GeneticsEngine.formatGenotype(parent.genome), fontSize = 9.sp, color = StudioColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
        Text(pred.compatibilityLabel, fontSize = 12.sp, color = StudioColors.Sky, fontWeight = FontWeight.Bold)
        Text(pred.gradeInheritance.label, fontSize = 11.sp, color = Color(0xFF4ADE80), fontWeight = FontWeight.SemiBold)

        CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(9.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Prediksi Segregasi Mendelian F1", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("Lokus Iridesen (Bl): Turquoise ${pred.pTurq}% · Royal Blue ${pred.pRoyal}% · Steel Blue ${pred.pSteel}%", fontSize = 11.sp)
                Text("Lokus Sirip: Crowntail ${pred.pCrown}% · Halfsun ${pred.pHalfsun}% · Doubletail ${pred.pDoubletail}% · Dumbo ${pred.pDumbo}%", fontSize = 11.sp)
                Text("Peluang Mutasi Nyata: ${pred.mutPct}% · Gacha Fiksi: ${pred.fictionalPct}% (Maks ${SpeciesCatalog.getRarityDef(pred.maxPotentialRarity).label})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD8B4FE))
            }
        }

        if (pred.potentialFictionals.isNotEmpty()) {
            Text("Kandidat Varian Fiksi Aktif:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            for (fv in pred.potentialFictionals) {
                Text("• ${fv.name}: ${fv.recipeHint}", fontSize = 10.sp, color = StudioColors.Muted)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Gunakan Katalis Bio-Lab (Stok ${st.labCatalystStock})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Switch(checked = st.useLabCatalyst && st.labCatalystStock > 0, enabled = st.labCatalystStock > 0, onCheckedChange = {
                st.useLabCatalyst = it
                vm.notifyUiChanged()
            })
        }
    }
}

@Composable
private fun StockEtalaseModalBody(vm: GameViewModel) {
    val _tick = vm.uiTick
    val candidates = vm.state.fishes.filter { it.tankId != "sell_tank" }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (candidates.isEmpty()) {
            Text("Semua cupangmu sudah dipajang di Kios Etalase.", fontSize = 12.sp, color = StudioColors.Honey, fontWeight = FontWeight.Bold)
        }
        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(candidates, key = { it.id }) { f ->
                val eval = GradingEngine.evaluateFishGrade(f)
                val valPrice = GameSimulation.computeSellPrice(f)
                val imgBmp = vm.getFishImageBitmap(f)
                CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)).background(StudioColors.JarWaterMid)) {
                            if (imgBmp != null) Image(bitmap = imgBmp, contentDescription = f.name, modifier = Modifier.fillMaxSize().padding(2.dp), contentScale = ContentScale.Fit)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${f.name} (Grade ${eval.grade})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Taksiran ~${valPrice}K · ${f.stage}", fontSize = 10.sp, color = StudioColors.Muted)
                        }
                        CraftButton("Ke Kios", tone = CraftTone.LEAF, fontSize = 11.sp, minHeight = 40.dp) {
                            vm.runAndToast({ vm.sim.moveFish(f, "sell_tank") }, "click")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideModalBody() {
    val sections = listOf(
        "1. Perawatan Harian & Mental Flare" to "Setiap cupang memiliki selera pakan Favorit (+45% nutrisi, kurangi stres) & Kurang Suka. Berikan Ketapang untuk menjaga tannin air dan latih dengan Cermin untuk menaikkan Mental Flare menjelang Kontes IBCA.",
        "2. Ethologi Betta: Bubble-Nester vs Mouthbrooder" to "Spesies domestic splendens & kompleks coccina membangun sarang gelembung (Bubble-Nester); jantan merawat telur dan betina perlu diangkat agar tidak diserang. Kompleks unimaculata/pugnax mengeram telur di dalam mulut (Mouthbrooder) dengan pembengkakan bukal.",
        "3. Biosekuriti 4 Patogen & Karantina" to "Cupang wild berisiko membawa Fin Rot (obati Acriflavine), Ich/White Spot (Methylene Blue), Velvet (Anti-Velvet + ketapang), atau Dropsy (Antibiotik). Pindahkan ikan sakit ke Rak Soliter dengan Sekat agar tidak menulari tank lain!",
        "4. Penjurian 4 Pilar IBCA & Kontes" to "Penilaian resmi memakai 4 pilar (masing-masing maks 25 poin): Form/Proporsi, Sirip/Finnage, Warna/Kilau, dan Mental/Deportment. Grade C hingga S+ menentukan kelayakan Kelas Lokal, Regional, Nasional, dan Dunia.",
        "5. Ekspedisi 4 Bioma Nusantara" to "Jelajahi Rawa Gambut Sumatera, Sungai Hutan Borneo, Perairan Karst Sulawesi, dan Sawah/Kanal Tropis Jawa-Bali. Hindari lintah raksasa & ikan pengganggu dengan serok bambu untuk menangkap spesies Wild Betta!",
        "6. Genetika Mendelian & 6 Varian Fiksi" to "Lokus Iridesen BlBl (Steel), Blbl (Royal Blue), blbl (Turquoise) serta alel Ct (Crowntail), dt (Doubletail), ca/nr (Cambodian/Non-Red) diwariskan secara Mendelian. Aktifkan Katalis Bio-Lab saat pemijahan silang untuk peluang mutasi nyata & 6 varian Fiksi ultra-langka!"
    )
    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for ((heading, body) in sections) {
            CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(10.dp)) {
                Text(heading, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.Ink)
                Spacer(Modifier.height(3.dp))
                Text(body, fontSize = 11.sp, color = StudioColors.Muted)
            }
        }
    }
}

@Composable
private fun SettingsModalBody(vm: GameViewModel) {
    val _tick = vm.uiTick
    val st = vm.state
    var confirmReset by remember { mutableStateOf(false) }
    var tapCount by remember { mutableIntStateOf(0) }
    var lastTapMs by remember { mutableLongStateOf(0L) }

    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Efek Suara (SFX)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Switch(checked = st.soundEnabled, onCheckedChange = {
                st.soundEnabled = it
                vm.audio.enabled = it
                vm.requestSave()
                vm.notifyUiChanged()
            })
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Musik Latar (BGM)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Switch(checked = st.musicEnabled, onCheckedChange = {
                st.musicEnabled = it
                vm.audio.setMusicEnabledState(it)
                if (it) vm.syncSceneBgm()
                vm.requestSave()
                vm.notifyUiChanged()
            })
        }

        if (vm.superuserUnlocked) {
            CraftCard(bgColor = Color(0xFF2B2009), borderColor = StudioColors.Honey, contentPadding = PaddingValues(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Mode Superuser Terbuka", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    CraftButton("Sembunyikan", tone = CraftTone.PAPER, fontSize = 10.sp) {
                        vm.superuserUnlocked = false
                        tapCount = 0
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Unlock Semua 50 Spesies", fontSize = 12.sp)
                    Switch(checked = st.betaUnlockAll, onCheckedChange = {
                        st.betaUnlockAll = it
                        if (it) st.unlockedSpecies = SpeciesCatalog.SPECIES_LIST.map { s -> s.id }.toMutableList()
                        vm.requestSave()
                        vm.notifyUiChanged()
                    })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Koin Unlimited (∞)", fontSize = 12.sp)
                    Switch(checked = st.betaUnlimitedCoins, onCheckedChange = {
                        st.betaUnlimitedCoins = it
                        vm.requestSave()
                        vm.notifyUiChanged()
                    })
                }
            }
        }

        CraftButton(
            if (confirmReset) "Ketuk Sekali Lagi untuk Reset Save" else "Reset Save Game",
            tone = CraftTone.CORAL,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (!confirmReset) {
                confirmReset = true
                vm.showToast("Ketuk ulang untuk menghapus save progres.")
            } else {
                vm.resetNewGame()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(StudioColors.PaperSoft)
                .clickable {
                    if (vm.superuserUnlocked) return@clickable
                    val now = System.currentTimeMillis()
                    if (now - lastTapMs > 3500L) tapCount = 0
                    lastTapMs = now
                    tapCount++
                    val rem = 7 - tapCount
                    if (rem in 1..3) vm.showToast("Kurang $rem ketukan lagi untuk opsi pengembang...")
                    else if (tapCount >= 7) {
                        vm.superuserUnlocked = true
                        tapCount = 0
                        vm.audio.playSfx("coin")
                        vm.showToast("Opsi Superuser dibuka!")
                    }
                }
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (vm.superuserUnlocked) "Betta Studio 3D · v1.0.8 Native · Superuser Aktif"
                else "Betta Studio 3D · v1.0.8 Native · Rilis Produksi Offline",
                fontSize = 11.sp,
                color = StudioColors.Muted
            )
        }
    }
}

@Composable
private fun NewGameConfirmBody(vm: GameViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Apakah kamu yakin ingin menghapus progres saat ini dan memulai peternakan baru dari awal?", fontSize = 13.sp)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CraftButton("Batal", tone = CraftTone.PAPER, modifier = Modifier.weight(1f)) { vm.closeModal() }
            CraftButton("Ya, Mulai Baru", tone = CraftTone.CORAL, modifier = Modifier.weight(1f)) {
                vm.resetNewGame()
                vm.enterGame()
            }
        }
    }
}
