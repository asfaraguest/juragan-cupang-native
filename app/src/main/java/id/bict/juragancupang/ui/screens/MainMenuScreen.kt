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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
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
    val mascotBmp = remember { vm.getAssetBitmap("game/ui/mascot_crowntail_abyssal_alien.png") }

    val lvl = GameSimulation.getJuraganLevel(st)
    val hasProgress = st.xp > 0 || st.fishes.size > 4 || st.tutorialDone

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0x99041018), Color.Transparent, Color.Transparent, Color(0xBB041018))
                )
            )
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // 1. Top Floating Hero Title Crest (keeps central 3D Betta swimming showcase wide open)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0x5522D3EE), Color(0xCC0A2230))))
                    .border(1.5.dp, StudioColors.GlassBorderBright, CircleShape)
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                if (mascotBmp != null) {
                    Image(
                        bitmap = mascotBmp.asImageBitmap(),
                        contentDescription = "Betta Studio 3D Mascot",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xCC0C2E3F))
                        .border(1.dp, StudioColors.Sky.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 9.dp, vertical = 2.dp)
                ) {
                    Text(
                        "SIMULASI AKUARIUM 3D · 50 SPESIES",
                        color = StudioColors.Sky,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    )
                }
                Text(
                    "Betta Studio 3D",
                    style = TextStyle(
                        fontFamily = AveriaDisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = StudioColors.Ink,
                        shadow = Shadow(Color(0xCC030D14), offset = androidx.compose.ui.geometry.Offset(0f, 3f), blurRadius = 8f)
                    )
                )
                Text(
                    "Budidaya Genetika · Aquascape · Kontes IBCA",
                    fontSize = 11.5.sp,
                    color = StudioColors.Muted,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // 2. Bottom Glass Launch Console
        CraftCard(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    translationX = -vm.parallaxX * 6f
                    translationY = vm.parallaxY * 4f
                },
            bgColor = StudioColors.GlassDeep,
            borderColor = StudioColors.GlassBorderBright,
            cornerRadius = 20.dp,
            elevationLip = 3.dp,
            contentPadding = PaddingValues(14.dp)
        ) {
            // Live Telemetry Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(StudioColors.GlassSurface)
                    .border(1.dp, StudioColors.GlassBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StudioIcons.Trophy(StudioColors.Honey, 16.dp)
                    Text("Lv.$lvl Juragan", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = StudioColors.Ink)
                }
                Text(
                    "${if (st.betaUnlimitedCoins) "∞" else st.coins} Koin · ${st.fishes.size} Ikan · ${st.unlockedSpecies.size}/${SpeciesCatalog.SPECIES_LIST.size}",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = StudioColors.Sky,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }

            Spacer(Modifier.height(10.dp))

            CraftButton(
                text = if (hasProgress) "Lanjutkan Bermain" else "Mulai Studio Baru",
                tone = CraftTone.HONEY,
                fontSize = 15.sp,
                contentPadding = PaddingValues(vertical = 13.dp, horizontal = 16.dp),
                modifier = Modifier.fillMaxWidth(),
                leading = { StudioIcons.Play(Color(0xFF1F1205), 18.dp) },
                onClick = {
                    vm.audio.playSfx("click")
                    vm.enterGame()
                }
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                CraftButton(
                    text = "Koleksi (${st.unlockedSpecies.size})",
                    tone = CraftTone.WOOD,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1.1f),
                    leading = { StudioIcons.Fish(StudioColors.Sky, 15.dp) },
                    onClick = {
                        vm.audio.playSfx("click")
                        vm.openModal(ActiveModal.ENCYCLOPEDIA)
                    }
                )
                CraftButton(
                    text = "Baru",
                    tone = CraftTone.PAPER,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(0.75f),
                    onClick = {
                        vm.audio.playSfx("click")
                        vm.openModal(ActiveModal.NEW_GAME_CONFIRM)
                    }
                )
                CraftButton(
                    text = "Atur",
                    tone = CraftTone.PAPER,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(0.75f),
                    onClick = {
                        vm.audio.playSfx("click")
                        vm.openModal(ActiveModal.SETTINGS)
                    }
                )
            }

            Spacer(Modifier.height(6.dp))
            Text(
                "v1.0.8 Native · Sentuh air untuk berinteraksi",
                fontSize = 10.sp,
                color = StudioColors.Muted,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}
