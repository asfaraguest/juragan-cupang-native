package id.bict.juragancupang.render

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.content.res.AssetManager
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

data class Fish25DMeshData(
    val positions: FloatArray,
    val uvs: FloatArray,
    val normals: FloatArray,
    val depths: FloatArray,
    val indices: IntArray
) {
    fun toGpuMesh(): GpuMesh = GpuMesh(positions, uvs, normals, indices, depths)
}

object Fish25DMeshBuilder {

    fun buildFish25DDataFromSamples(
        sampleDepthFn: (Float, Float) -> Float,
        width: Float = 1.24f,
        height: Float = 0.93f,
        segX: Int = 88,
        segY: Int = 66,
        maxHalfDepth: Float = 0.058f
    ): Fish25DMeshData {
        val cols = segX + 1
        val rows = segY + 1
        val totalVerts = cols * rows
        val positions = FloatArray(totalVerts * 3)
        val uvs = FloatArray(totalVerts * 2)
        val depths = FloatArray(totalVerts)
        val indices = IntArray(segX * segY * 6)

        for (iy in 0 until rows) {
            val v = iy.toFloat() / segY
            val y = (v - 0.5f) * height
            for (ix in 0 until cols) {
                val u = ix.toFloat() / segX
                val x = (u - 0.5f) * width
                val rawD = sampleDepthFn(u, v)
                val d = if (rawD < 0.032f) 0f else min(1f, rawD)

                val idx = iy * cols + ix
                positions[idx * 3] = x
                positions[idx * 3 + 1] = y
                val finZ = d * 0.014f
                val trunkBlend = ((d - 0.18f) / 0.34f).coerceIn(0f, 1f)
                val bodyZ = d.pow(0.88f) * maxHalfDepth
                val smoothBlend = trunkBlend * trunkBlend * (3f - 2f * trunkBlend)
                positions[idx * 3 + 2] = if (d == 0f) 0f else finZ + (bodyZ - finZ) * smoothBlend
                uvs[idx * 2] = u
                uvs[idx * 2 + 1] = v
                depths[idx] = d
            }
        }

        var k = 0
        for (iy in 0 until segY) {
            for (ix in 0 until segX) {
                val a = iy * cols + ix
                val b = a + 1
                val c = a + cols
                val dIdx = c + 1
                indices[k++] = a; indices[k++] = b; indices[k++] = c
                indices[k++] = b; indices[k++] = dIdx; indices[k++] = c
            }
        }

        val normals = MeshPrimitives.computeNormals(positions, indices)
        return Fish25DMeshData(positions, uvs, normals, depths, indices)
    }

    fun buildFallbackData(): Fish25DMeshData = buildFish25DDataFromSamples(
        sampleDepthFn = { u, v ->
            val dx = (u - 0.56f) / 0.34f
            val dy = (v - 0.50f) / 0.16f
            val d2 = dx * dx + dy * dy
            if (d2 < 1f) sqrt(1f - d2) else 0.14f
        },
        segX = 48,
        segY = 36
    )

    fun buildFromDepthBitmap(bmp: Bitmap): Fish25DMeshData {
        val w = bmp.width.coerceAtLeast(2)
        val h = bmp.height.coerceAtLeast(2)
        val pixels = IntArray(w * h)
        bmp.getPixels(pixels, 0, w, 0, 0, w, h)

        return buildFish25DDataFromSamples(
            sampleDepthFn = { u, v ->
                val fx = (u * (w - 1)).coerceIn(0f, (w - 1).toFloat())
                val fy = ((1f - v) * (h - 1)).coerceIn(0f, (h - 1).toFloat())
                val x0 = floor(fx).toInt()
                val y0 = floor(fy).toInt()
                val x1 = min(w - 1, x0 + 1)
                val y1 = min(h - 1, y0 + 1)
                val tx = fx - x0
                val ty = fy - y0
                val d00 = (pixels[y0 * w + x0] shr 16) and 0xFF
                val d10 = (pixels[y0 * w + x1] shr 16) and 0xFF
                val d01 = (pixels[y1 * w + x0] shr 16) and 0xFF
                val d11 = (pixels[y1 * w + x1] shr 16) and 0xFF
                val top = d00 + (d10 - d00) * tx
                val bot = d01 + (d11 - d01) * tx
                (top + (bot - top) * ty) / 255f
            }
        )
    }

    fun decodeAndBuildFromAssets(assets: AssetManager, assetPath: String): Fish25DMeshData? {
        return try {
            assets.open(assetPath).use { stream ->
                val bmp = BitmapFactory.decodeStream(stream) ?: return null
                val data = buildFromDepthBitmap(bmp)
                bmp.recycle()
                data
            }
        } catch (_: Exception) {
            null
        }
    }
}
