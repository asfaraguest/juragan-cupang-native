package id.bict.juragancupang.render

import android.opengl.GLES30
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.IntBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

class GpuMesh(
    positions: FloatArray,
    uvs: FloatArray,
    normals: FloatArray,
    indices: IntArray,
    depths: FloatArray? = null
) {
    val indexCount: Int = indices.size
    private val vaoId: Int
    private val vboIds: IntArray

    init {
        val vaos = IntArray(1)
        GLES30.glGenVertexArrays(1, vaos, 0)
        vaoId = vaos[0]

        val bufCount = if (depths != null) 5 else 4
        vboIds = IntArray(bufCount)
        GLES30.glGenBuffers(bufCount, vboIds, 0)

        GLES30.glBindVertexArray(vaoId)

        bindFloatAttrib(0, 3, vboIds[0], positions)
        bindFloatAttrib(1, 2, vboIds[1], uvs)
        bindFloatAttrib(2, 3, vboIds[2], normals)
        if (depths != null) {
            bindFloatAttrib(3, 1, vboIds[4], depths)
        }

        val ibo: IntBuffer = ByteBuffer.allocateDirect(indices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asIntBuffer()
            .put(indices)
        ibo.position(0)
        GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, vboIds[3])
        GLES30.glBufferData(GLES30.GL_ELEMENT_ARRAY_BUFFER, indices.size * 4, ibo, GLES30.GL_STATIC_DRAW)

        GLES30.glBindVertexArray(0)
    }

    private fun bindFloatAttrib(loc: Int, size: Int, vbo: Int, data: FloatArray) {
        val fb: FloatBuffer = ByteBuffer.allocateDirect(data.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(data)
        fb.position(0)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, data.size * 4, fb, GLES30.GL_STATIC_DRAW)
        GLES30.glEnableVertexAttribArray(loc)
        GLES30.glVertexAttribPointer(loc, size, GLES30.GL_FLOAT, false, 0, 0)
    }

    fun draw() {
        GLES30.glBindVertexArray(vaoId)
        GLES30.glDrawElements(GLES30.GL_TRIANGLES, indexCount, GLES30.GL_UNSIGNED_INT, 0)
        GLES30.glBindVertexArray(0)
    }

    fun dispose() {
        GLES30.glDeleteBuffers(vboIds.size, vboIds, 0)
        GLES30.glDeleteVertexArrays(1, intArrayOf(vaoId), 0)
    }
}

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
    fun cross(o: Vec3) = Vec3(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x)
    fun normalized(): Vec3 {
        val len = kotlin.math.sqrt(x * x + y * y + z * z)
        return if (len > 1e-6f) Vec3(x / len, y / len, z / len) else Vec3(0f, 1f, 0f)
    }
}

object MeshPrimitives {

    fun computeNormals(positions: FloatArray, indices: IntArray): FloatArray {
        val normals = FloatArray(positions.size)
        for (i in indices.indices step 3) {
            val i0 = indices[i] * 3
            val i1 = indices[i + 1] * 3
            val i2 = indices[i + 2] * 3
            val ax = positions[i1] - positions[i0]
            val ay = positions[i1 + 1] - positions[i0 + 1]
            val az = positions[i1 + 2] - positions[i0 + 2]
            val bx = positions[i2] - positions[i0]
            val by = positions[i2 + 1] - positions[i0 + 1]
            val bz = positions[i2 + 2] - positions[i0 + 2]
            val nx = ay * bz - az * by
            val ny = az * bx - ax * bz
            val nz = ax * by - ay * bx
            normals[i0] += nx; normals[i0 + 1] += ny; normals[i0 + 2] += nz
            normals[i1] += nx; normals[i1 + 1] += ny; normals[i1 + 2] += nz
            normals[i2] += nx; normals[i2 + 1] += ny; normals[i2 + 2] += nz
        }
        for (i in normals.indices step 3) {
            val len = kotlin.math.sqrt(normals[i] * normals[i] + normals[i + 1] * normals[i + 1] + normals[i + 2] * normals[i + 2])
            if (len > 1e-6f) {
                normals[i] /= len; normals[i + 1] /= len; normals[i + 2] /= len
            } else {
                normals[i + 2] = 1f
            }
        }
        return normals
    }

