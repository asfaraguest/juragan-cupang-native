package id.bict.juragancupang.ui

import id.bict.juragancupang.domain.model.CurrencyFmt
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.bict.juragancupang.audio.AudioEngine
import id.bict.juragancupang.audio.BgmCatalog
import id.bict.juragancupang.data.SaveRepository
import id.bict.juragancupang.domain.catalog.HabitatCatalog
import id.bict.juragancupang.domain.model.FishEntity
import id.bict.juragancupang.domain.model.GameState
import id.bict.juragancupang.domain.model.OfflineReport
import id.bict.juragancupang.domain.model.ShopCustomer
import id.bict.juragancupang.domain.sim.ActionResult
import id.bict.juragancupang.domain.sim.ContestReport
import id.bict.juragancupang.domain.sim.ExpeditionCompletionResult
import id.bict.juragancupang.domain.sim.ExpeditionFoodLoot
import id.bict.juragancupang.domain.sim.GameSimulation
import id.bict.juragancupang.domain.sim.SwimConfig
import id.bict.juragancupang.domain.sim.SwimKinematics
import id.bict.juragancupang.domain.sim.SwimTarget
import id.bict.juragancupang.render.RenderFishSnapshot
import id.bict.juragancupang.render.RenderFrameSnapshot
import id.bict.juragancupang.render.SpriteMutator
import id.bict.juragancupang.render.TankGLRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class ScreenMode { MENU, PLAYING, PAUSED, EXPEDITION }

enum class ActiveModal {
    NONE, SHOP, MISSIONS, ENCYCLOPEDIA, APPRAISAL, CONTEST,
    QUICK_PAIR, BREEDING_PREDICT, STOCK_ETALASE, GUIDE, SETTINGS, NEW_GAME_CONFIRM, OFFLINE_REPORT
}

enum class ActivePopover { NONE, TANK_SWITCH, FOOD, WATER_CARE, FEATURES }

data class DepartingNpcState(
    val cust: ShopCustomer,
    val popText: String,
    val expiresAtMs: Long
)

data class NpcFeedbackState(
    val tag: String,
    val popText: String,
    val expiresAtMs: Long
)

class GameViewModel(app: Application) : AndroidViewModel(app) {

    val saveRepo = SaveRepository(app.filesDir)
    val audio = AudioEngine()
    val renderer = TankGLRenderer(app)

    val sim: GameSimulation
    val menuMascots: List<FishEntity>

    // Reactive UI State
    var uiTick by mutableIntStateOf(0)
        private set
    var hudTick by mutableIntStateOf(0)
        private set
    var screenMode by mutableStateOf(ScreenMode.MENU)
        private set
    var activeModal by mutableStateOf(ActiveModal.NONE)
    var activePopover by mutableStateOf(ActivePopover.NONE)
    var inspVisible by mutableStateOf(false)
    var inspTab by mutableStateOf("care")
    var hudHidden by mutableStateOf(false)
    var toastMsg by mutableStateOf<String?>(null)
        private set
    var superuserUnlocked by mutableStateOf(false)
    var activeCustomerId by mutableStateOf<String?>(null)
    var appraisalFishId by mutableStateOf<String?>(null)
    var lastOfflineReport by mutableStateOf<OfflineReport?>(null)
    var departingNpcs by mutableStateOf<List<DepartingNpcState>>(emptyList())
    var npcFeedbackMap by mutableStateOf<Map<String, NpcFeedbackState>>(emptyMap())

    // Modal filters
    var shopTab by mutableStateOf("FISH")
    var shopAvailFilter by mutableStateOf("ALL")
    var shopGroupFilter by mutableStateOf("ALL")
    var shopRarityFilter by mutableStateOf("ALL")
    var lastBoughtFishId by mutableStateOf<String?>(null)
    var encyFilter by mutableStateOf("ALL")
    var expTierFilter by mutableStateOf("ALL")
    var expBiomeFilter by mutableStateOf("ALL")
    var activeMissionChapter by mutableStateOf("CH1")

    // Expedition state
    var expSubView by mutableStateOf("map") // "map" | "play"
    var expSpeciesId by mutableStateOf<String?>(null)
    var expPhase by mutableStateOf("TRAVEL")
    var expResult by mutableStateOf<ExpeditionCompletionResult?>(null)
    var expFailReason by mutableStateOf<String?>(null)

