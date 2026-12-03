package id.bict.juragancupang.ui.screens

import id.bict.juragancupang.domain.model.CurrencyFmt
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.zIndex
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import id.bict.juragancupang.ui.theme.MythicAuraSpriteBackdrop
import id.bict.juragancupang.ui.theme.OceanCircleMedallion
import id.bict.juragancupang.ui.theme.StatBar
import id.bict.juragancupang.ui.theme.StudioColors
import id.bict.juragancupang.ui.theme.StudioIcons
import id.bict.juragancupang.ui.theme.drawOceanMedallionBezel
import id.bict.juragancupang.ui.theme.parseHexColor
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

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
                    // Translucent Deep Ocean Blue frosted veil over live 3D water (no solid black)
                    Modifier.background(
                        Brush.verticalGradient(
                            listOf(Color(0x88062445), Color(0x9E041933), Color(0xAD031224))
                        )
                    )
                } else {
                    Modifier
                }
            )
    ) {
        if (isSoliter) {
            // Soft blurred ocean-blue light diffusion behind the Soliter rack
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .blur(40.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0x4438BDF8), Color(0x220284C7), Color.Transparent)
                        )
                    )
            )
        }
        // Photo / Zen Mode: hides all HUD bars for unobstructed aquarium viewing
        if (vm.hudHidden && !isSoliter) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(10.dp)
            ) {
                CraftPill(
                    bgColor = StudioColors.HudPill,
                    borderColor = StudioColors.HudPillBorder,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clickable {
                            vm.audio.playSfx("click")
                            vm.hudHidden = false
                        }
                ) {
                    StudioIcons.Eye(StudioColors.Ink, 14.dp)
                    Text("Tampilkan HUD", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink)
                }
            }
            return
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // 1. Docked Teak & Brass Top Header Bar
            TopCabinetDock(vm)

            // 2. Slim First-Run Tip (dismisses in 1 tap)
            AnimatedVisibility(visible = !st.tutorialDone) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(StudioColors.GlassDeep)
                            .border(1.dp, StudioColors.Brass, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Ketuk ikan di akuarium untuk merawat, pindah ke Breeding untuk kawin, atau ke Kios untuk jual.",
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            color = StudioColors.Ink,
                            modifier = Modifier.weight(1f)
                        )
                        CraftButton(
                            text = "Siap",
                            tone = CraftTone.HONEY,
                            fontSize = 11.sp,
                            minHeight = 32.dp,
                            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp),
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

            // 3. Main Open Aquarium Stage (78%+ open viewport)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (isSoliter) {
                    SoliterRackGrid(vm)
                } else {
                    TankContextStrip(
                        vm = vm,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                }

                // Right Floating Quick-Action Rail (Toko, Kontes, Misi, Findex)
                val showKiosOverlay = st.activeTankId == "sell_tank" && (st.shopCustomers.isNotEmpty() || vm.departingNpcs.isNotEmpty())
                if (!isSoliter && !vm.inspVisible && vm.activePopover == ActivePopover.NONE && !showKiosOverlay) {
                    RightQuickActionRail(
                        vm = vm,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 10.dp)
                    )
                }

                // Kios Buyer Stage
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
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Compact Floating Fish Inspector (never overwhelms the aquarium)
                androidx.compose.animation.AnimatedVisibility(
                    visible = vm.inspVisible && vm.selectedFish() != null,
                    enter = fadeIn() + slideInVertically { it / 3 },
                    exit = fadeOut() + slideOutVertically { it / 3 },
                    modifier = if (isLandscape) {
                        Modifier
                            .align(Alignment.CenterEnd)
                            .widthIn(min = 340.dp, max = 400.dp)
                            .fillMaxHeight()
                            .padding(8.dp)
                    } else {
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .heightIn(max = 530.dp)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    }
                ) {
                    vm.selectedFish()?.let { fish ->
                        InspectorPanel(vm = vm, fish = fish, modifier = Modifier.fillMaxSize())
                    }
                }

                // Tap outside popover to dismiss without leaking tap into 3D tank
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

            // 4. Grounded Teak & Brass Aquarium Stand (Room Tabs + 5 Primary Tools)
            BottomCabinetDock(vm)
        }
    }
}