    fun createPlane(
        width: Float,
        height: Float,
        segX: Int = 1,
        segY: Int = 1,
        pivotBottom: Boolean = false,
        archDepth: Float = 0f,
        waveSign: Float = 1f,
        bladeSeed: Int = 0
    ): GpuMesh {
        val cols = segX + 1
        val rows = segY + 1
        val pos = FloatArray(cols * rows * 3)
        val uvs = FloatArray(cols * rows * 2)
        val idx = IntArray(segX * segY * 6)

        for (iy in 0 until rows) {
            val v = iy.toFloat() / segY
            val yBase = if (pivotBottom) v * height else (v - 0.5f) * height
            for (ix in 0 until cols) {
                val u = ix.toFloat() / segX
                var x = (u - 0.5f) * width
                var z = 0f
                if (archDepth != 0f) {
                    z += v * v * archDepth * waveSign
                    x += sin(v * PI.toFloat() * 1.4f + bladeSeed) * 0.025f
                }
                val vi = iy * cols + ix
                pos[vi * 3] = x; pos[vi * 3 + 1] = yBase; pos[vi * 3 + 2] = z
                uvs[vi * 2] = u; uvs[vi * 2 + 1] = v
            }
        }
        var k = 0
        for (iy in 0 until segY) {
            for (ix in 0 until segX) {
                val a = iy * cols + ix
                val b = a + 1
                val c = a + cols
                val d = c + 1
                idx[k++] = a; idx[k++] = b; idx[k++] = c
                idx[k++] = b; idx[k++] = d; idx[k++] = c
            }
        }
        val norms = computeNormals(pos, idx)
        return GpuMesh(pos, uvs, norms, idx)
    }

    fun createKetapangPlane(width: Float, height: Float): GpuMesh {
        val segX = 4; val segY = 3
        val cols = segX + 1; val rows = segY + 1
        val pos = FloatArray(cols * rows * 3)
        val uvs = FloatArray(cols * rows * 2)
        val idx = IntArray(segX * segY * 6)
        for (iy in 0 until rows) {
            val v = iy.toFloat() / segY
            for (ix in 0 until cols) {
                val u = ix.toFloat() / segX
                val x = (u - 0.5f) * width
                val y = (v - 0.5f) * height
                val kx = x / (width * 0.5f)
                val z = 0.045f * (1f - kx * kx)
                val vi = iy * cols + ix
                pos[vi * 3] = x; pos[vi * 3 + 1] = y; pos[vi * 3 + 2] = z
                uvs[vi * 2] = u; uvs[vi * 2 + 1] = v
            }
        }
        var k = 0
        for (iy in 0 until segY) {
            for (ix in 0 until segX) {
                val a = iy * cols + ix
                val b = a + 1; val c = a + cols; val d = c + 1
                idx[k++] = a; idx[k++] = b; idx[k++] = c
                idx[k++] = b; idx[k++] = d; idx[k++] = c
            }
        }
        return GpuMesh(pos, uvs, computeNormals(pos, idx), idx)
    }

    fun createSandBed(width: Float = 18f, height: Float = 6.2f, segX: Int = 36, segY: Int = 12): GpuMesh {
        val cols = segX + 1; val rows = segY + 1
        val pos = FloatArray(cols * rows * 3)
        val uvs = FloatArray(cols * rows * 2)
        val idx = IntArray(segX * segY * 6)
        for (iy in 0 until rows) {
            val v = iy.toFloat() / segY
            val y = (v - 0.5f) * height
            for (ix in 0 until cols) {
                val u = ix.toFloat() / segX
                val x = (u - 0.5f) * width
                val z = sin(x * 0.85f) * 0.11f + cos(y * 1.4f) * 0.07f
                val vi = iy * cols + ix
                pos[vi * 3] = x; pos[vi * 3 + 1] = y; pos[vi * 3 + 2] = z
                uvs[vi * 2] = u; uvs[vi * 2 + 1] = v
            }
        }
        var k = 0
        for (iy in 0 until segY) {
            for (ix in 0 until segX) {
                val a = iy * cols + ix
                val b = a + 1; val c = a + cols; val d = c + 1
                idx[k++] = a; idx[k++] = b; idx[k++] = c
                idx[k++] = b; idx[k++] = d; idx[k++] = c
            }
        }
        return GpuMesh(pos, uvs, computeNormals(pos, idx), idx)
    }

