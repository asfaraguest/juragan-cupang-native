package id.bict.juragancupang.render

import android.annotation.SuppressLint
import android.content.Context
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("ViewConstructor")
class AquascapeGLView(
    context: Context,
    val renderer: TankGLRenderer,
    private val onTapNormalized: (nx: Float, ny: Float, hitFishId: String?) -> Unit,
    private val onPointerParallax: (nx: Float, ny: Float) -> Unit
) : GLSurfaceView(context) {

    init {
        setEGLContextClientVersion(3)
        setEGLConfigChooser(8, 8, 8, 8, 16, 0)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val w = width.coerceAtLeast(1).toFloat()
        val h = height.coerceAtLeast(1).toFloat()
        val nx = (event.x / w).coerceIn(0f, 1f)
        val ny = (1f - event.y / h).coerceIn(0f, 1f)
        onPointerParallax(nx * 2f - 1f, ny * 2f - 1f)

        return when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val hitId = renderer.pickFishAt(nx, ny)
                onTapNormalized(nx, ny, hitId)
                true
            }
            MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP -> true
            else -> super.onTouchEvent(event)
        }
    }
}

@Composable
fun AquascapeSurface(
    renderer: TankGLRenderer,
    onTapNormalized: (nx: Float, ny: Float, hitFishId: String?) -> Unit,
    onPointerParallax: (nx: Float, ny: Float) -> Unit,
    onBindView: (AquascapeGLView) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            AquascapeGLView(ctx, renderer, onTapNormalized, onPointerParallax).also(onBindView)
        }
    )
}
