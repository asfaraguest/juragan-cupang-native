package id.bict.juragancupang.render

import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.genetics.GeneticsEngine
import id.bict.juragancupang.domain.model.FishEntity
import id.bict.juragancupang.domain.sim.GameSimulation
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

object SpriteMutator {

    private val baseBitmapCache = ConcurrentHashMap<String, Bitmap>()
    private val mutatedBitmapCache = ConcurrentHashMap<String, Bitmap>()

    fun getMutantSignature(fish: FishEntity?): String {
        if (fish == null) return "default"
        fish.customSpritePath?.let { return "custom:$it" }
        val sp = SpeciesCatalog.getSpecies(fish.speciesId)
        val pri = fish.pri.ifEmpty { sp.pri }
        val sec = fish.sec.ifEmpty { sp.sec }
        val tail = fish.tail.ifEmpty { sp.tail }
        val pat = fish.pat.ifEmpty { sp.pat }
        val mutId = fish.mutationId ?: ""
        return "${sp.id}|$tail|$pri|$sec|$pat|$mutId|${fish.stage}"
    }

    fun needsSpriteMutation(fish: FishEntity?): Boolean {
        if (fish == null || fish.stage == "FRY" || fish.customSpritePath != null) return false
        if (fish.mutationId in GeneticsEngine.MYTHIC_BY_ID) return false
        if (fish.isFictional || fish.isMutantColor || fish.isMutantTail || fish.mutationId != null) return true
        val sp = SpeciesCatalog.getSpecies(fish.speciesId)
        return (fish.pri.isNotEmpty() && fish.pri != sp.pri) ||
            (fish.sec.isNotEmpty() && fish.sec != sp.sec) ||
            (fish.tail.isNotEmpty() && fish.tail != sp.tail)
    }

    private fun rgbToLightness(r: Int, g: Int, b: Int): Float {
        val rf = r / 255f; val gf = g / 255f; val bf = b / 255f
        val maxC = max(rf, max(gf, bf))
        val minC = min(rf, min(gf, bf))
        return (maxC + minC) * 0.5f
    }