    fun createDisplacedRock(radius: Float, rings: Int = 12, sectors: Int = 16, strataSeed: Float = 1f): GpuMesh {
        val verts = (rings + 1) * (sectors + 1)
        val pos = FloatArray(verts * 3)
        val uvs = FloatArray(verts * 2)
        val idx = IntArray(rings * sectors * 6)
        for (r in 0..rings) {
            val v = r.toFloat() / rings
            val phi = v * PI.toFloat()
            for (s in 0..sectors) {
                val u = s.toFloat() / sectors
                val theta = u * PI.toFloat() * 2f
                val rx = sin(phi) * cos(theta)
                val ry = cos(phi)
                val rz = sin(phi) * sin(theta)
                val terrace = 0.06f * sin(ry * 7.5f + rx * 2.0f * strataSeed)
                val jitter = 1.0f + 0.15f * sin(rx * 5.2f + ry * 3.8f) + 0.08f * cos(rz * 6.4f - ry * 4.1f) + terrace
                val vi = r * (sectors + 1) + s
                pos[vi * 3] = rx * radius * jitter
                pos[vi * 3 + 1] = ry * radius * jitter
                pos[vi * 3 + 2] = rz * radius * jitter
                uvs[vi * 2] = u
                uvs[vi * 2 + 1] = v
            }
        }
        var k = 0
        for (r in 0 until rings) {
            for (s in 0 until sectors) {
                val a = r * (sectors + 1) + s
                val b = a + 1; val c = a + sectors + 1; val d = c + 1
                idx[k++] = a; idx[k++] = c; idx[k++] = b
                idx[k++] = b; idx[k++] = c; idx[k++] = d
            }
        }
        return GpuMesh(pos, uvs, computeNormals(pos, idx), idx)
    }

    fun createSphere(radius: Float, rings: Int = 8, sectors: Int = 10): GpuMesh {
        val verts = (rings + 1) * (sectors + 1)
        val pos = FloatArray(verts * 3)
        val uvs = FloatArray(verts * 2)
        val idx = IntArray(rings * sectors * 6)
        for (r in 0..rings) {
            val v = r.toFloat() / rings
            val phi = v * PI.toFloat()
            for (s in 0..sectors) {
                val u = s.toFloat() / sectors
                val theta = u * PI.toFloat() * 2f
                val vi = r * (sectors + 1) + s
                pos[vi * 3] = sin(phi) * cos(theta) * radius
                pos[vi * 3 + 1] = cos(phi) * radius
                pos[vi * 3 + 2] = sin(phi) * sin(theta) * radius
                uvs[vi * 2] = u; uvs[vi * 2 + 1] = v
            }
        }
        var k = 0
        for (r in 0 until rings) {
            for (s in 0 until sectors) {
                val a = r * (sectors + 1) + s
                val b = a + 1; val c = a + sectors + 1; val d = c + 1
                idx[k++] = a; idx[k++] = c; idx[k++] = b
                idx[k++] = b; idx[k++] = c; idx[k++] = d
            }
        }
        return GpuMesh(pos, uvs, computeNormals(pos, idx), idx)
    }