@Composable
private fun TopCabinetDock(vm: GameViewModel) {
    val _hud = vm.hudTick
    val st = vm.state
    val coinsTxt = if (st.betaUnlimitedCoins) "∞" else CurrencyFmt.full(st.coins)
    val isSoliter = st.activeTankId == "soliter_rack"
    val roomLabel = when (st.activeTankId) {
        "soliter_rack" -> "Rak Soliter"
        "breeding_tank" -> "Kolam Breeding"
        "sell_tank" -> "Kios Etalase"
        else -> "Tank Aquascape"
    }
    val avatarBmp = vm.selectedFish()?.let { vm.getFishImageBitmap(it) }
        ?: vm.getAssetImageBitmap("game/bettas/splendens_halfmoon.png")

    val activeTank = st.tanks[st.activeTankId]
    val wq = activeTank?.waterQuality?.roundToInt() ?: 92
    val wqLow = wq < 60
    val fishesInTank = st.fishes.filter { it.tankId == st.activeTankId }
    val activeFish = fishesInTank.find { it.id == st.selectedFishId } ?: fishesInTank.firstOrNull()
    val sickAny = fishesInTank.any { it.disease != null }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Black notch/status-bar strip so the ocean-glass header stays slim and proportional
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                .background(
                    Brush.verticalGradient(listOf(Color(0x9C0D4170), Color(0xB8041428)))
                )
                .drawBehind {
                    drawOceanMedallionBezel(cornerRadiusPx = 22.dp.toPx(), accentColor = StudioColors.CyanIce, showGlints = false)
                }
                .border(
                    1.2.dp,
                    Brush.verticalGradient(listOf(StudioColors.GlassBorderBright, StudioColors.OceanAccent)),
                    RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
                )
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .blur(24.dp)
                    .background(Brush.verticalGradient(listOf(Color(0x4038BDF8), Color(0x160284C7), Color(0x24075985))))
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
            // Row 1: Avatar + Title on left, Coins + Rep + Pause + Eye on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    OceanCircleMedallion(size = 38.dp) {
                        if (avatarBmp != null) {
                            Image(bitmap = avatarBmp, contentDescription = "Avatar", modifier = Modifier.fillMaxSize().padding(4.dp), contentScale = ContentScale.Fit)
                        } else {
                            StudioIcons.Fish(StudioColors.CyanIce, 18.dp)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            "Betta Studio 3D",
                            fontFamily = AveriaDisplayFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            lineHeight = 16.sp,
                            color = StudioColors.Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            roomLabel,
                            fontSize = 10.5.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StudioColors.Sky,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CraftPill(
                        bgColor = StudioColors.CabinetBot,
                        borderColor = StudioColors.GlassBorder,
                        minHeight = 32.dp
                    ) {
                        StudioIcons.Coin(StudioColors.Honey, 14.dp)
                        Text(
                            coinsTxt,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StudioColors.CyanIce,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }

                    val repLow = st.shopReputation < 15
                    CraftPill(
                        bgColor = if (repLow) Color(0xFF4A1822) else StudioColors.CabinetBot,
                        borderColor = if (repLow) StudioColors.Coral else StudioColors.GlassBorderBright,
                        minHeight = 32.dp
                    ) {
                        StudioIcons.Star(if (repLow) StudioColors.Coral else StudioColors.Honey, 12.dp)
                        Text(
                            "${st.shopReputation}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (repLow) Color(0xFFFFB4BE) else StudioColors.Ink,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }

                    OceanCircleMedallion(
                        size = 36.dp,
                        onClick = {
                            vm.audio.playSfx("click")
                            vm.pauseGame()
                        }
                    ) {
                        StudioIcons.Pause(StudioColors.Ink, 14.dp)
                    }

                    if (!isSoliter) {
                        OceanCircleMedallion(
                            size = 36.dp,
                            onClick = {
                                vm.audio.playSfx("click")
                                vm.activePopover = ActivePopover.NONE
                                vm.inspVisible = false
                                vm.hudHidden = true
                            }
                        ) {
                            StudioIcons.Eye(StudioColors.Ink, 14.dp)
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(StudioColors.GlassBorder.copy(alpha = 0.45f))
            )

            // Row 2 (Docked cleanly inside TopCabinetDock): Air %, Speed 1x, and Fish Inspect Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    CraftPill(
                        bgColor = StudioColors.CabinetBot,
                        borderColor = if (wqLow) StudioColors.Coral else StudioColors.GlassBorder,
                        minHeight = 28.dp,
                        modifier = Modifier.clickable {
                            vm.audio.playSfx("click")
                            vm.activePopover = if (vm.activePopover == ActivePopover.WATER_CARE) ActivePopover.NONE else ActivePopover.WATER_CARE
                        }
                    ) {
                        StudioIcons.WaterDrop(if (wqLow) StudioColors.Coral else StudioColors.Sky, 12.dp)
                        Text(
                            "Air $wq%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (wqLow) Color(0xFFFFB4BE) else StudioColors.Ink,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                    CraftPill(
                        bgColor = if (st.speedMultiplier > 1) StudioColors.Honey else StudioColors.CabinetBot,
                        borderColor = if (st.speedMultiplier > 1) Color(0xFFBAE6FD) else StudioColors.GlassBorder,
                        minHeight = 28.dp,
                        modifier = Modifier.clickable { vm.toggleSpeed() }
                    ) {
                        Text(
                            "${st.speedMultiplier}x",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (st.speedMultiplier > 1) StudioColors.WoodDark else StudioColors.Ink,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                if (activeFish != null && !vm.inspVisible) {
                    CraftPill(
                        bgColor = if (sickAny) Color(0xFF4A1822) else StudioColors.CabinetBot,
                        borderColor = if (sickAny) StudioColors.Coral else StudioColors.GlassBorderBright,
                        minHeight = 28.dp,
                        modifier = Modifier
                            .widthIn(max = 220.dp)
                            .clickable { vm.selectFish(activeFish.id, openInspector = true) }
                    ) {
                        StudioIcons.Fish(if (sickAny) StudioColors.Coral else StudioColors.CyanIce, 14.dp)
                        Text(
                            if (sickAny) "Cek Ikan (${fishesInTank.size}) · Sakit!" else "${activeFish.name} (${fishesInTank.size})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (sickAny) Color(0xFFFFB4BE) else StudioColors.Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun RightQuickActionRail(vm: GameViewModel, modifier: Modifier = Modifier) {
    val missionBadge = vm.sim.getClaimableMissionCount()
    val btnAssetPaths = listOf(
        "game/ui/ui_btn_toko.png",
        "game/ui/ui_btn_kontes.png",
        "game/ui/ui_btn_misi.png",
        "game/ui/ui_btn_findex.png"
    )
    val items: List<Triple<String, @Composable () -> Unit, () -> Unit>> = listOf(
        Triple("Toko", { StudioIcons.Shop(StudioColors.Honey, 18.dp) }) { vm.openModal(ActiveModal.SHOP) },
        Triple("Kontes", { StudioIcons.Trophy(StudioColors.Honey, 18.dp) }) { vm.openModal(ActiveModal.CONTEST) },
        Triple("Misi", { StudioIcons.MenuGrid(StudioColors.Sky, 18.dp) }) { vm.openModal(ActiveModal.MISSIONS) },
        Triple("Findex", { StudioIcons.Fish(StudioColors.Sky, 18.dp) }) { vm.openModal(ActiveModal.ENCYCLOPEDIA) }
    )
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items.forEachIndexed { idx, (label, icon, onClick) ->
            val hasBadge = idx == 2 && missionBadge > 0
            val btnBmp = remember(idx) { vm.getAssetImageBitmap(btnAssetPaths[idx]) }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .widthIn(min = 52.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        vm.audio.playSfx("click")
                        onClick()
                    }
            ) {
                Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                    if (btnBmp != null) {
                        Image(
                            bitmap = btnBmp,
                            contentDescription = label,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        OceanCircleMedallion(size = 42.dp) {
                            icon()
                        }
                    }
                    if (hasBadge) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 2.dp, y = (-2).dp)
                                .size(17.dp)
                                .clip(CircleShape)
                                .background(StudioColors.Coral)
                                .border(1.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "$missionBadge",
                                fontSize = 9.sp,
                                lineHeight = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                Text(
                    label,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioColors.Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .widthIn(min = 48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xCC0B3866), Color(0xEB041428))))
                        .border(1.dp, Brush.verticalGradient(listOf(StudioColors.CyanIce, StudioColors.OceanAccent)), RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun TankContextStrip(vm: GameViewModel, modifier: Modifier = Modifier) {
    val _hud = vm.hudTick
    val st = vm.state
    val tankId = st.activeTankId
    val tank = st.tanks[tankId] ?: return
    val fishesInTank = st.fishes.filter { it.tankId == tankId }

    Column(
        modifier = modifier.widthIn(max = 620.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        when (tankId) {
            "breeding_tank" -> {
                val adults = fishesInTank.filter { it.stage == "ADULT" }
                val fryCount = fishesInTank.count { it.stage == "FRY" || it.stage == "JUVENILE" }
                val stratTag = if (tank.breedingStrategy == "MOUTHBROODER") "Mouthbrooder" else "Sarang ${tank.nestSize.toInt()}%"
                val phaseLabel = when (tank.breedingPhase) {
                    "SEPARATED_CHIMNEY" -> "Sekat · $stratTag"
                    "READY_TO_RELEASE" -> "Siap Kawin!"
                    "SPAWNING_EMBRACE" -> "Memijah..."
                    "INCUBATING" -> if (tank.breedingStrategy == "MOUTHBROODER") "Pengeraman ${ceil(tank.phaseTimer).toInt()}s" else "Telur ${ceil(tank.phaseTimer).toInt()}s"
                    "FRY_FREE_SWIM" -> "Burayak ($fryCount)"
                    else -> "Pilih 2 Indukan"
                }
                val catActive = st.useLabCatalyst && st.labCatalystStock > 0
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(StudioColors.GlassDeep)
                        .border(1.dp, StudioColors.GlassBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 9.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(phaseLabel, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.Honey)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (catActive) StudioColors.Honey else StudioColors.CabinetBot)
                                .border(1.dp, if (catActive) Color(0xFFBAE6FD) else StudioColors.BrassSoft, RoundedCornerShape(999.dp))
                                .clickable {
                                    if (st.labCatalystStock <= 0) vm.showToast("Stok Katalis habis — beli di Toko!")
                                    else {
                                        st.useLabCatalyst = !st.useLabCatalyst
                                        vm.audio.playSfx("click")
                                        vm.showToast(if (st.useLabCatalyst) "Katalis Bio-Lab aktif!" else "Katalis dimatikan.")
                                        vm.notifyUiChanged()
                                    }
                                }
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                if (catActive) "Katalis ON" else "Katalis (${st.labCatalystStock})",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (catActive) StudioColors.WoodDark else StudioColors.Ink
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CraftButton("Pasangkan", tone = CraftTone.SKY, fontSize = 11.sp, minHeight = 36.dp, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp), modifier = Modifier.weight(1f)) {
                            vm.openModal(ActiveModal.QUICK_PAIR)
                        }
                        if (adults.size == 2) {
                            CraftButton("Prediksi F1", tone = CraftTone.WOOD, fontSize = 11.sp, minHeight = 36.dp, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp), modifier = Modifier.weight(1f)) {
                                vm.openModal(ActiveModal.BREEDING_PREDICT)
                            }
                            if (tank.breedingPhase == "SEPARATED_CHIMNEY" || tank.breedingPhase == "READY_TO_RELEASE") {
                                CraftButton(
                                    if (catActive) "Kawinkan" else "Kawin ${CurrencyFmt.compact(-35)}",
                                    tone = CraftTone.HONEY,
                                    fontSize = 11.sp,
                                    minHeight = 36.dp,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    vm.runAndToast({ vm.sim.releaseBarrierAndSpawn() }, "splash")
                                }
                            }
                        }
                        if ((st.medStock["med_methylene"] ?: 0) > 0) {
                            CraftButton("Methylene (${st.medStock["med_methylene"]})", tone = CraftTone.SKY, fontSize = 10.5.sp, minHeight = 36.dp, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp), modifier = Modifier.weight(1f)) {
                                vm.runAndToast({ vm.sim.sterilizeBreedingWithMethylene() }, "splash")
                            }
                        }
                        if (tank.breedingPhase == "INCUBATING" && !tank.femalePulledSafely) {
                            CraftButton("Angkat Betina", tone = CraftTone.LEAF, fontSize = 11.sp, minHeight = 36.dp, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp), modifier = Modifier.weight(1f)) {
                                vm.runAndToast({ vm.sim.pullFemaleAfterSpawn() }, "click")
                            }
                        }
                        if (fishesInTank.size > adults.size) {
                            CraftButton("Pilah ($fryCount)", tone = CraftTone.LEAF, fontSize = 11.sp, minHeight = 36.dp, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp), modifier = Modifier.weight(1f)) {
                                vm.runAndToast({ vm.sim.graduateBreedingOffspring() }, "coin")
                            }
                        }
                    }
                }
            }

            "sell_tank" -> {
                val trend = ShopCatalog.getMarketTrendDef(st.marketTrend)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(StudioColors.GlassDeep)
                        .border(1.dp, StudioColors.GlassBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 9.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Etalase ${fishesInTank.size}/${tank.capacity}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = StudioColors.Ink
                        )
                        Text(
                            if (fishesInTank.isEmpty()) "Belum ada ikan dipajang" else "Tren: ${trend.label} (+${trend.bonusPct}%)",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (fishesInTank.isEmpty()) StudioColors.Honey else StudioColors.Leaf
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CraftButton("Pajang Ikan", tone = CraftTone.HONEY, fontSize = 11.sp, minHeight = 36.dp, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp), modifier = Modifier.weight(1f)) {
                            vm.openModal(ActiveModal.STOCK_ETALASE)
                        }
                        CraftButton("Pembeli", tone = CraftTone.SKY, fontSize = 11.sp, minHeight = 36.dp, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp), modifier = Modifier.weight(1f)) {
                            val res = vm.sim.summonKiosBuyer()
                            if (res.ok && res.cust != null) {
                                vm.activeCustomerId = res.cust.id
                                vm.audio.playSfx("click")
                            }
                            vm.showToast(res.msg)
                            vm.notifyUiChanged()
                        }
                        if (fishesInTank.isNotEmpty()) {
                            CraftButton("Grosir 72%", tone = CraftTone.CORAL, fontSize = 11.sp, minHeight = 36.dp, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp), modifier = Modifier.weight(1f)) {
                                vm.runAndToast({ vm.sim.sellAllKiosWholesale() }, "coin")
                            }
                        }
                    }
                    val queueList = st.shopCustomers
                    if (queueList.size > 1) {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            for (c in queueList) {
                                val isActive = c.id == vm.activeCustomerId
                                val bmp = vm.getAssetImageBitmap(c.avatarPath)
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (isActive) StudioColors.Honey else StudioColors.CabinetBot)
                                        .border(1.dp, if (isActive) StudioColors.WoodDark else StudioColors.BrassSoft, RoundedCornerShape(999.dp))
                                        .clickable {
                                            vm.audio.playSfx("click")
                                            vm.activeCustomerId = c.id
                                            vm.notifyUiChanged()
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (bmp != null) Image(bitmap = bmp, contentDescription = c.npcName, modifier = Modifier.size(16.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                                    Text("${c.npcName} · ${CurrencyFmt.compact(c.offer)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isActive) StudioColors.WoodDark else StudioColors.Ink)
                                }
                            }
                        }
                    }
                }
            }

            else -> Unit
        }
    }
}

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
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Warm Teak Rack Header Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(11.dp))
                .background(StudioColors.CabinetMid)
                .border(1.dp, StudioColors.BrassSoft, RoundedCornerShape(11.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "Rak Toples (${solFishes.size}/$cap)",
                fontFamily = AveriaDisplayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = StudioColors.Ink,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (hasDivider) Color(0xFF0B3B3A) else StudioColors.CabinetBot)
                    .border(1.dp, if (hasDivider) StudioColors.Leaf else StudioColors.BrassSoft, RoundedCornerShape(999.dp))
                    .clickable(enabled = !hasDivider) {
                        vm.shopTab = "ITEMS"
                        vm.openModal(ActiveModal.SHOP)
                    }
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    if (hasDivider) "Sekat Aktif" else "+ Sekat",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (hasDivider) Color(0xFF86EFAC) else StudioColors.Honey
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (hasHeater) Color(0xFF0E3E66) else StudioColors.CabinetBot)
                    .border(1.dp, if (hasHeater) StudioColors.Honey else StudioColors.BrassSoft, RoundedCornerShape(999.dp))
                    .clickable(enabled = !hasHeater) {
                        vm.shopTab = "ITEMS"
                        vm.openModal(ActiveModal.SHOP)
                    }
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    if (hasHeater) "${String.format("%.1f", solTemp)}°C Heater" else "${String.format("%.1f", solTemp)}°C (+Heater)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (hasHeater) StudioColors.Honey else StudioColors.CatalogMuted,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }

        // Clean Shelf Cards (zero micro-badge sprawl!)
        LazyVerticalGrid(
            columns = GridCells.Fixed(cols),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(cap) { slotIdx ->
                val f = slotMap[slotIdx]
                val isSelected = f != null && f.id == st.selectedFishId
                val borderTint = when {
                    isSelected -> StudioColors.Honey
                    f?.disease != null -> StudioColors.Coral
                    else -> StudioColors.BrassSoft
                }

                CraftCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(206.dp)
                        .clickable {
                            if (f != null) vm.selectFish(f.id, openInspector = true)
                            else {
                                vm.audio.playSfx("click")
                                vm.shopTab = "FISH"
                                vm.openModal(ActiveModal.SHOP)
                            }
                        },
                    bgColor = if (isSelected) Color(0xFF153D5E) else StudioColors.GlassCard,
                    borderColor = if (isSelected) StudioColors.Sky else borderTint,
                    cornerRadius = 15.dp,
                    elevationLip = 2.5.dp,
                    contentPadding = PaddingValues(8.dp)
                ) {
                    if (f != null) {
                        val eval = GradingEngine.evaluateFishGrade(f)
                        val imgBmp = vm.getFishImageBitmap(f)
                        val gradeAccent = parseHexColor(eval.gradeDef.colorHex, StudioColors.Honey)

                        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(102.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(Brush.verticalGradient(listOf(Color(0xFF288FB0), StudioColors.JarWaterMid, Color(0xFF072330))))
                                    .border(1.3.dp, if (f.disease != null) StudioColors.Coral else StudioColors.Sky.copy(alpha = 0.72f), RoundedCornerShape(11.dp))
                            ) {
                                AnimatedSoliterFishContent(
                                    fish = f,
                                    imgBmp = imgBmp,
                                    slotIdx = slotIdx,
                                    loadAsset = vm::getAssetImageBitmap
                                )
                                f.disease?.let {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(5.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(StudioColors.Coral)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("Sakit", color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(5.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xD9071822))
                                        .border(1.dp, gradeAccent.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(eval.grade, color = gradeAccent, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }

                            Text(
                                f.name,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = StudioColors.Ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Clean dual vital bars (no noisy % micro-text!)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                CleanMicroBar(f.health / 100f, if (f.health < 45f) StudioColors.Coral else StudioColors.Leaf, Modifier.weight(1f))
                                CleanMicroBar(f.hunger / 100f, StudioColors.Honey, Modifier.weight(1f))
                            }
                            Spacer(Modifier.weight(1f))

                            if (f.disease != null) {
                                CraftButton(
                                    text = "Obati",
                                    tone = CraftTone.CORAL,
                                    fontSize = 11.sp,
                                    minHeight = 44.dp,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { vm.selectFish(f.id, openInspector = true) }
                                )
                            } else {
                                CraftButton(
                                    text = "Pakan",
                                    tone = CraftTone.SKY,
                                    fontSize = 11.sp,
                                    minHeight = 44.dp,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        vm.sim.state.selectedFishId = f.id
                                        vm.runAndToast({ vm.sim.feedDirect(f, st.selectedFoodType) }, "splash")
                                    }
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(102.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(Brush.verticalGradient(listOf(Color(0x551A6B82), Color(0x88092334))))
                                    .border(1.dp, Brush.verticalGradient(listOf(StudioColors.GlassBorderBright, StudioColors.GlassBorder)), RoundedCornerShape(11.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                                    drawRoundRect(
                                        color = Color(0x664CC9F0),
                                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                                        style = Stroke(width = 1.4.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
                                    )
                                }
                                Text("Toples #${slotIdx + 1}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.CatalogMuted)
                            }
                            Text("Slot Kosong", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = StudioColors.CatalogMuted)
                            Spacer(Modifier.weight(1f))
                            CraftButton(
                                text = "+ Isi Cupang",
                                tone = CraftTone.WOOD,
                                fontSize = 11.sp,
                                minHeight = 44.dp,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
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
private fun AnimatedSoliterFishContent(
    fish: FishEntity,
    imgBmp: androidx.compose.ui.graphics.ImageBitmap?,
    slotIdx: Int,
    loadAsset: (String) -> androidx.compose.ui.graphics.ImageBitmap?
) {
    val isSick = fish.disease != null
    val isFlaring = fish.isFlaring || fish.aiState == "FLARING"
    val phaseOff = (slotIdx * 0.85f) % (2f * PI.toFloat())
    val inf = rememberInfiniteTransition(label = "soliter_$slotIdx")
    val t by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSick) 7800 else 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "soliter_phase"
    )
    val bubbleT by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "soliter_bubbles"
    )

    val angle = t + phaseOff
    val vx = cos(angle)
    val swimAmpX = if (isSick) 10f else if (isFlaring) 24f else 30f
    val swimAmpY = if (isSick) 5f else 11f
    val tx = sin(angle) * swimAmpX
    val ty = sin(angle * 2f) * swimAmpY + (if (isSick) 14f else 0f)
    val facingSign = if (vx >= -0.05f) 1f else -1f
    val flareBreath = if (isFlaring) 1.04f + sin(angle * 4f) * 0.03f else 1f + sin(angle * 2f) * 0.015f
    val pitchDeg = (cos(angle * 2f) * (if (isSick) 2.5f else 5.5f)) * facingSign

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        // Sunlit water rays
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0x337DD3FC), Color.Transparent),
                startY = 0f,
                endY = h * 0.65f
            )
        )
        // Sandy tank floor & subtle aquatic foliage silhouettes
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0x00000000), Color(0x889C8254)),
                startY = h * 0.80f,
                endY = h
            )
        )
        drawOval(color = Color(0x88228B4E), topLeft = Offset(w * 0.04f, h * 0.68f), size = Size(w * 0.16f, h * 0.24f))
        drawOval(color = Color(0x88166D3B), topLeft = Offset(w * 0.80f, h * 0.72f), size = Size(w * 0.16f, h * 0.20f))
        // Subtle water surface meniscus
        drawLine(
            color = Color(0x77CCF5FF),
            start = Offset(w * 0.04f, h * 0.10f),
            end = Offset(w * 0.96f, h * 0.10f),
            strokeWidth = 1.6.dp.toPx()
        )
        // 3 rising micro-bubbles
        for (b in 0..2) {
            val prog = (bubbleT + b * 0.33f + slotIdx * 0.17f) % 1f
            val bx = w * (0.24f + b * 0.26f) + sin(prog * 6.28f + b) * 3.dp.toPx()
            val by = h * (0.86f - prog * 0.74f)
            drawCircle(
                color = Color(0x77DDF9FF),
                radius = (1.6f + b * 0.5f).dp.toPx(),
                center = Offset(bx, by)
            )
        }
    }

    MythicAuraSpriteBackdrop(
        mutationId = fish.mutationId,
        loadAsset = loadAsset
    )

    if (imgBmp != null) {
        Image(
            bitmap = imgBmp,
            contentDescription = fish.name,
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .graphicsLayer {
                    translationX = tx
                    translationY = ty
                    scaleX = facingSign * flareBreath
                    scaleY = flareBreath
                    rotationZ = pitchDeg
                },
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
private fun CleanMicroBar(progress: Float, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(6.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(StudioColors.CabinetBot)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0.06f, 1f))
                .clip(RoundedCornerShape(999.dp))
                .background(color)
        )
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

    val activeTab = if (vm.inspTab == "move") "move" else "care"

    CraftCard(
        modifier = modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        bgColor = StudioColors.CatalogBg,
        borderColor = if (fish.disease != null) StudioColors.Coral else StudioColors.Brass,
        cornerRadius = 15.dp,
        elevationLip = 3.5.dp,
        contentPadding = PaddingValues(10.dp)
    ) {
        // 1. HTML-style Header: Name + Meta + AI behavior on left, compact "Tutup" on right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 6.dp), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(fish.name, fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = StudioColors.CatalogInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${sp.name} · ${fish.stage} · ${if (fish.sex == "MALE") "Jantan" else "Betina"} · Piala ${fish.trophies}", fontSize = 10.sp, color = StudioColors.CatalogMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Perilaku: ${GameSimulation.getAiLabel(fish.aiState)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StudioColors.Honey, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            CraftButton(
                text = "Tutup",
                tone = CraftTone.CATALOG,
                fontSize = 10.sp,
                minHeight = 28.dp,
                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                onClick = { vm.inspVisible = false }
            )
        }

        // 2. Compact ◀ 1 / N ▶ Nav Row (exact HTML insp-nav-row proportions)
        if (tankFishes.size > 1) {
            Spacer(Modifier.height(5.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(StudioColors.CatalogSoft)
                    .border(1.dp, StudioColors.CatalogBorder, RoundedCornerShape(9.dp))
                    .padding(horizontal = 5.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CraftButton("◀", tone = CraftTone.CATALOG, fontSize = 10.sp, minHeight = 26.dp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 2.dp)) {
                    vm.cycleSelectedFish(-1)
                }
                Text("$posIdx / ${tankFishes.size}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioColors.CatalogInk, style = TextStyle(fontFeatureSettings = "tnum"))
                CraftButton("▶", tone = CraftTone.CATALOG, fontSize = 10.sp, minHeight = 26.dp, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 2.dp)) {
                    vm.cycleSelectedFish(1)
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // 3. Dedicated Aqua Spotlight Preview Banner (matches Detail Ikan mockup)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(94.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFF28A4CC), StudioColors.JarWaterMid, StudioColors.GlassDeep)
                    )
                )
                .border(1.5.dp, if (fish.disease != null) StudioColors.Coral else StudioColors.Sky.copy(alpha = 0.78f), RoundedCornerShape(12.dp))
        ) {
            MythicAuraSpriteBackdrop(
                mutationId = fish.mutationId,
                loadAsset = vm::getAssetImageBitmap
            )

            if (imgBmp != null) {
                Image(bitmap = imgBmp, contentDescription = fish.name, modifier = Modifier.fillMaxSize().padding(6.dp), contentScale = ContentScale.Fit)
            }
            if (fish.disease != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(StudioColors.Coral)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("Sakit", color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xD9071929))
                    .border(1.dp, rarAccent, RoundedCornerShape(999.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(rarDef.label, color = StudioColors.Ink, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(StudioColors.Honey)
                    .border(1.dp, StudioColors.WoodDark, RoundedCornerShape(999.dp))
                    .clickable { vm.openModal(ActiveModal.APPRAISAL, fish.id) }
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text("Grade ${eval.grade} · ${CurrencyFmt.compact(valuation.finalPrice)}", color = StudioColors.WoodDark, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, style = TextStyle(fontFeatureSettings = "tnum"))
            }
        }

        Spacer(Modifier.height(6.dp))

        ShopCatalog.getMythicAuraSummary(fish.mutationId)?.let { auraSummary ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xCC0A2D4D))
                    .border(1.dp, StudioColors.CyanIce.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    auraSummary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioColors.CyanIce,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(6.dp))
        }

        // 4. Compact 2-Tab Row (Rawat & Latih | Pindah & Jual)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(9.dp))
                .background(StudioColors.CatalogSoft)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for ((tabId, label) in listOf("care" to "Rawat & Latih", "move" to "Pindah & Jual")) {
                val sel = activeTab == tabId
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (sel) StudioColors.CabinetTop else Color.Transparent)
                        .then(if (sel) Modifier.border(1.dp, StudioColors.Brass, RoundedCornerShape(7.dp)) else Modifier)
                        .clickable {
                            vm.audio.playSfx("click")
                            vm.inspTab = tabId
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        fontSize = 11.sp,
                        fontWeight = if (sel) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (sel) StudioColors.Honey else StudioColors.CatalogMuted
                    )
                }
            }
        }

        Spacer(Modifier.height(7.dp))

        // 5. Compact Scannable Body (fits all vitals + feed + train cleanly without clipping Sehat/Kenyang)
        Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (activeTab == "care") {
                // Single-line horizontal stat rows (Kesehatan, Kenyang, Mental, Stres, Warna)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CompactInspStatRow("Sehat", fish.health, StudioColors.Leaf)
                    CompactInspStatRow("Kenyang", fish.hunger, StudioColors.Honey)
                    CompactInspStatRow("Mental", fish.mental, StudioColors.Sky)
                    CompactInspStatRow("Stres", fish.stress, StudioColors.Coral)
                    CompactInspStatRow("Warna", fish.colorIntensity, Color(0xFFC084FC))
                }

                fish.disease?.let { disId ->
                    val dis = ShopCatalog.getDiseaseDef(disId)
                    val med = dis?.let { ShopCatalog.getMedicineItem(it.cureMedId) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color(0xFF4A1822))
                            .border(1.dp, StudioColors.Coral, RoundedCornerShape(9.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Sakit: ${dis?.name ?: disId}", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFB4BE), modifier = Modifier.weight(1f))
                        if (med != null) {
                            val stock = st.medStock[med.id] ?: 0
                            CraftButton(
                                if (stock > 0) "Obati ($stock)" else "Obati ${CurrencyFmt.compact(med.price)}",
                                tone = if (stock > 0) CraftTone.LEAF else CraftTone.HONEY,
                                fontSize = 10.sp,
                                minHeight = 28.dp,
                                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                if (stock > 0) vm.runAndToast({ vm.sim.treatFish(fish, med.id) }, "fanfare")
                                else vm.buyAndTreatFish(fish, med.id)
                            }
                        }
                    }
                }

                // Calm Teak Feed row (clean hierarchy: ★ favorite, ✕ disliked, no neon rainbow clutter)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    for ((type, label) in listOf("PELLET" to "Pelet", "MOSQUITO" to "Jentik", "WORMS" to "Cacing")) {
                        val spec = GameSimulation.FOOD_SPECS.getValue(type)
                        val stock = st.foodStock[type] ?: 0
                        val aff = GameSimulation.getFoodAffinity(fish, type)
                        val affTag = when (aff.tier) {
                            "FAVORITE" -> "★ "
                            "DISLIKED" -> "✕ "
                            else -> ""
                        }
                        val btnText = if (stock > 0) "$affTag$label ($stock)" else "$affTag+$label ${CurrencyFmt.compact(spec.cost)}"
                        CraftButton(
                            text = btnText,
                            tone = if (aff.tier == "FAVORITE" && stock > 0) CraftTone.WOOD else CraftTone.CATALOG,
                            fontSize = 10.sp,
                            minHeight = 32.dp,
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (stock > 0) vm.runAndToast({ vm.sim.feedDirect(fish, type) }, "splash")
                            else vm.buyAndFeedFish(fish, type)
                        }
                    }
                }

                // Primary Action Row: Train & Contest
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CraftButton(if (fish.mirrorCooldown > 0f) "Cermin (${ceil(fish.mirrorCooldown).toInt()}s)" else "Latih Cermin", tone = CraftTone.LEAF, fontSize = 10.5.sp, minHeight = 34.dp, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp), modifier = Modifier.weight(1f)) {
                        vm.runAndToast({ vm.sim.trainMirror(fish) }, "splash")
                    }
                    CraftButton("Ikut Kontes", tone = CraftTone.HONEY, fontSize = 10.5.sp, minHeight = 34.dp, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp), modifier = Modifier.weight(1f)) {
                        vm.openModal(ActiveModal.CONTEST)
                    }
                }
                val mStock = st.medStock["med_methylene"] ?: 0
                if (fish.disease == null && fish.immuneTimer <= 0f && mStock > 0) {
                    CraftButton("Karantina Methylene Blue ($mStock)", tone = CraftTone.SKY, fontSize = 10.5.sp, minHeight = 32.dp, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp), modifier = Modifier.fillMaxWidth()) {
                        vm.runAndToast({ vm.sim.treatFish(fish, "med_methylene") }, "splash")
                    }
                }

                // Compact Taste + Health Factors strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(StudioColors.CatalogSoft)
                        .border(1.dp, StudioColors.CatalogBorder, RoundedCornerShape(8.dp))
                        .clickable { vm.openModal(ActiveModal.APPRAISAL, fish.id) }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Selera: ★${favSpec.label} · ✕${disSpec.label}", fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, color = StudioColors.CatalogMuted)
                    Text("Audit →", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.Sky)
                }

                if (healthFactors.items.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (hf in healthFactors.items) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (hf.ok) Color(0xFF0B3B3A) else Color(0xFF4A1822))
                                    .border(1.dp, if (hf.ok) StudioColors.Leaf else StudioColors.Coral, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("${hf.label} (${hf.delta})", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (hf.ok) Color(0xFF86EFAC) else Color(0xFFFFB4BE))
                            }
                        }
                    }
                }
            } else {
                // Tab 2: Genetics Box + 2x2 Move Grid + Quick Sell (exact HTML order & compact sizing)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(StudioColors.CatalogSoft)
                        .border(1.dp, StudioColors.CatalogBorder, RoundedCornerShape(10.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val tailLabel = SpeciesCatalog.TAILS[fish.tail]?.label ?: fish.tail
                    val priLabel = SpeciesCatalog.COLORS[fish.pri]?.label ?: fish.pri
                    val originLabel = GradingEngine.formatGeneticOrigin(fish.geneticQuality)
                    if (fish.stage != "ADULT") {
                        Text("Potensi Dewasa: Grade ${eval.potentialAdultGrade} (~${eval.potentialAdultScore} pt)", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.Honey)
                    }
                    Text("Asal: $originLabel · F${fish.generation}", fontSize = 10.sp, color = StudioColors.CatalogInk)
                    Text("Ekor: $tailLabel · Warna: $priLabel", fontSize = 10.sp, color = StudioColors.CatalogMuted)
                    if (!fish.parentMaleName.isNullOrBlank() && !fish.parentFemaleName.isNullOrBlank()) {
                        Text("Induk: ${fish.parentMaleName} × ${fish.parentFemaleName}", fontSize = 9.5.sp, color = StudioColors.CatalogMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text("Genotipe: ${GeneticsEngine.formatGenotype(fish.genome)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StudioColors.Sky)
                }

                val dispCnt = st.fishes.count { it.tankId == "display_tank" }
                val dispCap = st.tanks["display_tank"]?.capacity ?: 8
                val breedCnt = st.fishes.count { it.tankId == "breeding_tank" }
                val breedCap = st.tanks["breeding_tank"]?.capacity ?: 2
                val sellCnt = st.fishes.count { it.tankId == "sell_tank" }
                val sellCap = st.tanks["sell_tank"]?.capacity ?: 6
                val solCnt = st.fishes.count { it.tankId == "soliter_rack" }
                val solCap = st.tanks["soliter_rack"]?.capacity ?: 6

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CraftButton(if (fish.tankId == "display_tank") "Di Aquascape ($dispCnt/$dispCap)" else "Ke Aquascape ($dispCnt/$dispCap)", tone = CraftTone.SKY, enabled = fish.tankId != "display_tank", fontSize = 10.sp, minHeight = 32.dp, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp), modifier = Modifier.weight(1f)) { vm.runAndToast({ vm.sim.moveFish(fish, "display_tank") }) }
                    CraftButton(if (fish.tankId == "breeding_tank") "Di Breeding ($breedCnt/$breedCap)" else "Ke Breeding ($breedCnt/$breedCap)", tone = CraftTone.HONEY, enabled = fish.tankId != "breeding_tank", fontSize = 10.sp, minHeight = 32.dp, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp), modifier = Modifier.weight(1f)) { vm.runAndToast({ vm.sim.moveFish(fish, "breeding_tank") }) }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CraftButton(if (fish.tankId == "sell_tank") "Di Kios ($sellCnt/$sellCap)" else "Ke Kios ($sellCnt/$sellCap)", tone = CraftTone.LEAF, enabled = fish.tankId != "sell_tank", fontSize = 10.sp, minHeight = 32.dp, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp), modifier = Modifier.weight(1f)) { vm.runAndToast({ vm.sim.moveFish(fish, "sell_tank") }) }
                    CraftButton(if (fish.tankId == "soliter_rack") "Di Soliter ($solCnt/$solCap)" else if (fish.disease != null) "Karantina ($solCnt/$solCap)" else "Ke Soliter ($solCnt/$solCap)", tone = if (fish.disease != null && fish.tankId != "soliter_rack") CraftTone.CORAL else CraftTone.CATALOG, enabled = fish.tankId != "soliter_rack", fontSize = 10.sp, minHeight = 32.dp, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp), modifier = Modifier.weight(1f)) { vm.runAndToast({ vm.sim.moveFish(fish, "soliter_rack") }) }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CraftButton("Audit (${CurrencyFmt.compact(valuation.finalPrice)})", tone = CraftTone.CATALOG, fontSize = 10.5.sp, minHeight = 34.dp, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp), modifier = Modifier.weight(0.9f)) { vm.openModal(ActiveModal.APPRAISAL, fish.id) }
                    CraftButton("Jual Cepat 72% (+${CurrencyFmt.compact(quickPrice)})", tone = CraftTone.CORAL, fontSize = 10.5.sp, minHeight = 34.dp, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp), modifier = Modifier.weight(1.4f)) { vm.runAndToast({ vm.sim.sellFish(fish) }, "coin") }
                }
            }
        }
    }
}

