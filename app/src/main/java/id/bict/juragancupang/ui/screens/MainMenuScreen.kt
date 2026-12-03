package id.bict.juragancupang.ui.screens

import id.bict.juragancupang.domain.model.CurrencyFmt
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.sim.GameSimulation
import id.bict.juragancupang.ui.ActiveModal
import id.bict.juragancupang.ui.GameViewModel
import id.bict.juragancupang.ui.theme.AveriaDisplayFont
import id.bict.juragancupang.ui.theme.OceanCircleMedallion
import id.bict.juragancupang.ui.theme.OceanMedallionActionButton
import id.bict.juragancupang.ui.theme.StudioColors
import id.bict.juragancupang.ui.theme.StudioIcons
import id.bict.juragancupang.ui.theme.drawOceanMedallionBezel

@Composable
fun MainMenuScreen(vm: GameViewModel) {
    val _tick = vm.uiTick
    val st = vm.state
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.screenWidthDp > cfg.screenHeightDp
    val mascotBmp = remember { vm.getAssetImageBitmap("game/ui/mascot_crowntail_abyssal_alien.png") }

    val lvl = GameSimulation.getJuraganLevel(st)
    val hasProgress = st.xp > 0 || st.fishes.size > 4 || st.tutorialDone
    val dockShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0x88051624), Color.Transparent, Color.Transparent, Color(0x9E030F1C))
                )
            )
    ) {
        // 1. Clean Top Brand Identity (keeps 75%+ center viewport unobstructed for the live 3D tank)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .widthIn(max = if (isLandscape) 640.dp else 500.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = if (isLandscape) 8.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OceanCircleMedallion(size = if (isLandscape) 46.dp else 56.dp) {
                if (mascotBmp != null) {
                    Image(
                        bitmap = mascotBmp,
                        contentDescription = "Betta Studio 3D",
                        modifier = Modifier.fillMaxSize().padding(if (isLandscape) 5.dp else 7.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "Betta Studio 3D",
                    style = TextStyle(
                        fontFamily = AveriaDisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isLandscape) 23.sp else 28.sp,
                        color = StudioColors.Ink,
                        shadow = Shadow(Color(0xD9030D14), offset = Offset(0f, 3f), blurRadius = 8f)
                    )
                )
                Text(
                    "Aquarium Simulator · Genetika · Kontes IBCA",
                    fontSize = if (isLandscape) 11.sp else 12.sp,
                    color = StudioColors.CatalogMuted,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(shadow = Shadow(Color(0xCC030D14), offset = Offset(0f, 1.5f), blurRadius = 4f))
                )
                // Quiet typographic Mythic legend (zero competing pill chrome)
                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val elements = listOf(
                        "Abyssal" to Color(0xFF22D3EE),
                        "Celestial" to Color(0xFFFACC15),
                        "Kronos" to Color(0xFFC084FC)
                    )
                        for ((label, dotCol) in elements) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(dotCol)
                                )
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StudioColors.Ink.copy(alpha = 0.88f),
                                    style = TextStyle(shadow = Shadow(Color(0xCC030D14), offset = Offset(0f, 1f), blurRadius = 3f))
                                )
                            }
                        }
                    }
                }
            OceanCircleMedallion(
                size = if (isLandscape) 38.dp else 42.dp,
                onClick = {
                    vm.audio.playSfx("click")
                    vm.openModal(ActiveModal.SETTINGS)
                }
            ) {
                StudioIcons.Settings(StudioColors.Ink, if (isLandscape) 16.dp else 18.dp)
            }
        }

        // 2. Unified Bottom-Docked Console designed per mobile Game UX & visual hierarchy:
        //    Status telemetry -> Unmistakable focal Play CTA -> Quiet borderless secondary links
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(dockShape)
                .background(Brush.verticalGradient(listOf(Color(0xCC093058), Color(0xF0041324))))
                .drawBehind {
                    drawOceanMedallionBezel(
                        cornerRadiusPx = 20.dp.toPx(),
                        accentColor = StudioColors.CyanIce,
                        showGlints = false
                    )
                }
                .border(
                    1.1.dp,
                    Brush.horizontalGradient(listOf(StudioColors.GlassBorder, StudioColors.GlassBorderBright, StudioColors.GlassBorder)),
                    dockShape
                )
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .blur(22.dp)
                    .background(Brush.verticalGradient(listOf(Color(0x3638BDF8), Color(0x140284C7), Color(0x22075985))))
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                    .padding(horizontal = 16.dp, vertical = if (isLandscape) 8.dp else 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.widthIn(max = if (isLandscape) 660.dp else 440.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(if (isLandscape) 6.dp else 8.dp)
                ) {
                    // Clean borderless telemetry row (no nested card inside card)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            StudioIcons.Trophy(StudioColors.Honey, 14.dp)
                            Text("Lv.$lvl Juragan", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                StudioIcons.Coin(StudioColors.Honey, 13.dp)
                                Text(
                                    if (st.betaUnlimitedCoins) "∞" else CurrencyFmt.full(st.coins),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = StudioColors.CyanIce,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                            Text(
                                "${st.fishes.size} Ikan · ${st.unlockedSpecies.size}/${SpeciesCatalog.SPECIES_LIST.size}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StudioColors.CatalogMuted,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0x2E7DD3FC))
                    )

                    if (isLandscape) {
                        // Landscape: single compact action strip (quiet links left, focal Play CTA right)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1.1f),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MainMenuQuietTab(
                                    label = "Koleksi (${st.unlockedSpecies.size})",
                                    modifier = Modifier.weight(1f),
                                    icon = { StudioIcons.Fish(StudioColors.Sky, 16.dp) },
                                    onClick = {
                                        vm.audio.playSfx("click")
                                        vm.openModal(ActiveModal.ENCYCLOPEDIA)
                                    }
                                )
                                MainMenuQuietTab(
                                    label = "Atur",
                                    modifier = Modifier.weight(0.8f),
                                    icon = { StudioIcons.Settings(StudioColors.Sky, 16.dp) },
                                    onClick = {
                                        vm.audio.playSfx("click")
                                        vm.openModal(ActiveModal.SETTINGS)
                                    }
                                )
                                if (hasProgress) {
                                    MainMenuQuietTab(
                                        label = "Reset",
                                        modifier = Modifier.weight(0.8f),
                                        muted = true,
                                        icon = { StudioIcons.Tank(StudioColors.CatalogMuted.copy(alpha = 0.78f), 15.dp) },
                                        onClick = {
                                            vm.audio.playSfx("click")
                                            vm.openModal(ActiveModal.NEW_GAME_CONFIRM)
                                        }
                                    )
                                }
                            }
                            OceanMedallionActionButton(
                                text = if (hasProgress) "Lanjutkan Bermain" else "Mulai Studio Baru",
                                modifier = Modifier.weight(1f),
                                minHeight = 46.dp,
                                fontSize = 14.5.sp,
                                leading = { StudioIcons.Play(StudioColors.WoodDark, 15.dp) },
                                onClick = {
                                    vm.audio.playSfx("click")
                                    vm.enterGame()
                                }
                            )
                        }
                    } else {
                        // Portrait: high-contrast Hero CTA at ergonomic eye-first focus, quiet links cleanly tucked below
                        OceanMedallionActionButton(
                            text = if (hasProgress) "Lanjutkan Bermain" else "Mulai Studio Baru",
                            modifier = Modifier.fillMaxWidth(),
                            minHeight = 52.dp,
                            fontSize = 15.sp,
                            leading = { StudioIcons.Play(StudioColors.WoodDark, 16.dp) },
                            onClick = {
                                vm.audio.playSfx("click")
                                vm.enterGame()
                            }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MainMenuQuietTab(
                                label = "Koleksi (${st.unlockedSpecies.size})",
                                modifier = Modifier.weight(1.1f),
                                icon = { StudioIcons.Fish(StudioColors.Sky, 16.dp) },
                                onClick = {
                                    vm.audio.playSfx("click")
                                    vm.openModal(ActiveModal.ENCYCLOPEDIA)
                                }
                            )
                            MainMenuQuietTab(
                                label = "Pengaturan",
                                modifier = Modifier.weight(1f),
                                icon = { StudioIcons.Settings(StudioColors.Sky, 16.dp) },
                                onClick = {
                                    vm.audio.playSfx("click")
                                    vm.openModal(ActiveModal.SETTINGS)
                                }
                            )
                            if (hasProgress) {
                                MainMenuQuietTab(
                                    label = "Mulai Ulang",
                                    modifier = Modifier.weight(0.95f),
                                    muted = true,
                                    icon = { StudioIcons.Tank(StudioColors.CatalogMuted.copy(alpha = 0.78f), 15.dp) },
                                    onClick = {
                                        vm.audio.playSfx("click")
                                        vm.openModal(ActiveModal.NEW_GAME_CONFIRM)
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
private fun MainMenuQuietTab(
    label: String,
    modifier: Modifier = Modifier,
    muted: Boolean = false,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (muted) StudioColors.CatalogMuted.copy(alpha = 0.78f) else StudioColors.Ink.copy(alpha = 0.90f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 5.dp)
        )
    }
}