    fun createBox(w: Float, h: Float, d: Float): GpuMesh {
        val hx = w * 0.5f; val hy = h * 0.5f; val hz = d * 0.5f
        val pos = floatArrayOf(
            -hx, -hy, hz, hx, -hy, hz, hx, hy, hz, -hx, hy, hz,
            hx, -hy, -hz, -hx, -hy, -hz, -hx, hy, -hz, hx, hy, -hz,
            -hx, hy, hz, hx, hy, hz, hx, hy, -hz, -hx, hy, -hz,
            -hx, -hy, -hz, hx, -hy, -hz, hx, -hy, hz, -hx, -hy, hz,
            hx, -hy, hz, hx, -hy, -hz, hx, hy, -hz, hx, hy, hz,
            -hx, -hy, -hz, -hx, -hy, hz, -hx, hy, hz, -hx, hy, -hz
        )
        val uvs = FloatArray(48)
        for (f in 0 until 6) {
            val b = f * 8
            uvs[b] = 0f; uvs[b + 1] = 0f; uvs[b + 2] = 1f; uvs[b + 3] = 0f
            uvs[b + 4] = 1f; uvs[b + 5] = 1f; uvs[b + 6] = 0f; uvs[b + 7] = 1f
        }
        val idx = IntArray(36)
        for (f in 0 until 6) {
            val v = f * 4; val b = f * 6
            idx[b] = v; idx[b + 1] = v + 1; idx[b + 2] = v + 2
            idx[b + 3] = v; idx[b + 4] = v + 2; idx[b + 5] = v + 3
        }
        return GpuMesh(pos, uvs, computeNormals(pos, idx), idx)
    }

    fun createCircle(radius: Float, segs: Int = 18, thetaStart: Float = 0f, thetaLen: Float = (PI * 2.0).toFloat(), pivotX: Float = 0f, pivotY: Float = 0f): GpuMesh {
        val pos = FloatArray((segs + 2) * 3)
        val uvs = FloatArray((segs + 2) * 2)
        val idx = IntArray(segs * 3)
        pos[0] = pivotX; pos[1] = pivotY; pos[2] = 0f
        uvs[0] = 0.5f; uvs[1] = 0.5f
        for (i in 0..segs) {
            val ang = thetaStart + (i.toFloat() / segs) * thetaLen
            val cx = cos(ang); val sy = sin(ang)
            pos[(i + 1) * 3] = cx * radius + pivotX
            pos[(i + 1) * 3 + 1] = sy * radius + pivotY
            pos[(i + 1) * 3 + 2] = 0f
            uvs[(i + 1) * 2] = cx * 0.5f + 0.5f
            uvs[(i + 1) * 2 + 1] = sy * 0.5f + 0.5f
        }
        for (i in 0 until segs) {
            idx[i * 3] = 0; idx[i * 3 + 1] = i + 1; idx[i * 3 + 2] = i + 2
        }
        return GpuMesh(pos, uvs, computeNormals(pos, idx), idx)
    }

    fun createRing(innerR: Float, outerR: Float, segs: Int = 20): GpuMesh {
        val pos = FloatArray((segs + 1) * 2 * 3)
        val uvs = FloatArray((segs + 1) * 2 * 2)
        val idx = IntArray(segs * 6)
        for (i in 0..segs) {
            val ang = (i.toFloat() / segs) * PI.toFloat() * 2f
            val c = cos(ang); val s = sin(ang)
            val vi = i * 2
            pos[vi * 3] = c * innerR; pos[vi * 3 + 1] = s * innerR; pos[vi * 3 + 2] = 0f
            pos[(vi + 1) * 3] = c * outerR; pos[(vi + 1) * 3 + 1] = s * outerR; pos[(vi + 1) * 3 + 2] = 0f
            uvs[vi * 2] = i.toFloat() / segs; uvs[vi * 2 + 1] = 0f
            uvs[(vi + 1) * 2] = i.toFloat() / segs; uvs[(vi + 1) * 2 + 1] = 1f
        }
        var k = 0
        for (i in 0 until segs) {
            val a = i * 2; val b = a + 1; val c = a + 2; val d = a + 3
            idx[k++] = a; idx[k++] = b; idx[k++] = c
            idx[k++] = b; idx[k++] = d; idx[k++] = c
        }
        return GpuMesh(pos, uvs, computeNormals(pos, idx), idx)
    }

