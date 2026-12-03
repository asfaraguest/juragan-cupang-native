package id.bict.juragancupang.ui.modals

import id.bict.juragancupang.domain.model.CurrencyFmt
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import id.bict.juragancupang.domain.catalog.HabitatCatalog
import id.bict.juragancupang.domain.catalog.ShopCatalog
import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.catalog.SpeciesDescriptions
import id.bict.juragancupang.domain.genetics.GeneticsEngine
import id.bict.juragancupang.domain.grading.GradeEvaluation
import id.bict.juragancupang.domain.grading.ContestEntry
import id.bict.juragancupang.domain.grading.GradingEngine
import id.bict.juragancupang.domain.grading.IbcPillars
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
import id.bict.juragancupang.ui.theme.MythicAuraSpriteBackdrop
import id.bict.juragancupang.ui.theme.OceanCircleMedallion
import id.bict.juragancupang.ui.theme.OceanSegmentTab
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
            .background(Color(0xA6071116))
            .safeDrawingPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        CraftCard(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
            bgColor = StudioColors.CatalogBg,
            borderColor = StudioColors.Brass,
            cornerRadius = 18.dp,
            elevationLip = 4.dp,
            contentPadding = PaddingValues(13.dp)
        ) {
            CompositionLocalProvider(LocalContentColor provides StudioColors.CatalogInk) {
                WoodPlankBar(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                    Text("Studio Dijeda", fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = StudioColors.Ink)
                    Box(modifier = Modifier.clip(RoundedCornerShape(7.dp)).background(StudioColors.Honey).padding(horizontal = 8.dp, vertical = 2.dp)) {
                        Text("JEDA", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.WoodDark)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(StudioColors.CatalogCard)
                        .border(1.dp, StudioColors.CatalogBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        StudioIcons.Coin(StudioColors.Honey, 15.dp)
                        Text(if (st.betaUnlimitedCoins) "∞" else CurrencyFmt.full(st.coins), fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.CatalogInk)
                    }
                    Text("${st.fishes.size} Cupang · ${st.trophies} Piala", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = StudioColors.CatalogMuted)
                }
                Spacer(Modifier.height(11.dp))
                CraftButton("Lanjutkan Bermain", tone = CraftTone.LEAF, fontSize = 14.sp, minHeight = 46.dp, modifier = Modifier.fillMaxWidth()) {
                    vm.audio.playSfx("click")
                    vm.resumeGame()
                }
                Spacer(Modifier.height(8.dp))
                CraftButton("Simpan Progres", tone = CraftTone.SKY, minHeight = 44.dp, modifier = Modifier.fillMaxWidth()) {
                    vm.audio.playSfx("coin")
                    vm.requestSave()
                    vm.showToast("Progres studio berhasil disimpan!")
                    vm.resumeGame()
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CraftButton("Pengaturan", tone = CraftTone.CATALOG, minHeight = 42.dp, modifier = Modifier.weight(1f)) {
                        vm.openModal(ActiveModal.SETTINGS)
                    }
                    CraftButton("Panduan", tone = CraftTone.CATALOG, minHeight = 42.dp, modifier = Modifier.weight(1f)) {
                        vm.openModal(ActiveModal.GUIDE)
                    }
                }
                Spacer(Modifier.height(8.dp))
                CraftButton("Simpan & Menu Utama", tone = CraftTone.CORAL, minHeight = 44.dp, modifier = Modifier.fillMaxWidth()) {
                    vm.audio.playSfx("click")
                    vm.showMenu()
                }
            }
        }
    }
}