    fun loadAssetBitmap(assets: AssetManager, path: String): Bitmap? {
        baseBitmapCache[path]?.let { return it }
        return try {
            assets.open(path).use { stream ->
                BitmapFactory.decodeStream(stream)?.also { bmp ->
                    baseBitmapCache[path] = bmp
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun resolveFishBitmap(assets: AssetManager, fish: FishEntity?): Bitmap? {
        val path = if (fish == null) {
            "game/bettas/splendens_halfmoon.png"
        } else {
            GameSimulation.getTexturePath(fish)
        }
        val base = loadAssetBitmap(assets, path) ?: return null
        if (!needsSpriteMutation(fish)) return base

        val sig = getMutantSignature(fish)
        mutatedBitmapCache[sig]?.let { return it }

        val mutated = renderMutatedBitmap(base, fish!!)
        mutatedBitmapCache[sig] = mutated
        return mutated
    }

    fun renderMutatedBitmap(baseBmp: Bitmap, fish: FishEntity): Bitmap {
        val w = 540
        val h = 405
        val scaled = Bitmap.createScaledBitmap(baseBmp, w, h, true)
        val src = IntArray(w * h)
        scaled.getPixels(src, 0, w, 0, 0, w, h)
        if (scaled != baseBmp) scaled.recycle()

        val dst = IntArray(w * h)
        val sp = SpeciesCatalog.getSpecies(fish.speciesId)
        val priCol = SpeciesCatalog.COLORS[fish.pri.ifEmpty { sp.pri }] ?: SpeciesCatalog.COLORS.getValue("RED")
        val secCol = SpeciesCatalog.COLORS[fish.sec.ifEmpty { sp.sec }] ?: SpeciesCatalog.COLORS.getValue("ROYAL_BLUE")
        val priRgb = priCol.resolvedRgb
        val secRgb = secCol.resolvedRgb
        val priL = rgbToLightness(priRgb[0], priRgb[1], priRgb[2])
        val secL = rgbToLightness(secRgb[0], secRgb[1], secRgb[2])

        val tail = fish.tail.ifEmpty { sp.tail }
        val hasTailWarp = tail in GeneticsEngine.MUTANT_TAIL_DEFS
        val isPhantom = fish.pri == "CELLOPHANE_OPAL" || fish.mutationId == "fictional_phantom"
        val isChimera = fish.mutationId == "fictional_chimera"
        val isPrism = fish.pri == "PRISM_NACRE" || fish.mutationId == "fictional_seraphim"

        val pedX = 0.365f
        val pedY = 0.484f
        val aspectHW = h.toFloat() / w.toFloat()
        val aspectWH = w.toFloat() / h.toFloat()

        for (y in 0 until h) {
            val ny = y.toFloat() / h
            for (x in 0 until w) {
                val nx = x.toFloat() / w
                var sx = nx
                var sy = ny

                if (hasTailWarp && nx < 0.40f) {
                    val dx = nx - pedX
                    val dy = (ny - pedY) * aspectHW
                    val rad = hypot(dx, dy)
                    if (rad > 0.03f) {
                        val ang = atan2(dy, dx)
                        val cosLeft = max(0f, -cos(ang))
                        val radialScale = when (tail) {
                            "LYRETAIL" -> {
                                val lobe = abs(sin(ang)).pow(1.6f)
                                val centerNotch = cosLeft.pow(3.0f)
                                1.0f + (0.28f * lobe - 0.24f * centerNotch) * cosLeft
                            }
                            "SERAPHIM_CROWN" -> {
                                val serration = 1.0f + 0.13f * sin(ang * 26.0f) * min(1f, rad / 0.20f)
                                1.12f * serration
                            }
                            "TRILOBATA" -> {
                                val lobes = sin((ang - Math.PI.toFloat()) * 3.0f)
                                (1.06f + 0.24f * abs(lobes) - 0.16f * max(0f, -lobes)) * (0.85f + 0.15f * cosLeft)
                            }
                            "PLUME_RIBBON" -> 1.0f + 0.24f * cosLeft.pow(1.4f)
                            "FEATHER_OVERHM" -> {
                                val feather = 1.0f + 0.08f * sin(ang * 18.0f)
                                1.24f * feather * (0.88f + 0.12f * cosLeft)
                            }
                            "SPADE_DRAGONSPIKE" -> {
                                val centerTip = cosLeft.pow(2.8f)
                                val serrate = 1.0f + 0.09f * sin(ang * 22.0f)
                                (0.86f + 0.36f * centerTip) * serrate
                            }
                            "ROYAL_CRESCENT_COMB" -> {
                                val comb = 1.0f + 0.14f * sin(ang * 28.0f)
                                (1.04f + 0.18f * abs(sin(ang))) * comb
                            }
                            else -> 1.0f
                        }
                        if (abs(radialScale - 1.0f) > 0.005f) {
                            val srcRad = rad / radialScale
                            sx = pedX + cos(ang) * srcRad
                            sy = pedY + (sin(ang) * srcRad) * aspectWH
                        }
                    }
                }

                val ix = (sx * (w - 1)).roundToInt()
                val iy = (sy * (h - 1)).roundToInt()
                val dIdx = y * w + x
                if (ix < 0 || ix >= w || iy < 0 || iy >= h) {
                    dst[dIdx] = 0
                    continue
                }

                val px = src[iy * w + ix]
                var a = Color.alpha(px)
                if (a < 32) {
                    dst[dIdx] = 0
                    continue
                }
                var r = Color.red(px)
                var g = Color.green(px)
                var b = Color.blue(px)

                val lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
                val ex = (sx - 0.875f) / 0.026f
                val ey = (sy - 0.435f) / 0.032f
                val isInk = lum < 0.16f
                val isEye = (ex * ex + ey * ey) < 1.0f

                if (!isInk && !isEye) {
                    val srcL = rgbToLightness(r, g, b)
                    val tx = ((sx - 0.32f) / 0.14f).coerceIn(0f, 1f)
                    val ty = (1.0f - ((sy - 0.47f) / 0.21f).let { it * it }).coerceIn(0f, 1f)
                    val isTorso = (tx * ty * 1.35f).coerceIn(0f, 1f)

                    var tr = priRgb[0] * isTorso + secRgb[0] * (1f - isTorso)
                    var tg = priRgb[1] * isTorso + secRgb[1] * (1f - isTorso)
                    var tb = priRgb[2] * isTorso + secRgb[2] * (1f - isTorso)
                    var tL = priL * isTorso + secL * (1f - isTorso)

                    if (isChimera && sin(sx * 24.0f + sy * 18.0f) > 0.25f) {
                        if (isTorso > 0.5f) {
                            tr = secRgb[0].toFloat(); tg = secRgb[1].toFloat(); tb = secRgb[2].toFloat(); tL = secL
                        } else {
                            tr = priRgb[0].toFloat(); tg = priRgb[1].toFloat(); tb = priRgb[2].toFloat(); tL = priL
                        }
                    }

                    val shade = (srcL / 0.50f).coerceIn(0.42f, 1.28f)
                    val mixStr = 0.92f
                    var nr = tr * shade * (0.68f + tL * 0.36f)
                    var ng = tg * shade * (0.68f + tL * 0.36f)
                    var nb = tb * shade * (0.68f + tL * 0.36f)

                    if (isPrism) {
                        val iridWave = sin((sx * 14.0f + sy * 10.0f) * Math.PI.toFloat())
                        nr += iridWave * 28f
                        ng += cos(sx * 11.0f) * 26f
                        nb += -iridWave * 30f + 24f
                    }

                    r = (r * (1f - mixStr) + nr * mixStr).roundToInt().coerceIn(0, 255)
                    g = (g * (1f - mixStr) + ng * mixStr).roundToInt().coerceIn(0, 255)
                    b = (b * (1f - mixStr) + nb * mixStr).roundToInt().coerceIn(0, 255)

                    if (isPhantom) {
                        a = (a * if (isTorso > 0.5f) 0.76f else 0.82f).roundToInt().coerceIn(0, 255)
                    }
                }
                dst[dIdx] = Color.argb(a, r, g, b)
            }
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(dst, 0, w, 0, 0, w, h)
        if (fish.mutationId?.startsWith("mythic_") == true) {
            val c = Canvas(out)
            val (trimColor, auraColor) = when (fish.mutationId) {
                "mythic_leviathan" -> Color.argb(185, 34, 211, 238) to Color.argb(115, 6, 182, 212)
                "mythic_celestial" -> Color.argb(200, 250, 204, 21) to Color.argb(120, 186, 230, 253)
                else -> Color.argb(190, 245, 158, 11) to Color.argb(120, 192, 132, 252)
            }
            val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w * 0.50f, h * 0.48f, w * 0.42f,
                    intArrayOf(Color.TRANSPARENT, auraColor, Color.TRANSPARENT),
                    floatArrayOf(0.42f, 0.76f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), auraPaint)

            // Procedural royal armor plate chevrons on torso & opercle
            val platePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = trimColor
                style = Paint.Style.STROKE
                strokeWidth = 3.2f
            }
            val helmX = w * 0.62f
            val cy = h * 0.48f
            for (i in 0 until 4) {
                val px = helmX - i * (w * 0.055f)
                val rx = w * 0.032f
                val ry = h * (0.11f - i * 0.012f)
                c.drawArc(px - rx, cy - ry, px + rx, cy + ry, -72f, 144f, false, platePaint)
            }
        }
        return out
    }

    fun createGoldenHaloBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.shader = RadialGradient(
            64f, 64f, 62f,
            intArrayOf(
                Color.argb(120, 255, 224, 118),
                Color.argb(66, 247, 194, 62),
                Color.argb(18, 210, 145, 28),
                Color.argb(0, 0, 0, 0)
            ),
            floatArrayOf(0f, 0.32f, 0.65f, 1f),
            Shader.TileMode.CLAMP
        )
        c.drawRect(0f, 0f, 128f, 128f, paint)
        return bmp
    }

    fun createGillBeardBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val path = Path().apply {
            moveTo(46f, 6f)
            quadTo(60f, 32f, 38f, 56f)
            quadTo(10f, 60f, 6f, 32f)
            quadTo(14f, 10f, 46f, 6f)
            close()
        }
        c.save()
        c.clipPath(path)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                44f, 14f, 36f,
                intArrayOf(Color.rgb(90, 7, 16), Color.rgb(140, 13, 27), Color.rgb(30, 5, 8)),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        c.drawRect(0f, 0f, 64f, 64f, fillPaint)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(184, 20, 4, 6)
            strokeWidth = 2f
            style = Paint.Style.STROKE
        }
        for (i in 0 until 6) {
            c.drawLine(44f, 10f, 10f + i * 7f, 56f, linePaint)
        }
        c.restore()
        return bmp
    }
}