    // Parallax
    var parallaxX by mutableStateOf(0f)
        private set
    var parallaxY by mutableStateOf(0f)
        private set

    private var saveAccum = 0f
    private var hudAccum = 0f
    private var toastClearAtMs = 0L
    private val toastQueue = ArrayDeque<String>()

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (app.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private val imageBitmapCache = ConcurrentHashMap<String, ImageBitmap>()
    private val saveSignal = Channel<Unit>(Channel.CONFLATED)

    init {
        val loadedSave = saveRepo.load()
        sim = GameSimulation(loadedSave ?: GameSimulation.createNewState())
        if (loadedSave != null) {
            lastOfflineReport = sim.applyOfflineProgress()
        }
        audio.enabled = sim.state.soundEnabled
        audio.musicEnabled = sim.state.musicEnabled
        audio.start()

        menuMascots = id.bict.juragancupang.domain.genetics.GeneticsEngine.MYTHIC_VARIANTS.mapIndexed { idx, mv ->
            val startX = listOf(0.32f, 0.56f, 0.74f)[idx % 3]
            val startY = listOf(0.60f, 0.46f, 0.66f)[idx % 3]
            val startZ = listOf(0.28f, 0.46f, 0.64f)[idx % 3]
            GameSimulation.makeFishFromSpecies(
                speciesId = mv.baseSpriteId,
                id = "menu_mascot_${idx + 1}",
                customName = mv.name,
                sex = "MALE",
                tankId = "display_tank",
                slot = idx,
                x = startX, y = startY, z = startZ,
                customSpritePath = "game/bettas/${mv.id}.png",
                customDepthPath = "game/bettas/${mv.id}_depth.png",
                customBodyScale = mv.bodyScale
            ).apply {
                tail = mv.tail
                pec = mv.pec
                pri = mv.pri
                sec = mv.sec
                pat = mv.pat
                mutationId = mv.id
                baseRarity = "MYTHIC"
                rarity = "MYTHIC"
                isFictional = true
                isMutantColor = true
                isMutantTail = true
                isMutantFin = true
                vx = if (idx % 2 == 0) 0.04f else -0.04f
                facing = if (idx % 2 == 0) 1 else -1
            }
        }

        syncSceneBgm()
        startBackgroundSaveWorker()
        startFrameLoop()
    }

    private fun startBackgroundSaveWorker() {
        viewModelScope.launch(Dispatchers.Default) {
            val jsonFmt = kotlinx.serialization.json.Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
                prettyPrint = false
            }
            for (sig in saveSignal) {
                // Serialize on Default/Main-safe snapshot, then write on IO without stalling UI clicks
                val encoded = withContext(Dispatchers.Main) {
                    sim.state.lastSavedAt = System.currentTimeMillis()
                    runCatching { jsonFmt.encodeToString(kotlinx.serialization.serializer<GameState>(), sim.state) }.getOrNull()
                }
                if (encoded != null) {
                    withContext(Dispatchers.IO) {
                        saveRepo.writeSerialized(encoded)
                    }
                }
                delay(250L)
            }
        }
    }

    fun requestSave() {
        saveSignal.trySend(Unit)
    }

    val state: GameState get() = sim.state

    fun notifyUiChanged() {
        uiTick++
        hudTick++
    }

    fun notifyHudTick() {
        hudTick++
    }