@Composable
private fun CompactInspStatRow(label: String, value: Float, color: Color) {
    val pct = value.coerceIn(0f, 100f)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StudioColors.CatalogInk, modifier = Modifier.widthIn(min = 52.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(StudioColors.CatalogSoft)
                .border(0.8.dp, StudioColors.CatalogBorder, RoundedCornerShape(999.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth((pct / 100f).coerceIn(0.03f, 1f))
                    .clip(RoundedCornerShape(999.dp))
                    .background(color)
            )
        }
        Text("${pct.roundToInt()}%", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StudioColors.CatalogMuted, style = TextStyle(fontFeatureSettings = "tnum"), modifier = Modifier.widthIn(min = 32.dp))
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
        "ANNOYED" -> cust.avatarPath.replace(".png", "_annoyed.png")
        "WALKOUT" -> cust.avatarPath.replace(".png", "_angry.png")
        else -> cust.avatarPath
    }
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

    // Visual Novel Emotion Animation State
    val infiniteTransition = rememberInfiniteTransition(label = "vn_idle")
    val idleBob by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "vn_bob"
    )
    val reactionY = remember(cust.id) { Animatable(0f) }
    val reactionX = remember(cust.id) { Animatable(0f) }
    val reactionScale = remember(cust.id) { Animatable(1f) }
    val reactionTilt = remember(cust.id) { Animatable(0f) }

    LaunchedEffect(cust.id, cust.mood, popBadge) {
        when (cust.mood) {
            "HAPPY_DEAL", "SOLD_PACK" -> {
                reactionTilt.animateTo(0f, tween(160))
                reactionScale.animateTo(1.08f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                reactionY.animateTo(-18f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                reactionY.animateTo(0f, spring(dampingRatio = Spring.DampingRatioLowBouncy))
                reactionScale.animateTo(1.02f, tween(200))
            }
            "COUNTER" -> {
                reactionY.animateTo(-4f, tween(180))
                reactionScale.animateTo(1.05f, tween(220))
                reactionTilt.animateTo(-2.5f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            }
            "ANNOYED", "WALKOUT" -> {
                reactionScale.animateTo(0.97f, tween(150))
                reactionTilt.animateTo(2.5f, tween(120))
                for (dx in listOf(-14f, 12f, -9f, 6f, 0f)) {
                    reactionX.animateTo(dx, tween(55))
                }
            }
            else -> {
                reactionY.animateTo(0f, tween(220))
                reactionX.animateTo(0f, tween(180))
                reactionScale.animateTo(1f, tween(220))
                reactionTilt.animateTo(0f, tween(220))
            }
        }
    }

    val auraColor = when (cust.mood) {
        "HAPPY_DEAL", "SOLD_PACK" -> StudioColors.Honey.copy(alpha = 0.34f)
        "COUNTER" -> StudioColors.Sky.copy(alpha = 0.28f)
        "ANNOYED", "WALKOUT" -> StudioColors.Coral.copy(alpha = 0.30f)
        else -> StudioColors.Sky.copy(alpha = 0.16f)
    }
    val moodChip = when (cust.mood) {
        "HAPPY_DEAL", "SOLD_PACK" -> "Puas!" to StudioColors.Leaf
        "COUNTER" -> "Menawar" to StudioColors.SkyDark
        "ANNOYED", "WALKOUT" -> "Kesal" to StudioColors.Coral
        else -> "Mengamati" to StudioColors.WoodMid
    }
    // Align NPC stage side (BottomStart vs BottomEnd) with the active expression's natural gaze so they always look inward without mirroring uniform badges
    val looksLeft = when {
        cust.mood == "WALKOUT" -> true
        cust.mood == "HAPPY_DEAL" || cust.mood == "SOLD_PACK" -> false
        cust.mood == "ANNOYED" -> cust.avatarPath.contains("collector")
        else -> cust.gaze == "left"
    }
    val stageAlign = if (looksLeft) Alignment.BottomEnd else Alignment.BottomStart
    val tiltDir = if (looksLeft) -1f else 1f

    Box(
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .alpha(if (isDeparting) 0.80f else 1f)
    ) {
        // Layer 0 (Bawah): Proportional Waist-Up Visual Novel Character Stage behind the dialog card
        Box(
            modifier = Modifier
                .align(stageAlign)
                .padding(
                    start = if (looksLeft) 0.dp else 4.dp,
                    end = if (looksLeft) 4.dp else 0.dp,
                    bottom = 152.dp
                )
                .size(width = 186.dp, height = 216.dp)
                .zIndex(0f)
                .graphicsLayer {
                    translationX = reactionX.value
                    translationY = idleBob + reactionY.value
                    scaleX = reactionScale.value
                    scaleY = reactionScale.value
                    rotationZ = reactionTilt.value * tiltDir
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .align(Alignment.Center)
                    .background(Brush.radialGradient(listOf(auraColor, Color.Transparent)), CircleShape)
            )
            Crossfade(targetState = avatarFile, animationSpec = tween(220), label = "vn_expr") { exprPath ->
                val exprBmp = vm.getAssetImageBitmap(exprPath) ?: vm.getAssetImageBitmap(cust.avatarPath)
                if (exprBmp != null) {
                    Image(
                        bitmap = exprBmp,
                        contentDescription = cust.npcName,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }
            if (popBadge != null) {
                Box(
                    modifier = Modifier
                        .align(if (looksLeft) Alignment.TopStart else Alignment.TopEnd)
                        .padding(
                            top = 6.dp,
                            start = if (looksLeft) 4.dp else 0.dp,
                            end = if (looksLeft) 0.dp else 4.dp
                        )
                        .clip(RoundedCornerShape(999.dp))
                        .background(if ("+" in popBadge) StudioColors.Leaf else StudioColors.Coral)
                        .border(1.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(popBadge, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // Layer 1 (Atas): Sleek Semi-Translucent Visual Novel Dialog & Negotiation Box
        CraftCard(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .zIndex(1f)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
            bgColor = StudioColors.GlassDeep,
            borderColor = StudioColors.Brass,
            cornerRadius = 15.dp,
            elevationLip = 3.5.dp,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                // Nameplate & Mood + Patience Hearts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(StudioColors.WoodDark)
                                .border(1.dp, StudioColors.Brass, RoundedCornerShape(7.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(cust.title, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, color = StudioColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(moodChip.second)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(moodChip.first, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                    Text(hearts, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.Coral)
                }

                if (cust.trustLevel > 0 || cust.trendMatch || cust.isPreferred || cust.disease != null || cust.inspectionTags.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (cust.trustLevel > 0) {
                            Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFF16324A)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                                Text("Langganan Lv.${cust.trustLevel}", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF93C5FD))
                            }
                        }
                        if (cust.trendMatch) {
                            Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFF0B3B3A)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                                Text("Tren Pasar!", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF86EFAC))
                            }
                        }
                        if (cust.isPreferred) {
                            Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFF1A3A54)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                                Text("Incaran Pas!", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.Honey)
                            }
                        }
                        if (cust.disease != null) {
                            Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFF4A1822)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                                Text("Waspada Sakit", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFB4BE))
                            }
                        }
                        for (tag in cust.inspectionTags.take(3)) {
                            val isWarn = tag in setOf("Sakit!", "Sirip Geripis", "Stres/Lemas", "Grade Rendah", "Air Keruh", "Bukan Standar IBCA", "Mental Kurang", "Tak Layak Pijah", "Gen Umum", "Kurang Estetik", "Kurus/Lapar", "Susah Laku")
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (isWarn) Color(0xFF4A1822) else Color(0xFF282019))
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            ) {
                                Text(tag, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = if (isWarn) Color(0xFFFFB4BE) else StudioColors.CatalogInk)
                            }
                        }
                    }
                }

                Text(
                    "\"${cust.speech}\"",
                    fontSize = 11.5.sp,
                    lineHeight = 14.5.sp,
                    color = StudioColors.CatalogInk,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(StudioColors.CatalogCard)
                        .border(1.dp, StudioColors.CatalogBorder, RoundedCornerShape(9.dp))
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    if (fishBmp != null) {
                        Image(
                            bitmap = fishBmp,
                            contentDescription = cust.fishName,
                            modifier = Modifier.size(26.dp).clip(RoundedCornerShape(6.dp)).background(StudioColors.JarLightMid),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Text(
                        "${cust.fishName} · ${cust.grade} (${cust.gradeScore})",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = StudioColors.CatalogInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(StudioColors.Honey).padding(horizontal = 8.dp, vertical = 2.dp)) {
                        Text(CurrencyFmt.full(cust.offer), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = StudioColors.WoodDark)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CraftButton("Terima +${CurrencyFmt.compact(cust.offer)}", tone = CraftTone.LEAF, fontSize = 11.5.sp, minHeight = 40.dp, enabled = !isDeparting, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp), modifier = Modifier.weight(1.7f)) {
                        vm.customerAct(cust.id, "accept")
                    }
                    CraftButton("Tolak", tone = CraftTone.CORAL, fontSize = 11.sp, minHeight = 40.dp, enabled = !isDeparting, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp), modifier = Modifier.weight(0.75f)) {
                        vm.customerAct(cust.id, "reject")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    CraftButton("Rayu Halus", tone = CraftTone.CATALOG, fontSize = 10.5.sp, minHeight = 38.dp, enabled = !isDeparting, contentPadding = PaddingValues(horizontal = 5.dp, vertical = 4.dp), modifier = Modifier.weight(1f)) { vm.customerAct(cust.id, "nego", "GENTLE") }
                    CraftButton("Nego Standar", tone = CraftTone.HONEY, fontSize = 10.5.sp, minHeight = 38.dp, enabled = !isDeparting, contentPadding = PaddingValues(horizontal = 5.dp, vertical = 4.dp), modifier = Modifier.weight(1f)) { vm.customerAct(cust.id, "nego", "STANDARD") }
                    CraftButton("Nego Keras", tone = CraftTone.CATALOG, fontSize = 10.5.sp, minHeight = 38.dp, enabled = !isDeparting, contentPadding = PaddingValues(horizontal = 5.dp, vertical = 4.dp), modifier = Modifier.weight(1f)) { vm.customerAct(cust.id, "nego", "BOLD") }
                }
            }
        }
    }
}

