package id.bict.juragancupang.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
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

@Composable
fun MainMenuScreen(vm: GameViewModel) {
    val _tick = vm.uiTick
    val st = vm.state
    val mascotBmp = remember { vm.getAssetBitmap("game/ui/mascot_crowntail_abyssal_alien.png") }

    val lvl = GameSimulation.getJuraganLevel(st)
    val summary = if (st.fishes.isNotEmpty()) {
        "Lv.$lvl Juragan · ${st.coins} Koin · ${st.fishes.size} Cupang · ${st.unlockedSpecies.size}/${SpeciesCatalog.SPECIES_LIST.size} Spesies"
    } else {
        "Siap memulai peternakan cupang hias pertamamu!"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(18.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        CraftCard(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    cameraDistance = 12f * density
                    rotationX = vm.parallaxY * 3.5f
                    rotationY = -vm.parallaxX * 4.5f
                    translationX = -vm.parallaxX * 10f
                    translationY = vm.parallaxY * 6f
                },
            bgColor = StudioColors.PaperCard.copy(alpha = 0.94f),
            cornerRadius = 18.dp,
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp, 70.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.radialGradient(
                                listOf(Color(0x5512B2D4), Color(0x220C2A3E), Color.Transparent)
                            )
                        )
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (mascotBmp != null) {
                        Image(
                            bitmap = mascotBmp.asImageBitmap(),
                            contentDescription = "Mascot Crowntail Abyssal Alien",
                            modifier = Modifier.fillMaxSize().padding(2.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(StudioColors.WoodMid)
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            "STUDIO BUDIDAYA CUPANG 3D",
                            color = Color(0xFFFFF6E5),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Betta Studio 3D",
                        fontFamily = AveriaDisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = StudioColors.Ink
                    )
                    Text(
                        "50 Spesies Dunia · Genetika & Karantina · Kontes",
                        fontSize = 11.sp,
                        color = StudioColors.Muted
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudioColors.PaperSoft)
                    .border(1.5.dp, StudioColors.WoodMid.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(summary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = StudioColors.Ink)
            }

            Spacer(Modifier.height(12.dp))
            val hasProgress = st.xp > 0 || st.fishes.size > 4 || st.tutorialDone
            CraftButton(
                text = if (hasProgress) "Lanjutkan Bermain" else "Mulai Bermain",
                tone = CraftTone.HONEY,
                fontSize = 15.sp,
                contentPadding = PaddingValues(vertical = 12.dp, horizontal = 16.dp),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    vm.audio.playSfx("click")
                    vm.enterGame()
                }
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CraftButton(
                    text = "Permainan Baru",
                    tone = CraftTone.SKY,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        vm.audio.playSfx("click")
                        vm.openModal(ActiveModal.NEW_GAME_CONFIRM)
                    }
                )
                CraftButton(
                    text = "Koleksi (${SpeciesCatalog.SPECIES_LIST.size})",
                    tone = CraftTone.LEAF,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        vm.audio.playSfx("click")
                        vm.openModal(ActiveModal.ENCYCLOPEDIA)
                    }
                )
            }
            Spacer(Modifier.height(8.dp))
            CraftButton(
                text = "Pengaturan",
                tone = CraftTone.WOOD,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    vm.audio.playSfx("click")
                    vm.openModal(ActiveModal.SETTINGS)
                }
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Versi 1.0.8 Native · 100% Offline OpenGL ES 3.0",
                fontSize = 11.sp,
                color = StudioColors.Muted,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}