    fun triggerHaptic(strong: Boolean = false) {
        if (!sim.state.hapticEnabled) return
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        val ms = if (strong) 26L else 12L
        val amp = if (strong) 140 else 75
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(VibrationEffect.createOneShot(ms, amp))
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(ms)
        }
    }

    fun showToast(msg: String) {
        if (toastMsg == null) {
            toastMsg = msg
            toastClearAtMs = System.currentTimeMillis() + 2800L
        } else if (toastMsg != msg && toastQueue.lastOrNull() != msg) {
            if (toastQueue.size >= 3) toastQueue.removeFirst()
            toastQueue.addLast(msg)
        }
    }

    fun updateParallax(nx: Float, ny: Float) {
        parallaxX = nx.coerceIn(-1f, 1f)
        parallaxY = ny.coerceIn(-1f, 1f)
        val strength = if (screenMode == ScreenMode.MENU) 1.25f else 0.32f
        renderer.setParallaxInput(parallaxX, parallaxY, strength)
    }

    fun syncSceneBgm() {
        val modalTag = when (activeModal) {
            ActiveModal.CONTEST -> "CONTEST"
            ActiveModal.SHOP -> "SHOP"
            else -> null
        }
        val key = BgmCatalog.resolveSceneBgmKey(
            mode = screenMode.name.lowercase(),
            activeTankId = sim.state.activeTankId,
            modalTag = modalTag,
            expSubView = expSubView,
            expPhase = expPhase
        )
        val variant = if (screenMode == ScreenMode.EXPEDITION && expSubView == "play" && expSpeciesId != null) {
            HabitatCatalog.getHabitatInfo(expSpeciesId!!).biome.id
        } else null
        audio.setBgm(key, variant)
        audio.setPausedState(screenMode == ScreenMode.PAUSED)
    }

    private fun startFrameLoop() {
        viewModelScope.launch {
            var lastNs = System.nanoTime()
            var smoothDt = 0.016f
            while (isActive) {
                val nowNs = System.nanoTime()
                val rawDt = ((nowNs - lastNs) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.05f)
                lastNs = nowNs
                smoothDt = smoothDt * 0.65f + rawDt * 0.35f
                val dt = smoothDt.coerceAtMost(0.045f)

                if (toastMsg != null && System.currentTimeMillis() >= toastClearAtMs) {
                    val next = toastQueue.removeFirstOrNull()
                    toastMsg = next
                    if (next != null) {
                        toastClearAtMs = System.currentTimeMillis() + 2200L
                    }
                }
                val nowMs = System.currentTimeMillis()
                if (departingNpcs.any { it.expiresAtMs <= nowMs }) {
                    departingNpcs = departingNpcs.filter { it.expiresAtMs > nowMs }
                    notifyUiChanged()
                }
                if (npcFeedbackMap.values.any { it.expiresAtMs <= nowMs }) {
                    npcFeedbackMap = npcFeedbackMap.filterValues { it.expiresAtMs > nowMs }
                }

                when (screenMode) {
                    ScreenMode.MENU -> {
                        stepMenuMascot(dt)
                        pushRendererSnapshot(
                            menuMascots,
                            "display_tank",
                            showMirror = false,
                            ownedPlantsOverride = setOf("plant_pistia", "plant_javamoss", "plant_anubias", "plant_vallisneria"),
                            ownedItemsOverride = setOf("soliter_heater", "shop_led_display", "auto_canister"),
                            ownedTankMatesOverride = mapOf("mate_rcs" to 4, "mate_amano" to 2, "mate_cory" to 1),
                            isMenuPreview = true
                        )
                    }
                    ScreenMode.PLAYING, ScreenMode.PAUSED -> {
                        sim.paused = (screenMode == ScreenMode.PAUSED)
                        if (screenMode == ScreenMode.PLAYING) {
                            sim.step(dt, renderer.worldSpanX, renderer.worldSpanY)
                        }
                        val activeTankId = sim.state.activeTankId
                        val visibleFishes = when {
                            activeTankId == "sell_tank" -> sim.state.fishes.filter { it.tankId == "sell_tank" }
                            activeTankId == "soliter_rack" -> emptyList()
                            else -> sim.state.fishes.filter { it.tankId == activeTankId }
                        }
                        val effectiveSelectedId = if (activeTankId == "sell_tank") {
                            val sel = sim.state.selectedFishId
                            if (sel != null && visibleFishes.any { it.id == sel }) sel
                            else {
                                val focusedCust = sim.state.shopCustomers.find { it.id == activeCustomerId }
                                    ?: sim.state.shopCustomers.firstOrNull()
                                focusedCust?.fishId?.takeIf { fid -> visibleFishes.any { it.id == fid } }
                            }
                        } else {
                            sim.state.selectedFishId
                        }

                        val fx = sim.consumeFxEvents(activeTankId)
                        for (ev in fx) {
                            if ((ev.type == "FRY_HATCH" || ev.type == "UNLOCK_SPECIES") && ev.msg != null) {
                                audio.playSfx("fanfare")
                                showToast(ev.msg)
                            }
                        }
                        renderer.enqueueFxEvents(fx.filter { it.type != "UNLOCK_SPECIES" })
                        pushRendererSnapshot(
                            visibleFishes,
                            activeTankId,
                            showMirror = sim.state.mirrorActive && activeTankId != "soliter_rack",
                            selectedFishIdOverride = effectiveSelectedId
                        )

                        if (screenMode == ScreenMode.PLAYING) {
                            hudAccum += dt
                            saveAccum += dt
                            if (hudAccum >= 0.45f) {
                                hudAccum = 0f
                                if (activeCustomerId == null || (sim.state.shopCustomers.none { it.id == activeCustomerId } && departingNpcs.none { it.cust.id == activeCustomerId })) {
                                    activeCustomerId = sim.state.shopCustomers.firstOrNull()?.id
                                }
                                // Refresh lightweight live HUD/timers without forcing heavy static modals to recompose
                                notifyHudTick()
                            }
                            if (saveAccum >= 1.5f) {
                                saveAccum = 0f
                                requestSave()
                            }
                        }
                    }
                    ScreenMode.EXPEDITION -> Unit
                }
                delay(16L)
            }
        }
    }

    private fun stepMenuMascot(dt: Float) {
        val elapsed = System.currentTimeMillis() / 1000.0
        val minX = if (renderer.isPortrait) 0.14f else 0.34f
        val minY = if (renderer.isPortrait) 0.44f else 0.22f
        for ((idx, mascot) in menuMascots.withIndex()) {
            val phase = idx * 2.15
            if (abs(mascot.x - mascot.targetX) < 0.06f && abs(mascot.y - mascot.targetY) < 0.06f) {
                val spanX = maxOf(0.18f, 0.86f - minX)
                val spanY = maxOf(0.20f, 0.82f - minY)
                mascot.targetX = minX + 0.06f + ((sin(elapsed * 0.65 + phase) * 0.5 + 0.5).toFloat() * spanX * 0.88f)
                mascot.targetY = minY + 0.06f + ((cos(elapsed * 0.48 + phase) * 0.5 + 0.5).toFloat() * spanY * 0.86f)
                mascot.targetZ = 0.22f + ((sin(elapsed * 0.38 + phase) * 0.5 + 0.5).toFloat() * 0.54f)
            }
            SwimKinematics.stepSwimKinematics(
                mascot,
                SwimTarget(mascot.targetX, mascot.targetY, mascot.targetZ),
                dt,
                SwimConfig(minX = minX, maxX = 0.86f, minY = minY, maxY = 0.84f, maxSpeed = 0.072f, maxTurnRate = 1.45f)
            )
            mascot.x = mascot.x.coerceIn(minX, 0.89f)
            mascot.y = mascot.y.coerceIn(minY, 0.87f)
        }
    }

    private fun pushRendererSnapshot(
        visibleFishes: List<FishEntity>,
        tankId: String,
        showMirror: Boolean,
        selectedFishIdOverride: String? = sim.state.selectedFishId,
        ownedPlantsOverride: Set<String>? = null,
        ownedItemsOverride: Set<String>? = null,
        ownedTankMatesOverride: Map<String, Int>? = null,
        isMenuPreview: Boolean = false
    ) {
        val t = sim.state.tanks[tankId]
        val fishSnaps = visibleFishes.map { f ->
            RenderFishSnapshot(
                id = f.id, speciesId = f.speciesId, stage = f.stage,
                tail = f.tail, pec = f.pec, pri = f.pri, sec = f.sec, pat = f.pat,
                mutationId = f.mutationId, isFictional = f.isFictional,
                isMutantColor = f.isMutantColor, isMutantTail = f.isMutantTail, isMutantFin = f.isMutantFin,
                rarity = f.rarity, customSpritePath = f.customSpritePath, customDepthPath = f.customDepthPath,
                customBodyScale = f.customBodyScale,
                x = f.x, y = f.y, z = f.z, vx = f.vx, vy = f.vy,
                facing = f.facing, yaw = f.yaw, yawRate = f.yawRate, pitch = f.pitch, pitchRate = f.pitchRate,
                forwardSpeed = f.forwardSpeed, glideFactor = f.glideFactor, swimCycle = f.swimCycle,
                aiState = f.aiState, isFlaring = f.isFlaring, gillFlare = f.gillFlare,
                finSpread = f.finSpread, buccalSwell = f.buccalSwell, stressPallor = f.stressPallor,
                colorIntensity = f.colorIntensity,
                disease = f.disease
            )
        }
        renderer.updateSnapshot(
            RenderFrameSnapshot(
                fishes = fishSnaps,
                tankId = tankId,
                ketapang = t?.ketapang ?: 28f,
                breedingPhase = t?.breedingPhase ?: "NONE",
                breedingStrategy = t?.breedingStrategy ?: "BUBBLE_NESTER",
                nestSize = t?.nestSize ?: 0f,
                pellets = sim.pellets.filter { it.tankId == tankId },
                showMirror = showMirror,
                selectedFishId = selectedFishIdOverride,
                ownedPlants = ownedPlantsOverride ?: sim.state.ownedPlants.toSet(),
                ownedItems = ownedItemsOverride ?: sim.state.ownedItems.toSet(),
                ownedTankMates = ownedTankMatesOverride ?: sim.state.ownedTankMates.toMap(),
                isMenuPreview = isMenuPreview
            )
        )
    }

    // === Navigation & Actions ===

    fun enterGame() {
        screenMode = ScreenMode.PLAYING
        activeModal = if (lastOfflineReport != null) ActiveModal.OFFLINE_REPORT else ActiveModal.NONE
        activePopover = ActivePopover.NONE
        hudHidden = false
        syncSceneBgm()
        notifyUiChanged()
    }

    fun showMenu() {
        requestSave()
        screenMode = ScreenMode.MENU
        activeModal = ActiveModal.NONE
        activePopover = ActivePopover.NONE
        inspVisible = false
        hudHidden = false
        syncSceneBgm()
        notifyUiChanged()
    }

    fun pauseGame() {
        if (screenMode == ScreenMode.PLAYING) {
            screenMode = ScreenMode.PAUSED
            activePopover = ActivePopover.NONE
            syncSceneBgm()
            notifyUiChanged()
        }
    }

    fun resumeGame() {
        if (screenMode == ScreenMode.PAUSED) {
            screenMode = ScreenMode.PLAYING
            syncSceneBgm()
            notifyUiChanged()
        }
    }

    fun resetNewGame() {
        val fresh = GameSimulation.createNewState()
        sim.resetState(fresh)
        audio.enabled = fresh.soundEnabled
        audio.setMusicEnabledState(fresh.musicEnabled)
        requestSave()
        activeCustomerId = null
        inspVisible = false
        activeModal = ActiveModal.NONE
        notifyUiChanged()
    }

    fun switchTank(tankId: String) {
        sim.state.activeTankId = tankId
        activePopover = ActivePopover.NONE
        inspVisible = false
        val fishesInTank = sim.state.fishes.filter { it.tankId == tankId }
        if (fishesInTank.isNotEmpty() && fishesInTank.none { it.id == sim.state.selectedFishId }) {
            sim.state.selectedFishId = fishesInTank.first().id
        }
        syncSceneBgm()
        notifyUiChanged()
    }

    fun selectFish(fishId: String, openInspector: Boolean = true) {
        sim.state.selectedFishId = fishId
        if (openInspector) inspVisible = true
        audio.playSfx("click")
        notifyUiChanged()
    }

    fun onTankTap(nx: Float, ny: Float, hitFishId: String?) {
        if (screenMode != ScreenMode.PLAYING || sim.state.activeTankId == "soliter_rack") return
        if (sim.state.activeTankId == "sell_tank") {
            if (hitFishId != null) {
                if (sim.state.selectedFishId == hitFishId) {
                    sim.state.selectedFishId = null
                    inspVisible = false
                    audio.playSfx("click")
                    notifyUiChanged()
                } else {
                    selectFish(hitFishId, openInspector = false)
                }
                return
            }
            if (sim.state.selectedFishId != null) {
                sim.state.selectedFishId = null
                inspVisible = false
                audio.playSfx("click")
                notifyUiChanged()
                return
            }
        }
        if (hitFishId != null) {
            selectFish(hitFishId, openInspector = true)
            return
        }
        sim.notifyTankTap(sim.state.activeTankId, nx, ny)
        renderer.enqueueFxEvents(listOf(id.bict.juragancupang.domain.model.FxEvent("TAP_RIPPLE", sim.state.activeTankId, nx, ny, 0.55f)))
        audio.playSfx("splash")
        notifyUiChanged()
    }

    fun cycleSelectedFish(delta: Int) {
        val tankId = sim.state.activeTankId
        val list = sim.state.fishes.filter { it.tankId == tankId }.ifEmpty { sim.state.fishes }
        if (list.isEmpty()) return
        val idx = list.indexOfFirst { it.id == sim.state.selectedFishId }.coerceAtLeast(0)
        val nextIdx = (idx + delta + list.size) % list.size
        sim.state.selectedFishId = list[nextIdx].id
        audio.playSfx("click")
        notifyUiChanged()
    }

    fun selectedFish(): FishEntity? =
        sim.state.fishes.find { it.id == sim.state.selectedFishId } ?: sim.state.fishes.firstOrNull()

    fun toggleSpeed() {
        sim.state.speedMultiplier = when (sim.state.speedMultiplier) {
            1 -> 2; 2 -> 4; else -> 1
        }
        audio.playSfx("click")
        notifyUiChanged()
    }

    fun openModal(modal: ActiveModal, fishId: String? = null) {
        if (fishId != null) appraisalFishId = fishId
        if (modal == ActiveModal.SHOP) lastBoughtFishId = null
        activePopover = ActivePopover.NONE
        activeModal = modal
        syncSceneBgm()
        notifyUiChanged()
    }

    fun closeModal() {
        activeModal = ActiveModal.NONE
        lastBoughtFishId = null
        syncSceneBgm()
        notifyUiChanged()
    }

    fun openExpeditionMap(focusTier: String? = null) {
        if (focusTier != null) expTierFilter = focusTier
        screenMode = ScreenMode.EXPEDITION
        expSubView = "map"
        expSpeciesId = null
        expResult = null
        expFailReason = null
        activeModal = ActiveModal.NONE
        activePopover = ActivePopover.NONE
        syncSceneBgm()
        notifyUiChanged()
    }

    fun launchExpedition(speciesId: String) {
        val res = sim.startHabitatExpedition(speciesId)
        if (!res.ok) {
            audio.playSfx("click")
            showToast(res.msg)
            return
        }
        expSpeciesId = speciesId
        expSubView = "play"
        expPhase = "TRAVEL"
        expResult = null
        expFailReason = null
        audio.playSfx("splash")
        syncSceneBgm()
        notifyUiChanged()
    }

    fun finishExpeditionSuccess(loot: ExpeditionFoodLoot, bonusCoins: Int = 0, maxCombo: Int = 0, perfects: Int = 0) {
        val spId = expSpeciesId ?: return
        val res = sim.completeHabitatExpedition(spId, loot)
        val extraParts = buildList {
            if (bonusCoins > 0) {
                sim.state.coins += bonusCoins
                add("+${CurrencyFmt.full(bonusCoins)} Harta Rawa")
            }
            if (res.foodReward.ketapangLeaves > 0) add("+${res.foodReward.ketapangLeaves} Ketapang Liar")
            val medTotal = res.foodReward.meds.values.sum()
            if (medTotal > 0) add("+$medTotal Obat Bioma")
            if (perfects > 0) add("${perfects}x Perfect Catch")
            if (maxCombo >= 2) add("Combo Max ${maxCombo}x")
        }
        expResult = if (extraParts.isNotEmpty()) {
            res.copy(msg = "${res.msg}\nBonus Ekspedisi: ${extraParts.joinToString(" · ")}")
        } else {
            res
        }
        requestSave()
        audio.playSfx("fanfare")
        triggerHaptic(strong = true)
        notifyUiChanged()
    }

    fun finishExpeditionFail(loot: ExpeditionFoodLoot) {
        val foodReward = sim.grantExpeditionFoodLoot(loot)
        val foodNote = buildList {
            if (foodReward.mosquitoes > 0) add("+${foodReward.mosquitoes} Jentik")
            if (foodReward.worms > 0) add("+${foodReward.worms} Cacing")
            if (foodReward.ketapangLeaves > 0) add("+${foodReward.ketapangLeaves} Ketapang")
            val medTotal = foodReward.meds.values.sum()
            if (medTotal > 0) add("+$medTotal Obat")
        }.joinToString(", ")
        expFailReason = "Jaring serok putus sebelum menangkap target Wild Betta!" +
            if (foodNote.isNotEmpty()) " Temuan terbawa pulang: $foodNote." else ""
        requestSave()
        notifyUiChanged()
    }

    fun runAndToast(action: () -> ActionResult, sfxOnOk: String? = "click") {
        val res = action()
        if (res.ok) {
            if (sfxOnOk != null) audio.playSfx(sfxOnOk)
            triggerHaptic(strong = sfxOnOk in setOf("coin", "fanfare", "splash"))
        }
        showToast(res.msg)
        requestSave()
        notifyUiChanged()
    }

    fun buyAndTreatFish(fish: FishEntity, medId: String) {
        val stock = sim.state.medStock[medId] ?: 0
        if (stock <= 0) {
            val buyRes = sim.buyMedicine(medId)
            if (!buyRes.ok) {
                audio.playSfx("click")
                showToast(buyRes.msg)
                notifyUiChanged()
                return
            }
        }
        val treatRes = sim.treatFish(fish, medId)
        audio.playSfx(if (treatRes.ok) "fanfare" else "click")
        if (treatRes.ok) triggerHaptic(strong = true)
        showToast(treatRes.msg)
        requestSave()
        notifyUiChanged()
    }

    fun buyAndFeedFish(fish: FishEntity, foodType: String) {
        val stock = sim.state.foodStock[foodType] ?: 0
        if (stock <= 0) {
            val buyRes = sim.buyFood(foodType, 5)
            if (!buyRes.ok) {
                audio.playSfx("click")
                showToast(buyRes.msg)
                notifyUiChanged()
                return
            }
        }
        val feedRes = sim.feedDirect(fish, foodType)
        audio.playSfx(if (feedRes.ok) "splash" else "click")
        if (feedRes.ok) triggerHaptic(strong = false)
        showToast(feedRes.msg)
        requestSave()
        notifyUiChanged()
    }

    fun buySpeciesFromShop(speciesId: String) {
        val res = sim.buySpecies(speciesId)
        if (res.ok) {
            audio.playSfx("coin")
            triggerHaptic(strong = true)
            lastBoughtFishId = res.fish?.id
        } else {
            audio.playSfx("click")
        }
        showToast(res.msg)
        requestSave()
        notifyUiChanged()
    }

    fun inspectFishAndSwitchTank(fish: FishEntity) {
        activeModal = ActiveModal.NONE
        activePopover = ActivePopover.NONE
        lastBoughtFishId = null
        sim.state.activeTankId = fish.tankId
        sim.state.selectedFishId = fish.id
        inspVisible = true
        inspTab = "care"
        audio.playSfx("click")
        syncSceneBgm()
        notifyUiChanged()
    }

    fun customerAct(custId: String, kind: String, strategy: String = "STANDARD") {
        val res = when (kind) {
            "accept" -> sim.acceptCustomerOffer(custId)
            "nego" -> sim.negotiateCustomerOffer(custId, strategy = strategy)
            else -> sim.dismissCustomer(custId)
        }
        val nowMs = System.currentTimeMillis()
        when (kind) {
            "accept" -> {
                if (res.walkedOut) {
                    audio.playSfx("click")
                    res.cust?.let { caught ->
                        val repStr = if (caught.repDelta < 0) "${caught.repDelta} Rep!" else "Batal!"
                        departingNpcs = departingNpcs.filter { it.cust.id != custId } +
                            DepartingNpcState(caught, repStr, nowMs + 1150L)
                        activeCustomerId = caught.id
                    }
                } else if (res.ok) {
                    audio.playSfx("coin")
                    res.cust?.let { packed ->
                        val repTag = if (packed.repDelta >= 0) "+${packed.repDelta} Rep" else "${packed.repDelta} Rep"
                        departingNpcs = departingNpcs.filter { it.cust.id != custId } +
                            DepartingNpcState(packed, "+${CurrencyFmt.compact(packed.offer)} · $repTag", nowMs + 1050L)
                        activeCustomerId = packed.id
                    }
                }
            }
            "nego" -> {
                if (res.walkedOut) {
                    audio.playSfx("click")
                    res.cust?.let { left ->
                        val isTantrum = left.profileId == "hobbyist"
                        val pop = if (isTantrum) "Tantrum! ${left.repDelta} Rep" else "Pergi! ${left.repDelta} Rep"
                        departingNpcs = departingNpcs.filter { it.cust.id != custId } +
                            DepartingNpcState(left, pop, nowMs + 1150L)
                        activeCustomerId = left.id
                    }
                } else {
                    audio.playSfx(if (res.accepted) "coin" else "click")
                    val popText = if (res.accepted) {
                        val d = res.cust?.lastDelta ?: 0
                        if (res.isPartialCounter) "Nego Ketat (+${CurrencyFmt.compact(d)})" else "+${CurrencyFmt.compact(d)}!"
                    } else {
                        "Tolak!"
                    }
                    npcFeedbackMap = npcFeedbackMap + (custId to NpcFeedbackState(
                        tag = if (res.accepted) "happy" else "annoyed",
                        popText = popText,
                        expiresAtMs = nowMs + 1400L
                    ))
                }
            }
            else -> {
                audio.playSfx("click")
                res.cust?.let { left ->
                    val pop = if (left.repDelta < 0) "Diusir! ${left.repDelta} Rep" else "Sampai jumpa!"
                    departingNpcs = departingNpcs.filter { it.cust.id != custId } +
                        DepartingNpcState(left, pop, nowMs + 950L)
                }
                if (activeCustomerId == custId) {
                    activeCustomerId = sim.state.shopCustomers.firstOrNull()?.id
                }
            }
        }
        showToast(res.msg)
        requestSave()
        notifyUiChanged()
    }

    fun runContestAndReport(fish: FishEntity, tier: String, deferFeedback: Boolean = false): ContestReport {
        val report = sim.runContest(fish, tier)
        if (!deferFeedback || !report.ok) {
            if (report.ok) {
                audio.playSfx(if (report.win) "fanfare" else "coin")
            }
            showToast(report.msg)
        }
        requestSave()
        notifyUiChanged()
        return report
    }

    fun revealContestResult(report: ContestReport) {
        if (!report.ok) return
        audio.playSfx(if (report.win) "fanfare" else if (report.runnerUp) "coin" else "click")
        showToast(report.msg)
        notifyUiChanged()
    }

    fun handleBackAction(): Boolean {
        if (activePopover != ActivePopover.NONE) {
            activePopover = ActivePopover.NONE
            return true
        }
        if (activeModal != ActiveModal.NONE) {
            closeModal()
            return true
        }
        if (screenMode == ScreenMode.EXPEDITION) {
            if (expSubView == "play") {
                expSubView = "map"
                syncSceneBgm()
            } else {
                enterGame()
            }
            return true
        }
        if (screenMode == ScreenMode.PAUSED) {
            resumeGame()
            return true
        }
        if (screenMode == ScreenMode.PLAYING) {
            if (hudHidden) {
                hudHidden = false
                return true
            }
            if (inspVisible) {
                inspVisible = false
                return true
            }
            pauseGame()
            return true
        }
        return false
    }

    fun getFishBitmap(fish: FishEntity?): Bitmap? =
        SpriteMutator.resolveFishBitmap(getApplication<Application>().assets, fish)

    fun getFishImageBitmap(fish: FishEntity?): ImageBitmap? {
        val sig = SpriteMutator.getMutantSignature(fish)
        imageBitmapCache[sig]?.let { return it }
        val bmp = getFishBitmap(fish) ?: return null
        return bmp.asImageBitmap().also { imageBitmapCache[sig] = it }
    }

    fun getAssetBitmap(path: String): Bitmap? =
        SpriteMutator.loadAssetBitmap(getApplication<Application>().assets, path)

    fun getAssetImageBitmap(path: String): ImageBitmap? {
        imageBitmapCache[path]?.let { return it }
        val bmp = getAssetBitmap(path) ?: return null
        return bmp.asImageBitmap().also { imageBitmapCache[path] = it }
    }

    override fun onCleared() {
        saveRepo.save(sim.state)
        audio.release()
        super.onCleared()
    }
}