@Composable
fun ModalContainer(vm: GameViewModel) {
    if (vm.activeModal == ActiveModal.NONE) return

    val title = when (vm.activeModal) {
        ActiveModal.SHOP -> "Toko Akuarium & Perlengkapan"
        ActiveModal.MISSIONS -> "Karir Juragan & Kontrak"
        ActiveModal.ENCYCLOPEDIA -> "Findex Spesies & Lab Mutasi"
        ActiveModal.APPRAISAL -> "Audit Grade IBC & Harga"
        ActiveModal.CONTEST -> "Arena Kontes IBCA"
        ActiveModal.QUICK_PAIR -> "Pilih Indukan Breeding"
        ActiveModal.BREEDING_PREDICT -> "Prediksi Genetika F1"
        ActiveModal.STOCK_ETALASE -> "Pajang ke Kios Etalase"
        ActiveModal.GUIDE -> "Buku Panduan Akuaris"
        ActiveModal.SETTINGS -> "Pengaturan Studio"
        ActiveModal.NEW_GAME_CONFIRM -> "Mulai Studio Baru?"
        ActiveModal.OFFLINE_REPORT -> "Laporan Studio Saat Ditinggal"
        ActiveModal.NONE -> ""
    }

    val isTallCatalog = vm.activeModal == ActiveModal.SHOP || vm.activeModal == ActiveModal.ENCYCLOPEDIA
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x7A041821))
            .clickable(onClick = { vm.closeModal() })
            .safeDrawingPadding()
            .padding(if (isTallCatalog) 10.dp else 14.dp),
        contentAlignment = Alignment.Center
    ) {
        CraftCard(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .heightIn(max = if (isTallCatalog) 720.dp else 640.dp)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
            bgColor = StudioColors.CatalogBg,
            borderColor = StudioColors.Brass,
            cornerRadius = 18.dp,
            elevationLip = 4.dp,
            contentPadding = PaddingValues(11.dp)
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
                    color = StudioColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                OceanCircleMedallion(
                    size = 34.dp,
                    onClick = {
                        vm.audio.playSfx("click")
                        vm.closeModal()
                    }
                ) {
                    StudioIcons.CloseX(StudioColors.Ink, 13.dp)
                }
            }
            Spacer(Modifier.height(9.dp))
            CompositionLocalProvider(LocalContentColor provides StudioColors.CatalogInk) {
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
                        ActiveModal.OFFLINE_REPORT -> OfflineReportModalBody(vm)
                        ActiveModal.NONE -> Unit
                    }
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
            .background(Color(0xFF1A100B))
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
        // Slim Wallet & Tank Occupancy Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(StudioColors.CatalogCard)
                .border(1.dp, StudioColors.CatalogBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                StudioIcons.Coin(StudioColors.Honey, 15.dp)
                Text(
                    if (st.betaUnlimitedCoins) "Saldo: ∞" else CurrencyFmt.full(st.coins),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = StudioColors.CatalogInk,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
            Text(
                "Soliter $solCnt/$solCap · Aquascape $dispCnt/$dispCap",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (solCnt >= solCap && dispCnt >= dispCap) StudioColors.Coral else StudioColors.SkyDark,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }

        val totalFood = st.foodStock.values.sum()
        if (!st.betaUnlimitedCoins && st.coins < GameSimulation.EMERGENCY_AID_THRESHOLD && totalFood <= 0) {
            CraftButton("Klaim Bantuan Darurat (+8 Pelet & +${CurrencyFmt.full(GameSimulation.EMERGENCY_AID_COINS)})", tone = CraftTone.HONEY, minHeight = 40.dp, modifier = Modifier.fillMaxWidth()) {
                vm.runAndToast({ vm.sim.claimEmergencyAid() }, "coin")
            }
        }

        // Clean Scrollable Segmented Store Categories
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(11.dp))
                .background(StudioColors.CatalogSoft)
                .border(1.dp, StudioColors.CatalogBorder.copy(alpha = 0.7f), RoundedCornerShape(11.dp))
                .horizontalScroll(rememberScrollState())
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for ((id, lbl) in listOf(
                "FISH" to "Cupang",
                "BLACKMARKET" to "Blindbox",
                "RESEARCH" to "Riset Lab",
                "MEDS" to if (totalSickFish > 0) "Obat ($totalSickFish!)" else "Pakan",
                "ITEMS" to "Alat",
                "PLANTS" to "Tanam",
                "MATES" to "Teman"
            )) {
                val active = normalizedTab == id
                val hasSickAlert = id == "MEDS" && totalSickFish > 0 && !active
                if (hasSickAlert) {
                    Box(
                        modifier = Modifier
                            .widthIn(min = 64.dp)
                            .height(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color(0xFF4A1822))
                            .border(1.dp, StudioColors.Coral, RoundedCornerShape(9.dp))
                            .clickable {
                                vm.audio.playSfx("click")
                                vm.shopTab = id
                            }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            lbl,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFFB4BE),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    OceanSegmentTab(
                        text = lbl,
                        active = active,
                        onClick = {
                            vm.audio.playSfx("click")
                            vm.shopTab = id
                        },
                        modifier = Modifier.widthIn(min = 64.dp),
                        fontSize = 10.5.sp
                    )
                }
            }
        }

        val lastBought = vm.lastBoughtFishId?.let { bid -> st.fishes.find { it.id == bid } }
        if (lastBought != null && normalizedTab == "FISH") {
            val destLabel = if (lastBought.tankId == "soliter_rack") "Soliter" else "Aquascape"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0B3B3A))
                    .border(1.dp, StudioColors.Leaf, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("✓ ${lastBought.name} masuk ke $destLabel", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF86EFAC), modifier = Modifier.weight(1f))
                CraftButton("Lihat Detail", tone = CraftTone.LEAF, fontSize = 10.5.sp, minHeight = 32.dp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                    vm.inspectFishAndSwitchTank(lastBought)
                }
            }
        }

        // Clean 4-Part Segmented Availability Bar + Explicit Group/Rarity Chips
        if (normalizedTab == "FISH") {
            val availOptions = listOf("ALL" to "Semua", "READY" to "Siap Beli", "WILD" to "Wild", "LOCKED" to "Terkunci")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(StudioColors.CatalogSoft)
                    .border(1.dp, StudioColors.CatalogBorder.copy(alpha = 0.65f), RoundedCornerShape(11.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for ((af, lbl) in availOptions) {
                    val sel = vm.shopAvailFilter == af
                    OceanSegmentTab(
                        text = lbl,
                        active = sel,
                        onClick = { vm.shopAvailFilter = af },
                        modifier = Modifier.weight(1f),
                        fontSize = 10.5.sp
                    )
                }
            }
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                for (g in SpeciesCatalog.SPECIES_GROUPS) {
                    val sel = vm.shopGroupFilter == g.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (sel) Brush.verticalGradient(listOf(StudioColors.CyanIce, StudioColors.OceanAccent))
                                else Brush.verticalGradient(listOf(Color(0xCC0A2E52), Color(0xEB041528)))
                            )
                            .border(
                                1.1.dp,
                                if (sel) Color(0xFFE0F2FE) else StudioColors.CatalogBorder,
                                RoundedCornerShape(999.dp)
                            )
                            .clickable { vm.shopGroupFilter = g.id }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            g.label,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (sel) StudioColors.WoodDark else StudioColors.CatalogInk
                        )
                    }
                }
                for ((rf, lbl) in listOf("RARE_PLUS" to "Rare+", "EPIC_PLUS" to "Epic+", "LEGENDARY" to "Legendary")) {
                    val sel = vm.shopRarityFilter == rf
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (sel) Brush.verticalGradient(listOf(StudioColors.Sky, StudioColors.SkyDark))
                                else Brush.verticalGradient(listOf(Color(0xCC0A2E52), Color(0xEB041528)))
                            )
                            .border(
                                1.1.dp,
                                if (sel) StudioColors.CyanIce else StudioColors.CatalogBorder,
                                RoundedCornerShape(999.dp)
                            )
                            .clickable { vm.shopRarityFilter = if (sel) "ALL" else rf }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(lbl, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = if (sel) Color.White else StudioColors.CatalogInk)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            when (normalizedTab) {
                "MEDS" -> {
                    item {
                        Text("Pakan Harian (+5 Porsi)", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = StudioColors.CatalogInk)
                    }
                    items(GameSimulation.FOOD_SPECS.values.toList(), key = { it.id }) { spec ->
                        val stock = st.foodStock[spec.id] ?: 0
                        CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text("${spec.label} (Stok: $stock)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.CatalogInk)
                                    Text("Kenyang +${spec.hungerGain.toInt()} · Sehat +${spec.heal.toInt()} · Warna +${spec.colorBoost.toInt()}", fontSize = 11.sp, color = StudioColors.CatalogMuted)
                                }
                                CraftButton("Beli ${CurrencyFmt.compact(spec.cost)}", tone = CraftTone.LEAF, fontSize = 11.sp, minHeight = 40.dp) {
                                    vm.runAndToast({ vm.sim.buyFood(spec.id, 5) }, "coin")
                                }
                            }
                        }
                    }
                    item {
                        Text("Obat Karantina Patogen", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = StudioColors.CatalogInk)
                    }
                    items(ShopCatalog.MEDICINE_ITEMS, key = { it.id }) { med ->
                        val stock = st.medStock[med.id] ?: 0
                        val needCnt = sickNeedCounts[med.id] ?: 0
                        CraftCard(
                            bgColor = if (needCnt > 0) Color(0xFF4A1822) else StudioColors.CatalogCard,
                            borderColor = if (needCnt > 0) StudioColors.Coral else StudioColors.CatalogBorder,
                            contentPadding = PaddingValues(10.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("${med.name} (Stok: $stock)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.CatalogInk)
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
                                    Text(med.desc, fontSize = 11.sp, color = StudioColors.CatalogMuted)
                                }
                                CraftButton("Beli ${CurrencyFmt.compact(med.price)}", tone = if (needCnt > 0) CraftTone.HONEY else CraftTone.SKY, fontSize = 11.sp, minHeight = 40.dp) {
                                    vm.runAndToast({ vm.sim.buyMedicine(med.id) }, "coin")
                                }
                            }
                        }
                    }
                    item {
                        Text("Bio-Lab & Genetika", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = StudioColors.CatalogInk)
                    }
                    item {
                        CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text("Katalis Bio-Lab (Stok: ${st.labCatalystStock})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.CatalogInk)
                                    Text("Melipatgandakan peluang mutasi nyata & 6 varian fiksi saat breeding.", fontSize = 11.sp, color = StudioColors.CatalogMuted)
                                }
                                CraftButton("Beli ${CurrencyFmt.compact(GameSimulation.CATALYST_COST)}", tone = CraftTone.HONEY, fontSize = 11.sp, minHeight = 40.dp) {
                                    vm.runAndToast({ vm.sim.buyCatalyst() }, "coin")
                                }
                            }
                        }
                    }
                }
                "BLACKMARKET" -> {
                    item {
                        CraftCard(bgColor = Color(0xFF0A2036), borderColor = Color(0xFFC084FC), contentPadding = PaddingValues(10.dp)) {
                            Text(
                                "Blindbox Pasar Gelap (Gacha Bertingkat)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = Color(0xFFE9D5FF)
                            )
                            Text(
                                "Kotak misteri berisiko tinggi & mahal dengan peluang mencetak burayak Legendary hingga Mitos (tahap FRY) dan sifat genetik acak!",
                                fontSize = 11.sp,
                                color = StudioColors.CatalogMuted
                            )
                        }
                    }
                    items(ShopCatalog.BLACKMARKET_BOXES, key = { it.id }) { box ->
                        val canAfford = vm.sim.hasCoins(box.price)
                        CraftCard(bgColor = StudioColors.CatalogCard, borderColor = Color(0x99A855F7), contentPadding = PaddingValues(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("${box.name} [${box.tag}]", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.CatalogInk)
                                    Text(box.desc, fontSize = 10.5.sp, color = StudioColors.CatalogMuted)
                                    Text(box.oddsHint, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StudioColors.CyanIce)
                                }
                                CraftButton("Beli ${CurrencyFmt.compact(box.price)}", tone = if (canAfford) CraftTone.HONEY else CraftTone.CATALOG, fontSize = 11.sp, minHeight = 40.dp) {
                                    vm.runAndToast({ vm.sim.buyBlackmarketBurayak(box.id) }, "fanfare")
                                }
                            }
                        }
                    }
                }
                "RESEARCH" -> {
                    item {
                        Text(
                            "Riset Teknologi Studio (Permanen Lv 1–3)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            color = StudioColors.CyanIce
                        )
                    }
                    items(ShopCatalog.RESEARCH_TOPICS, key = { it.id }) { topic ->
                        val lv = (st.researchLevels[topic.id] ?: 0).coerceIn(0, 3)
                        val maxed = lv >= 3
                        val nextCost = if (!maxed) topic.levelCosts[lv] else 0
                        val activeDesc = if (lv > 0) "Aktif Lv.$lv: ${topic.levelEffects[lv - 1]}" else "Belum diriset (Lv.0/3)"
                        val nextDesc = if (!maxed) "Lv.${lv + 1}: ${topic.levelEffects[lv]}" else "Teknologi maksimal tercapai"
                        CraftCard(bgColor = StudioColors.CatalogCard, borderColor = if (maxed) StudioColors.Leaf else StudioColors.CatalogBorder, contentPadding = PaddingValues(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("${topic.name} (Lv.$lv/3)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.CatalogInk)
                                    Text(topic.desc, fontSize = 10.5.sp, color = StudioColors.CatalogMuted)
                                    Text(activeDesc, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = if (lv > 0) StudioColors.Leaf else StudioColors.CatalogMuted)
                                    if (!maxed) {
                                        Text(nextDesc, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StudioColors.CyanIce)
                                    }
                                }
                                CraftButton(
                                    if (maxed) "Maks" else "Riset ${CurrencyFmt.compact(nextCost)}",
                                    tone = if (maxed) CraftTone.CATALOG else if (vm.sim.hasCoins(nextCost)) CraftTone.HONEY else CraftTone.CATALOG,
                                    enabled = !maxed,
                                    fontSize = 11.sp,
                                    minHeight = 40.dp
                                ) {
                                    vm.runAndToast({ vm.sim.upgradeResearch(topic.id) }, "fanfare")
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
                        CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text("${item.name}$countNote", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.CatalogInk)
                                    Text("${item.desc} · [${item.effectLabel}]", fontSize = 11.sp, color = StudioColors.CatalogMuted)
                                }
                                CraftButton(if (owned) "Terpasang" else "Beli ${CurrencyFmt.compact(item.price)}", tone = if (owned) CraftTone.CATALOG else CraftTone.HONEY, enabled = !owned, fontSize = 11.sp, minHeight = 40.dp) {
                                    vm.runAndToast({ vm.sim.buySoliterItem(item.id) }, "coin")
                                }
                            }
                        }
                    }
                }
                "PLANTS" -> {
                    items(ShopCatalog.AQUATIC_PLANTS, key = { it.id }) { plant ->
                        val owned = plant.id in st.ownedPlants
                        CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text("${plant.name} (${plant.sci})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.CatalogInk)
                                    Text("${plant.desc} · [${plant.effectLabel}]", fontSize = 11.sp, color = StudioColors.CatalogMuted)
                                }
                                CraftButton(if (owned) "Tumbuh" else "Beli ${CurrencyFmt.compact(plant.price)}", tone = if (owned) CraftTone.CATALOG else CraftTone.LEAF, enabled = !owned, fontSize = 11.sp, minHeight = 40.dp) {
                                    vm.runAndToast({ vm.sim.buyAquaticPlant(plant.id) }, "coin")
                                }
                            }
                        }
                    }
                }
                "MATES" -> {
                    items(ShopCatalog.TANK_MATES, key = { it.id }) { mate ->
                        val ownedQty = st.ownedTankMates[mate.id] ?: 0
                        val maxed = ownedQty >= mate.maxQty
                        val thumbPath = when (mate.id) {
                            "mate_nerite" -> "game/tankmates/mate_nerite_crawl.png"
                            "mate_rcs" -> "game/tankmates/mate_rcs_walk.png"
                            "mate_amano" -> "game/tankmates/mate_amano_idle.png"
                            "mate_oto" -> "game/tankmates/mate_oto_idle.png"
                            else -> "game/tankmates/mate_cory_idle.png"
                        }
                        val thumbBmp = vm.getAssetImageBitmap(thumbPath)
                        CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Brush.verticalGradient(listOf(StudioColors.JarLightTop, StudioColors.JarLightBot)))
                                        .border(1.dp, StudioColors.CatalogBorder, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (thumbBmp != null) {
                                        Image(bitmap = thumbBmp, contentDescription = mate.name, modifier = Modifier.fillMaxSize().padding(4.dp), contentScale = ContentScale.Fit)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("${mate.name} ($ownedQty/${mate.maxQty})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.CatalogInk)
                                    Text("${mate.category} · ${mate.desc}", fontSize = 10.5.sp, color = StudioColors.CatalogMuted)
                                    Text(mate.effectLabel, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = StudioColors.Sky)
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.End) {
                                    CraftButton(
                                        text = if (maxed) "Penuh" else "Beli ${CurrencyFmt.compact(mate.price)}",
                                        tone = if (maxed) CraftTone.CATALOG else CraftTone.HONEY,
                                        enabled = !maxed,
                                        fontSize = 11.sp,
                                        minHeight = 38.dp
                                    ) {
                                        vm.runAndToast({ vm.sim.buyTankMate(mate.id) }, "coin")
                                    }
                                    if (ownedQty > 0) {
                                        val refund = maxOf(1, (mate.price * 0.65f).toInt())
                                        CraftButton(
                                            text = "Jual +${CurrencyFmt.compact(refund)}",
                                            tone = CraftTone.CORAL,
                                            fontSize = 10.5.sp,
                                            minHeight = 34.dp
                                        ) {
                                            vm.runAndToast({ vm.sim.sellTankMate(mate.id) }, "coin")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (filteredSpecies.isEmpty()) {
                        item {
                            CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(14.dp)) {
                                Text("Tidak ada spesies yang cocok dengan filter ini.", fontSize = 12.sp, color = StudioColors.CatalogMuted)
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
                            bgColor = if (unlocked) StudioColors.CatalogCard else StudioColors.CatalogSoft,
                            borderColor = StudioColors.CatalogBorder,
                            contentPadding = PaddingValues(9.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Brush.verticalGradient(listOf(StudioColors.JarLightTop, StudioColors.JarLightBot)))
                                        .border(1.dp, StudioColors.CatalogBorder, RoundedCornerShape(10.dp)),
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
                                        Text(sp.name, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = StudioColors.CatalogInk, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                        if (ownedCnt > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(Color(0xFF0B3B3A))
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
                                                .background(rarAccent.copy(alpha = 0.16f))
                                                .border(1.dp, rarAccent, RoundedCornerShape(5.dp))
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(rarDef.label, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.CatalogInk)
                                        }
                                        Text("${sp.sci} · ${sp.origin}", fontSize = 9.5.sp, color = StudioColors.CatalogMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    if (!unlocked) {
                                        Text(SpeciesCatalog.getSpeciesUnlockHint(sp), fontSize = 10.sp, color = StudioColors.CoralDark)
                                    }
                                }
                                if (unlocked) {
                                    CraftButton(
                                        CurrencyFmt.compact(sp.price),
                                        tone = if (canAfford) CraftTone.HONEY else CraftTone.CATALOG,
                                        fontSize = 11.sp,
                                        minHeight = 40.dp
                                    ) {
                                        vm.buySpeciesFromShop(sp.id)
                                    }
                                } else if (isWild && habInfo != null) {
                                    CraftButton("Ekspedisi ${CurrencyFmt.compact(habInfo.diff.fee)}", tone = CraftTone.CORAL, fontSize = 10.sp, minHeight = 40.dp) {
                                        vm.openExpeditionMap(sp.rarity)
                                    }
                                } else {
                                    CraftButton("Terkunci", tone = CraftTone.CATALOG, enabled = false, fontSize = 10.sp, minHeight = 40.dp) {}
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

    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text("Kontrak Harian", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = StudioColors.CatalogInk)
        for (c in st.activeContracts) {
            val prog = vm.sim.getContractProgress(c)
            val ready = prog >= c.targetDelta
            val ratio = (prog.toFloat() / c.targetDelta.coerceAtLeast(1)).coerceIn(0f, 1f)
            CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(c.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StudioColors.CatalogInk)
                        Text("${c.desc} ($prog/${c.targetDelta})", fontSize = 11.sp, color = StudioColors.CatalogMuted)
                        ModalProgressBar(ratio, if (ready) StudioColors.Honey else StudioColors.Sky)
                    }
                    Spacer(Modifier.size(8.dp))
                    CraftButton(if (ready) "Klaim +${CurrencyFmt.compact(c.reward)}" else "$prog/${c.targetDelta}", tone = if (ready) CraftTone.HONEY else CraftTone.CATALOG, enabled = ready, fontSize = 11.sp) {
                        vm.runAndToast({ vm.sim.claimContract(c.id) }, "coin")
                    }
                }
            }
        }

        Text("Karir Juragan (6 Bab)", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = StudioColors.CatalogInk)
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
                    tone = if (isSelected) CraftTone.HONEY else if (claimableHere > 0) CraftTone.LEAF else CraftTone.CATALOG,
                    fontSize = 11.sp
                ) {
                    vm.activeMissionChapter = ch.def.id.uppercase()
                }
            }
        }

        CraftCard(
            bgColor = if (activeCh.unlocked) StudioColors.CatalogCard else StudioColors.CatalogSoft,
            borderColor = StudioColors.CatalogBorder,
            contentPadding = PaddingValues(11.dp)
        ) {
            Text(activeCh.def.title, fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = StudioColors.CatalogInk)
            Text(activeCh.def.subtitle, fontSize = 11.sp, color = StudioColors.CatalogMuted)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (activeCh.unlocked) "Progres Bab: ${activeCh.claimedCount}/${activeCh.totalCount}" else "Terkunci — selesaikan bab sebelumnya",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (activeCh.unlocked) StudioColors.CatalogInk else Color(0xFFFFB4BE)
                )
                CraftPill(bgColor = Color(0xFF14344E), borderColor = StudioColors.Honey) {
                    Text("Bonus Tuntas: +${CurrencyFmt.full(activeCh.def.bonusReward)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StudioColors.Honey)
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
                    CraftCard(bgColor = StudioColors.CatalogBg, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(9.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(m.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StudioColors.CatalogInk)
                                Text("${m.desc} ($prog/${m.target})", fontSize = 10.sp, color = StudioColors.CatalogMuted)
                                ModalProgressBar(prog.toFloat() / m.target.coerceAtLeast(1), if (claimed || ready) StudioColors.Leaf else StudioColors.Sky)
                            }
                            Spacer(Modifier.size(8.dp))
                            CraftButton(
                                when {
                                    claimed -> "Selesai"
                                    ready -> "Klaim +${CurrencyFmt.compact(m.reward)}"
                                    else -> "+${CurrencyFmt.compact(m.reward)}"
                                },
                                tone = if (ready) CraftTone.HONEY else CraftTone.CATALOG,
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
    var expandedSpeciesId by remember { mutableStateOf<String?>(null) }
    val filteredList = remember(vm.encyFilter) {
        if (vm.encyFilter == "MUTATIONS" || vm.encyFilter == "BREEDING_TREE") emptyList()
        else SpeciesCatalog.SPECIES_LIST.filter { vm.encyFilter == "ALL" || it.group == vm.encyFilter }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Terbuka: ${st.unlockedSpecies.size}/${SpeciesCatalog.SPECIES_LIST.size} Spesies · Mutasi/Fiksi: ${st.discoveredMutations.size}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = StudioColors.CatalogInk
        )
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (g in SpeciesCatalog.SPECIES_GROUPS) {
                CraftButton(g.label, tone = if (vm.encyFilter == g.id) CraftTone.HONEY else CraftTone.CATALOG, fontSize = 10.sp, minHeight = 36.dp) {
                    vm.encyFilter = g.id
                }
            }
            CraftButton("Lab Mutasi (${GeneticsEngine.FICTIONAL_VARIANTS.size + GeneticsEngine.MYTHIC_VARIANTS.size})", tone = if (vm.encyFilter == "MUTATIONS") CraftTone.HONEY else CraftTone.CATALOG, fontSize = 10.sp, minHeight = 36.dp) {
                vm.encyFilter = "MUTATIONS"
            }
            CraftButton("Pohon Kawin", tone = if (vm.encyFilter == "BREEDING_TREE") CraftTone.HONEY else CraftTone.CATALOG, fontSize = 10.sp, minHeight = 36.dp) {
                vm.encyFilter = "BREEDING_TREE"
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (vm.encyFilter == "BREEDING_TREE") {
                item {
                    CraftCard(bgColor = Color(0xFF0A2238), borderColor = StudioColors.CyanIce, contentPadding = PaddingValues(10.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Pohon Silsilah & Jalur Persilangan (Breeding Tree)", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = StudioColors.CyanIce)
                            Text("Ikuti cabang dari Indukan Dasar → Varian Fiksi → Mitos End-Game F4+ (Resonansi saat ini: ${st.stats.mythicPityCount}/30).", fontSize = 10.5.sp, color = StudioColors.CatalogMuted)
                        }
                    }
                }
                item {
                    Text("Cabang I: Indukan Dasar → 6 Varian Fiksi Ilmiah", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = StudioColors.Honey)
                }
                items(GeneticsEngine.FICTIONAL_VARIANTS, key = { "tree_${it.id}" }) { fv ->
                    val found = fv.id in st.discoveredMutations
                    val recipeLabel = when (fv.id) {
                        "fictional_seraphim" -> "Halfmoon / Rosetail × Crowntail / Halfsun / Doubletail"
                        "fictional_opaline" -> "Induk Cambodian (ca/ca) × Galur Non-Merah (nr)"
                        "fictional_ametis" -> "Galur Marble (Mb) × Iridescent Ungu/Amber"
                        "fictional_cyan_veil" -> "Wild Betta (Imbellis/Mahachai) × Domestic Longfin"
                        "fictional_trident" -> "Doubletail × Doubletail / Gen dt resesif ganda"
                        else -> "Wild B. imbellis × Splendens Longfin / Halfmoon"
                    }
                    CraftCard(bgColor = if (found) Color(0xFF0E2F44) else StudioColors.CatalogCard, borderColor = if (found) StudioColors.Honey else StudioColors.CatalogBorder, contentPadding = PaddingValues(8.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("├─ ${fv.name}", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = StudioColors.CatalogInk)
                                Text(if (found) "TERUNGKAP" else "TERKUNCI", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = if (found) StudioColors.Leaf else StudioColors.CatalogMuted)
                            }
                            Text("│   Syarat Induk: $recipeLabel", fontSize = 10.sp, color = StudioColors.CyanIce)
                        }
                    }
                }
                item {
                    Text("Cabang II: Galur Legendary F4+ → 3 Mitos End-Game", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = Color(0xFF22D3EE))
                }
                items(GeneticsEngine.MYTHIC_VARIANTS, key = { "tree_${it.id}" }) { mv ->
                    val found = mv.id in st.discoveredMutations
                    CraftCard(bgColor = if (found) Color(0xFF0B3554) else StudioColors.CatalogCard, borderColor = if (found) Color(0xFF22D3EE) else StudioColors.CatalogBorder, contentPadding = PaddingValues(8.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("└─ ${mv.name}", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = StudioColors.CatalogInk)
                                Text(if (found) "MITOS AKTIF" else "F4+ · Air ≥90%", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = if (found) Color(0xFF22D3EE) else StudioColors.Honey)
                            }
                            Text("    Jalur Induk: ${mv.recipeHint}", fontSize = 10.sp, color = StudioColors.CatalogMuted)
                        }
                    }
                }
                val studioPedigrees = st.fishes.filter { it.generation >= 2 || it.parentMaleName != null }
                    .sortedByDescending { it.generation }
                item {
                    Text("Silsilah Galur Studio Saya (${studioPedigrees.size} Anakan)", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = StudioColors.CatalogInk)
                }
                if (studioPedigrees.isEmpty()) {
                    item {
                        Text("Belum ada anakan hasil breeding di studio. Kawinkan 1 Jantan + 1 Betina dewasa untuk membangun silsilah F2–F4+.", fontSize = 10.5.sp, color = StudioColors.CatalogMuted)
                    }
                } else {
                    items(studioPedigrees, key = { "ped_${it.id}" }) { pf ->
                        val eval = GradingEngine.evaluateFishGrade(pf)
                        val originTxt = GradingEngine.formatGeneticOrigin(pf.geneticQuality)
                        CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(8.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${pf.name} (F${pf.generation})", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = StudioColors.CatalogInk)
                                    Text("Grade ${eval.grade}", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.Honey)
                                }
                                Text("Status: $originTxt", fontSize = 10.sp, color = StudioColors.CyanIce)
                                if (!pf.parentMaleName.isNullOrBlank() && !pf.parentFemaleName.isNullOrBlank()) {
                                    Text("Induk: ${pf.parentMaleName} × ${pf.parentFemaleName}", fontSize = 10.sp, color = StudioColors.CatalogMuted)
                                }
                            }
                        }
                    }
                }
            } else if (vm.encyFilter == "MUTATIONS") {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("3 Spesies Mitos End-Game (Armor Elemental)", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = Color(0xFF22D3EE))
                        Text("Resonansi Mitos (Pity Breeding): ${st.stats.mythicPityCount}/30 batch memenuhi syarat", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = StudioColors.CatalogMuted)
                    }
                }
                items(GeneticsEngine.MYTHIC_VARIANTS, key = { it.id }) { mv ->
                    val found = mv.id in st.discoveredMutations
                    val previewStub = remember(mv.id) {
                        FishEntity(
                            id = "preview_${mv.id}",
                            name = mv.name,
                            speciesId = mv.baseSpriteId,
                            stage = "ADULT",
                            tail = mv.tail,
                            pec = mv.pec,
                            pri = mv.pri,
                            sec = mv.sec,
                            pat = mv.pat,
                            mutationId = mv.id,
                            isFictional = true,
                            isMutantColor = true,
                            isMutantTail = true,
                            isMutantFin = true,
                            rarity = "MYTHIC",
                            customSpritePath = "game/bettas/${mv.id}.png",
                            customDepthPath = "game/bettas/${mv.id}_depth.png"
                        )
                    }
                    val mutatedImg = remember(mv.id) { vm.getFishImageBitmap(previewStub) }
                    CraftCard(bgColor = if (found) Color(0xFF0E2F44) else StudioColors.CatalogCard, borderColor = if (found) Color(0xFF22D3EE) else StudioColors.CatalogBorder, contentPadding = PaddingValues(9.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(60.dp).clip(RoundedCornerShape(9.dp)).background(Brush.verticalGradient(listOf(StudioColors.JarLightTop, StudioColors.JarLightBot))),
                                contentAlignment = Alignment.Center
                            ) {
                                MythicAuraSpriteBackdrop(
                                    mutationId = mv.id,
                                    loadAsset = vm::getAssetImageBitmap,
                                    alpha = if (found) 0.95f else 0.28f,
                                    animated = found
                                )
                                if (mutatedImg != null) {
                                    Image(
                                        bitmap = mutatedImg,
                                        contentDescription = mv.name,
                                        modifier = Modifier.fillMaxSize().padding(3.dp).alpha(if (found) 1f else 0.65f),
                                        contentScale = ContentScale.Fit,
                                        colorFilter = if (found) null else grayFilter
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(mv.name, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StudioColors.CatalogInk)
                                    Text(
                                        if (found) "MITOS TERUNGKAP" else "TERSEMBUNYI",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (found) Color(0xFF22D3EE) else Color(0xFFFFB4BE)
                                    )
                                }
                                Text(mv.sci, fontSize = 10.sp, color = StudioColors.CatalogMuted)
                                Text("Syarat: ${mv.recipeHint}", fontSize = 10.sp, color = StudioColors.CatalogInk)
                                Text(mv.scienceNote, fontSize = 10.sp, color = StudioColors.CatalogMuted)
                            }
                        }
                    }
                }
                item {
                    Text("6 Varian Fiksi Ilmiah (Breeding Transgresif & Gacha)", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = StudioColors.CatalogInk)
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
                    CraftCard(bgColor = if (found) Color(0xFF14344E) else StudioColors.CatalogCard, borderColor = if (found) StudioColors.Honey else StudioColors.CatalogBorder, contentPadding = PaddingValues(9.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(60.dp).clip(RoundedCornerShape(9.dp)).background(Brush.verticalGradient(listOf(StudioColors.JarLightTop, StudioColors.JarLightBot))),
                                contentAlignment = Alignment.Center
                            ) {
                                if (mutatedImg != null) {
                                    Image(
                                        bitmap = mutatedImg,
                                        contentDescription = fv.name,
                                        modifier = Modifier.fillMaxSize().padding(3.dp).alpha(if (found) 1f else 0.65f),
                                        contentScale = ContentScale.Fit,
                                        colorFilter = if (found) null else grayFilter
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(fv.name, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StudioColors.CatalogInk)
                                    Text(
                                        if (found) "TERUNGKAP" else "TERSEMBUNYI",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (found) Color(0xFF86EFAC) else Color(0xFFFFB4BE)
                                    )
                                }
                                Text(fv.sci, fontSize = 10.sp, color = StudioColors.CatalogMuted)
                                Text("Resep: ${fv.recipeHint}", fontSize = 10.sp, color = StudioColors.CatalogInk)
                                Text(fv.scienceNote, fontSize = 10.sp, color = StudioColors.CatalogMuted)
                            }
                        }
                    }
                }
                item {
                    Text("Mutasi Warna & Ekor Nyata", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = StudioColors.CatalogInk)
                }
                items(GeneticsEngine.MUTANT_COLOR_DEFS.values.toList(), key = { "col_${it.id}" }) { c ->
                    CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Kromatofora: ${c.label}", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = StudioColors.CatalogInk)
                            Box(modifier = Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).background(parseHexColor(c.hex)).border(1.dp, StudioColors.CatalogInk, RoundedCornerShape(4.dp)))
                        }
                    }
                }
                items(GeneticsEngine.MUTANT_TAIL_DEFS.values.toList(), key = { "tail_${it.id}" }) { t ->
                    CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(8.dp)) {
                        Text("Morfologi Ekor: ${t.label} (Bonus Kontes +${t.contestBonus} · Lebar ${(t.spread * 100).roundToInt()}%)", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = StudioColors.CatalogInk)
                    }
                }
            } else {
                items(filteredList, key = { it.id }) { sp ->
                    val unlocked = vm.sim.isSpeciesUnlocked(sp)
                    val imgBmp = vm.getAssetImageBitmap("game/bettas/${sp.id}.png")
                    val rarDef = SpeciesCatalog.getRarityDef(sp.rarity)
                    val rarAccent = parseHexColor(rarDef.colorHex)
                    val infoEntry = remember(sp.id) { SpeciesDescriptions.getInfo(sp) }
                    val isExpanded = expandedSpeciesId == sp.id
                    val tailLabel = SpeciesCatalog.TAILS[sp.tail]?.label ?: sp.tail
                    val breedLabel = if (sp.group == "WILD_MOUTHBROODER") "Mouthbrooder (Eram Mulut)" else "Bubble Nester (Sarang Busa)"

                    CraftCard(
                        modifier = Modifier.clickable {
                            vm.audio.playSfx("click")
                            expandedSpeciesId = if (isExpanded) null else sp.id
                        },
                        bgColor = if (unlocked) StudioColors.CatalogCard else StudioColors.CatalogSoft,
                        borderColor = if (isExpanded) StudioColors.Honey else StudioColors.CatalogBorder,
                        contentPadding = PaddingValues(9.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(56.dp).clip(RoundedCornerShape(9.dp)).background(Brush.verticalGradient(listOf(StudioColors.JarLightTop, StudioColors.JarLightBot)))) {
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
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(sp.name, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StudioColors.CatalogInk, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(rarAccent.copy(alpha = 0.22f))
                                            .border(1.dp, rarAccent, RoundedCornerShape(5.dp))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(rarDef.label, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.CatalogInk)
                                    }
                                }
                                Text("${sp.sci} · ${sp.origin}", fontSize = 10.sp, color = StudioColors.CatalogMuted)
                                Text(
                                    infoEntry.summary,
                                    fontSize = 10.sp,
                                    lineHeight = 13.5.sp,
                                    color = StudioColors.CatalogInk.copy(alpha = 0.92f),
                                    maxLines = if (isExpanded) 6 else 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    if (unlocked) "✓ Terbuka · Ketuk untuk ${if (isExpanded) "tutup" else "detail & tips"}" else "🔒 ${SpeciesCatalog.getSpeciesUnlockHint(sp)}",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (unlocked) Color(0xFF86EFAC) else Color(0xFFFFB4BE)
                                )
                            }
                        }

                        if (isExpanded) {
                            Spacer(Modifier.height(7.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(StudioColors.CatalogSoft)
                                    .border(1.dp, StudioColors.CatalogBorder, RoundedCornerShape(9.dp))
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Morfologi & Biologi", fontWeight = FontWeight.ExtraBold, fontSize = 10.5.sp, color = StudioColors.Honey)
                                Text(
                                    "• Ekor: $tailLabel  ·  Pijah: $breedLabel\n• Iridesen: ${(sp.irid * 100).roundToInt()}%  ·  Skala Tubuh: ${"%.2f".format(sp.bodyScale)}x  ·  Nilai Dasar: ${CurrencyFmt.full(sp.price)}",
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp,
                                    color = StudioColors.CatalogInk
                                )
                                Text("Tips Akuaris", fontWeight = FontWeight.ExtraBold, fontSize = 10.5.sp, color = StudioColors.Sky)
                                Text(infoEntry.careTip, fontSize = 10.sp, lineHeight = 14.sp, color = StudioColors.CatalogMuted)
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
                color = StudioColors.CatalogInk
            )
            if (isNonAdult) {
                CraftPill(bgColor = Color(0xFF33204A), borderColor = Color(0xFF8B5CF6)) {
                    Text("Potensi: ${eval.potentialAdultGrade} (~${eval.potentialAdultScore})", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD8B4FE))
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
                        .background(StudioColors.CatalogCard)
                        .border(1.dp, StudioColors.CatalogBorder, RoundedCornerShape(8.dp))
                        .padding(6.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(lbl, fontSize = 10.sp, color = StudioColors.CatalogMuted)
                        Text("${v.roundToInt()}/25", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.CatalogInk)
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
                    .background(Color(0xFF4A1822))
                    .border(1.dp, StudioColors.Coral, RoundedCornerShape(8.dp))
                    .padding(7.dp)
            ) {
                Text("Diskualifikasi Juri (DQ): ${eval.dqReasons.joinToString("; ")}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFB4BE))
            }
        }
        if (eval.faults.isNotEmpty()) {
            Text("Catatan Audit Juri: ${eval.faults.joinToString(" · ")}", fontSize = 11.sp, color = StudioColors.CatalogMuted)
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
        Text(fish.name, fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = StudioColors.CatalogInk)
        IbcPillarSummary(eval, isNonAdult = fish.stage != "ADULT")

        Text("Kesiapan Kelas Kontes IBCA", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StudioColors.CatalogInk)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (tier in GradingEngine.CONTEST_TIERS.values) {
                val elig = GradingEngine.checkContestEligibility(fish, tier.id)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (elig.eligible) Color(0xFF0B3B3A) else StudioColors.CatalogCard)
                        .border(1.dp, if (elig.eligible) StudioColors.Leaf else StudioColors.CatalogBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        "${tier.id}: ${if (elig.eligible) "SIAP" else "Min ${tier.minGrade}"}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (elig.eligible) Color(0xFF86EFAC) else StudioColors.CatalogMuted
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0B3B3A))
                .border(1.5.dp, StudioColors.Leaf, RoundedCornerShape(10.dp))
                .padding(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Total Taksiran Pasar Adil", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF86EFAC))
                Text(CurrencyFmt.full(valRes.finalPrice), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = StudioColors.Honey)
            }
        }

        CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(9.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                for (r in valRes.reasons) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(r.label, fontSize = 11.sp, color = StudioColors.CatalogMuted, modifier = Modifier.weight(1f))
                        Text(r.value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioColors.CatalogInk)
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
    var activeReport by remember { mutableStateOf<ContestReport?>(null) }
    var judgingStage by remember { mutableIntStateOf(0) } // 0=Form, 1=Sirip, 2=Warna, 3=Mental, 4=Podium
    var revealedForReport by remember { mutableStateOf<ContestReport?>(null) }

    LaunchedEffect(activeReport) {
        val rep = activeReport ?: return@LaunchedEffect
        judgingStage = 0
        for (stage in 1..4) {
            delay(1500L)
            if (activeReport == rep && judgingStage < stage) {
                judgingStage = stage
            }
        }
    }

    LaunchedEffect(judgingStage, activeReport) {
        val rep = activeReport
        if (rep != null && judgingStage >= 4 && revealedForReport != rep) {
            revealedForReport = rep
            vm.revealContestResult(rep)
        }
    }

    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val rep = activeReport
        if (rep == null || !rep.ok) {
            Text("${fish.name} · ${div.label}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioColors.CatalogInk)
            IbcPillarSummary(eval, isNonAdult = fish.stage != "ADULT")

            for (tier in GradingEngine.CONTEST_TIERS.values) {
                val elig = GradingEngine.checkContestEligibility(fish, tier.id)
                val runnerUpPrize = (tier.reward * 0.45f).roundToInt()
                CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${tier.label} · Min. Grade ${tier.minGrade} (${tier.minScore}+)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.CatalogInk)
                            Text("Biaya ${CurrencyFmt.compact(tier.fee)} · Juara #1: ${CurrencyFmt.compact(tier.reward)} · #2: ${CurrencyFmt.compact(runnerUpPrize)}", fontSize = 11.sp, color = StudioColors.LeafDark, fontWeight = FontWeight.SemiBold)
                            if (!elig.eligible) {
                                Text(elig.reasons.firstOrNull() ?: "", fontSize = 10.sp, color = StudioColors.CoralDark)
                            }
                        }
                        CraftButton("Daftar", tone = if (elig.eligible) CraftTone.HONEY else CraftTone.CATALOG, enabled = elig.eligible, fontSize = 11.sp) {
                            val res = vm.runContestAndReport(fish, tier.id, deferFeedback = true)
                            if (res.ok) {
                                activeReport = res
                                judgingStage = 0
                            }
                        }
                    }
                }
            }
        } else {
            val stageHeadline = when (judgingStage) {
                0 -> "Pilar 1/4 · Juri menilai Form & Proporsi..."
                1 -> "Pilar 2/4 · Juri memeriksa Simetri Sirip..."
                2 -> "Pilar 3/4 · Juri menilai Warna & Kilau..."
                3 -> "Pilar 4/4 · Juri menguji Mental & Flare..."
                else -> "HASIL PODIUM IBCA · ${rep.tier}"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stageHeadline,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp,
                    color = if (judgingStage >= 4) StudioColors.Honey else StudioColors.CatalogInk,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (judgingStage < 4) {
                    CraftButton("Lewati", tone = CraftTone.CATALOG, fontSize = 10.5.sp, minHeight = 32.dp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                        judgingStage = 4
                    }
                } else {
                    CraftButton("Daftar Kelas", tone = CraftTone.WOOD, fontSize = 10.5.sp, minHeight = 32.dp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                        activeReport = null
                        judgingStage = 0
                    }
                }
            }

            // Keep participant order deterministic (player first, then opponents) so podium isn't spoiled before reveal
            val rankById = rep.contestants.withIndex().associate { (i, c) -> c.id to (i + 1) }
            val stageOrder = remember(rep) {
                val player = rep.contestants.filter { it.isPlayer }
                val opps = rep.contestants.filterNot { it.isPlayer }.sortedBy { it.id }
                player + opps
            }

            val infiniteTransition = rememberInfiniteTransition(label = "contest_idle")
            val idleBob by infiniteTransition.animateFloat(
                initialValue = -2.5f,
                targetValue = 2.5f,
                animationSpec = infiniteRepeatable(animation = tween(1400), repeatMode = RepeatMode.Reverse),
                label = "jar_bob"
            )
            val scanSweep by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(animation = tween(1150), repeatMode = RepeatMode.Reverse),
                label = "judge_scan"
            )

            if (judgingStage < 4) {
                ContestJudgeSpotlightCard(
                    vm = vm,
                    judgingStage = judgingStage,
                    pillars = eval.pillars,
                    idleBob = idleBob
                )
            }

            // 2x2 Soliter Participant Jar Grid
            for (rowEntries in stageOrder.chunked(2)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (entry in rowEntries) {
                        val finalRank = rankById[entry.id] ?: 4
                        ContestParticipantJarCard(
                            vm = vm,
                            entry = entry,
                            playerFish = if (entry.isPlayer) fish else null,
                            finalRank = finalRank,
                            judgingStage = judgingStage,
                            idleBob = idleBob,
                            scanSweep = scanSweep,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (judgingStage >= 4) {
                val winBg = if (rep.win) Color(0xFF14344E) else if (rep.runnerUp) Color(0xFF16324A) else StudioColors.CatalogCard
                val winBorder = if (rep.win) StudioColors.Honey else if (rep.runnerUp) StudioColors.Sky else StudioColors.CatalogBorder
                val titleCol = if (rep.win) StudioColors.Honey else if (rep.runnerUp) StudioColors.Sky else StudioColors.CatalogInk
                CraftCard(bgColor = winBg, borderColor = winBorder, contentPadding = PaddingValues(10.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${rep.podiumLabel} — Skor ${rep.playerScore} (${rep.grade})", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = titleCol)
                            if (rep.reward > 0) {
                                Text("+${CurrencyFmt.compact(rep.reward)}${if (rep.win) " + Piala" else ""}", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = StudioColors.Honey)
                            }
                        }
                        Text(rep.judgeNote, fontSize = 11.sp, color = if (rep.win || rep.runnerUp) StudioColors.Ink else StudioColors.CatalogMuted)
                    }
                }
            }
        }
    }
}

