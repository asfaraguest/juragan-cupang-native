package id.bict.juragancupang

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import id.bict.juragancupang.render.AquascapeGLView
import id.bict.juragancupang.render.AquascapeSurface
import id.bict.juragancupang.ui.GameViewModel
import id.bict.juragancupang.ui.ScreenMode
import id.bict.juragancupang.ui.modals.ModalContainer
import id.bict.juragancupang.ui.modals.PauseOverlay
import id.bict.juragancupang.ui.screens.ExpeditionScreen
import id.bict.juragancupang.ui.screens.GameHudScreen
import id.bict.juragancupang.ui.screens.MainMenuScreen
import id.bict.juragancupang.ui.theme.CraftCard
import id.bict.juragancupang.ui.theme.JuraganCupangTheme
import id.bict.juragancupang.ui.theme.StudioColors

class MainActivity : ComponentActivity(), SensorEventListener {

    private val vm: GameViewModel by viewModels()
    private var glView: AquascapeGLView? = null
    private var sensorManager: SensorManager? = null
    private var gyroSensor: Sensor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        applyFullscreen()

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        gyroSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!vm.handleBackAction()) {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        setContent {
            JuraganCupangTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    AquascapeSurface(
                        renderer = vm.renderer,
                        onTapNormalized = { nx, ny, hitId -> vm.onTankTap(nx, ny, hitId) },
                        onPointerParallax = { px, py -> vm.updateParallax(px, py) },
                        onBindView = { glView = it },
                        modifier = Modifier.fillMaxSize()
                    )

                    when (vm.screenMode) {
                        ScreenMode.MENU -> MainMenuScreen(vm)
                        ScreenMode.PLAYING -> GameHudScreen(vm)
                        ScreenMode.PAUSED -> {
                            GameHudScreen(vm)
                            PauseOverlay(vm)
                        }
                        ScreenMode.EXPEDITION -> ExpeditionScreen(vm)
                    }

                    ModalContainer(vm)

                    // Global Floating Game Toast (visible above HUD, Expedition, Pause, and Modals)
                    AnimatedVisibility(
                        visible = vm.toastMsg != null,
                        enter = fadeIn() + slideInVertically { it / 2 },
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .safeDrawingPadding()
                            .padding(horizontal = 16.dp, vertical = 84.dp)
                    ) {
                        vm.toastMsg?.let { msg ->
                            CraftCard(
                                bgColor = Color(0xF50A2332),
                                borderColor = StudioColors.Sky.copy(alpha = 0.85f),
                                cornerRadius = 999.dp,
                                elevationLip = 2.dp,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(msg, color = StudioColors.Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) applyFullscreen()
    }

    private fun applyFullscreen() {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    override fun onResume() {
        super.onResume()
        glView?.onResume()
        vm.audio.onAppResume()
        gyroSensor?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        sensorManager?.unregisterListener(this)
        vm.audio.onAppPause()
        vm.saveRepo.save(vm.state)
        glView?.onPause()
        super.onPause()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        if (event.sensor.type == Sensor.TYPE_GAME_ROTATION_VECTOR && event.values.size >= 3) {
            val nx = (event.values[1] * 2.2f).coerceIn(-1f, 1f)
            val ny = (-event.values[0] * 2.2f).coerceIn(-1f, 1f)
            vm.updateParallax(nx, ny)
        } else if (event.sensor.type == Sensor.TYPE_ACCELEROMETER && event.values.size >= 3) {
            val nx = (-event.values[0] / 6.5f).coerceIn(-1f, 1f)
            val ny = ((event.values[1] - 4.5f) / 6.5f).coerceIn(-1f, 1f)
            vm.updateParallax(nx, ny)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
