package id.bict.juragancupang.ui.modals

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.bict.juragancupang.domain.catalog.HabitatCatalog
import id.bict.juragancupang.domain.catalog.ShopCatalog
import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.genetics.GeneticsEngine
import id.bict.juragancupang.domain.grading.GradeEvaluation
import id.bict.juragancupang.domain.grading.GradingEngine
import id.bict.juragancupang.domain.sim.ContestReport
import id.bict.juragancupang.domain.sim.GameSimulation
import id.bict.juragancupang.ui.ActiveModal
import id.bict.juragancupang.ui.GameViewModel
import id.bict.juragancupang.ui.theme.AveriaDisplayFont
import id.bict.juragancupang.ui.theme.CraftButton
import id.bict.juragancupang.ui.theme.CraftCard
import id.bict.juragancupang.ui.theme.CraftTone
import id.bict.juragancupang.ui.theme.StudioColors
import id.bict.juragancupang.ui.theme.parseHexColor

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
            modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth(),
            bgColor = StudioColors.PaperCard,
            cornerRadius = 18.dp,
            contentPadding = PaddingValues(18.dp)
        ) {
            Text("PERMAINAN DIJEDA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioColors.Muted)
            Text("Studio Berhenti Sejenak", fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = StudioColors.Ink)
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
            CraftButton("Lanjutkan Permainan", tone = CraftTone.LEAF, fontSize = 14.sp, modifier = Modifier.fillMaxWidth()) {
                vm.audio.playSfx("click")
                vm.resumeGame()
            }
            Spacer(Modifier.height(8.dp))
            CraftButton("Simpan Progres Sekarang", tone = CraftTone.SKY, modifier = Modifier.fillMaxWidth()) {
                vm.audio.playSfx("coin")
                vm.saveRepo.save(st)
                vm.showToast("Progres studio berhasil disimpan!")
                vm.resumeGame()
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CraftButton("Pengaturan", tone = CraftTone.WOOD, modifier = Modifier.weight(1f)) {
                    vm.openModal(ActiveModal.SETTINGS)
                }
                CraftButton("Panduan", tone = CraftTone.PAPER, modifier = Modifier.weight(1f)) {
                    vm.openModal(ActiveModal.GUIDE)
                }
            }
            Spacer(Modifier.height(8.dp))
            CraftButton("Simpan & Ke Menu Utama", tone = CraftTone.CORAL, modifier = Modifier.fillMaxWidth()) {
                vm.audio.playSfx("click")
                vm.showMenu()
            }
        }
    }
}