private data class JudgeStageSpec(
    val title: String,
    val origin: String,
    val assetPath: String,
    val accent: Color,
    val pillarTitle: String,
    val score: Float
)

@Composable
private fun ContestJudgeSpotlightCard(
    vm: GameViewModel,
    judgingStage: Int,
    pillars: IbcPillars,
    idleBob: Float
) {
    AnimatedContent(
        targetState = judgingStage.coerceIn(0, 3),
        transitionSpec = {
            (slideInHorizontally(animationSpec = tween(320)) { it / 3 } + fadeIn(tween(260))) togetherWith
                (slideOutHorizontally(animationSpec = tween(260)) { -it / 3 } + fadeOut(tween(200)))
        },
        label = "judge_spotlight"
    ) { stg ->
        val spec = when (stg) {
            0 -> JudgeStageSpec("Uncle Sam", "Juri 1 · Amerika Serikat", "game/judges/judge_sam.png", Color(0xFF4ADE80), "Pilar 1: Form & Proporsi", pillars.form)
            1 -> JudgeStageSpec("Yuki", "Juri 3 · Jepang", "game/judges/judge_yuki.png", Color(0xFF38BDF8), "Pilar 2: Simetri Sirip", pillars.finnage)
            2 -> JudgeStageSpec("Mas Hendra", "Juri 2 · Indonesia", "game/judges/judge_hendra.png", Color(0xFFFACC15), "Pilar 3: Warna & Kilau", pillars.color)
            else -> JudgeStageSpec("Pak Somchai", "Juri 4 · Thailand", "game/judges/judge_somchai.png", Color(0xFFFB923C), "Pilar 4: Mental & Flare", pillars.deportment)
        }
        val jBmp = remember(spec.assetPath) { vm.getAssetImageBitmap(spec.assetPath) }
        val pScore = spec.score
        val accent = spec.accent
        val comment = when (stg) {
            0 -> if (pScore >= 21f) "\"Proporsi tubuh & dorsal sangat presisi!\"" else if (pScore >= 17f) "\"Bentuk badan rapi dan proporsional.\"" else "\"Form tubuh masih bisa dimaksimalkan.\""
            1 -> if (pScore >= 21f) "\"Scan simetri 180° sempurna tanpa celah!\"" else if (pScore >= 17f) "\"Bukaan sirip & ray cukup seimbang.\"" else "\"Ujung sirip perlu pemulihan agar simetris.\""
            2 -> if (pScore >= 21f) "\"Sorot senter memantulkan guanin murni!\"" else if (pScore >= 17f) "\"Pigmen warna merata dan cerah.\"" else "\"Kilau warna kurang pekat di bawah senter.\""
            else -> if (pScore >= 21f) "\"Mental baja! Flare gagah dan stabil!\"" else if (pScore >= 17f) "\"Respons flare cukup berani di panggung.\"" else "\"Perlu latihan cermin agar mental makin berani.\""
        }

        CraftCard(
            bgColor = Color(0xFF0E2538),
            borderColor = accent.copy(alpha = 0.72f),
            cornerRadius = 12.dp,
            contentPadding = PaddingValues(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF153650), Color(0xFF091B2B))))
                        .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (jBmp != null) {
                        Image(
                            bitmap = jBmp,
                            contentDescription = spec.title,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 3.dp)
                                .graphicsLayer {
                                    translationY = idleBob * 0.7f
                                    rotationZ = idleBob * 0.45f
                                },
                            contentScale = ContentScale.Fit
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${spec.title} · ${spec.origin}", fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp, color = accent)
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            for (d in 0..3) {
                                Box(
                                    modifier = Modifier
                                        .size(if (d == stg) 8.dp else 6.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (d == stg) accent else if (d < stg) accent.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.2f))
                                )
                            }
                        }
                    }
                    Text(spec.pillarTitle, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink)
                    Text(comment, fontSize = 10.5.sp, color = Color(0xFFD9EEFA), lineHeight = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun ContestParticipantJarCard(
    vm: GameViewModel,
    entry: ContestEntry,
    playerFish: FishEntity?,
    finalRank: Int,
    judgingStage: Int,
    idleBob: Float,
    scanSweep: Float,
    modifier: Modifier = Modifier
) {
    val isPodium = judgingStage >= 4
    val isWinner = isPodium && finalRank == 1
    val borderColor = when {
        isWinner -> StudioColors.Honey
        entry.isPlayer -> StudioColors.Leaf
        else -> StudioColors.CatalogBorder
    }
    val cardBg = if (entry.isPlayer) Color(0xFF0B3554) else StudioColors.CatalogCard
    val textCol = if (entry.isPlayer) StudioColors.Ink else StudioColors.CatalogInk
    val mutedCol = if (entry.isPlayer) StudioColors.CatalogBorder else StudioColors.CatalogMuted
    val fishBmp = if (playerFish != null) {
        vm.getFishImageBitmap(playerFish)
    } else {
        vm.getAssetImageBitmap("game/bettas/${entry.speciesId}.png")
    }
    val flareScale = if (judgingStage == 3) 1.08f else 1f
    val animFlare by animateFloatAsState(targetValue = flareScale, animationSpec = tween(300), label = "flare")

    CraftCard(
        bgColor = cardBg,
        borderColor = borderColor,
        cornerRadius = 11.dp,
        contentPadding = PaddingValues(8.dp),
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (entry.isPlayer) "${entry.name} (Kamu)" else entry.name,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (entry.isPlayer) StudioColors.Honey else textCol,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isPodium) {
                    val badgeCol = when (finalRank) {
                        1 -> StudioColors.Honey
                        2 -> StudioColors.Sky
                        else -> StudioColors.WoodMid
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(badgeCol)
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            "#$finalRank · ${entry.score}",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (finalRank <= 2) StudioColors.WoodDark else Color.White
                        )
                    }
                } else {
                    Text(
                        entry.difficultyLabel,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = mutedCol
                    )
                }
            }

            // Glass Soliter Jar Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.verticalGradient(listOf(StudioColors.JarLightTop, StudioColors.JarLightMid)))
                    .border(1.dp, StudioColors.BrassSoft, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                MythicAuraSpriteBackdrop(
                    mutationId = playerFish?.mutationId,
                    loadAsset = vm::getAssetImageBitmap
                )
                if (fishBmp != null) {
                    Image(
                        bitmap = fishBmp,
                        contentDescription = entry.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .graphicsLayer {
                                translationY = idleBob
                                scaleX = animFlare
                                scaleY = animFlare
                            },
                        contentScale = ContentScale.Fit
                    )
                }
                if (judgingStage < 4) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        when (judgingStage) {
                            0 -> {
                                // Uncle Sam: green focus reticle + measurement brackets + magnifying lens
                                val cx = w * (0.34f + scanSweep * 0.32f)
                                val cy = h * 0.50f
                                val r = h * 0.33f
                                val green = Color(0xFF4ADE80)
                                drawCircle(green.copy(alpha = 0.16f), radius = r, center = Offset(cx, cy))
                                drawCircle(green.copy(alpha = 0.85f), radius = r, center = Offset(cx, cy), style = Stroke(width = 2f))
                                drawLine(green.copy(alpha = 0.7f), Offset(cx - r * 1.2f, cy), Offset(cx + r * 1.2f, cy), strokeWidth = 1.2f)
                                drawLine(green.copy(alpha = 0.7f), Offset(cx, cy - r * 1.2f), Offset(cx, cy + r * 1.2f), strokeWidth = 1.2f)
                                drawRect(green.copy(alpha = 0.45f), topLeft = Offset(w * 0.16f, h * 0.14f), size = Size(w * 0.68f, h * 0.72f), style = Stroke(width = 1.2f))
                            }
                            1 -> {
                                // Yuki: cyan digital grid + sweeping scanner laser beam
                                val cyan = Color(0xFF38BDF8)
                                for (gx in 1..4) {
                                    val x = w * (gx / 5f)
                                    drawLine(cyan.copy(alpha = 0.18f), Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                                }
                                for (gy in 1..2) {
                                    val y = h * (gy / 3f)
                                    drawLine(cyan.copy(alpha = 0.18f), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                                }
                                val scanX = w * (0.12f + scanSweep * 0.76f)
                                drawLine(cyan.copy(alpha = 0.92f), Offset(scanX, 4f), Offset(scanX, h - 4f), strokeWidth = 2.6f, cap = StrokeCap.Round)
                                drawRect(cyan.copy(alpha = 0.18f), topLeft = Offset(scanX - 10f, 0f), size = Size(20f, h))
                            }
                            2 -> {
                                // Mas Hendra: warm flashlight cone + specular sparkles
                                val gold = Color(0xFFFDE047)
                                val sx = w * (0.15f + scanSweep * 0.45f)
                                val beam = Path().apply {
                                    moveTo(w * 0.08f, h * 0.08f)
                                    lineTo(sx + w * 0.28f, h * 0.95f)
                                    lineTo(sx - w * 0.08f, h * 0.95f)
                                    close()
                                }
                                drawPath(beam, color = gold.copy(alpha = 0.24f))
                                for (spIdx in 0..2) {
                                    val px = w * (0.28f + spIdx * 0.22f)
                                    val py = h * (0.34f + ((spIdx + 1) % 2) * 0.24f)
                                    val sr = 3.5f + scanSweep * 2.5f
                                    drawLine(Color.White.copy(alpha = 0.85f), Offset(px - sr, py), Offset(px + sr, py), strokeWidth = 1.5f)
                                    drawLine(Color.White.copy(alpha = 0.85f), Offset(px, py - sr), Offset(px, py + sr), strokeWidth = 1.5f)
                                }
                            }
                            else -> {
                                // Pak Somchai: fiery flare aura + mental pulse ring
                                val flame = Color(0xFFFB923C)
                                val rad = h * (0.36f + scanSweep * 0.10f)
                                drawCircle(flame.copy(alpha = 0.22f), radius = rad, center = Offset(w * 0.5f, h * 0.5f))
                                drawCircle(Color(0xFFFACC15).copy(alpha = 0.65f), radius = rad * 0.82f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = 2f))
                            }
                        }
                    }
                }
                Text(
                    entry.handler,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }

            // 4 IBCA Pillar Mini Bars (F, S, W, M) revealed sequentially
            val pillars = listOf(
                Triple("F", entry.pillars.form, 0),
                Triple("S", entry.pillars.finnage, 1),
                Triple("W", entry.pillars.color, 2),
                Triple("M", entry.pillars.deportment, 3)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                for ((label, value, stageIdx) in pillars) {
                    val revealed = judgingStage >= stageIdx
                    val targetProg = if (revealed) (value / 25f).coerceIn(0f, 1f) else 0f
                    val animProg by animateFloatAsState(targetValue = targetProg, animationSpec = tween(420), label = "pillar_$label")
                    val isCurrent = judgingStage == stageIdx
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            label,
                            fontSize = 9.sp,
                            fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Bold,
                            color = if (isCurrent) StudioColors.Honey else mutedCol,
                            modifier = Modifier.widthIn(min = 12.dp)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.Black.copy(alpha = 0.25f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animProg)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (isCurrent) StudioColors.Honey else StudioColors.Leaf)
                            )
                        }
                        Text(
                            if (revealed) "${value.roundToInt()}" else "?",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = textCol,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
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
        Text("Pilih 1 Jantan + 1 Betina dewasa sehat untuk dipindahkan ke Tank Breeding:", fontSize = 12.sp, color = StudioColors.CatalogMuted)
        if (adults.isEmpty()) {
            Text("Belum ada cupang dewasa sehat tersedia.", fontSize = 12.sp, color = StudioColors.HoneyDark, fontWeight = FontWeight.Bold)
        }
        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(adults, key = { it.id }) { f ->
                val eval = GradingEngine.evaluateFishGrade(f)
                val imgBmp = vm.getFishImageBitmap(f)
                CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)).background(Brush.verticalGradient(listOf(StudioColors.JarLightTop, StudioColors.JarLightBot)))) {
                            MythicAuraSpriteBackdrop(mutationId = f.mutationId, loadAsset = vm::getAssetImageBitmap)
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
                            Text("${f.name} (${if (f.sex == "MALE") "Jantan" else "Betina"})", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StudioColors.CatalogInk)
                            Text("Grade ${eval.grade} (${eval.score}) · Di $locLabel", fontSize = 10.sp, color = StudioColors.CatalogMuted)
                        }
                        CraftButton(if (f.tankId == "breeding_tank") "Di Breeding" else "Masukkan", tone = CraftTone.HONEY, enabled = f.tankId != "breeding_tank", fontSize = 11.sp, minHeight = 38.dp) {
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
        Text("Masukkan 1 Jantan + 1 Betina dewasa di Tank Breeding terlebih dulu.", fontSize = 12.sp, color = StudioColors.CatalogInk)
        return
    }
    val (male, female, pred) = res
    val mBmp = vm.getFishImageBitmap(male)
    val fBmp = vm.getFishImageBitmap(female)
    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((parent, bmp, role) in listOf(Triple(male, mBmp, "Jantan"), Triple(female, fBmp, "Betina"))) {
                CraftCard(modifier = Modifier.weight(1f), bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(7.dp)).background(Brush.verticalGradient(listOf(StudioColors.JarLightTop, StudioColors.JarLightBot)))) {
                            MythicAuraSpriteBackdrop(mutationId = parent.mutationId, loadAsset = vm::getAssetImageBitmap)
                            if (bmp != null) Image(bitmap = bmp, contentDescription = parent.name, modifier = Modifier.fillMaxSize().padding(2.dp), contentScale = ContentScale.Fit)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(role, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = StudioColors.SkyDark)
                            Text("${parent.name} (F${parent.generation})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioColors.CatalogInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(GeneticsEngine.formatGenotype(parent.genome), fontSize = 9.sp, color = StudioColors.CatalogMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
        Text(pred.compatibilityLabel, fontSize = 12.sp, color = StudioColors.SkyDark, fontWeight = FontWeight.Bold)
        Text(pred.gradeInheritance.label, fontSize = 11.sp, color = StudioColors.LeafDark, fontWeight = FontWeight.SemiBold)

        CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(9.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Prediksi Segregasi Mendelian F1", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StudioColors.CatalogInk)
                Text("Lokus Iridesen (Bl): Turquoise ${pred.pTurq}% · Royal Blue ${pred.pRoyal}% · Steel Blue ${pred.pSteel}%", fontSize = 11.sp, color = StudioColors.CatalogInk)
                Text("Lokus Sirip: Crowntail ${pred.pCrown}% · Halfsun ${pred.pHalfsun}% · Doubletail ${pred.pDoubletail}% · Dumbo ${pred.pDumbo}%", fontSize = 11.sp, color = StudioColors.CatalogInk)
                Text("Peluang Mutasi Nyata: ${pred.mutPct}% · Gacha Fiksi: ${pred.fictionalPct}% (Maks ${SpeciesCatalog.getRarityDef(pred.maxPotentialRarity).label})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7E22CE))
                if (pred.potentialMythics.isNotEmpty()) {
                    Text("Peluang Mitos (F${pred.nextGeneration}): ${pred.mythicPct}% · Resonansi ${st.stats.mythicPityCount}/30", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF06B6D4))
                } else if (pred.mythicBlockerHint != null) {
                    Text(pred.mythicBlockerHint, fontSize = 10.sp, color = StudioColors.CatalogMuted)
                }
            }
        }

        if (pred.potentialMythics.isNotEmpty()) {
            Text("Kandidat Mitos End-Game Aktif (Armor Elemental):", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF22D3EE))
            for (mv in pred.potentialMythics) {
                Text("• ${mv.name}: ${mv.recipeHint}", fontSize = 10.sp, color = StudioColors.CatalogInk)
            }
        }

        if (pred.potentialFictionals.isNotEmpty()) {
            Text("Kandidat Varian Fiksi Aktif:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StudioColors.CatalogInk)
            for (fv in pred.potentialFictionals) {
                Text("• ${fv.name}: ${fv.recipeHint}", fontSize = 10.sp, color = StudioColors.CatalogMuted)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Gunakan Katalis Bio-Lab (Stok ${st.labCatalystStock})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = StudioColors.CatalogInk)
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
            Text("Semua cupangmu sudah dipajang di Kios Etalase.", fontSize = 12.sp, color = StudioColors.HoneyDark, fontWeight = FontWeight.Bold)
        }
        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(candidates, key = { it.id }) { f ->
                val eval = GradingEngine.evaluateFishGrade(f)
                val valPrice = GameSimulation.computeSellPrice(f)
                val imgBmp = vm.getFishImageBitmap(f)
                CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)).background(Brush.verticalGradient(listOf(StudioColors.JarLightTop, StudioColors.JarLightBot)))) {
                            MythicAuraSpriteBackdrop(mutationId = f.mutationId, loadAsset = vm::getAssetImageBitmap)
                            if (imgBmp != null) Image(bitmap = imgBmp, contentDescription = f.name, modifier = Modifier.fillMaxSize().padding(2.dp), contentScale = ContentScale.Fit)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${f.name} (Grade ${eval.grade})", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StudioColors.CatalogInk)
                            Text("Taksiran ~${valPrice}K · ${f.stage}", fontSize = 10.sp, color = StudioColors.CatalogMuted)
                        }
                        CraftButton("Ke Kios", tone = CraftTone.LEAF, fontSize = 11.sp, minHeight = 38.dp) {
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
            CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(10.dp)) {
                Text(heading, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.CatalogInk)
                Spacer(Modifier.height(3.dp))
                Text(body, fontSize = 11.sp, color = StudioColors.CatalogMuted)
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
            Text("Efek Suara (SFX)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.CatalogInk)
            Switch(checked = st.soundEnabled, onCheckedChange = {
                st.soundEnabled = it
                vm.audio.enabled = it
                vm.requestSave()
                vm.notifyUiChanged()
            })
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Musik Latar (BGM)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.CatalogInk)
            Switch(checked = st.musicEnabled, onCheckedChange = {
                st.musicEnabled = it
                vm.audio.setMusicEnabledState(it)
                if (it) vm.syncSceneBgm()
                vm.requestSave()
                vm.notifyUiChanged()
            })
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Getaran (Haptic)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.CatalogInk)
            Switch(checked = st.hapticEnabled, onCheckedChange = {
                st.hapticEnabled = it
                if (it) vm.triggerHaptic(strong = false)
                vm.requestSave()
                vm.notifyUiChanged()
            })
        }

        if (vm.superuserUnlocked) {
            CraftCard(bgColor = Color(0xFF14344E), borderColor = StudioColors.Honey, contentPadding = PaddingValues(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Mode Superuser Terbuka", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioColors.Honey)
                    CraftButton("Sembunyikan", tone = CraftTone.CATALOG, fontSize = 10.sp) {
                        vm.superuserUnlocked = false
                        tapCount = 0
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Unlock Semua 50 Spesies", fontSize = 12.sp, color = StudioColors.CatalogInk)
                    Switch(checked = st.betaUnlockAll, onCheckedChange = {
                        st.betaUnlockAll = it
                        if (it) st.unlockedSpecies = SpeciesCatalog.SPECIES_LIST.map { s -> s.id }.toMutableList()
                        vm.requestSave()
                        vm.notifyUiChanged()
                    })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Koin Unlimited (∞)", fontSize = 12.sp, color = StudioColors.CatalogInk)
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
                .background(StudioColors.CatalogSoft)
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
                color = StudioColors.CatalogMuted
            )
        }
    }
}