    private fun catmullRom(pts: List<Vec3>, tGlobal: Float): Vec3 {
        val n = pts.size - 1
        val scaled = (tGlobal.coerceIn(0f, 1f)) * n
        val seg = min(n - 1, scaled.toInt())
        val t = scaled - seg
        val p0 = pts[max(0, seg - 1)]
        val p1 = pts[seg]
        val p2 = pts[min(n, seg + 1)]
        val p3 = pts[min(n, seg + 2)]
        val t2 = t * t
        val t3 = t2 * t
        fun interp(a: Float, b: Float, c: Float, d: Float): Float =
            0.5f * ((2f * b) + (-a + c) * t + (2f * a - 5f * b + 4f * c - d) * t2 + (-a + 3f * b - 3f * c + d) * t3)
        return Vec3(interp(p0.x, p1.x, p2.x, p3.x), interp(p0.y, p1.y, p2.y, p3.y), interp(p0.z, p1.z, p2.z, p3.z))
    }

    fun createTaperedBranch(pts: List<Vec3>, baseR: Float, tipR: Float, segs: Int = 18, radialSegs: Int = 8): GpuMesh {
        val ringVerts = radialSegs + 1
        val totalVerts = (segs + 1) * ringVerts
        val pos = FloatArray(totalVerts * 3)
        val uvs = FloatArray(totalVerts * 2)
        val idx = IntArray(segs * radialSegs * 6)

        for (i in 0..segs) {
            val t = i.toFloat() / segs
            val cPt = catmullRom(pts, t)
            val nextPt = catmullRom(pts, min(1f, t + 0.02f))
            val prevPt = catmullRom(pts, max(0f, t - 0.02f))
            val tangent = (nextPt - prevPt).normalized()
            val upRef = if (kotlin.math.abs(tangent.y) < 0.9f) Vec3(0f, 1f, 0f) else Vec3(1f, 0f, 0f)
            val normal = tangent.cross(upRef).normalized()
            val binormal = tangent.cross(normal).normalized()
            val r = baseR * (1f - t) + tipR * t

            for (j in 0..radialSegs) {
                val u = j.toFloat() / radialSegs
                val ang = u * PI.toFloat() * 2f
                val off = normal * (cos(ang) * r) + binormal * (sin(ang) * r)
                val p = cPt + off
                val vi = i * ringVerts + j
                pos[vi * 3] = p.x; pos[vi * 3 + 1] = p.y; pos[vi * 3 + 2] = p.z
                uvs[vi * 2] = u; uvs[vi * 2 + 1] = t
            }
        }
        var k = 0
        for (i in 0 until segs) {
            for (j in 0 until radialSegs) {
                val a = i * ringVerts + j
                val b = a + 1; val c = a + ringVerts; val d = c + 1
                idx[k++] = a; idx[k++] = c; idx[k++] = b
                idx[k++] = b; idx[k++] = c; idx[k++] = d
            }
        }
        return GpuMesh(pos, uvs, computeNormals(pos, idx), idx)
    }

    /** Vallisneria spiralis: twisted ribbon blade with V-midrib and surface-bending tip. */
    fun createVallisBladeMesh(
        width: Float,
        height: Float,
        archDepth: Float = 0.32f,
        twistTurns: Float = 0.55f,
        waveSign: Float = 1f,
        seed: Int = 0
    ): GpuMesh {
        val segX = 3
        val segY = 14
        val cols = segX + 1
        val rows = segY + 1
        val pos = FloatArray(cols * rows * 3)
        val uvs = FloatArray(cols * rows * 2)
        val idx = IntArray(segX * segY * 6)

        for (iy in 0 until rows) {
            val v = iy.toFloat() / segY
            val y = v * height
            val archZ = v * v * archDepth * waveSign
            val bendX = sin(v * PI.toFloat() * 1.45f + seed * 0.9f) * 0.045f * v
            val twist = v * twistTurns * PI.toFloat() * (if (seed % 2 == 0) 1f else -1f)
            val cosT = cos(twist)
            val sinT = sin(twist)
            for (ix in 0 until cols) {
                val u = ix.toFloat() / segX
                val localX = (u - 0.5f) * width
                val localZ = -kotlin.math.abs(u - 0.5f) * 0.032f
                val rx = localX * cosT - localZ * sinT + bendX
                val rz = localX * sinT + localZ * cosT + archZ
                val vi = iy * cols + ix
                pos[vi * 3] = rx; pos[vi * 3 + 1] = y; pos[vi * 3 + 2] = rz
                uvs[vi * 2] = u; uvs[vi * 2 + 1] = v
            }
        }
        var k = 0
        for (iy in 0 until segY) {
            for (ix in 0 until segX) {
                val a = iy * cols + ix
                val b = a + 1; val c = a + cols; val d = c + 1
                idx[k++] = a; idx[k++] = b; idx[k++] = c
                idx[k++] = b; idx[k++] = d; idx[k++] = c
            }
        }
        return GpuMesh(pos, uvs, computeNormals(pos, idx), idx)
    }