@Composable
fun ModalContainer(vm: GameViewModel) {
    val _tick = vm.uiTick
    if (vm.activeModal == ActiveModal.NONE) return

    val title = when (vm.activeModal) {
        ActiveModal.SHOP -> "Toko Cupang, Perlengkapan & Obat"
        ActiveModal.MISSIONS -> "Karir Juragan (6 Bab) & Kontrak Aktif"
        ActiveModal.ENCYCLOPEDIA -> "Ensiklopedia & Lab Mutasi Genetika"
        ActiveModal.APPRAISAL -> "Audit Grade IBC & Harga"
        ActiveModal.CONTEST -> "Arena Kontes IBCA"
        ActiveModal.QUICK_PAIR -> "Pilih Indukan ke Breeding"
        ActiveModal.BREEDING_PREDICT -> "Analisis Genetika & Prediksi F1"
        ActiveModal.STOCK_ETALASE -> "Pajang Cupang ke Kios Etalase"
        ActiveModal.GUIDE -> "Panduan Genetika & Mutasi Ilmiah"
        ActiveModal.SETTINGS -> "Pengaturan Studio"
        ActiveModal.NEW_GAME_CONFIRM -> "Mulai Permainan Baru?"
        ActiveModal.NONE -> ""
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x990D1F28))
            .clickable(onClick = { vm.closeModal() })
            .safeDrawingPadding()
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        CraftCard(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .clickable(enabled = false, onClick = {}),
            bgColor = StudioColors.PaperCard,
            cornerRadius = 16.dp,
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                CraftButton("Tutup", tone = CraftTone.PAPER, fontSize = 12.sp, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)) {
                    vm.audio.playSfx("click")
                    vm.closeModal()
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.verticalScroll(rememberScrollState())) {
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
private fun ShopModalBody(vm: GameViewModel) {
    val st = vm.state
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val totalFood = st.foodStock.values.sum()
        if (st.coins < 25 && totalFood <= 0) {
            CraftButton("Klaim Bantuan Darurat (+8 Pelet & +45K)", tone = CraftTone.HONEY, modifier = Modifier.fillMaxWidth()) {
                vm.runAndToast({ vm.sim.claimEmergencyAid() }, "coin")
            }
        }

        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for ((id, lbl) in listOf("FISH" to "Cupang", "ITEMS" to "Perlengkapan", "PLANTS" to "Tanaman", "CARE" to "Pakan & Obat")) {
                CraftButton(lbl, tone = if (vm.shopTab == id) CraftTone.HONEY else CraftTone.PAPER, fontSize = 11.sp) {
                    vm.shopTab = id
                }
            }
        }

        when (vm.shopTab) {
            "CARE" -> {
                Text("Pakan Harian", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                for (spec in GameSimulation.FOOD_SPECS.values) {
                    val stock = st.foodStock[spec.id] ?: 0
                    CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${spec.label} (Stok: $stock)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("+5 porsi · Kenyang +${spec.hungerGain.toInt()} · Warna +${spec.colorBoost.toInt()}", fontSize = 11.sp, color = StudioColors.Muted)
                            }
                            CraftButton("Beli ${spec.cost}K", tone = CraftTone.LEAF, fontSize = 11.sp) {
                                vm.runAndToast({ vm.sim.buyFood(spec.id, 5) }, "coin")
                            }
                        }
                    }
                }
                Text("Obat & Karantina Biosekuriti", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                for (med in ShopCatalog.MEDICINE_ITEMS) {
                    val stock = st.medStock[med.id] ?: 0
                    CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${med.name} (Stok: $stock)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(med.desc, fontSize = 11.sp, color = StudioColors.Muted)
                            }
                            CraftButton("Beli ${med.price}K", tone = CraftTone.SKY, fontSize = 11.sp) {
                                vm.runAndToast({ vm.sim.buyMedicine(med.id) }, "coin")
                            }
                        }
                    }
                }
                CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Katalis Bio-Lab (Stok: ${st.labCatalystStock})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Meningkatkan peluang mutasi & varian fiksi saat breeding.", fontSize = 11.sp, color = StudioColors.Muted)
                        }
                        CraftButton("Beli 180K", tone = CraftTone.HONEY, fontSize = 11.sp) {
                            vm.runAndToast({ vm.sim.buyCatalyst() }, "coin")
                        }
                    }
                }
            }
            "ITEMS" -> {
                for (item in ShopCatalog.SOLITER_ITEMS) {
                    val owned = if (item.id == "soliter_rack_expand") st.soliterLevel >= item.maxQty else item.id in st.ownedItems
                    CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("${item.desc} (${item.effectLabel})", fontSize = 11.sp, color = StudioColors.Muted)
                            }
                            CraftButton(if (owned) "Terpasang" else "${item.price}K", tone = if (owned) CraftTone.PAPER else CraftTone.HONEY, enabled = !owned, fontSize = 11.sp) {
                                vm.runAndToast({ vm.sim.buySoliterItem(item.id) }, "coin")
                            }
                        }
                    }
                }
            }
            "PLANTS" -> {
                for (plant in ShopCatalog.AQUATIC_PLANTS) {
                    val owned = plant.id in st.ownedPlants
                    CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(plant.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("${plant.desc} (${plant.effectLabel})", fontSize = 11.sp, color = StudioColors.Muted)
                            }
                            CraftButton(if (owned) "Tumbuh" else "${plant.price}K", tone = if (owned) CraftTone.PAPER else CraftTone.LEAF, enabled = !owned, fontSize = 11.sp) {
                                vm.runAndToast({ vm.sim.buyAquaticPlant(plant.id) }, "coin")
                            }
                        }
                    }
                }
            }
            else -> {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (g in SpeciesCatalog.SPECIES_GROUPS) {
                        CraftButton(g.label, tone = if (vm.shopGroupFilter == g.id) CraftTone.HONEY else CraftTone.PAPER, fontSize = 10.sp) {
                            vm.shopGroupFilter = g.id
                        }
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    CraftButton("Semua Rarity", tone = if (vm.shopRarityFilter == "ALL") CraftTone.SKY else CraftTone.PAPER, fontSize = 10.sp) { vm.shopRarityFilter = "ALL" }
                    for (r in SpeciesCatalog.RARITY_ORDER) {
                        val def = SpeciesCatalog.getRarityDef(r)
                        CraftButton(def.label, tone = if (vm.shopRarityFilter == r) CraftTone.SKY else CraftTone.PAPER, fontSize = 10.sp) { vm.shopRarityFilter = r }
                    }
                }
                val filtered = SpeciesCatalog.SPECIES_LIST.filter { sp ->
                    (vm.shopGroupFilter == "ALL" || sp.group == vm.shopGroupFilter) &&
                        (vm.shopRarityFilter == "ALL" || sp.rarity == vm.shopRarityFilter)
                }
                for (sp in filtered) {
                    val unlocked = vm.sim.isSpeciesUnlocked(sp)
                    val isWild = HabitatCatalog.isWildSpecies(sp)
                    val rarDef = SpeciesCatalog.getRarityDef(sp.rarity)
                    val bmp = vm.getAssetBitmap("game/bettas/${sp.id}.png")
                    CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF173D4D)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (bmp != null) Image(bitmap = bmp.asImageBitmap(), contentDescription = sp.name, modifier = Modifier.fillMaxSize().padding(2.dp), contentScale = ContentScale.Fit)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sp.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("${sp.sci} · ${rarDef.label}", fontSize = 10.sp, color = parseHexColor(rarDef.colorHex))
                                if (!unlocked) Text(SpeciesCatalog.getSpeciesUnlockHint(sp), fontSize = 10.sp, color = StudioColors.Coral)
                            }
                            if (unlocked) {
                                CraftButton("${sp.price}K", tone = CraftTone.HONEY, fontSize = 11.sp) {
                                    vm.runAndToast({ vm.sim.buySpecies(sp.id) }, "coin")
                                }
                            } else if (isWild) {
                                CraftButton("Ke Habitat", tone = CraftTone.CORAL, fontSize = 10.sp) {
                                    vm.openExpeditionMap(sp.rarity)
                                }
                            } else {
                                CraftButton("Terkunci", tone = CraftTone.PAPER, enabled = false, fontSize = 10.sp) {}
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
    val st = vm.state
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Kontrak Harian Aktif", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        for (c in st.activeContracts) {
            val prog = vm.sim.getContractProgress(c)
            val ready = prog >= c.targetDelta
            CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("${c.desc} ($prog/${c.targetDelta})", fontSize = 11.sp, color = StudioColors.Muted)
                    }
                    CraftButton(if (ready) "Klaim +${c.reward}K" else "$prog/${c.targetDelta}", tone = if (ready) CraftTone.HONEY else CraftTone.PAPER, enabled = ready, fontSize = 11.sp) {
                        vm.runAndToast({ vm.sim.claimContract(c.id) }, "coin")
                    }
                }
            }
        }

        Text("Karir Juragan (6 Bab)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        for (ch in vm.sim.getMissionChapterStatus()) {
            CraftCard(bgColor = if (ch.unlocked) StudioColors.Paper else StudioColors.PaperSoft, contentPadding = PaddingValues(10.dp)) {
                Text("${ch.def.title} (${ch.claimedCount}/${ch.totalCount})${if (!ch.unlocked) " [Terkunci]" else ""}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(ch.def.subtitle, fontSize = 11.sp, color = StudioColors.Muted)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (m in ch.missions) {
                        val claimed = m.id in st.missionsClaimed
                        val prog = vm.sim.getMissionProgress(m)
                        val ready = ch.unlocked && !claimed && prog >= m.target
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m.title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Text("${m.desc} (${prog.coerceAtMost(m.target)}/${m.target})", fontSize = 10.sp, color = StudioColors.Muted)
                            }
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
    val st = vm.state
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Terbuka: ${st.unlockedSpecies.size}/${SpeciesCatalog.SPECIES_LIST.size} Spesies · Mutasi: ${st.discoveredMutations.size}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (g in SpeciesCatalog.SPECIES_GROUPS) {
                CraftButton(g.label, tone = if (vm.encyFilter == g.id) CraftTone.HONEY else CraftTone.PAPER, fontSize = 10.sp) {
                    vm.encyFilter = g.id
                }
            }
        }
        val list = SpeciesCatalog.SPECIES_LIST.filter { vm.encyFilter == "ALL" || it.group == vm.encyFilter }
        for (sp in list) {
            val unlocked = vm.sim.isSpeciesUnlocked(sp)
            val bmp = vm.getAssetBitmap("game/bettas/${sp.id}.png")
            val rarDef = SpeciesCatalog.getRarityDef(sp.rarity)
            CraftCard(bgColor = if (unlocked) StudioColors.Paper else StudioColors.PaperSoft, contentPadding = PaddingValues(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF173D4D))) {
                        if (bmp != null) Image(bitmap = bmp.asImageBitmap(), contentDescription = sp.name, modifier = Modifier.fillMaxSize().padding(2.dp), contentScale = ContentScale.Fit)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sp.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("${sp.sci} · ${sp.origin}", fontSize = 10.sp, color = StudioColors.Muted)
                        Text(if (unlocked) "${rarDef.label} · Terbuka" else SpeciesCatalog.getSpeciesUnlockHint(sp), fontSize = 10.sp, color = if (unlocked) StudioColors.LeafDark else StudioColors.Coral)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("Lab Penemuan Fiksi Ilmiah (Gacha Breeding)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        for (fv in GeneticsEngine.FICTIONAL_VARIANTS) {
            val found = fv.id in st.discoveredMutations
            CraftCard(bgColor = if (found) Color(0xFFFEF3C7) else StudioColors.Paper, contentPadding = PaddingValues(9.dp)) {
                Text("${fv.name}${if (found) " [TERUNGKAP]" else ""}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(fv.recipeHint, fontSize = 10.sp, color = StudioColors.Muted)
            }
        }
    }
}

@Composable
private fun IbcPillarSummary(eval: GradeEvaluation) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Grade ${eval.grade} · Skor ${eval.score}/100 (${eval.gradeDef.label})", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = parseHexColor(eval.gradeDef.colorHex))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for ((lbl, v) in listOf("Form" to eval.pillars.form, "Sirip" to eval.pillars.finnage, "Warna" to eval.pillars.color, "Mental" to eval.pillars.deportment)) {
                Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(StudioColors.PaperSoft).padding(6.dp)) {
                    Column {
                        Text(lbl, fontSize = 10.sp, color = StudioColors.Muted)
                        Text("$v/25", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        if (eval.dqReasons.isNotEmpty()) {
            Text("Diskualifikasi: ${eval.dqReasons.joinToString("; ")}", fontSize = 11.sp, color = StudioColors.Coral)
        }
        if (eval.faults.isNotEmpty()) {
            Text("Catatan: ${eval.faults.joinToString(" · ")}", fontSize = 11.sp, color = StudioColors.Muted)
        }
    }
}

@Composable
private fun AppraisalModalBody(vm: GameViewModel) {
    val fish = vm.state.fishes.find { it.id == vm.appraisalFishId } ?: vm.selectedFish() ?: return
    val valRes = GradingEngine.getFishValuationBreakdown(fish)
    val eval = valRes.evalRes ?: GradingEngine.evaluateFishGrade(fish)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(fish.name, fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        IbcPillarSummary(eval)
        Text("Taksiran Pasar Adil: ${valRes.finalPrice} Koin", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StudioColors.LeafDark)
        for (r in valRes.reasons) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(r.label, fontSize = 11.sp, color = StudioColors.Muted, modifier = Modifier.weight(1f))
                Text(r.value, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ContestModalBody(vm: GameViewModel) {
    val fish = vm.selectedFish() ?: return
    val eval = GradingEngine.evaluateFishGrade(fish)
    val div = GradingEngine.getContestDivision(fish)
    var lastReport by remember { mutableStateOf<ContestReport?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("${fish.name} · ${div.label}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        IbcPillarSummary(eval)
        for (tier in GradingEngine.CONTEST_TIERS.values) {
            val elig = GradingEngine.checkContestEligibility(fish, tier.id)
            CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${tier.label} (Min ${tier.minGrade})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Biaya ${tier.fee}K · Hadiah ${tier.reward}K", fontSize = 11.sp, color = StudioColors.Muted)
                        if (!elig.eligible) Text(elig.reasons.firstOrNull() ?: "", fontSize = 10.sp, color = StudioColors.Coral)
                    }
                    CraftButton("Daftar", tone = if (elig.eligible) CraftTone.HONEY else CraftTone.PAPER, enabled = elig.eligible, fontSize = 11.sp) {
                        lastReport = vm.runContestAndReport(fish, tier.id)
                    }
                }
            }
        }
        lastReport?.takeIf { it.ok }?.let { rep ->
            CraftCard(bgColor = Color(0xFFFEF3C7), contentPadding = PaddingValues(10.dp)) {
                Text("${rep.podiumLabel} — Skor ${rep.playerScore}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Text(rep.judgeNote, fontSize = 11.sp, color = StudioColors.Ink)
                Spacer(Modifier.height(4.dp))
                for ((idx, c) in rep.contestants.withIndex()) {
                    Text("#${idx + 1} ${c.name} (${c.handler}) — ${c.score} [${c.grade}]", fontSize = 11.sp, fontWeight = if (c.isPlayer) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }
}

@Composable
private fun QuickPairModalBody(vm: GameViewModel) {
    val adults = vm.state.fishes.filter { it.stage == "ADULT" && it.disease == null }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Pilih 1 Jantan + 1 Betina dewasa sehat untuk dipindahkan ke Tank Breeding:", fontSize = 12.sp, color = StudioColors.Muted)
        for (f in adults) {
            val eval = GradingEngine.evaluateFishGrade(f)
            CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${f.name} (${if (f.sex == "MALE") "Jantan" else "Betina"})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Grade ${eval.grade} (${eval.score}) · Lokasi: ${f.tankId}", fontSize = 10.sp, color = StudioColors.Muted)
                    }
                    CraftButton(if (f.tankId == "breeding_tank") "Di Breeding" else "Masukkan", tone = CraftTone.HONEY, enabled = f.tankId != "breeding_tank", fontSize = 11.sp) {
                        vm.runAndToast({ vm.sim.moveFish(f, "breeding_tank") }, "click")
                    }
                }
            }
        }
    }
}

@Composable
private fun BreedingPredictModalBody(vm: GameViewModel) {
    val st = vm.state
    val res = vm.sim.getBreedingPrediction()
    if (res == null) {
        Text("Masukkan 1 Jantan + 1 Betina dewasa di Tank Breeding terlebih dulu.", fontSize = 12.sp)
        return
    }
    val (male, female, pred) = res
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("${male.name} × ${female.name}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(pred.compatibilityLabel, fontSize = 12.sp, color = StudioColors.Sky, fontWeight = FontWeight.SemiBold)
        Text(pred.gradeInheritance.label, fontSize = 11.sp, color = StudioColors.LeafDark)
        Text("Lokus Bl: Turquoise ${pred.pTurq}% · Royal ${pred.pRoyal}% · Steel ${pred.pSteel}%", fontSize = 11.sp)
        Text("Lokus Sirip: Crowntail ${pred.pCrown}% · Halfsun ${pred.pHalfsun}% · Doubletail ${pred.pDoubletail}% · Dumbo ${pred.pDumbo}%", fontSize = 11.sp)
        Text("Peluang Mutasi Nyata: ${pred.mutPct}% · Gacha Fiksi: ${pred.fictionalPct}%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
    val candidates = vm.state.fishes.filter { it.tankId != "sell_tank" }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (f in candidates) {
            val eval = GradingEngine.evaluateFishGrade(f)
            val valPrice = GameSimulation.computeSellPrice(f)
            CraftCard(bgColor = StudioColors.Paper, contentPadding = PaddingValues(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${f.name} (Grade ${eval.grade})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Taksiran ~${valPrice}K · ${f.stage}", fontSize = 10.sp, color = StudioColors.Muted)
                    }
                    CraftButton("Ke Kios", tone = CraftTone.LEAF, fontSize = 11.sp) {
                        vm.runAndToast({ vm.sim.moveFish(f, "sell_tank") }, "click")
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideModalBody() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1. Merawat & Melatih Cupang", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("Berikan pakan favorit (Pelet/Jentik/Cacing) untuk mendongkrak warna & kesehatan. Gunakan Latih Cermin untuk menaikkan Mental Flare agar siap menang kontes IBCA.", fontSize = 12.sp, color = StudioColors.Muted)
        Text("2. Karantina & 4 Patogen Penyakit", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("Ikan tangkapan alam bisa membawa Fin Rot, Ich, Velvet, atau Dropsy. Pisahkan di Soliter (karantina aman) lalu obati dengan Acriflavine, Methylene Blue, Anti-Velvet, atau Antibiotik.", fontSize = 12.sp, color = StudioColors.Muted)
        Text("3. Genetika & Mutasi F1/Fiksi", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("Silangkan indukan Grade A/S untuk mencetak galur S/S+ konsisten. Persilangan Wild×Domestic membuka lini Alien & berpeluang memicu 7 varian Fiksi Ilmiah ultra-langka!", fontSize = 12.sp, color = StudioColors.Muted)
    }
}

@Composable
private fun SettingsModalBody(vm: GameViewModel) {
    val st = vm.state
    var confirmReset by remember { mutableStateOf(false) }
    var tapCount by remember { mutableIntStateOf(0) }
    var lastTapMs by remember { mutableLongStateOf(0L) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Efek Suara (SFX)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Switch(checked = st.soundEnabled, onCheckedChange = {
                st.soundEnabled = it
                vm.audio.enabled = it
                vm.saveRepo.save(st)
                vm.notifyUiChanged()
            })
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Musik Latar (BGM)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Switch(checked = st.musicEnabled, onCheckedChange = {
                st.musicEnabled = it
                vm.audio.setMusicEnabledState(it)
                if (it) vm.syncSceneBgm()
                vm.saveRepo.save(st)
                vm.notifyUiChanged()
            })
        }

        if (vm.superuserUnlocked) {
            CraftCard(bgColor = Color(0xFFFEF3C7), contentPadding = PaddingValues(10.dp)) {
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
                        vm.saveRepo.save(st)
                        vm.notifyUiChanged()
                    })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Koin Unlimited (∞)", fontSize = 12.sp)
                    Switch(checked = st.betaUnlimitedCoins, onCheckedChange = {
                        st.betaUnlimitedCoins = it
                        vm.saveRepo.save(st)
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
                if (vm.superuserUnlocked) "Juragan Cupang 3D · v1.0.8 Native · Superuser Aktif"
                else "Juragan Cupang 3D · v1.0.8 Native · Rilis Produksi Offline",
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