@Composable
private fun BottomCabinetDock(vm: GameViewModel) {
    val _hud = vm.hudTick
    val st = vm.state
    val foodStock = st.foodStock[st.selectedFoodType] ?: 0
    val lowFood = foodStock <= 3
    val missionBadge = vm.sim.getClaimableMissionCount()
    val breedPhase = st.tanks["breeding_tank"]?.breedingPhase ?: "NONE"
    val breedReady = breedPhase in listOf("READY_TO_RELEASE", "FRY_FREE_SWIM")
    val kiosCount = st.shopCustomers.size
    val activeTankWq = st.tanks[st.activeTankId]?.waterQuality?.roundToInt() ?: 92
    val waterNeedsCare = activeTankWq < 75

    val rooms = listOf(
        Triple("soliter_rack", "Soliter", st.fishes.count { it.tankId == "soliter_rack" }),
        Triple("display_tank", "Tank", st.fishes.count { it.tankId == "display_tank" }),
        Triple("breeding_tank", "Breed", st.fishes.count { it.tankId == "breeding_tank" }),
        Triple("sell_tank", "Kios", st.fishes.count { it.tankId == "sell_tank" })
    )
    val dockShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Compact Separated Floating Tank Dock (100% Deep Ocean Blue frosted glass)
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 7.dp)
                .widthIn(max = 360.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.verticalGradient(listOf(Color(0xBD093259), Color(0xD9051C36))))
                .border(
                    1.0.dp,
                    Brush.horizontalGradient(listOf(StudioColors.GlassBorder, StudioColors.GlassBorderBright, StudioColors.GlassBorder)),
                    RoundedCornerShape(999.dp)
                )
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .padding(horizontal = 4.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for ((tid, name, count) in rooms) {
                val active = st.activeTankId == tid
                val hasAlert = (tid == "breeding_tank" && breedReady && !active) ||
                    (tid == "sell_tank" && kiosCount > 0 && !active)
                val tint = when {
                    active -> StudioColors.WoodDark
                    hasAlert -> StudioColors.CyanIce
                    else -> StudioColors.Ink.copy(alpha = 0.92f)
                }
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 30.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .then(
                            if (active) {
                                Modifier
                                    .background(Brush.verticalGradient(listOf(StudioColors.CyanIce, StudioColors.OceanAccent)))
                                    .border(0.85.dp, StudioColors.GlassBorderBright, RoundedCornerShape(999.dp))
                            } else if (hasAlert) {
                                Modifier
                                    .background(Color(0x3D124B82))
                                    .border(0.75.dp, StudioColors.GlassBorder, RoundedCornerShape(999.dp))
                            } else {
                                Modifier.background(Color(0x2E0B2945))
                            }
                        )
                        .clickable {
                            vm.audio.playSfx("click")
                            vm.switchTank(tid)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.5.dp)
                    ) {
                        when (tid) {
                            "soliter_rack" -> StudioIcons.Jar(tint, 11.dp)
                            "display_tank" -> StudioIcons.Tank(tint, 11.dp)
                            "breeding_tank" -> StudioIcons.Heart(tint, 11.dp)
                            else -> StudioIcons.KiosTag(tint, 11.dp)
                        }
                        Text(
                            "$name ($count)",
                            fontSize = 10.sp,
                            lineHeight = 11.5.sp,
                            fontWeight = if (active || hasAlert) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = tint,
                            maxLines = 1,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                    if (hasAlert) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-2).dp, y = 2.dp)
                                .size(5.5.dp)
                                .clip(CircleShape)
                                .background(StudioColors.Coral)
                                .border(0.8.dp, Color.White, CircleShape)
                        )
                    }
                }
            }
        }

        // Grounded Slim Frosted Ocean-Glass Bottom Action Dock (4 balanced Deep Ocean Blue tools)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(dockShape)
                .background(Brush.verticalGradient(listOf(Color(0xCC0B3866), Color(0xEA041428))))
                .drawBehind {
                    drawOceanMedallionBezel(cornerRadiusPx = 18.dp.toPx(), accentColor = StudioColors.CyanIce, showGlints = false)
                }
                .border(
                    1.2.dp,
                    Brush.horizontalGradient(listOf(StudioColors.GlassBorder, StudioColors.GlassBorderBright, StudioColors.GlassBorder)),
                    dockShape
                )
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .blur(24.dp)
                    .background(Brush.verticalGradient(listOf(Color(0x3D38BDF8), Color(0x160284C7), Color(0x24075985))))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockTabButton(
                    label = "Pakan ($foodStock)",
                    active = vm.activePopover == ActivePopover.FOOD,
                    alert = lowFood,
                    modifier = Modifier.weight(1f),
                    icon = {
                        StudioIcons.Feed(
                            color = if (lowFood) StudioColors.Coral else if (vm.activePopover == ActivePopover.FOOD) StudioColors.CyanIce else StudioColors.Sky,
                            size = 20.dp,
                            accent = if (lowFood) StudioColors.Coral else StudioColors.CyanIce
                        )
                    },
                    onClick = {
                        vm.audio.playSfx("click")
                        vm.activePopover = if (vm.activePopover == ActivePopover.FOOD) ActivePopover.NONE else ActivePopover.FOOD
                    }
                )
                DockTabButton(
                    label = "Rawat",
                    active = vm.activePopover == ActivePopover.WATER_CARE,
                    alert = waterNeedsCare,
                    modifier = Modifier.weight(1f),
                    icon = {
                        StudioIcons.WaterDrop(
                            color = if (waterNeedsCare) StudioColors.Coral else if (vm.activePopover == ActivePopover.WATER_CARE) StudioColors.CyanIce else StudioColors.Sky,
                            size = 20.dp,
                            accent = if (waterNeedsCare) StudioColors.Coral else StudioColors.CyanIce
                        )
                    },
                    onClick = {
                        vm.audio.playSfx("click")
                        vm.activePopover = if (vm.activePopover == ActivePopover.WATER_CARE) ActivePopover.NONE else ActivePopover.WATER_CARE
                    }
                )
                DockTabButton(
                    label = "Habitat",
                    active = false,
                    modifier = Modifier.weight(1f),
                    icon = {
                        StudioIcons.Compass(
                            color = StudioColors.Sky,
                            size = 20.dp,
                            accent = StudioColors.CyanIce
                        )
                    },
                    onClick = {
                        vm.audio.playSfx("click")
                        vm.openExpeditionMap()
                    }
                )
                DockTabButton(
                    label = "Studio",
                    active = vm.activePopover == ActivePopover.FEATURES,
                    badgeCount = missionBadge,
                    modifier = Modifier.weight(1f),
                    icon = {
                        StudioIcons.MenuGrid(
                            color = if (vm.activePopover == ActivePopover.FEATURES) StudioColors.CyanIce else StudioColors.Sky,
                            size = 20.dp,
                            accent = StudioColors.CyanIce
                        )
                    },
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
    badgeCount: Int = 0,
    isHero: Boolean = false,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    val textCol = when {
        isHero -> StudioColors.WoodDark
        active -> StudioColors.CyanIce
        alert -> Color(0xFFFFB0BA)
        else -> StudioColors.Ink
    }

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (active) {
                    Modifier
                        .background(Color(0x4738BDF8))
                        .border(0.9.dp, Brush.linearGradient(listOf(StudioColors.CyanIce, StudioColors.OceanAccent)), RoundedCornerShape(12.dp))
                } else {
                    Modifier.background(Color.Transparent)
                }
            )
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            icon()
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 5.dp, y = (-2).dp)
                        .defaultMinSize(minWidth = 15.dp)
                        .height(15.dp)
                        .clip(CircleShape)
                        .background(StudioColors.Coral)
                        .border(1.dp, Color.White, CircleShape)
                        .padding(horizontal = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "$badgeCount",
                        fontSize = 8.5.sp,
                        lineHeight = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            } else if (alert) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-1).dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(StudioColors.Coral)
                        .border(0.8.dp, Color.White, CircleShape)
                )
            }
        }
        Text(
            label,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = textCol,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            style = TextStyle(fontFeatureSettings = "tnum")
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
        bgColor = StudioColors.CabinetMid,
        borderColor = StudioColors.Brass,
        cornerRadius = 16.dp,
        elevationLip = 3.5.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        when (vm.activePopover) {
            ActivePopover.FOOD -> {
                val targetFish = vm.selectedFish()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        targetFish?.let { "Pakan Ikan (${it.name})" } ?: "Pakan Ikan",
                        fontFamily = AveriaDisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = StudioColors.Ink
                    )
                    OceanCircleMedallion(
                        size = 28.dp,
                        onClick = { vm.activePopover = ActivePopover.NONE }
                    ) {
                        StudioIcons.CloseX(StudioColors.Ink, 11.dp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for ((fid, spec) in GameSimulation.FOOD_SPECS) {
                        val stock = st.foodStock[fid] ?: 0
                        val aff = GameSimulation.getFoodAffinity(targetFish, fid)
                        val isDef = st.selectedFoodType == fid
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(11.dp))
                                .background(if (isDef) Color(0xFF153D5E) else StudioColors.CabinetBot)
                                .border(if (isDef) 1.5.dp else 1.dp, if (isDef) StudioColors.Sky else StudioColors.BrassSoft, RoundedCornerShape(11.dp))
                                .clickable {
                                    st.selectedFoodType = fid
                                    vm.audio.playSfx("click")
                                    vm.notifyUiChanged()
                                }
                                .padding(horizontal = 6.dp, vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            StudioIcons.Feed(if (isDef) StudioColors.Honey else StudioColors.Sky, 20.dp)
                            Text(
                                spec.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = StudioColors.Ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "x$stock${if (aff.tier == "FAVORITE") " ★" else ""}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (stock <= 0) StudioColors.Coral else if (aff.tier == "FAVORITE") StudioColors.Honey else StudioColors.CatalogMuted,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                val activeFood = GameSimulation.FOOD_SPECS[st.selectedFoodType] ?: GameSimulation.FOOD_SPECS.getValue("PELLET")
                CraftButton(
                    text = if (st.activeTankId == "soliter_rack") "Suapi ${activeFood.label}" else "Beri Pakan (${activeFood.label})",
                    tone = CraftTone.HONEY,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val fid = st.selectedFoodType
                    if (st.activeTankId == "soliter_rack") {
                        targetFish?.let { vm.runAndToast({ vm.sim.feedDirect(it, fid) }, "splash") } ?: vm.showToast("Pilih ikan di Soliter dulu.")
                    } else {
                        vm.runAndToast({ vm.sim.dropFood(st.activeTankId, fid) }, "splash")
                    }
                    vm.activePopover = ActivePopover.NONE
                }
                Spacer(Modifier.height(5.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val totalFood = st.foodStock.values.sum()
                    if (!st.betaUnlimitedCoins && st.coins < 25 && totalFood <= 0) {
                        CraftButton("Darurat (+8 Pelet)", tone = CraftTone.LEAF, fontSize = 10.5.sp, modifier = Modifier.weight(1f)) {
                            vm.runAndToast({ vm.sim.claimEmergencyAid() }, "coin")
                            vm.activePopover = ActivePopover.NONE
                        }
                    }
                    CraftButton("Beli Stok Pakan", tone = CraftTone.CATALOG, fontSize = 10.5.sp, modifier = Modifier.weight(1f)) {
                        vm.shopTab = "FOOD"
                        vm.openModal(ActiveModal.SHOP)
                    }
                }
            }
            ActivePopover.WATER_CARE -> {
                Text("Perawatan Air & Cermin", fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioColors.Ink)
                Spacer(Modifier.height(7.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val cleanCost = GameSimulation.getCleanWaterCost(st.activeTankId)
                    CraftButton("Kuras Air 100% (-${CurrencyFmt.compact(cleanCost)})", tone = CraftTone.SKY, modifier = Modifier.fillMaxWidth()) { vm.runAndToast({ vm.sim.cleanWater(st.activeTankId) }, "splash") }
                    CraftButton("Beri Daun Ketapang (-${CurrencyFmt.compact(GameSimulation.KETAPANG_COST)})", tone = CraftTone.LEAF, modifier = Modifier.fillMaxWidth()) { vm.runAndToast({ vm.sim.addKetapang(st.activeTankId) }, "splash") }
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
                Text("Menu Studio", fontFamily = AveriaDisplayFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioColors.Ink)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        CraftButton(
                            "Karir${if (claimCnt > 0) " ($claimCnt)" else ""}",
                            tone = if (claimCnt > 0) CraftTone.HONEY else CraftTone.WOOD,
                            minHeight = 44.dp,
                            leading = { StudioIcons.Trophy(if (claimCnt > 0) StudioColors.WoodDark else StudioColors.Honey, 15.dp) },
                            modifier = Modifier.weight(1f)
                        ) { vm.openModal(ActiveModal.MISSIONS) }
                        CraftButton(
                            "Kontes IBCA",
                            tone = CraftTone.WOOD,
                            minHeight = 44.dp,
                            leading = { StudioIcons.Trophy(StudioColors.Coral, 15.dp) },
                            modifier = Modifier.weight(1f)
                        ) { vm.openModal(ActiveModal.CONTEST) }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        CraftButton(
                            "Ensiklopedia",
                            tone = CraftTone.WOOD,
                            minHeight = 44.dp,
                            leading = { StudioIcons.Fish(StudioColors.Sky, 15.dp) },
                            modifier = Modifier.weight(1f)
                        ) { vm.openModal(ActiveModal.ENCYCLOPEDIA) }
                        CraftButton(
                            "Panduan",
                            tone = CraftTone.WOOD,
                            minHeight = 44.dp,
                            modifier = Modifier.weight(1f)
                        ) { vm.openModal(ActiveModal.GUIDE) }
                    }
                    CraftButton("Pengaturan Studio", tone = CraftTone.HONEY, minHeight = 44.dp, modifier = Modifier.fillMaxWidth()) { vm.openModal(ActiveModal.SETTINGS) }
                }
            }
            ActivePopover.TANK_SWITCH, ActivePopover.NONE -> Unit
        }
    }
}
