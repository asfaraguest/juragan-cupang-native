package id.bict.juragancupang.ui.screens

import id.bict.juragancupang.domain.model.CurrencyFmt
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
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
import id.bict.juragancupang.ui.theme.CraftButton
import id.bict.juragancupang.ui.theme.CraftTone
import id.bict.juragancupang.ui.theme.OceanCircleMedallion
import id.bict.juragancupang.ui.theme.StudioColors
import id.bict.juragancupang.ui.theme.StudioIcons
import id.bict.juragancupang.ui.theme.drawOceanMedallionBezel

@Composable
fun MainMenuScreen(vm: GameViewModel) {
    val _tick = vm.uiTick
    val st = vm.state
    val mascotBmp = remember { vm.getAssetImageBitmap("game/ui/mascot_crowntail_abyssal_alien.png") }

    val lvl = GameSimulation.getJuraganLevel(st)
    val hasProgress = st.xp > 0 || st.fishes.size > 4 || st.tutorialDone
    val mythicThumbs = remember(vm.menuMascots) {
        vm.menuMascots.map { it to vm.getFishImageBitmap(it) }
    }

    val dockShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, Color.Transparent, Color(0x66041424), Color(0xB8030F1C))
                )
            )
    ) {
        // Keeps top & center 3D aquarium 100% open; Start CTA hovers above the bottom-docked panel
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Standalone Hero Start Button (floating above the bottom dock)
            Box(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .graphicsLayer {
                        translationX = -vm.parallaxX * 3.5f
                        translationY = vm.parallaxY * 2f
                    },
                contentAlignment = Alignment.Center
            ) {
                CraftButton(
                    text = if (hasProgress) "Lanjutkan Bermain" else "Mulai Studio Baru",
                    tone = CraftTone.HONEY,
                    fontSize = 15.5.sp,
                    minHeight = 52.dp,
                    contentPadding = PaddingValues(vertical = 13.dp, horizontal = 24.dp),
                    modifier = Modifier.widthIn(min = 240.dp, max = 330.dp).fillMaxWidth(),
                    leading = { StudioIcons.Play(CraftTone.HONEY.fg, 18.dp) },
                    onClick = {
                        vm.audio.playSfx("click")
                        vm.enterGame()
                    }
                )
            }

            // 2. Everything else cleanly docked at the bottom edge (Deep Ocean Medallion Dock)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(dockShape)
                    .background(Brush.verticalGradient(listOf(Color(0xCC0B3866), Color(0xED041428))))
                    .drawBehind {
                        drawOceanMedallionBezel(
                            cornerRadiusPx = 20.dp.toPx(),
                            accentColor = StudioColors.CyanIce,
                            showGlints = true
                        )
                    }
                    .border(
                        1.2.dp,
                        Brush.horizontalGradient(listOf(StudioColors.GlassBorder, StudioColors.GlassBorderBright, StudioColors.GlassBorder)),
                        dockShape
                    )
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .blur(24.dp)
                        .background(Brush.verticalGradient(listOf(Color(0x3D38BDF8), Color(0x160284C7), Color(0x24075985))))
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Compact Docked Brand + Stats Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OceanCircleMedallion(size = 44.dp) {
                                if (mascotBmp != null) {
                                    Image(
                                        bitmap = mascotBmp,
                                        contentDescription = "Betta Studio 3D",
                                        modifier = Modifier.fillMaxSize().padding(5.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Betta Studio 3D",
                                        style = TextStyle(
                                            fontFamily = AveriaDisplayFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 19.sp,
                                            color = StudioColors.Ink,
                                            shadow = Shadow(Color(0xD9030D14), offset = Offset(0f, 2f), blurRadius = 5f)
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false).padding(end = 6.dp)
                                    )
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(Color(0xCC041426))
                                            .border(1.dp, StudioColors.GlassBorder.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        StudioIcons.Trophy(StudioColors.Honey, 12.dp)
                                        Text(
                                            "Lv.$lvl",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = StudioColors.Ink
                                        )
                                        StudioIcons.Coin(StudioColors.Honey, 12.dp)
                                        Text(
                                            if (st.betaUnlimitedCoins) "∞" else CurrencyFmt.compact(st.coins),
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = StudioColors.CyanIce,
                                            style = TextStyle(fontFeatureSettings = "tnum")
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val mythicBadges = listOf(
                                        Triple("Abyssal", Color(0xFF22D3EE), "mythic_leviathan"),
                                        Triple("Celestial", Color(0xFFFACC15), "mythic_celestial"),
                                        Triple("Kronos", Color(0xFFC084FC), "mythic_obsidian")
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        for ((bLabel, accentCol, mutId) in mythicBadges) {
                                            val thumb = mythicThumbs.firstOrNull { it.first.mutationId == mutId }?.second
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(Color(0xBF051C36))
                                                    .border(0.9.dp, accentCol.copy(alpha = 0.72f), RoundedCornerShape(999.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                if (thumb != null) {
                                                    Image(bitmap = thumb, contentDescription = bLabel, modifier = Modifier.size(12.dp), contentScale = ContentScale.Fit)
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(accentCol)
                                                    )
                                                }
                                                Text(
                                                    text = bLabel,
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = StudioColors.Ink
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        "${st.fishes.size} Ikan · ${st.unlockedSpecies.size}/${SpeciesCatalog.SPECIES_LIST.size}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = StudioColors.CatalogMuted,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                }
                            }
                        }

                        // Docked Utility Buttons Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CraftButton(
                                text = "Koleksi (${st.unlockedSpecies.size})",
                                tone = CraftTone.WOOD,
                                fontSize = 11.5.sp,
                                minHeight = 42.dp,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 7.dp),
                                modifier = Modifier.weight(1.15f),
                                leading = { StudioIcons.Fish(StudioColors.Sky, 14.dp) },
                                onClick = {
                                    vm.audio.playSfx("click")
                                    vm.openModal(ActiveModal.ENCYCLOPEDIA)
                                }
                            )
                            CraftButton(
                                text = "Pengaturan",
                                tone = CraftTone.WOOD,
                                fontSize = 11.5.sp,
                                minHeight = 42.dp,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 7.dp),
                                modifier = Modifier.weight(1.1f),
                                leading = { StudioIcons.Settings(StudioColors.Sky, 14.dp) },
                                onClick = {
                                    vm.audio.playSfx("click")
                                    vm.openModal(ActiveModal.SETTINGS)
                                }
                            )
                            CraftButton(
                                text = "Baru",
                                tone = CraftTone.WOOD,
                                fontSize = 11.5.sp,
                                minHeight = 42.dp,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 7.dp),
                                modifier = Modifier.weight(0.75f),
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
