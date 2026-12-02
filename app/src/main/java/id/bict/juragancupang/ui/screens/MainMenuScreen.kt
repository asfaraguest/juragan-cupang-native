package id.bict.juragancupang.ui.screens

import id.bict.juragancupang.domain.model.CurrencyFmt
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.sim.GameSimulation
import id.bict.juragancupang.ui.ActiveModal
import id.bict.juragancupang.ui.GameViewModel
import id.bict.juragancupang.ui.theme.AveriaDisplayFont
import id.bict.juragancupang.ui.theme.CraftButton
import id.bict.juragancupang.ui.theme.CraftCard
import id.bict.juragancupang.ui.theme.CraftTone
import id.bict.juragancupang.ui.theme.StudioColors
import id.bict.juragancupang.ui.theme.StudioIcons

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xA6051624), Color.Transparent, Color.Transparent, Color(0xCC04111D))
                )
            )
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // 1. Clean Game Title Crest (keeps center 3D aquarium open & uncluttered for live Mythic mascots)
        val titleLogoBmp = remember { vm.getAssetImageBitmap("game/ui/menu_title_logo.png") }
        val badgeAbyssal = remember { vm.getAssetImageBitmap("game/ui/menu_badge_abyssal.png") }
        val badgeCelestial = remember { vm.getAssetImageBitmap("game/ui/menu_badge_celestial.png") }
        val badgeKronos = remember { vm.getAssetImageBitmap("game/ui/menu_badge_kronos.png") }
        val statsBarBmp = remember { vm.getAssetImageBitmap("game/ui/menu_stats_bar.png") }
        val primaryBtnBmp = remember { vm.getAssetImageBitmap("game/ui/menu_btn_primary.png") }
        val footerBtnBmp = remember { vm.getAssetImageBitmap("game/ui/menu_btn_footer.png") }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (titleLogoBmp != null) {
                Image(
                    bitmap = titleLogoBmp,
                    contentDescription = "Betta Studio 3D",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(78.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(Color(0x6622BCE0), Color(0xCC122833))))
                            .border(1.5.dp, StudioColors.Brass, CircleShape)
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (mascotBmp != null) {
                            Image(
                                bitmap = mascotBmp,
                                contentDescription = "Betta Studio 3D",
                                modifier = Modifier.fillMaxSize(),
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
                                fontSize = 31.sp,
                                color = StudioColors.Ink,
                                shadow = Shadow(Color(0xD9030D14), offset = Offset(0f, 3f), blurRadius = 8f)
                            )
                        )
                        Text(
                            "Aquarium Simulator · Genetika · Kontes IBCA",
                            fontSize = 12.sp,
                            color = Color(0xFFEBD9BC),
                            fontWeight = FontWeight.SemiBold,
                            style = TextStyle(shadow = Shadow(Color(0xCC030D14), offset = Offset(0f, 1.5f), blurRadius = 4f))
                        )
                    }
                }
            }

            if (badgeAbyssal != null && badgeCelestial != null && badgeKronos != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(bitmap = badgeAbyssal, contentDescription = "Abyssal", modifier = Modifier.height(22.dp), contentScale = ContentScale.Fit)
                    Image(bitmap = badgeCelestial, contentDescription = "Celestial", modifier = Modifier.height(22.dp), contentScale = ContentScale.Fit)
                    Image(bitmap = badgeKronos, contentDescription = "Kronos", modifier = Modifier.height(20.dp), contentScale = ContentScale.Fit)
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    for ((mFish, mBmp) in mythicThumbs) {
                        val badgeCol = when (mFish.mutationId) {
                            "mythic_leviathan" -> Color(0xFF22D3EE)
                            "mythic_celestial" -> Color(0xFFFACC15)
                            else -> Color(0xFFC084FC)
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0x88081C2E))
                                .border(1.dp, badgeCol.copy(alpha = 0.72f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (mBmp != null) {
                                Image(bitmap = mBmp, contentDescription = mFish.name, modifier = Modifier.size(16.dp), contentScale = ContentScale.Fit)
                            }
                            Text(
                                text = when (mFish.mutationId) {
                                    "mythic_leviathan" -> "Abyssal"
                                    "mythic_celestial" -> "Celestial"
                                    else -> "Kronos"
                                },
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeCol
                            )
                        }
                    }
                }
            }
        }

        // 2. Grounded Ocean Glass & Gold-Trimmed Menu Console
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 430.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    translationX = -vm.parallaxX * 5f
                    translationY = vm.parallaxY * 3f
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .then(
                        if (statsBarBmp == null) {
                            Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(StudioColors.CabinetBot)
                                .border(1.dp, StudioColors.BrassSoft, RoundedCornerShape(10.dp))
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (statsBarBmp != null) {
                    Image(
                        bitmap = statsBarBmp,
                        contentDescription = null,
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.FillBounds
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StudioIcons.Trophy(StudioColors.Honey, 15.dp)
                        Text("Lv.$lvl Juragan", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFF4E0))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            StudioIcons.Coin(StudioColors.Honey, 14.dp)
                            Text(
                                if (st.betaUnlimitedCoins) "∞" else CurrencyFmt.full(st.coins),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = StudioColors.Honey,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                        Text(
                            "${st.fishes.size} Ikan · ${st.unlockedSpecies.size}/${SpeciesCatalog.SPECIES_LIST.size}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFD6C4A9),
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }
            }

            if (primaryBtnBmp != null) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 310.dp)
                        .fillMaxWidth()
                        .height(58.dp)
                        .clickable {
                            vm.audio.playSfx("click")
                            vm.enterGame()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = primaryBtnBmp,
                        contentDescription = null,
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.FillBounds
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StudioIcons.Play(Color(0xFFFFE082), 18.dp)
                        Text(
                            if (hasProgress) "Lanjutkan Bermain" else "Mulai Studio Baru",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            style = TextStyle(shadow = Shadow(Color(0x99031A2B), offset = Offset(0f, 1.5f), blurRadius = 3f))
                        )
                    }
                }
            } else {
                CraftButton(
                    text = if (hasProgress) "Lanjutkan Bermain" else "Mulai Studio Baru",
                    tone = CraftTone.HONEY,
                    fontSize = 15.5.sp,
                    minHeight = 52.dp,
                    contentPadding = PaddingValues(vertical = 13.dp, horizontal = 16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    leading = { StudioIcons.Play(Color(0xFF261603), 18.dp) },
                    onClick = {
                        vm.audio.playSfx("click")
                        vm.enterGame()
                    }
                )
            }

            if (footerBtnBmp != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val footerItems = listOf(
                        Triple("Koleksi (${st.unlockedSpecies.size})", 1.15f) {
                            vm.audio.playSfx("click")
                            vm.openModal(ActiveModal.ENCYCLOPEDIA)
                        },
                        Triple("Pengaturan", 1f) {
                            vm.audio.playSfx("click")
                            vm.openModal(ActiveModal.SETTINGS)
                        },
                        Triple("Baru", 0.85f) {
                            vm.audio.playSfx("click")
                            vm.openModal(ActiveModal.NEW_GAME_CONFIRM)
                        }
                    )
                    footerItems.forEachIndexed { idx, (label, weight, onClick) ->
                        Box(
                            modifier = Modifier
                                .weight(weight)
                                .height(46.dp)
                                .clickable(onClick = onClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = footerBtnBmp,
                                contentDescription = label,
                                modifier = Modifier.matchParentSize(),
                                contentScale = ContentScale.FillBounds
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                when (idx) {
                                    0 -> StudioIcons.Fish(StudioColors.Sky, 14.dp)
                                    1 -> StudioIcons.MenuGrid(Color(0xFFC8DCE8), 13.dp)
                                    else -> StudioIcons.Trophy(StudioColors.Honey, 13.dp)
                                }
                                Text(
                                    label,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CraftButton(
                        text = "Koleksi (${st.unlockedSpecies.size})",
                        tone = CraftTone.WOOD,
                        fontSize = 12.sp,
                        minHeight = 44.dp,
                        modifier = Modifier.weight(1.2f),
                        leading = { StudioIcons.Fish(StudioColors.Sky, 15.dp) },
                        onClick = {
                            vm.audio.playSfx("click")
                            vm.openModal(ActiveModal.ENCYCLOPEDIA)
                        }
                    )
                    CraftButton(
                        text = "Pengaturan",
                        tone = CraftTone.WOOD,
                        fontSize = 12.sp,
                        minHeight = 44.dp,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            vm.audio.playSfx("click")
                            vm.openModal(ActiveModal.SETTINGS)
                        }
                    )
                    CraftButton(
                        text = "Baru",
                        tone = CraftTone.WOOD,
                        fontSize = 12.sp,
                        minHeight = 44.dp,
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