    /** Echinodorus / Anubias / Lotus broad ribbed leaf with cupped midrib and natural margin ruffle. */
    fun createBotanicalLeafMesh(
        width: Float,
        height: Float,
        archDepth: Float = 0.28f,
        cupDepth: Float = 0.055f,
        ruffleAmp: Float = 0.022f,
        waveSign: Float = 1f,
        seed: Int = 0
    ): GpuMesh {
        val segX = 4
        val segY = 12
        val cols = segX + 1
        val rows = segY + 1
        val pos = FloatArray(cols * rows * 3)
        val uvs = FloatArray(cols * rows * 2)
        val idx = IntArray(segX * segY * 6)

        for (iy in 0 until rows) {
            val v = iy.toFloat() / segY
            val yBase = v * height
            val archZ = v * v * archDepth * waveSign
            for (ix in 0 until cols) {
                val u = ix.toFloat() / segX
                val edgeFrac = kotlin.math.abs(u - 0.5f) * 2f
                val x = (u - 0.5f) * width + sin(v * PI.toFloat() * 1.2f + seed) * 0.02f * v
                val ruffle = sin(v * 15f + seed * 1.3f + u * 3f) * edgeFrac * ruffleAmp
                val z = archZ + edgeFrac * cupDepth * sin(v * PI.toFloat()) + ruffle
                val vi = iy * cols + ix
                pos[vi * 3] = x; pos[vi * 3 + 1] = yBase - (v * v * archDepth * 0.18f); pos[vi * 3 + 2] = z
                uvs[vi * 2] = u; uvs[vi * 2 + 1] = v
            }
        }
        var k = 0
        for (iy in 0 until segY) {
            for (ix in 0 until segX) {
                val a = iy * cols + ix
                val b = a + 1; val c = a + cols; val d = c + 1
                idx[k++] = a; idx[k++] = b; idx[k++] = c
                idx[k++] = b; idx[k++] = d; idx[k++] = c
            }
        }
        return GpuMesh(pos, uvs, computeNormals(pos, idx), idx)
    }

    /** Red Tiger Lotus cordate notched pad curving softly in 3D, UV-mapped onto central burgundy veins. */
    fun createLotusPadMesh(radius: Float = 0.24f, segs: Int = 22): GpuMesh {
        val rings = 3
        val verts = 1 + rings * (segs + 1)
        val pos = FloatArray(verts * 3)
        val uvs = FloatArray(verts * 2)
        val idx = IntArray(segs * 3 + (rings - 1) * segs * 6)

        pos[0] = 0f; pos[1] = -0.012f; pos[2] = 0f
        uvs[0] = 0.50f; uvs[1] = 0.42f

        val startAng = 0.24f
        val sweepAng = (PI * 2.0).toFloat() - 0.48f
        for (r in 1..rings) {
            val rf = r.toFloat() / rings
            for (s in 0..segs) {
                val u = s.toFloat() / segs
                val theta = startAng + u * sweepAng
                val radJitter = 0.94f + 0.06f * sin(theta * 5f)
                val rad = radius * rf * radJitter
                val x = cos(theta) * rad
                val z = sin(theta) * rad
                val y = (rf * rf) * 0.028f + sin(theta * 9f) * 0.011f * rf
                val vi = 1 + (r - 1) * (segs + 1) + s
                pos[vi * 3] = x; pos[vi * 3 + 1] = y; pos[vi * 3 + 2] = z
                uvs[vi * 2] = 0.50f + cos(theta) * 0.14f * rf
                uvs[vi * 2 + 1] = 0.52f + sin(theta) * 0.22f * rf
            }
        }
        var k = 0
        for (s in 0 until segs) {
            idx[k++] = 0; idx[k++] = 1 + s; idx[k++] = 2 + s
        }
        for (r in 1 until rings) {
            val row0 = 1 + (r - 1) * (segs + 1)
            val row1 = 1 + r * (segs + 1)
            for (s in 0 until segs) {
                val a = row0 + s; val b = a + 1; val c = row1 + s; val d = c + 1
                idx[k++] = a; idx[k++] = c; idx[k++] = b
                idx[k++] = b; idx[k++] = c; idx[k++] = d
            }
        }
        return GpuMesh(pos, uvs, computeNormals(pos, idx), idx)
    }