@Composable
private fun NewGameConfirmBody(vm: GameViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Apakah kamu yakin ingin menghapus progres saat ini dan memulai peternakan baru dari awal?", fontSize = 13.sp, color = StudioColors.CatalogInk)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CraftButton("Batal", tone = CraftTone.CATALOG, modifier = Modifier.weight(1f)) { vm.closeModal() }
            CraftButton("Ya, Mulai Baru", tone = CraftTone.CORAL, modifier = Modifier.weight(1f)) {
                vm.resetNewGame()
                vm.enterGame()
            }
        }
    }
}

@Composable
private fun OfflineReportModalBody(vm: GameViewModel) {
    val rep = vm.lastOfflineReport ?: return
    val timeLabel = if (rep.elapsedMinutes >= 60) {
        val h = rep.elapsedMinutes / 60
        val m = rep.elapsedMinutes % 60
        if (m > 0) "${h}j ${m}m" else "${h} jam"
    } else "${rep.elapsedMinutes} menit"

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CraftCard(bgColor = StudioColors.CatalogCard, borderColor = StudioColors.CatalogBorder, contentPadding = PaddingValues(11.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Waktu Ditinggal: $timeLabel", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = StudioColors.CyanIce)
                Text("• Burayak menjadi Remaja: ${rep.grownToJuvenile} ekor", fontSize = 12.sp, color = StudioColors.CatalogInk)
                Text("• Remaja matang Dewasa: ${rep.grownToAdult} ekor", fontSize = 12.sp, color = StudioColors.CatalogInk)
                Text("• Cooldown pijah/kontes pulih: ${rep.cooldownsRecovered} ikan", fontSize = 12.sp, color = StudioColors.CatalogInk)
                Text(
                    "Simulasi offline aman aktif: tidak ada ikan mati; periksa pakan & kualitas air jika perlu.",
                    fontSize = 10.5.sp,
                    color = StudioColors.CatalogMuted
                )
            }
        }
        CraftButton("Lanjutkan Merawat Studio", tone = CraftTone.HONEY, minHeight = 44.dp, modifier = Modifier.fillMaxWidth()) {
            vm.lastOfflineReport = null
            vm.closeModal()
        }
    }
}