    /** Organic domed foreground moss/Monte Carlo pillow cushion hugging the substrate. */
    fun createCarpetCushionMesh(width: Float = 0.72f, depth: Float = 0.44f, height: Float = 0.16f): GpuMesh {
        val segX = 8; val segY = 6
        val cols = segX + 1; val rows = segY + 1
        val pos = FloatArray(cols * rows * 3)
        val uvs = FloatArray(cols * rows * 2)
        val idx = IntArray(segX * segY * 6)
        for (iy in 0 until rows) {
            val v = iy.toFloat() / segY
            for (ix in 0 until cols) {
                val u = ix.toFloat() / segX
                val x = (u - 0.5f) * width
                val z = (v - 0.5f) * depth
                val dome = sin(u * PI.toFloat()) * sin(v * PI.toFloat())
                val microBump = 1f + 0.22f * sin(u * 14f) * cos(v * 11f)
                val y = dome * height * microBump
                val vi = iy * cols + ix
                pos[vi * 3] = x; pos[vi * 3 + 1] = y; pos[vi * 3 + 2] = z
                uvs[vi * 2] = 0.15f + u * 0.70f
                uvs[vi * 2 + 1] = 0.12f + v * 0.65f
            }
        }
        var k = 0
        for (iy in 0 until segY) {
            for (ix in 0 until segX) {
                val a = iy * cols + ix
                val b = a + 1; val c = a + cols; val d = c + 1
                idx[k++] = a; idx[k++] = c; idx[k++] = b
                idx[k++] = b; idx[k++] = c; idx[k++] = d
            }
        }
        return GpuMesh(pos, uvs, computeNormals(pos, idx), idx)
    }

    /** Cupped spoon-shaped floating Water Lettuce (Pistia) leaf curving upward. */
    fun createPistiaLeafMesh(width: Float = 0.15f, length: Float = 0.20f): GpuMesh {
        val segX = 4; val segY = 6
        val cols = segX + 1; val rows = segY + 1
        val pos = FloatArray(cols * rows * 3)
        val uvs = FloatArray(cols * rows * 2)
        val idx = IntArray(segX * segY * 6)
        for (iy in 0 until rows) {
            val v = iy.toFloat() / segY
            val flareW = sin(v * PI.toFloat() * 0.85f).coerceAtLeast(0.22f)
            for (ix in 0 until cols) {
                val u = ix.toFloat() / segX
                val edgeFrac = kotlin.math.abs(u - 0.5f) * 2f
                val x = (u - 0.5f) * width * flareW
                val z = v * length
                val y = v * v * 0.085f + edgeFrac * 0.022f * sin(v * PI.toFloat())
                val vi = iy * cols + ix
                pos[vi * 3] = x; pos[vi * 3 + 1] = y; pos[vi * 3 + 2] = z
                uvs[vi * 2] = u; uvs[vi * 2 + 1] = v
            }
        }
        var k = 0
        for (iy in 0 until segY) {
            for (ix in 0 until segX) {
                val a = iy * cols + ix
                val b = a + 1; val c = a + cols; val d = c + 1
                idx[k++] = a; idx[k++] = c; idx[k++] = b
                idx[k++] = b; idx[k++] = c; idx[k++] = d
            }
        }
        return GpuMesh(pos, uvs, computeNormals(pos, idx), idx)
    }
}
