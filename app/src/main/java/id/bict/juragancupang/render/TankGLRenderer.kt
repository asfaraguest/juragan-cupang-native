package id.bict.juragancupang.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import android.opengl.Matrix as GlMatrix
import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.model.FishEntity
import id.bict.juragancupang.domain.model.FxEvent
import id.bict.juragancupang.domain.model.PelletEntity
import id.bict.juragancupang.domain.model.TankModel
import id.bict.juragancupang.domain.sim.GameSimulation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.random.Random

data class RenderFishSnapshot(
    val id: String,
    val speciesId: String,
    val stage: String,
    val tail: String,
    val pec: String,
    val pri: String,
    val sec: String,
    val pat: String,
    val mutationId: String?,
    val isFictional: Boolean,
    val isMutantColor: Boolean,
    val isMutantTail: Boolean,
    val isMutantFin: Boolean,
    val rarity: String,
    val customSpritePath: String?,
    val customDepthPath: String?,
    val customBodyScale: Float?,
    val x: Float,
    val y: Float,
    val z: Float,
    val vx: Float,
    val vy: Float,
    val facing: Int,
    val yaw: Float,
    val yawRate: Float,
    val pitch: Float,
    val pitchRate: Float,
    val forwardSpeed: Float,
    val glideFactor: Float,
    val swimCycle: Float,
    val aiState: String,
    val isFlaring: Boolean,
    val gillFlare: Float,
    val finSpread: Float,
    val buccalSwell: Float,
    val stressPallor: Float,
    val colorIntensity: Float = 75f,
    val disease: String?
) {
    fun toFishEntityStub(): FishEntity = FishEntity(
        id = id, name = id, speciesId = speciesId, stage = stage,
        tail = tail, pec = pec, pri = pri, sec = sec, pat = pat,
        mutationId = mutationId, isFictional = isFictional,
        isMutantColor = isMutantColor, isMutantTail = isMutantTail,
        isMutantFin = isMutantFin, rarity = rarity,
        customSpritePath = customSpritePath, customDepthPath = customDepthPath,
        customBodyScale = customBodyScale
    )
}

data class RenderFrameSnapshot(
    val fishes: List<RenderFishSnapshot> = emptyList(),
    val tankId: String = "display_tank",
    val ketapang: Float = 28f,
    val breedingPhase: String = "NONE",
    val breedingStrategy: String = "BUBBLE_NESTER",
    val nestSize: Float = 0f,
    val pellets: List<PelletEntity> = emptyList(),
    val showMirror: Boolean = false,
    val selectedFishId: String? = null,
    val ownedPlants: Set<String> = emptySet(),
    val ownedItems: Set<String> = emptySet(),
    val ownedTankMates: Map<String, Int> = emptyMap()
)

private data class FishVisualState(
    var smoothX: Float = Float.NaN,
    var smoothY: Float = Float.NaN,
    var smoothZ: Float = 0f,
    var renderCycle: Float = Float.NaN,
    var lockedFacing: Int = 1,
    var turnAngle: Float = 0f,
    var turnDirSign: Float = 1f,
    var visualFlipX: Float = 1f,
    var smoothTurnRotY: Float = 0f,
    var smoothPitch: Float = 0f,
    var smoothBank: Float = 0f,
    var smoothAmp: Float = 0.017f,
    var smoothTurnCurl: Float = 0f,
    var smoothPitchLag: Float = 0f,
    var smoothGillFlare: Float = 0f,
    var scullPhase: Float = 0f,
    var mutSig: String = "",
    var depthSrc: String = "",
    var lastWx: Float = 0f,
    var lastWy: Float = 0f,
    var lastWz: Float = 0f,
    var lastScale: Float = 1f,
    var mythicTrailTimer: Float = 0f
)

private data class FxParticle(
    val kind: String,
    var x: Float,
    var y: Float,
    var z: Float,
    val vx: Float,
    val vy: Float,
    var life: Float = 0f,
    val maxLife: Float,
    val baseOpacity: Float,
    val rotY: Float = 0f,
    val colorRgb: FloatArray = floatArrayOf(0.92f, 0.99f, 1.0f),
    val elemKey: String = "",
    var rotZ: Float = 0f,
    val sizeScale: Float = 1f
)

class TankGLRenderer(private val context: Context) : GLSurfaceView.Renderer {

    @Volatile var worldSpanX: Float = 5.4f
        private set
    @Volatile var worldSpanY: Float = 2.6f
        private set
    @Volatile var isPortrait: Boolean = false
        private set

    @Volatile private var snapshot = RenderFrameSnapshot()
    private val pendingFx = ConcurrentLinkedQueue<FxEvent>()

    private var parallaxTargetX = 0f
    private var parallaxTargetY = 0f
    private var parallaxStrength = 1f
    private var parallaxCurrentX = 0f
    private var parallaxCurrentY = 0f

    private var viewW = 1280
    private var viewH = 720
    private var baseCamZ = 5.2f
    private var kioskCamX = 0f
    private var kioskCamY = 0.22f
    private var kioskCamZ = -1f
    private val viewMatrix = FloatArray(16)
    private val projMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    private val normalMatrix = FloatArray(9)

    private var fishProg = 0
    private var backdropProg = 0
    private var causticProg = 0
    private var litPropProg = 0
    private var unlitProg = 0
    private var waterSurfaceProg = 0
    private var godRayProg = 0
    private var currentElapsed = 0f
    private var currentKetapang = 0f

    private val texIds = ConcurrentHashMap<String, Int>()
    private val loadedLinearTex = ConcurrentHashMap.newKeySet<String>()
    private val pendingTexUploads = ConcurrentLinkedQueue<Triple<String, Bitmap, Boolean>>()
    private val depthMeshCache = ConcurrentHashMap<String, GpuMesh>()
    private val pendingMeshData = ConcurrentLinkedQueue<Pair<String, Fish25DMeshData>>()
    private val loadingDepthPaths = ConcurrentHashMap.newKeySet<String>()
    private val loadingMutSigs = ConcurrentHashMap.newKeySet<String>()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private lateinit var fallbackFishMesh: GpuMesh
    private lateinit var backdropPlane: GpuMesh
    private lateinit var sandBedMesh: GpuMesh
    private lateinit var craggyRockMesh: GpuMesh
    private lateinit var ridgeRockMesh: GpuMesh
    private lateinit var mossTuftMesh: GpuMesh
    private lateinit var driftwoodBranches: List<GpuMesh>
    private lateinit var surfaceLineMesh: GpuMesh
    private lateinit var waterSurfaceMesh: GpuMesh
    private lateinit var godRayMesh: GpuMesh
    private lateinit var bubbleSphere: GpuMesh
    private lateinit var shadowCircle: GpuMesh
    private lateinit var haloPlane: GpuMesh
    private lateinit var unitPlane: GpuMesh
    private lateinit var beardPlane: GpuMesh
    private lateinit var rippleRing: GpuMesh
    private lateinit var boxMesh: GpuMesh
    private lateinit var nestMainPlane: GpuMesh
    private lateinit var nestUpperPlane: GpuMesh
    private lateinit var ketapangPlane: GpuMesh
    private lateinit var carpetPlane: GpuMesh
    private lateinit var carpetCushionMesh: GpuMesh
    private lateinit var lotusPadMesh: GpuMesh
    private lateinit var lotusStems: List<GpuMesh>
    private lateinit var pistiaLeafMesh: GpuMesh
    private lateinit var anubiasLeafMesh: GpuMesh
    private lateinit var plantBlades: List<GpuMesh>
    private lateinit var ownedVallisBlades: List<GpuMesh>
    private val fishParentMatrix = FloatArray(16)
    private val childMatrix = FloatArray(16)

    private var haloTexId = 0
    private var beardTexId = 0

    private data class BubbleDot(var x: Float, var y: Float, val z: Float, val speed: Float, val scale: Float)
    private val midBubbles = List(22) {
        BubbleDot((Random.nextFloat() - 0.5f) * 4.5f, -1.3f + Random.nextFloat() * 2.8f, (Random.nextFloat() - 0.5f) * 2.0f, 0.32f + Random.nextFloat() * 0.42f, 0.5f + Random.nextFloat() * 0.9f)
    }
    private val fgBokeh = List(14) {
        BubbleDot((Random.nextFloat() - 0.5f) * 4.2f, (Random.nextFloat() - 0.5f) * 2.2f, 1.65f + Random.nextFloat() * 0.75f, 0.18f + Random.nextFloat() * 0.28f, 0.6f + Random.nextFloat() * 1.1f)
    }
    private val midDust = List(28) {
        BubbleDot((Random.nextFloat() - 0.5f) * 5.2f, -1.35f + Random.nextFloat() * 2.6f, -1.2f + Random.nextFloat() * 2.2f, 0.08f + Random.nextFloat() * 0.14f, 0.28f + Random.nextFloat() * 0.36f)
    }
    private val fxParticles = mutableListOf<FxParticle>()
    private val fishVisStates = ConcurrentHashMap<String, FishVisualState>()
    private val tankMateActors = ConcurrentHashMap<String, TankMateActor>()

    private data class TankMateActor(
        var x: Float,
        var y: Float,
        var z: Float,
        var vx: Float = 0.08f,
        var vy: Float = 0f,
        var smoothVx: Float = 0f,
        var smoothVy: Float = 0f,
        var state: String = "IDLE",
        var timer: Float = 2.0f,
        var facingRight: Boolean = true,
        var turnYawDeg: Float = 0f,
        var smoothPitchDeg: Float = 0f,
        var phase: Float = 0f
    )

    private fun ensureAssetTex(path: String): Int {
        texIds[path]?.let { return it }
        if (loadingMutSigs.add(path)) {
            scope.launch {
                SpriteMutator.loadAssetBitmap(context.assets, path)?.let { bmp ->
                    pendingTexUploads.add(Triple(path, bmp, false))
                }
                loadingMutSigs.remove(path)
            }
        }
        return 0
    }

    private var startTimeNs = System.nanoTime()
    private var lastFrameNs = startTimeNs

    private data class PlantBladeMeta(val meshIdx: Int, val baseRotX: Float, val baseRotZ: Float, val rotY: Float, val phaseOff: Float)
    private data class PlantClusterMeta(val kind: String, val baseX: Float, val y: Float, val z: Float, val blades: List<PlantBladeMeta>)
    private lateinit var plantClusters: List<PlantClusterMeta>

    fun updateSnapshot(newSnapshot: RenderFrameSnapshot) {
        snapshot = newSnapshot
    }

    fun enqueueFxEvents(events: List<FxEvent>) {
        for (ev in events) pendingFx.add(ev)
    }

    fun setParallaxInput(nx: Float, ny: Float, strength: Float) {
        parallaxTargetX = nx.coerceIn(-1f, 1f)
        parallaxTargetY = ny.coerceIn(-1f, 1f)
        parallaxStrength = strength
    }

    fun pickFishAt(nx: Float, ny: Float): String? {
        val snap = snapshot
        if (snap.fishes.isEmpty()) return null
        val ndcX = nx * 2f - 1f
        val ndcY = ny * 2f - 1f

        val invVp = FloatArray(16)
        if (!GlMatrix.invertM(invVp, 0, vpMatrix, 0)) return null
        val nearPt = floatArrayOf(ndcX, ndcY, -1f, 1f)
        val farPt = floatArrayOf(ndcX, ndcY, 1f, 1f)
        val nearW = FloatArray(4); val farW = FloatArray(4)
        GlMatrix.multiplyMV(nearW, 0, invVp, 0, nearPt, 0)
        GlMatrix.multiplyMV(farW, 0, invVp, 0, farPt, 0)
        if (abs(nearW[3]) < 1e-5f || abs(farW[3]) < 1e-5f) return null
        val ox = nearW[0] / nearW[3]; val oy = nearW[1] / nearW[3]; val oz = nearW[2] / nearW[3]
        val dx = farW[0] / farW[3] - ox; val dy = farW[1] / farW[3] - oy; val dz = farW[2] / farW[3] - oz
        if (abs(dz) < 1e-5f) return null

        val sortedFrontToBack = snap.fishes.sortedByDescending { it.z }
        for (f in sortedFrontToBack) {
            val vs = fishVisStates[f.id] ?: continue
            val t = (vs.lastWz - oz) / dz
            if (t <= 0f) continue
            val hx = ox + dx * t
            val hy = oy + dy * t
            val halfW = max(0.28f, 1.24f * vs.lastScale * 0.45f)
            val halfH = max(0.24f, 0.93f * vs.lastScale * 0.40f)
            if (abs(hx - vs.lastWx) <= halfW && abs(hy - vs.lastWy) <= halfH) {
                return f.id
            }
        }
        return null
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        // Clear any handles from a destroyed EGL context on pause/resume
        texIds.clear()
        loadedLinearTex.clear()
        pendingTexUploads.clear()
        depthMeshCache.clear()
        pendingMeshData.clear()
        loadingDepthPaths.clear()
        loadingMutSigs.clear()

        GLES30.glClearColor(0.09f, 0.23f, 0.29f, 1f)
        GLES30.glDisable(GLES30.GL_CULL_FACE)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glDepthFunc(GLES30.GL_LEQUAL)

        fishProg = ShaderBank.compileProgram(ShaderBank.FISH_25D_VERT, ShaderBank.FISH_25D_FRAG)
        backdropProg = ShaderBank.compileProgram(ShaderBank.SIMPLE_QUAD_VERT, ShaderBank.WATER_BACKDROP_FRAG)
        causticProg = ShaderBank.compileProgram(ShaderBank.SIMPLE_QUAD_VERT, ShaderBank.CAUSTIC_FRAG)
        litPropProg = ShaderBank.compileProgram(ShaderBank.LIT_PROP_VERT, ShaderBank.LIT_PROP_FRAG)
        unlitProg = ShaderBank.compileProgram(ShaderBank.SIMPLE_QUAD_VERT, ShaderBank.UNLIT_COLOR_FRAG)
        waterSurfaceProg = ShaderBank.compileProgram(ShaderBank.SIMPLE_QUAD_VERT, ShaderBank.WATER_SURFACE_FRAG)
        godRayProg = ShaderBank.compileProgram(ShaderBank.SIMPLE_QUAD_VERT, ShaderBank.GOD_RAY_FRAG)

        fallbackFishMesh = Fish25DMeshBuilder.buildFallbackData().toGpuMesh()
        backdropPlane = MeshPrimitives.createPlane(24f, 14f)
        sandBedMesh = MeshPrimitives.createSandBed(18f, 6.2f, 36, 12)
        craggyRockMesh = MeshPrimitives.createDisplacedRock(0.68f, 12, 16, 1f)
        ridgeRockMesh = MeshPrimitives.createDisplacedRock(1.0f, 10, 14, 0.7f)
        mossTuftMesh = MeshPrimitives.createDisplacedRock(0.14f, 6, 8, 1.3f)

        driftwoodBranches = listOf(
            MeshPrimitives.createTaperedBranch(
                listOf(Vec3(-1.22f, -1.66f, -1.44f), Vec3(-0.45f, -1.18f, -1.32f), Vec3(0.32f, -0.78f, -1.24f), Vec3(0.98f, -0.34f, -1.34f)),
                0.16f, 0.008f, 20
            ),
            MeshPrimitives.createTaperedBranch(
                listOf(Vec3(-0.22f, -1.04f, -1.30f), Vec3(-0.55f, -0.62f, -1.18f), Vec3(-0.88f, -0.22f, -1.26f)),
                0.085f, 0.006f, 14
            ),
            MeshPrimitives.createTaperedBranch(
                listOf(Vec3(0.20f, -0.84f, -1.25f), Vec3(0.05f, -0.44f, -1.14f), Vec3(0.18f, -0.05f, -1.22f)),
                0.062f, 0.006f, 12
            )
        )

        surfaceLineMesh = MeshPrimitives.createPlane(18f, 0.055f)
        waterSurfaceMesh = MeshPrimitives.createPlane(18f, 3.8f)
        godRayMesh = MeshPrimitives.createPlane(1.35f, 3.6f)
        bubbleSphere = MeshPrimitives.createSphere(0.030f, 8, 8)
        shadowCircle = MeshPrimitives.createCircle(0.32f, 18)
        haloPlane = MeshPrimitives.createPlane(1.42f, 1.06f)
        unitPlane = MeshPrimitives.createPlane(1f, 1f)
        beardPlane = MeshPrimitives.createPlane(0.16f, 0.145f)
        rippleRing = MeshPrimitives.createRing(0.06f, 0.095f, 20)
        boxMesh = MeshPrimitives.createBox(1f, 1f, 1f)
        nestMainPlane = MeshPrimitives.createPlane(1.32f, 0.66f)
        nestUpperPlane = MeshPrimitives.createPlane(1.05f, 0.52f)
        ketapangPlane = MeshPrimitives.createKetapangPlane(0.48f, 0.52f)
        carpetPlane = MeshPrimitives.createPlane(0.68f, 0.34f, 4, 3, pivotBottom = true, archDepth = 0.10f)
        carpetCushionMesh = MeshPrimitives.createCarpetCushionMesh(0.84f, 0.52f, 0.17f)
        lotusPadMesh = MeshPrimitives.createLotusPadMesh(0.24f, 22)
        lotusStems = listOf(
            MeshPrimitives.createTaperedBranch(listOf(Vec3(0f, 0f, 0f), Vec3(-0.08f, 0.42f, 0.06f), Vec3(-0.14f, 0.88f, 0.16f)), 0.017f, 0.008f, 12, 6),
            MeshPrimitives.createTaperedBranch(listOf(Vec3(0f, 0f, 0f), Vec3(0.06f, 0.52f, -0.04f), Vec3(0.12f, 1.12f, 0.08f)), 0.016f, 0.008f, 12, 6),
            MeshPrimitives.createTaperedBranch(listOf(Vec3(0f, 0f, 0f), Vec3(0.02f, 0.32f, 0.12f), Vec3(0.04f, 0.62f, 0.24f)), 0.016f, 0.009f, 10, 6)
        )
        pistiaLeafMesh = MeshPrimitives.createPistiaLeafMesh(0.15f, 0.21f)
        anubiasLeafMesh = MeshPrimitives.createBotanicalLeafMesh(0.28f, 0.46f, archDepth = 0.18f, cupDepth = 0.045f, ruffleAmp = 0.012f, seed = 5)
        ownedVallisBlades = (0 until 4).map { b ->
            MeshPrimitives.createVallisBladeMesh(0.21f, 1.55f + b * 0.24f, archDepth = 0.28f, twistTurns = 0.55f, waveSign = if (b % 2 == 0) 1f else -0.8f, seed = b + 11)
        }

        val builtBlades = mutableListOf<GpuMesh>()
        data class ClusterCfg(val px: Float, val pz: Float, val kind: String, val count: Int, val w: Float, val minH: Float, val maxH: Float, val spreadZ: Float, val tiltOutX: Float, val arch: Float)
        val clusterSpecs = listOf(
            ClusterCfg(-2.4f, -1.48f, "VALLIS", 7, 0.24f, 1.45f, 2.35f, 0.24f, 0.10f, 0.30f),
            ClusterCfg(-1.8f, -1.24f, "SWORD", 6, 0.36f, 0.85f, 1.42f, 0.26f, 0.36f, 0.24f),
            ClusterCfg(1.8f, -1.24f, "SWORD", 6, 0.36f, 0.85f, 1.42f, 0.26f, 0.36f, 0.24f),
            ClusterCfg(2.4f, -1.48f, "VALLIS", 7, 0.24f, 1.45f, 2.35f, 0.24f, 0.10f, 0.30f)
        )
        plantClusters = clusterSpecs.map { cfg ->
            val metas = (0 until cfg.count).map { b ->
                val bh = cfg.minH + ((b * 0.618f) % 1f) * (cfg.maxH - cfg.minH)
                val mesh = when (cfg.kind) {
                    "VALLIS" -> MeshPrimitives.createVallisBladeMesh(cfg.w, bh, archDepth = cfg.arch, twistTurns = 0.62f, waveSign = if (b % 2 == 0) 1f else -0.8f, seed = b)
                    "LOTUS" -> MeshPrimitives.createBotanicalLeafMesh(cfg.w, bh, archDepth = cfg.arch, cupDepth = 0.05f, ruffleAmp = 0.025f, waveSign = if (b % 2 == 0) 1f else -0.7f, seed = b)
                    else -> MeshPrimitives.createBotanicalLeafMesh(cfg.w, bh, archDepth = cfg.arch, cupDepth = 0.055f, ruffleAmp = 0.024f, waveSign = if (b % 2 == 0) 1f else -0.75f, seed = b)
                }
                builtBlades.add(mesh)
                val radialYaw = if (cfg.kind == "VALLIS") (b - cfg.count * 0.5f) * 0.45f else b * 2.39996f
                val outerTilt = cfg.tiltOutX * (0.45f + (b.toFloat() / cfg.count) * 0.55f)
                val frac = if (cfg.count > 1) (b.toFloat() / (cfg.count - 1) - 0.5f) * 2f else 0f
                PlantBladeMeta(builtBlades.lastIndex, outerTilt, frac * cfg.spreadZ, radialYaw, b * 0.85f)
            }
            PlantClusterMeta(cfg.kind, cfg.px, -1.48f, cfg.pz, metas)
        }
        plantBlades = builtBlades

        haloTexId = uploadBitmapTexture(SpriteMutator.createGoldenHaloBitmap(), isLinear = false, repeat = false)
        beardTexId = uploadBitmapTexture(SpriteMutator.createGillBeardBitmap(), isLinear = false, repeat = false)

        preloadStaticEnvTextures()
    }

    private fun preloadStaticEnvTextures() {
        val envPaths = listOf(
            "game/env/sand_3d.png" to true,
            "game/env/rock_3d.png" to true,
            "game/env/wood_3d.png" to true,
            "game/env/leaf_vallis.png" to false,
            "game/env/leaf_sword.png" to false,
            "game/env/leaf_lotus.png" to false,
            "game/env/plant_carpet.png" to false,
            "game/env/ketapang_leaf.png" to false,
            "game/env/bubble_nest.png" to false,
            "game/env/leaf_ludwigia.png" to false,
            "game/env/plant_anubias.png" to false,
            "game/env/plant_frogbit.png" to false,
            "game/env/prop_driftwood.png" to false,
            "game/env/prop_moss_ball.png" to false,
            "game/env/prop_seiryu.png" to false,
            "game/env/prop_dragon_stone.png" to false,
            "game/env/prop_clay_cave.png" to false,
            "game/env/equip_sponge_filter.png" to false,
            "game/env/equip_led_lamp.png" to false,
            "game/env/equip_heater.png" to false,
            "game/env/water_churn_foam.png" to false,
            "game/env/water_duckweed.png" to false,
            "game/env/nest_start.png" to false,
            "game/env/nest_medium.png" to false,
            "game/env/nest_large.png" to false,
            "game/env/nest_eggs.png" to false,
            "game/env/nest_fry.png" to false,
            "game/aura/aura_abyssal_glow.png" to false,
            "game/aura/aura_abyssal_arcs.png" to false,
            "game/aura/aura_abyssal_particles.png" to false,
            "game/aura/aura_abyssal_ring.png" to false,
            "game/aura/aura_abyssal_unique.png" to false,
            "game/aura/aura_celestial_glow.png" to false,
            "game/aura/aura_celestial_arcs.png" to false,
            "game/aura/aura_celestial_particles.png" to false,
            "game/aura/aura_celestial_ring.png" to false,
            "game/aura/aura_celestial_unique.png" to false,
            "game/aura/aura_kronos_glow.png" to false,
            "game/aura/aura_kronos_arcs.png" to false,
            "game/aura/aura_kronos_particles.png" to false,
            "game/aura/aura_kronos_ring.png" to false,
            "game/aura/aura_kronos_unique.png" to false
        )
        for ((p, rep) in envPaths) {
            SpriteMutator.loadAssetBitmap(context.assets, p)?.let { bmp ->
                texIds[p] = uploadBitmapTexture(bmp, isLinear = false, repeat = rep)
            }
        }
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewW = max(1, width)
        viewH = max(1, height)
        GLES30.glViewport(0, 0, viewW, viewH)
        val aspect = viewW.toFloat() / viewH.toFloat()
        isPortrait = aspect < 1.0f
        baseCamZ = if (isPortrait) 6.5f else 5.2f
        val vH = 2f * tan(Math.toRadians(42.0 * 0.5)).toFloat() * baseCamZ
        val vW = vH * aspect
        val edgeMargin = if (isPortrait) 0.58f else 1.25f
        worldSpanX = ((vW - edgeMargin) / 0.84f).coerceIn(1.30f, 5.6f)
        worldSpanY = (vH * 0.58f).coerceIn(2.05f, 2.75f)
        GlMatrix.perspectiveM(projMatrix, 0, 42f, aspect, 0.1f, 40f)
    }

    private fun drainPendingAsyncUploads() {
        var uploaded = 0
        while (uploaded < 4) {
            val item = pendingTexUploads.poll() ?: break
            val (key, bmp, isLinear) = item
            texIds[key] = uploadBitmapTexture(bmp, isLinear = isLinear, repeat = false)
            if (isLinear) loadedLinearTex.add(key)
            uploaded++
        }
        var built = 0
        while (built < 2) {
            val item = pendingMeshData.poll() ?: break
            depthMeshCache[item.first] = item.second.toGpuMesh()
            built++
        }
    }

    private fun uploadBitmapTexture(bmp: Bitmap, isLinear: Boolean, repeat: Boolean): Int {
        val m = Matrix().apply { postScale(1f, -1f) }
        val flipped = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, false)
        val ids = IntArray(1)
        GLES30.glGenTextures(1, ids, 0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, ids[0])
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, if (isLinear) GLES30.GL_LINEAR else GLES30.GL_LINEAR_MIPMAP_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
        val wrap = if (repeat) GLES30.GL_REPEAT else GLES30.GL_CLAMP_TO_EDGE
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, wrap)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, wrap)
        GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, flipped, 0)
        if (!isLinear) GLES30.glGenerateMipmap(GLES30.GL_TEXTURE_2D)
        if (flipped != bmp) flipped.recycle()
        return ids[0]
    }

    private fun ensureFishTexture(f: RenderFishSnapshot): Pair<String, Int> {
        val mutSig = SpriteMutator.getMutantSignature(f.toFishEntityStub())
        texIds[mutSig]?.let { return mutSig to it }

        val stub = f.toFishEntityStub()
        val basePath = GameSimulation.getTexturePath(stub)
        if (!SpriteMutator.needsSpriteMutation(stub)) {
            texIds[basePath]?.let { return basePath to it }
            if (loadingMutSigs.add(basePath)) {
                scope.launch {
                    SpriteMutator.loadAssetBitmap(context.assets, basePath)?.let { bmp ->
                        pendingTexUploads.add(Triple(basePath, bmp, false))
                    }
                    loadingMutSigs.remove(basePath)
                }
            }
            return basePath to 0
        }

        if (loadingMutSigs.add(mutSig)) {
            scope.launch {
                SpriteMutator.resolveFishBitmap(context.assets, stub)?.let { bmp ->
                    pendingTexUploads.add(Triple(mutSig, bmp, false))
                }
                loadingMutSigs.remove(mutSig)
            }
        }
        return mutSig to (texIds[basePath] ?: 0)
    }

    private fun ensureDepthTextureAndMesh(f: RenderFishSnapshot): Pair<Int, GpuMesh> {
        val depthPath = GameSimulation.getDepthPath(f.toFishEntityStub())
        val dTex = texIds[depthPath] ?: run {
            if (loadingDepthPaths.add("tex:$depthPath")) {
                scope.launch {
                    SpriteMutator.loadAssetBitmap(context.assets, depthPath)?.let { bmp ->
                        pendingTexUploads.add(Triple(depthPath, bmp, true))
                    }
                    loadingDepthPaths.remove("tex:$depthPath")
                }
            }
            0
        }
        val mesh = depthMeshCache[depthPath] ?: run {
            if (loadingDepthPaths.add("mesh:$depthPath")) {
                scope.launch {
                    Fish25DMeshBuilder.decodeAndBuildFromAssets(context.assets, depthPath)?.let { data ->
                        pendingMeshData.add(depthPath to data)
                    }
                    loadingDepthPaths.remove("mesh:$depthPath")
                }
            }
            fallbackFishMesh
        }
        return dTex to mesh
    }

    override fun onDrawFrame(gl: GL10?) {
        drainPendingAsyncUploads()
        val nowNs = System.nanoTime()
        val elapsed = ((nowNs - startTimeNs) / 1_000_000_000.0).toFloat()
        val frameDt = (((nowNs - lastFrameNs) / 1_000_000_000.0).toFloat()).coerceIn(0.001f, 0.05f)
        lastFrameNs = nowNs

        val snap = snapshot
        val ketapangNorm = (snap.ketapang / 100f).coerceIn(0f, 1f)
        currentElapsed = elapsed
        currentKetapang = ketapangNorm
        val isKiosk = snap.tankId == "sell_tank"

        val kioskSorted = if (isKiosk) snap.fishes.sortedBy { it.id } else emptyList()
        val kioskSlots = if (isKiosk) max(3, kioskSorted.size.coerceAtMost(6)) else 0
        val kioskSpan = if (isKiosk) (worldSpanX * (if (isPortrait) 0.90f else 0.84f)).coerceAtMost(4.8f) else 0f
        val kioskSlotW = if (kioskSlots > 0) kioskSpan / kioskSlots else 1f
        val kioskJarH = if (isKiosk) (kioskSlotW * 1.18f).coerceIn(0.95f, 1.48f) else 1.2f
        val kioskJarY = 0.28f
        val kioskSlotCenters = HashMap<String, Float>(kioskSorted.size)
        for ((si, kf) in kioskSorted.withIndex()) {
            val slotIdx = si % kioskSlots.coerceAtLeast(1)
            kioskSlotCenters[kf.id] = -kioskSpan * 0.5f + kioskSlotW * (slotIdx + 0.5f)
        }

        val idleX = sin(elapsed * 0.45f) * 0.14f
        val idleY = cos(elapsed * 0.38f) * 0.07f
        parallaxCurrentX += (parallaxTargetX - parallaxCurrentX) * 0.08f
        parallaxCurrentY += (parallaxTargetY - parallaxCurrentY) * 0.08f

        val focusedKioskX = if (isKiosk && snap.selectedFishId != null) kioskSlotCenters[snap.selectedFishId] else null
        val targetCamX = if (focusedKioskX != null) {
            focusedKioskX * 0.92f + parallaxCurrentX * 0.14f
        } else {
            (parallaxCurrentX * 0.55f + idleX) * parallaxStrength
        }
        val targetCamY = if (focusedKioskX != null) {
            (kioskJarY - 0.10f) + parallaxCurrentY * 0.08f
        } else if (isKiosk) {
            0.14f + (parallaxCurrentY * 0.20f + idleY * 0.5f) * parallaxStrength
        } else {
            0.22f + (parallaxCurrentY * 0.30f + idleY) * parallaxStrength
        }
        val targetCamZ = if (focusedKioskX != null) {
            baseCamZ * (if (isPortrait) 0.58f else 0.60f)
        } else {
            baseCamZ
        }
        if (kioskCamZ < 0f) {
            kioskCamX = targetCamX; kioskCamY = targetCamY; kioskCamZ = targetCamZ
        } else {
            val camAlpha = 1f - exp(-6.5f * frameDt)
            kioskCamX += (targetCamX - kioskCamX) * camAlpha
            kioskCamY += (targetCamY - kioskCamY) * camAlpha
            kioskCamZ += (targetCamZ - kioskCamZ) * camAlpha
        }
        val camX = kioskCamX
        val camY = kioskCamY
        val camZ = kioskCamZ
        val lookX = if (focusedKioskX != null) camX * 0.88f else camX * 0.35f
        val lookY = if (isKiosk) kioskJarY - 0.12f else 0.02f + camY * 0.25f

        GlMatrix.setLookAtM(
            viewMatrix, 0,
            camX, camY, camZ,
            lookX, lookY, 0f,
            0f, 1f, 0f
        )
        GlMatrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        // 1. Far Water Backdrop
        GLES30.glDisable(GLES30.GL_DEPTH_TEST)
        GLES30.glDisable(GLES30.GL_BLEND)
        GlMatrix.setIdentityM(modelMatrix, 0)
        GlMatrix.translateM(modelMatrix, 0, 0f, 0f, -4.3f)
        GlMatrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES30.glUseProgram(backdropProg)
        GLES30.glUniformMatrix4fv(GLES30.glGetUniformLocation(backdropProg, "uMVP"), 1, false, mvpMatrix, 0)
        GLES30.glUniform1f(GLES30.glGetUniformLocation(backdropProg, "uTime"), elapsed)
        GLES30.glUniform1f(GLES30.glGetUniformLocation(backdropProg, "uKetapang"), ketapangNorm)
        backdropPlane.draw()

        GLES30.glEnable(GLES30.GL_DEPTH_TEST)

        // 2. Opaque / Alpha-tested Environment
        if (!isKiosk) {
            // Distant Seiryu ridges
            for ((rx, ry, rz, sc, rotY) in listOf(
                floatArrayOf(-2.85f, -1.20f, -2.85f, 1.42f, 0.4f),
                floatArrayOf(2.80f, -1.24f, -2.92f, 1.50f, -0.5f),
                floatArrayOf(0.25f, -1.40f, -3.15f, 1.12f, 0.9f)
            )) {
                drawLitProp(ridgeRockMesh, null, rx, ry, rz, 0f, rotY * 57.3f, 0f, sc * 1.48f, sc * 0.72f, sc * 0.72f, 0.09f, 0.28f, 0.32f, 1f)
            }
        }

        // Sand seabed (omitted in Kios so floating middle-zone showcase shelf stays clean)
        if (!isKiosk) {
            val sandTex = texIds["game/env/sand_3d.png"]
            drawLitProp(sandBedMesh, sandTex, 0f, -1.52f, -0.5f, -90f, 0f, 0f, 1f, 1f, 1f, 1f, 1f, 1f, 1f, uvRepX = 6f, uvRepY = 2f)
        }

        // Dancing caustics
        if (!isKiosk) {
            GLES30.glEnable(GLES30.GL_BLEND)
            GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE)
            GLES30.glDepthMask(false)
            GlMatrix.setIdentityM(modelMatrix, 0)
            GlMatrix.translateM(modelMatrix, 0, 0f, -1.505f, -0.5f)
            GlMatrix.rotateM(modelMatrix, 0, -90f, 1f, 0f, 0f)
            GlMatrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
            GLES30.glUseProgram(causticProg)
            GLES30.glUniformMatrix4fv(GLES30.glGetUniformLocation(causticProg, "uMVP"), 1, false, mvpMatrix, 0)
            GLES30.glUniform1f(GLES30.glGetUniformLocation(causticProg, "uTime"), elapsed)
            GLES30.glUniform1f(GLES30.glGetUniformLocation(causticProg, "uKetapang"), ketapangNorm)
            sandBedMesh.draw()
            GLES30.glDepthMask(true)
            GLES30.glDisable(GLES30.GL_BLEND)

            // Volumetric God-Ray light shafts angling down from water surface
            if (godRayProg != 0) {
                GLES30.glEnable(GLES30.GL_BLEND)
                GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE)
                GLES30.glDepthMask(false)
                GLES30.glUseProgram(godRayProg)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(godRayProg, "uTime"), elapsed)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(godRayProg, "uKetapang"), ketapangNorm)
                for ((ri, rSpec) in listOf(
                    floatArrayOf(-1.15f, 0.25f, -1.55f, -14f),
                    floatArrayOf(0.15f, 0.28f, -1.25f, -12f),
                    floatArrayOf(1.25f, 0.24f, -1.45f, -15f)
                ).withIndex()) {
                    GlMatrix.setIdentityM(modelMatrix, 0)
                    GlMatrix.translateM(modelMatrix, 0, rSpec[0] + sin(elapsed * 0.28f + ri) * 0.14f, rSpec[1], rSpec[2])
                    GlMatrix.rotateM(modelMatrix, 0, rSpec[3], 0f, 0f, 1f)
                    GlMatrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
                    GLES30.glUniformMatrix4fv(GLES30.glGetUniformLocation(godRayProg, "uMVP"), 1, false, mvpMatrix, 0)
                    godRayMesh.draw()
                }
                GLES30.glDepthMask(true)
                GLES30.glDisable(GLES30.GL_BLEND)
            }
        }

        if (!isKiosk) {
            val isAquascape = snap.tankId == "display_tank"
            val isBreeding = snap.tankId == "breeding_tank"
            val edgeX = if (isPortrait) 1.08f else min(worldSpanX * 0.52f, 2.30f)
            val sScale = if (isPortrait) 0.86f else 1.0f

            // Subtle rear aquarium glass top rim so clip-on LED lamp rests physically on the tank frame
            val rearRimY = if (isPortrait) 1.73f else 1.69f
            drawLitProp(boxMesh, null, 0f, rearRimY, -1.46f, 0f, 0f, 0f, edgeX * 2.45f, 0.026f, 0.04f, 0.14f, 0.34f, 0.44f, 0.85f)
            drawLitProp(boxMesh, null, 0f, rearRimY + 0.015f, -1.45f, 0f, 0f, 0f, edgeX * 2.45f, 0.008f, 0.045f, 0.72f, 0.92f, 0.99f, 0.90f, lightBoost = 0.25f)

            // Aquarium Equipment (Rear corners, aspect-correct, clear of plants & swim zone)
            texIds["game/env/equip_sponge_filter.png"]?.let { sfTex ->
                val fx = edgeX * 0.95f
                drawLitProp(unitPlane, sfTex, fx, -0.92f, -1.52f, 0f, 0f, 0f, 0.34f * sScale, 0.88f * sScale, 1f, 0.96f, 0.97f, 0.98f, 1f, alphaTest = 0.14f)
            }
            if ("soliter_heater" in snap.ownedItems || isBreeding) {
                texIds["game/env/equip_heater.png"]?.let { htTex ->
                    drawLitProp(unitPlane, htTex, -edgeX * 0.96f, -0.18f, -1.56f, 0f, 0f, 0f, 0.21f * sScale, 0.82f * sScale, 1f, 0.96f, 0.97f, 0.98f, 1f, alphaTest = 0.14f)
                }
            }
            if (isAquascape && "shop_led_display" in snap.ownedItems) {
                texIds["game/env/equip_led_lamp.png"]?.let { ledTex ->
                    // Clamp grips the rear glass top rim; gooseneck & LED bar rise cleanly above water
                    val lampW = 0.36f * sScale
                    val lampH = 0.54f * sScale
                    drawLitProp(unitPlane, ledTex, -edgeX * 0.72f, rearRimY + lampH * 0.37f, -1.43f, 0f, 0f, 0f, lampW, lampH, 1f, 0.98f, 0.99f, 1f, 1f, alphaTest = 0.14f, lightBoost = 0.6f)
                }
            }

            if (isAquascape) {
                // Aquascape Centerpiece & Layered Hardscape (zero duplicate 3D blobs/branches)
                texIds["game/env/prop_driftwood.png"]?.let { dTex ->
                    drawLitProp(unitPlane, dTex, 0f, -1.04f, -1.14f, 0f, 0f, 0f, 1.42f * sScale, 0.665f * sScale, 1f, 0.96f, 0.94f, 0.92f, 1f, alphaTest = 0.14f)
                }
                texIds["game/env/prop_seiryu.png"]?.let { syTex ->
                    drawLitProp(unitPlane, syTex, -edgeX * 0.62f, -1.26f, -0.88f, 0f, 0f, 0f, 0.54f * sScale, 0.41f * sScale, 1f, 0.95f, 0.96f, 0.98f, 1f, alphaTest = 0.14f)
                }
                texIds["game/env/prop_dragon_stone.png"]?.let { drTex ->
                    drawLitProp(unitPlane, drTex, edgeX * 0.62f, -1.26f, -0.88f, 0f, 0f, 0f, 0.62f * sScale, 0.39f * sScale, 1f, 0.96f, 0.94f, 0.90f, 1f, alphaTest = 0.14f)
                }
                texIds["game/env/prop_clay_cave.png"]?.let { cvTex ->
                    drawLitProp(unitPlane, cvTex, -edgeX * 0.28f, -1.34f, -0.56f, 0f, 0f, 0f, 0.48f * sScale, 0.29f * sScale, 1f, 0.96f, 0.93f, 0.90f, 1f, alphaTest = 0.14f)
                }
                texIds["game/env/prop_moss_ball.png"]?.let { mbTex ->
                    drawLitProp(unitPlane, mbTex, edgeX * 0.30f, -1.36f, -0.52f, 0f, 0f, sin(elapsed * 0.9f) * 2f, 0.25f * sScale, 0.25f * sScale, 1f, 0.95f, 0.98f, 0.92f, 1f, alphaTest = 0.14f)
                }
                texIds["game/env/leaf_ludwigia.png"]?.let { ludTex ->
                    for ((lx, lz) in listOf(-edgeX * 0.68f to -1.36f, edgeX * 0.68f to -1.36f)) {
                        val ludSway = sin(elapsed * 1.15f + lx) * 2.8f
                        drawLitProp(unitPlane, ludTex, lx, -0.94f, lz, 0f, 0f, ludSway, 0.54f * sScale, 0.65f * sScale, 1f, 0.98f, 0.94f, 0.92f, 1f, alphaTest = 0.14f)
                    }
                }
            } else if (isBreeding) {
                // Clean Breeding Tank hardscape tucked to the sides so divider, pair & nest stay clear
                texIds["game/env/prop_clay_cave.png"]?.let { cvTex ->
                    drawLitProp(unitPlane, cvTex, -edgeX * 0.54f, -1.34f, -0.72f, 0f, 0f, 0f, 0.44f * sScale, 0.26f * sScale, 1f, 0.96f, 0.93f, 0.90f, 1f, alphaTest = 0.14f)
                }
                texIds["game/env/prop_moss_ball.png"]?.let { mbTex ->
                    drawLitProp(unitPlane, mbTex, edgeX * 0.54f, -1.36f, -0.68f, 0f, 0f, sin(elapsed * 0.9f) * 2f, 0.24f * sScale, 0.24f * sScale, 1f, 0.95f, 0.98f, 0.92f, 1f, alphaTest = 0.14f)
                }
            }

            // Botanical Aquatic Plant Clusters (Corner Vallisneria + Side Sword in Aquascape; corner Vallis only in Breeding)
            val pOffsets = if (isPortrait) {
                floatArrayOf(-edgeX * 0.88f, -edgeX * 0.54f, edgeX * 0.54f, edgeX * 0.88f)
            } else {
                floatArrayOf(-edgeX * 0.90f, -edgeX * 0.64f, edgeX * 0.64f, edgeX * 0.90f)
            }
            for ((ci, cl) in plantClusters.withIndex()) {
                if (isBreeding && cl.kind != "VALLIS") continue
                val leafTex = if (cl.kind == "VALLIS") texIds["game/env/leaf_vallis.png"] else texIds["game/env/leaf_sword.png"]
                val grpSwayZ = sin(elapsed * 1.05f + ci * 0.95f) * 2.5f
                val pScale = if (isPortrait) 0.84f else 1.0f
                for (bm in cl.blades) {
                    val bladeSway = sin(elapsed * 1.45f + bm.phaseOff + ci) * 0.042f * 57.3f
                    drawLitProp(
                        plantBlades[bm.meshIdx], leafTex,
                        pOffsets[ci], cl.y, cl.z,
                        bm.baseRotX * 57.3f, bm.rotY * 57.3f, bm.baseRotZ * 57.3f + bladeSway + grpSwayZ,
                        pScale, pScale, pScale,
                        1f, 1f, 1f, 1f,
                        alphaTest = 0.14f
                    )
                }
            }

            // Carpet Cushions framing outer foreground edges in Aquascape
            if (isAquascape) {
                val carpetTex = texIds["game/env/plant_carpet.png"]
                val carpetX = floatArrayOf(-edgeX * 0.78f, edgeX * 0.78f)
                val carpetZ = floatArrayOf(-0.62f, -0.62f)
                val carpetS = (if (isPortrait) 0.62f else 0.76f)
                for (i in 0..1) {
                    val sway = sin(elapsed * 1.3f + i * 1.2f) * 1.0f
                    drawLitProp(carpetCushionMesh, carpetTex, carpetX[i], -1.53f, carpetZ[i], 0f, if (i == 1) -20f else 18f, sway, carpetS, carpetS, carpetS, 0.94f, 1f, 0.90f, 1f, alphaTest = 0.08f)
                }
            }

            // Ketapang leaves resting cleanly on open sand pockets (never overlapping surface frogbits or lamp)
            val kShow = if (snap.ketapang >= 70f) 3 else if (snap.ketapang >= 34f) 2 else if (snap.ketapang >= 12f) 1 else 0
            val kTex = texIds["game/env/ketapang_leaf.png"]
            val kSpecs = if (isBreeding) {
                listOf(
                    floatArrayOf(edgeX * 0.34f, -1.42f, -0.42f, -68f, -18f, 12f),
                    floatArrayOf(-edgeX * 0.34f, -1.42f, -0.42f, -72f, 22f, -10f),
                    floatArrayOf(edgeX * 0.48f, -1.41f, -0.78f, -66f, 8f, -6f)
                )
            } else {
                listOf(
                    floatArrayOf(0.02f, -1.42f, -0.32f, -70f, 14f, -8f),
                    floatArrayOf(edgeX * 0.48f, -1.41f, -0.68f, -66f, -20f, 10f),
                    floatArrayOf(-edgeX * 0.48f, -1.41f, -0.70f, -68f, 16f, -14f)
                )
            }
            for (i in 0 until kShow) {
                val ks = kSpecs[i]
                val ky = ks[1] + sin(elapsed * 0.55f + i * 1.7f) * 0.006f
                val krz = ks[5] + sin(elapsed * 0.7f + i) * 0.6f
                drawLitProp(ketapangPlane, kTex, ks[0], ky, ks[2], ks[3], ks[4], krz, sScale, sScale, sScale, 0.98f, 0.94f, 0.87f, 1f, alphaTest = 0.14f)
            }

            // Owned Shop Plants — strictly inside Aquascape ("display_tank")
            if (isAquascape) {
                if ("plant_javamoss" in snap.ownedPlants) {
                    val mossCarpetTex = texIds["game/env/plant_carpet.png"]
                    for ((mx, my, mz) in listOf(floatArrayOf(-edgeX * 0.68f, -1.44f, -0.76f), floatArrayOf(edgeX * 0.68f, -1.44f, -0.76f))) {
                        drawLitProp(carpetCushionMesh, mossCarpetTex, mx, my, mz, 8f, mx * 30f, 0f, 0.54f * sScale, 0.70f * sScale, 0.54f * sScale, 0.55f, 0.82f, 0.50f, 1f, alphaTest = 0.08f)
                    }
                }
                if ("plant_anubias" in snap.ownedPlants) {
                    val anuTex = texIds["game/env/plant_anubias.png"] ?: texIds["game/env/leaf_sword.png"]
                    for ((ax, ay, az, aw, ah) in listOf(
                        floatArrayOf(-0.24f * sScale, -0.96f, -1.06f, 0.38f * sScale, 0.33f * sScale),
                        floatArrayOf(0.24f * sScale, -0.92f, -1.06f, 0.34f * sScale, 0.29f * sScale)
                    )) {
                        val sway = sin(elapsed * 1.1f + ax) * 2.0f
                        drawLitProp(unitPlane, anuTex, ax, ay, az, 0f, 0f, sway, aw, ah, 1f, 0.96f, 1f, 0.94f, 1f, alphaTest = 0.14f)
                    }
                }
                if ("plant_pistia" in snap.ownedPlants) {
                    val frogTex = texIds["game/env/plant_frogbit.png"]
                    val duckTex = texIds["game/env/water_duckweed.png"]
                    val pistiaPos = listOf(-edgeX * 0.72f, -edgeX * 0.24f, edgeX * 0.24f, edgeX * 0.72f)
                    for ((pi, pxi) in pistiaPos.withIndex()) {
                        val py = 1.40f + sin(elapsed * 1.4f + pi * 1.2f) * 0.015f
                        val isFrogbit = pi % 2 == 0
                        val activeTex = if (isFrogbit) frogTex else duckTex
                        if (activeTex != null) {
                            val fw = (if (isFrogbit) 0.42f else 0.44f) * sScale
                            val fh = (if (isFrogbit) 0.34f else 0.23f) * sScale
                            drawLitProp(unitPlane, activeTex, pxi, py - fh * 0.24f, -0.35f, 0f, 0f, sin(elapsed * 1.2f + pi) * 2.2f, fw, fh, 1f, 0.96f, 1f, 0.94f, 1f, alphaTest = 0.14f)
                        } else {
                            for (l in 0 until 6) {
                                val ly = (l.toFloat() / 6f) * 360f + pi * 35f
                                val tierScale = if (l % 2 == 0) 0.95f else 0.72f
                                drawLitProp(
                                    pistiaLeafMesh, null,
                                    pxi, py, -0.35f,
                                    if (l % 2 == 0) -14f else -28f, ly, 0f,
                                    tierScale, tierScale, tierScale,
                                    0.48f, 0.80f, 0.34f, 1f
                                )
                            }
                        }
                    }
                }
                if ("plant_vallisneria" in snap.ownedPlants) {
                    val valTex = texIds["game/env/leaf_vallis.png"]
                    val valCols = listOf(-edgeX * 0.76f, edgeX * 0.76f)
                    for ((vi, vx) in valCols.withIndex()) {
                        for (b in ownedVallisBlades.indices) {
                            val swayZ = ((b - 1.5f) * 5f) + sin(elapsed * 1.35f + vi * 0.9f + b) * 4.0f
                            drawLitProp(
                                ownedVallisBlades[b], valTex,
                                vx + (b - 1.5f) * 0.035f, -1.46f, -1.36f + (b - 1.5f) * 0.03f,
                                6f, b * 42f, swayZ,
                                1f, 1f, 1f,
                                0.92f, 1.0f, 0.90f, 1f,
                                alphaTest = 0.14f
                            )
                        }
                    }
                }
            }
        } else {
            // Kios Etalase Wooden Shelf, Back Wall & Dividers
            val hasLed = "shop_led_display" in snap.ownedItems
            val boost = if (hasLed) 0.48f else 0f
            drawLitProp(boxMesh, null, 0f, 0.25f, -2.55f, 0f, 0f, 0f, 14f, 4.2f, 0.05f, 0.14f, 0.31f, 0.38f, 1f, lightBoost = boost)
            drawLitProp(boxMesh, null, 0f, -1.32f, -0.35f, 0f, 0f, 0f, 9.2f, 0.34f, 1.3f, 0.44f, 0.26f, 0.14f, 1f, lightBoost = boost)
            drawLitProp(boxMesh, null, 0f, 1.48f, -0.35f, 0f, 0f, 0f, 8.8f, 0.14f, 0.25f, 0.44f, 0.26f, 0.14f, 1f, lightBoost = boost)
            if (hasLed) {
                // Overhead warm LED light bar under top shelf
                drawLitProp(boxMesh, null, 0f, 1.39f, -0.25f, 0f, 0f, 0f, 6.2f, 0.04f, 0.08f, 1.0f, 0.95f, 0.80f, 1f, lightBoost = 1.0f)
            }
        }

        // Mirror (parked cleanly at right edge of swim zone so fish never slice through it)
        val mirrorX = worldSpanX * 0.56f + (if (isPortrait) 0.14f else 0.20f)
        if (snap.showMirror) {
            drawLitProp(boxMesh, null, mirrorX + 0.025f, 0f, 0.05f, 0f, -12f, 0f, 0.028f, 1.42f, 0.88f, 0.36f, 0.22f, 0.12f, 1f)
            drawLitProp(boxMesh, null, mirrorX, 0.69f, 0.05f, 0f, -12f, 0f, 0.06f, 0.07f, 0.90f, 0.36f, 0.22f, 0.12f, 1f)
            drawLitProp(boxMesh, null, mirrorX, -0.69f, 0.05f, 0f, -12f, 0f, 0.06f, 0.07f, 0.90f, 0.36f, 0.22f, 0.12f, 1f)
            drawLitProp(boxMesh, null, mirrorX - 0.08f, 0f, 0.47f, 0f, -12f, 0f, 0.06f, 1.42f, 0.055f, 0.36f, 0.22f, 0.12f, 1f)
            drawLitProp(boxMesh, null, mirrorX + 0.08f, 0f, -0.37f, 0f, -12f, 0f, 0.06f, 1.42f, 0.055f, 0.36f, 0.22f, 0.12f, 1f)
        }

        // Pellets
        for (p in snap.pellets) {
            drawLitProp(
                bubbleSphere, null,
                (p.x - 0.5f) * worldSpanX, (p.y - 0.5f) * worldSpanY, (p.z - 0.5f) * 1.8f,
                0f, 0f, 0f, 1.2f, 1.2f, 1.2f, 0.76f, 0.40f, 0.15f, 1f
            )
        }

        // Tank Mates (real-life species behaviors + clean extracted sprite poses in display_tank)
        if (snap.ownedTankMates.isEmpty()) {
            tankMateActors.clear()
        }
        if (snap.tankId == "display_tank" && snap.ownedTankMates.isNotEmpty()) {
            val activeKeys = HashSet<String>()
            for ((mateId, qty) in snap.ownedTankMates) {
                for (k in 0 until qty.coerceAtMost(5)) {
                    activeKeys.add("${mateId}_$k")
                }
            }
            tankMateActors.keys.retainAll(activeKeys)
            GLES30.glEnable(GLES30.GL_BLEND)
            GLES30.glDepthMask(false)
            val schoolX = sin(elapsed * 0.24f) * (worldSpanX * 0.24f)
            val coryPositions = mutableListOf<Pair<Float, Float>>()
            for ((mateId, qty) in snap.ownedTankMates) {
                for (k in 0 until qty.coerceAtMost(5)) {
                    val key = "${mateId}_$k"
                    val actor = tankMateActors.getOrPut(key) {
                        val seed = (k * 1.37f + mateId.hashCode() * 0.13f)
                        TankMateActor(
                            x = sin(seed) * (worldSpanX * 0.28f),
                            y = -1.32f,
                            z = -0.25f + cos(seed) * 0.35f,
                            vx = if (k % 2 == 0) 0.16f else -0.16f,
                            state = if (mateId == "mate_nerite") "CRAWL" else "IDLE",
                            timer = 1.5f + (k % 3) * 1.2f,
                            facingRight = k % 2 == 0
                        )
                    }
                    // Check if any Betta is close by (startles shrimp / cory / oto)
                    var nearestBettaDist = 99f
                    var awayDir = 1f
                    for (bf in snap.fishes) {
                        val bwx = (bf.x - 0.5f) * worldSpanX
                        val bwy = (bf.y - 0.5f) * worldSpanY
                        val d = hypot(actor.x - bwx, actor.y - bwy)
                        if (d < nearestBettaDist) {
                            nearestBettaDist = d
                            awayDir = if (actor.x >= bwx) 1f else -1f
                        }
                    }

                    actor.timer -= frameDt
                    val prevState = actor.state
                    var targetVx = 0f
                    var targetVy = 0f
                    var accelRate = 4.5f

                    when (mateId) {
                        "mate_nerite" -> {
                            // Nerite Snail: slow steady crawler on sand or climbing front glass to rasp algae
                            if (actor.timer <= 0f) {
                                actor.state = when (actor.state) {
                                    "CRAWL" -> if (Random.nextFloat() < 0.48f) "CLIMB" else "IDLE"
                                    "CLIMB" -> "GLASS_EAT"
                                    "GLASS_EAT" -> "CRAWL"
                                    else -> "CRAWL"
                                }
                                actor.timer = when (actor.state) {
                                    "CLIMB" -> 3.0f
                                    "GLASS_EAT" -> 5.5f
                                    "IDLE" -> 2.5f
                                    else -> 5.0f
                                }
                                if (actor.state == "CRAWL") actor.vx = (if (Random.nextBoolean()) 1f else -1f) * 0.09f
                            }
                            when (actor.state) {
                                "CRAWL" -> {
                                    targetVx = actor.vx
                                    actor.y += (-1.34f - actor.y) * frameDt * 2.5f
                                    actor.z += (0.15f - actor.z) * frameDt
                                    actor.facingRight = actor.vx >= 0f
                                }
                                "CLIMB" -> {
                                    targetVy = 0.14f
                                    actor.z += (0.55f - actor.z) * frameDt * 2f
                                }
                                "GLASS_EAT" -> {
                                    targetVx = sin(elapsed * 0.4f + k) * 0.03f
                                    actor.z += (0.55f - actor.z) * frameDt * 3f
                                }
                                else -> {
                                    actor.y += (-1.34f - actor.y) * frameDt * 2f
                                }
                            }
                            accelRate = 2.5f
                        }
                        "mate_rcs", "mate_amano" -> {
                            // Shrimp: walk & graze on sand/moss, occasional short swim hops, backward dart when startled by Betta
                            if (nearestBettaDist < 0.52f && actor.state != "DART") {
                                actor.state = "DART"
                                actor.timer = 0.52f
                                actor.vx = awayDir * 1.25f
                                actor.vy = 0.36f
                                actor.facingRight = awayDir < 0f // shrimp darts tail-first (backward)!
                            } else if (actor.timer <= 0f) {
                                actor.state = when (Random.nextFloat()) {
                                    in 0f..0.48f -> "WALK"
                                    in 0.48f..0.78f -> "IDLE"
                                    else -> "SWIM"
                                }
                                actor.timer = if (actor.state == "SWIM") 1.8f else 2.8f + Random.nextFloat() * 2f
                                val spd = if (mateId == "mate_amano") 0.24f else 0.18f
                                actor.vx = (if (Random.nextBoolean()) 1f else -1f) * spd
                                actor.vy = if (actor.state == "SWIM") 0.14f else 0f
                                if (actor.state != "IDLE") actor.facingRight = actor.vx >= 0f
                            }
                            when (actor.state) {
                                "DART" -> {
                                    if (prevState != "DART") { actor.smoothVx = actor.vx; actor.smoothVy = actor.vy }
                                    targetVx = actor.vx * 0.15f
                                    targetVy = -0.25f
                                    accelRate = 3.2f
                                }
                                "SWIM" -> {
                                    targetVx = actor.vx * 1.35f
                                    targetVy = actor.vy + sin(elapsed * 3.8f + k) * 0.09f
                                    actor.facingRight = targetVx >= 0f
                                    accelRate = 4.2f
                                }
                                "WALK" -> {
                                    targetVx = actor.vx
                                    actor.y += (-1.34f - actor.y) * frameDt * 3.5f
                                    actor.facingRight = targetVx >= 0f
                                    accelRate = 5.5f
                                }
                                else -> {
                                    actor.y += (-1.34f - actor.y) * frameDt * 3.5f
                                    accelRate = 6.0f
                                }
                            }
                        }
                        "mate_cory" -> {
                            // Corydoras Panda: bottom-dwelling schooling scavenger, snout-down scavenging, occasional air gulp swim
                            if (nearestBettaDist < 0.45f && actor.state != "DART") {
                                actor.state = "DART"
                                actor.timer = 0.55f
                                actor.vx = awayDir * 1.15f
                                actor.facingRight = actor.vx >= 0f
                            } else if (actor.timer <= 0f) {
                                val r = Random.nextFloat()
                                actor.state = when {
                                    r < 0.54f -> "SCAVENGE"
                                    r < 0.80f -> "IDLE"
                                    else -> "SWIM"
                                }
                                actor.timer = if (actor.state == "SWIM") 1.6f else 2.6f + Random.nextFloat() * 2.2f
                                val targetX = snap.pellets.firstOrNull()?.let { (it.x - 0.5f) * worldSpanX }
                                    ?: (schoolX + (k - 1) * 0.28f)
                                val dir = if (targetX >= actor.x) 1f else -1f
                                actor.vx = dir * (0.26f + Random.nextFloat() * 0.10f)
                                actor.vy = if (actor.state == "SWIM") 0.58f else 0f
                                if (actor.state != "IDLE") actor.facingRight = actor.vx >= 0f
                            }
                            when (actor.state) {
                                "SWIM" -> {
                                    targetVx = actor.vx * 1.2f
                                    if (actor.y >= 0.35f) actor.vy = -0.62f
                                    targetVy = actor.vy
                                    accelRate = 4.5f
                                }
                                "DART" -> {
                                    if (prevState != "DART") actor.smoothVx = actor.vx
                                    targetVx = actor.vx * 0.25f
                                    actor.y += (-1.30f - actor.y) * frameDt * 3f
                                    accelRate = 3.8f
                                }
                                "SCAVENGE" -> {
                                    targetVx = actor.vx * 0.72f
                                    actor.y += (-1.34f - actor.y) * frameDt * 3.5f
                                    accelRate = 4.5f
                                }
                                else -> {
                                    targetVx = actor.vx * 0.08f
                                    actor.y += (-1.34f - actor.y) * frameDt * 3.5f
                                    accelRate = 5.0f
                                }
                            }
                            coryPositions.add(actor.x to actor.y)
                        }
                        else -> {
                            // Otocinclus Mini: peaceful algae grazer resting on plants/wood or sucking on front glass
                            if (nearestBettaDist < 0.48f && actor.state != "DART") {
                                actor.state = "DART"
                                actor.timer = 0.50f
                                actor.vx = awayDir * 1.05f
                                actor.facingRight = actor.vx >= 0f
                            } else if (actor.timer <= 0f) {
                                val r = Random.nextFloat()
                                actor.state = when {
                                    r < 0.42f -> "SUCK_GLASS"
                                    r < 0.74f -> "IDLE"
                                    else -> "SWIM"
                                }
                                actor.timer = if (actor.state == "SWIM") 1.5f else 3.4f + Random.nextFloat() * 2.5f
                                actor.vx = (if (Random.nextBoolean()) 1f else -1f) * 0.30f
                                actor.vy = (Random.nextFloat() - 0.4f) * 0.28f
                                if (actor.state != "IDLE") actor.facingRight = actor.vx >= 0f
                            }
                            when (actor.state) {
                                "SUCK_GLASS" -> {
                                    actor.z += (0.52f - actor.z) * frameDt * 2.5f
                                    actor.y = actor.y.coerceIn(-1.10f, 0.35f)
                                    accelRate = 6.0f
                                }
                                "SWIM", "DART" -> {
                                    if (actor.state == "DART" && prevState != "DART") actor.smoothVx = actor.vx
                                    targetVx = actor.vx
                                    targetVy = actor.vy
                                    actor.z += (0.05f - actor.z) * frameDt * 2f
                                    accelRate = 5.0f
                                }
                                else -> {
                                    actor.y += (-1.18f - actor.y) * frameDt * 2.5f
                                    accelRate = 5.5f
                                }
                            }
                        }
                    }

                    // Smooth velocity & position integration
                    val kSmooth = 1f - exp(-accelRate * frameDt)
                    actor.smoothVx += (targetVx - actor.smoothVx) * kSmooth
                    actor.smoothVy += (targetVy - actor.smoothVy) * kSmooth
                    actor.x += actor.smoothVx * frameDt
                    actor.y = (actor.y + actor.smoothVy * frameDt).coerceIn(-1.36f, 0.45f)
                    actor.phase += frameDt * (1.8f + abs(actor.smoothVx) * 6f)

                    // Smooth 3D Y-axis turnaround (no instant 180-deg flip snap)
                    val targetYaw = if (actor.facingRight) 0f else 180f
                    actor.turnYawDeg += (targetYaw - actor.turnYawDeg) * (1f - exp(-10f * frameDt))

                    // Keep inside tank horizontal bounds
                    val maxX = worldSpanX * 0.44f
                    if (actor.x < -maxX) { actor.x = -maxX; actor.vx = abs(actor.vx); actor.smoothVx = abs(actor.smoothVx); actor.facingRight = true }
                    if (actor.x > maxX) { actor.x = maxX; actor.vx = -abs(actor.vx); actor.smoothVx = -abs(actor.smoothVx); actor.facingRight = false }

                    val (texPath, spriteFacesRight, baseSize) = when (mateId) {
                        "mate_nerite" -> when (actor.state) {
                            "CLIMB" -> Triple("game/tankmates/mate_nerite_climb.png", true, 0.26f)
                            "GLASS_EAT" -> Triple("game/tankmates/mate_nerite_glass.png", false, 0.26f)
                            "IDLE" -> Triple("game/tankmates/mate_nerite_idle.png", true, 0.25f)
                            else -> Triple("game/tankmates/mate_nerite_crawl.png", true, 0.26f)
                        }
                        "mate_rcs" -> when (actor.state) {
                            "DART" -> Triple("game/tankmates/mate_rcs_dart.png", false, 0.24f)
                            "SWIM" -> Triple("game/tankmates/mate_rcs_swim.png", true, 0.24f)
                            "IDLE" -> Triple("game/tankmates/mate_rcs_idle.png", false, 0.23f)
                            else -> Triple("game/tankmates/mate_rcs_walk.png", true, 0.24f)
                        }
                        "mate_amano" -> when (actor.state) {
                            "DART" -> Triple("game/tankmates/mate_amano_dart.png", false, 0.28f)
                            "SWIM" -> Triple("game/tankmates/mate_amano_swim.png", true, 0.28f)
                            "IDLE" -> Triple("game/tankmates/mate_amano_idle.png", false, 0.27f)
                            else -> Triple("game/tankmates/mate_amano_walk.png", true, 0.28f)
                        }
                        "mate_cory" -> when (actor.state) {
                            "SCAVENGE" -> Triple("game/tankmates/mate_cory_scavenge.png", false, 0.36f)
                            "SWIM" -> Triple("game/tankmates/mate_cory_swim.png", true, 0.35f)
                            "DART" -> Triple("game/tankmates/mate_cory_dart.png", true, 0.36f)
                            else -> Triple("game/tankmates/mate_cory_idle.png", false, 0.35f)
                        }
                        else -> when (actor.state) {
                            "SUCK_GLASS" -> Triple("game/tankmates/mate_oto_suck.png", true, 0.31f)
                            "SWIM" -> Triple("game/tankmates/mate_oto_swim.png", true, 0.32f)
                            "DART" -> Triple("game/tankmates/mate_oto_dart.png", true, 0.32f)
                            else -> Triple("game/tankmates/mate_oto_idle.png", false, 0.31f)
                        }
                    }

                    // Organic per-species micro-motion (bob, pitch, stretch)
                    var bobY = 0f
                    var targetPitchDeg = 0f
                    var stretchX = 1f
                    var stretchY = 1f
                    when (mateId) {
                        "mate_nerite" -> {
                            stretchX = 1f + sin(actor.phase * 2.2f) * 0.03f
                            stretchY = 1f - sin(actor.phase * 2.2f) * 0.025f
                            if (actor.state == "CLIMB") targetPitchDeg = 16f
                        }
                        "mate_rcs", "mate_amano" -> when (actor.state) {
                            "WALK" -> {
                                bobY = abs(sin(actor.phase * 7.5f)) * 0.014f
                                targetPitchDeg = sin(actor.phase * 7.5f) * 2.8f
                            }
                            "SWIM" -> {
                                bobY = sin(actor.phase * 4.5f) * 0.025f
                                targetPitchDeg = (actor.smoothVy * 22f).coerceIn(-18f, 18f)
                                stretchX = 1f + sin(actor.phase * 10f) * 0.03f
                            }
                            "DART" -> {
                                targetPitchDeg = sin(actor.phase * 16f) * 14f
                            }
                            else -> {
                                stretchY = 1f + sin(actor.phase * 2.5f) * 0.02f
                            }
                        }
                        "mate_cory" -> when (actor.state) {
                            "SCAVENGE" -> {
                                bobY = abs(sin(actor.phase * 9.5f)) * 0.012f
                                targetPitchDeg = -5f + sin(actor.phase * 9.5f) * 5.0f
                                stretchX = 1f + sin(actor.phase * 9.5f) * 0.025f
                            }
                            "SWIM", "DART" -> {
                                targetPitchDeg = (actor.smoothVy * 26f).coerceIn(-22f, 22f)
                                stretchX = 1f + sin(actor.phase * 13f) * 0.04f
                            }
                            else -> {
                                stretchY = 1f + sin(actor.phase * 3f) * 0.02f
                            }
                        }
                        else -> when (actor.state) {
                            "SUCK_GLASS" -> {
                                targetPitchDeg = sin(actor.phase * 6f) * 4.5f
                                stretchY = 1f + sin(actor.phase * 6f) * 0.03f
                            }
                            "SWIM", "DART" -> {
                                targetPitchDeg = (actor.smoothVy * 25f).coerceIn(-20f, 20f)
                                stretchX = 1f + sin(actor.phase * 12f) * 0.035f
                            }
                            else -> {
                                bobY = sin(actor.phase * 2.5f) * 0.008f
                            }
                        }
                    }
                    actor.smoothPitchDeg += (targetPitchDeg - actor.smoothPitchDeg) * (1f - exp(-8f * frameDt))

                    val mTex = ensureAssetTex(texPath)
                    if (mTex != 0) {
                        val isFrontGlass = actor.state == "SUCK_GLASS" || actor.state == "GLASS_EAT"
                        if (!isFrontGlass) {
                            val heightOffSand = (actor.y - (-1.45f)).coerceIn(0f, 1.4f)
                            val shAlpha = (0.28f * (1f - heightOffSand * 0.55f)).coerceIn(0.06f, 0.28f)
                            val shScale = baseSize * (1.25f + heightOffSand * 0.35f)
                            drawUnlit(
                                shadowCircle, 0,
                                actor.x, -1.502f, actor.z,
                                -90f, 0f, 0f,
                                shScale * 1.35f, shScale * 0.72f, 1f,
                                0.02f, 0.06f, 0.10f, shAlpha,
                                additive = false
                            )
                        }
                        val baseSpriteSign = if (isFrontGlass || spriteFacesRight) 1f else -1f
                        val yaw = if (isFrontGlass) 0f else actor.turnYawDeg
                        drawUnlit(
                            haloPlane, mTex,
                            actor.x, actor.y + bobY, actor.z,
                            0f, yaw, actor.smoothPitchDeg,
                            baseSize * 1.33f * baseSpriteSign * stretchX, baseSize * stretchY, 1f,
                            1f, 1f, 1f, 1f,
                            additive = false
                        )
                    }
                }
            }
            GLES30.glDepthMask(true)
        }

        // 3. Z-Sorted Fishes & Shadows (Enable alpha blending so shadows, halos, fin edges, and gill-beards never render opaque black boxes!)
        val activeFishIds = snap.fishes.map { it.id }.toSet()
        fishVisStates.keys.retainAll(activeFishIds)
        val sortedFishes = snap.fishes.sortedWith(compareBy<RenderFishSnapshot> { it.z }.thenBy { it.id })
        val nFish = sortedFishes.size
        val crowdScale = if (nFish > 5) max(0.62f, 1.0f - (nFish - 5) * 0.05f) else 1.0f

        GLES30.glEnable(GLES30.GL_BLEND)
        for ((idx, f) in sortedFishes.withIndex()) {
            val vs = fishVisStates.getOrPut(f.id) { FishVisualState(smoothZ = (f.z - 0.5f) * 1.2f) }
            val slotCenter = if (isKiosk) kioskSlotCenters[f.id] else null
            val rawWx = if (slotCenter != null) {
                slotCenter + ((f.x - 0.5f) * kioskSlotW * 0.42f)
            } else {
                (f.x - 0.5f) * worldSpanX
            }
            val rawWy = if (isKiosk) {
                kioskJarY + ((f.y - 0.5f) * kioskJarH * 0.50f)
            } else {
                (f.y - 0.5f) * worldSpanY
            }
            val rawDepthZ = if (isKiosk) {
                (f.z - 0.5f) * 0.42f
            } else {
                (f.z - 0.5f) * (if (nFish <= 1) 0.90f else 1.45f)
            }
            val targetZ = rawDepthZ.coerceIn(-0.72f, 0.72f)
            val xyAlpha = 1.0f - exp(-20.0f * frameDt)
            val zAlpha = 1.0f - exp(-8.0f * frameDt)
            if (vs.smoothX.isNaN()) vs.smoothX = rawWx else vs.smoothX += (rawWx - vs.smoothX) * xyAlpha
            if (vs.smoothY.isNaN()) vs.smoothY = rawWy else vs.smoothY += (rawWy - vs.smoothY) * xyAlpha
            vs.smoothZ += (targetZ - vs.smoothZ) * zAlpha
            val wx = vs.smoothX
            val wy = vs.smoothY
            val wz = vs.smoothZ

            // Vsync-continuous swim cycle interpolation so fin ripples never hitch on coroutine frame jitter
            val swimEffForCycle = min(1f, f.forwardSpeed / 0.12f)
            val cycleRate = 3.8f + swimEffForCycle * 6.8f + (if (f.isFlaring) 2.2f else 0f)
            if (vs.renderCycle.isNaN()) {
                vs.renderCycle = f.swimCycle
            } else {
                vs.renderCycle += frameDt * cycleRate
                val drift = f.swimCycle - vs.renderCycle
                if (abs(drift) > 1.8f) vs.renderCycle = f.swimCycle
                else vs.renderCycle += drift * min(1f, 6.0f * frameDt)
            }

            val sp = SpeciesCatalog.getSpecies(f.speciesId)
            val portraitFactor = if (isPortrait) 0.50f else 0.68f
            val depthScale = 1.0f + wz * 0.14f
            val stageFactor = when (f.stage) {
                "FRY" -> 0.28f
                "JUVENILE" -> portraitFactor * 0.72f
                else -> portraitFactor
            }
            val baseBodyScale = f.customBodyScale ?: max(0.72f, sp.bodyScale)
            val kioskFitScale = if (isKiosk) min(1.0f, kioskSlotW / 1.05f) else 1.0f
            val scale = stageFactor * baseBodyScale * crowdScale * depthScale * kioskFitScale

            vs.lastWx = wx; vs.lastWy = wy; vs.lastWz = wz; vs.lastScale = scale

            // Seabed / shelf shadow (blended, no depth write)
            GLES30.glDepthMask(false)
            val shadowY = if (isKiosk) kioskJarY - kioskJarH * 0.5f + 0.02f else -1.46f
            val hNorm = if (isKiosk) ((wy - shadowY) / kioskJarH).coerceIn(0f, 1f) else ((wy + 1.45f) / 2.8f).coerceIn(0f, 1f)
            drawUnlit(
                shadowCircle, 0,
                wx, shadowY, wz.coerceIn(-1.6f, 0.4f), -90f, 0f, 0f,
                scale * (1.05f - hNorm * 0.3f), scale * 0.42f, 1f,
                0.05f, 0.14f, 0.18f, 0.22f * (1.0f - hNorm * 0.55f),
                additive = false
            )

            // Bespoke 3-layer behind-fish Mythic Elemental Aura (Back Glow, Base Ring, Energy Arcs)
            val mythicElemKey = when (f.mutationId) {
                "mythic_leviathan" -> "abyssal"
                "mythic_celestial" -> "celestial"
                "mythic_chronos" -> "kronos"
                else -> null
            }
            if (mythicElemKey != null && f.stage != "FRY") {
                val auraPulse = 0.98f + 0.02f * sin(elapsed * 1.6f + idx * 1.1f)
                val flareBoost = if (f.isFlaring) 1.04f else 1.0f
                val isAdd = mythicElemKey != "abyssal"
                val glowTex = texIds["game/aura/aura_${mythicElemKey}_glow.png"] ?: 0
                if (glowTex != 0) {
                    val gs = scale * 0.90f * auraPulse * flareBoost
                    drawUnlit(
                        unitPlane, glowTex,
                        wx, wy, wz - 0.085f,
                        0f, 0f, 0f,
                        gs * 1.10f, gs, 1f,
                        1f, 1f, 1f, if (mythicElemKey == "abyssal") 0.040f else 0.035f,
                        additive = mythicElemKey == "celestial"
                    )
                }
                val ringTex = texIds["game/aura/aura_${mythicElemKey}_ring.png"] ?: 0
                if (ringTex != 0) {
                    val rs = scale * 0.74f * flareBoost
                    drawUnlit(
                        unitPlane, ringTex,
                        wx, wy - 0.26f * scale, wz,
                        -76f, (elapsed * 16f + idx * 45f) % 360f, 0f,
                        rs * 1.05f, rs * 0.58f, 1f,
                        1f, 1f, 1f, if (f.isFlaring) 0.08f else 0.045f,
                        additive = isAdd
                    )
                }
                val arcsTex = texIds["game/aura/aura_${mythicElemKey}_arcs.png"] ?: 0
                if (arcsTex != 0) {
                    val dirSign = if (vs.visualFlipX >= 0f) 1f else -1f
                    val arcS = scale * 0.80f * flareBoost
                    val swayZ = sin(elapsed * 1.8f + idx * 0.8f) * 3f
                    drawUnlit(
                        unitPlane, arcsTex,
                        wx - dirSign * 0.04f * scale, wy, wz - 0.045f,
                        0f, 0f, swayZ,
                        -dirSign * arcS * 1.24f, arcS * 0.82f, 1f,
                        1f, 1f, 1f, if (f.isFlaring) 0.07f else 0.04f,
                        additive = isAdd
                    )
                }
            }

            // Golden Selection Halo (additive blend behind fish, no depth write)
            val isSelected = snap.selectedFishId != null && f.id == snap.selectedFishId
            if (isSelected) {
                val hScale = scale * (0.86f + sin(elapsed * 2.8f) * 0.04f)
                drawUnlit(haloPlane, haloTexId, wx, wy, wz - 0.04f, 0f, 0f, 0f, hScale, hScale, 1f, 0.72f, 0.72f, 0.72f, 0.72f, additive = true)
            }
            GLES30.glDepthMask(true)
            GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)

            // C1 turnaround & kinematics smoothing
            val cosYaw = cos(f.yaw)
            if (cosYaw > 0.16f) vs.lockedFacing = 1 else if (cosYaw < -0.16f) vs.lockedFacing = -1
            val targetTurnAngle = if (vs.lockedFacing < 0) PI.toFloat() else 0f
            val turnDiff = targetTurnAngle - vs.turnAngle
            val midBoost = 0.72f + 0.88f * sin(vs.turnAngle)
            val maxTurnStep = 8.8f * midBoost * frameDt
            if (abs(turnDiff) > maxTurnStep) vs.turnAngle += sign(turnDiff) * maxTurnStep
            else vs.turnAngle += turnDiff * (1f - exp(-16.0f * frameDt))
            vs.visualFlipX = cos(vs.turnAngle)
            val flipSign = if (vs.visualFlipX >= 0f) 1f else -1f
            if (abs(f.yawRate) > 0.15f) vs.turnDirSign = sign(f.yawRate)

            val fwdSpd = f.forwardSpeed
            val swimEff = min(1f, fwdSpd / 0.12f)
            val turnProgress = sin(vs.turnAngle)
            val targetTurnRotY = flipSign * (sin(f.yaw) * 0.24f - 0.10f) + turnProgress * vs.turnDirSign * 0.22f
            vs.smoothTurnRotY += (targetTurnRotY - vs.smoothTurnRotY) * (1f - exp(-11.0f * frameDt))
            val rotY = vs.smoothTurnRotY.coerceIn(-0.34f, 0.34f) + sin(vs.renderCycle * 0.85f) * (0.042f * swimEff)

            val isBreathPitch = f.aiState in setOf("SURFACING", "GULP_AIR", "NEST_WEAVE")
            val targetPitch = if (isBreathPitch) 0.50f else f.pitch
            vs.smoothPitch += (targetPitch - vs.smoothPitch) * (1f - exp(-10.5f * frameDt))
            val rotZ = vs.visualFlipX * vs.smoothPitch

            val targetBank = (-f.yawRate * 0.16f * flipSign).coerceIn(-0.30f, 0.30f) +
                if (f.aiState == "COURTSHIP_DANCE") sin(elapsed * 3.4f + idx) * 0.36f else 0f
            vs.smoothBank += (targetBank - vs.smoothBank) * (1f - exp(-8.5f * frameDt))
            val rotX = vs.smoothBank

            val targetAmp = 0.017f + swimEff * 0.048f * f.glideFactor + (if (f.isFlaring) 0.026f else 0f)
            val rawCurl = -f.yawRate / 0.90f
            val targetTurnCurl = if (abs(turnDiff) > 0.10f) -sign(turnDiff) * abs(rawCurl).coerceIn(0.72f, 1.0f) else rawCurl.coerceIn(-1f, 1f)
            val targetPitchLag = (f.pitchRate * 0.45f + f.vy * 1.8f).coerceIn(-0.90f, 0.90f)
            val targetGillFlare = if (f.stage == "FRY") 0f else f.gillFlare.coerceIn(0f, 1f)

            val scullRate = if (f.isFlaring) 9.5f else if (fwdSpd < 0.03f) 6.6f else 4.8f + swimEff * 3.2f
            vs.scullPhase += frameDt * scullRate
            val kSmooth = 1f - exp(-9.5f * frameDt)
            vs.smoothAmp += (targetAmp - vs.smoothAmp) * kSmooth
            vs.smoothTurnCurl += (targetTurnCurl - vs.smoothTurnCurl) * kSmooth
            vs.smoothPitchLag += (targetPitchLag - vs.smoothPitchLag) * kSmooth
            vs.smoothGillFlare += (targetGillFlare - vs.smoothGillFlare) * kSmooth

            val (_, mapTexId) = ensureFishTexture(f)
            val (depthTexId, mesh) = ensureDepthTextureAndMesh(f)
            if (mapTexId != 0) {
                GlMatrix.setIdentityM(fishParentMatrix, 0)
                GlMatrix.translateM(fishParentMatrix, 0, wx, wy, wz)
                // XYZ Euler order matching Three.js default
                GlMatrix.rotateM(fishParentMatrix, 0, rotX * 57.3f, 1f, 0f, 0f)
                GlMatrix.rotateM(fishParentMatrix, 0, rotY * 57.3f, 0f, 1f, 0f)
                GlMatrix.rotateM(fishParentMatrix, 0, rotZ * 57.3f, 0f, 0f, 1f)
                GlMatrix.scaleM(modelMatrix, 0, fishParentMatrix, 0, scale, scale, scale)
                GlMatrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
                extractNormalMatrix(modelMatrix, normalMatrix)

                GLES30.glUseProgram(fishProg)
                GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
                GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, mapTexId)
                GLES30.glUniform1i(GLES30.glGetUniformLocation(fishProg, "uMap"), 0)

                GLES30.glActiveTexture(GLES30.GL_TEXTURE1)
                GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, depthTexId)
                GLES30.glUniform1i(GLES30.glGetUniformLocation(fishProg, "uDepthMap"), 1)

                GLES30.glUniformMatrix4fv(GLES30.glGetUniformLocation(fishProg, "uMVP"), 1, false, mvpMatrix, 0)
                GLES30.glUniformMatrix4fv(GLES30.glGetUniformLocation(fishProg, "uModel"), 1, false, modelMatrix, 0)
                GLES30.glUniformMatrix3fv(GLES30.glGetUniformLocation(fishProg, "uNormalMat"), 1, false, normalMatrix, 0)
                GLES30.glUniform3f(GLES30.glGetUniformLocation(fishProg, "uCameraPos"), camX, camY, camZ)

                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uHasDepth"), if (depthTexId != 0) 1f else 0f)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uFlipX"), vs.visualFlipX)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uTurnCurl"), vs.smoothTurnCurl)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uDepthTint"), max(0f, -wz * 0.14f))
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uTime"), elapsed)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uCycle"), vs.renderCycle)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uAmp"), vs.smoothAmp)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uRuffle"), getTailRuffle(f.tail))
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uIrid"), sp.irid)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uFlare"), if (f.isFlaring) 1f else 0f)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uGillFlare"), vs.smoothGillFlare)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uKetapang"), ketapangNorm)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uMutantPrism"), if (f.rarity == "MYTHIC") 0.28f else if (f.isFictional) 0.95f else if (f.isMutantColor) 0.55f else 0f)
                val mythicElemCode = when (f.mutationId) {
                    "mythic_leviathan" -> 1f
                    "mythic_celestial" -> 2f
                    "mythic_chronos" -> 3f
                    else -> 0f
                }
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uMythicElement"), mythicElemCode)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uFinSpread"), f.finSpread)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uBuccalSwell"), f.buccalSwell)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uStressPallor"), f.stressPallor)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uColorRichness"), (f.colorIntensity / 70f).coerceIn(0.65f, 1.35f))
                val disCode = when (f.disease) {
                    "FIN_ROT" -> 1f; "ICH" -> 2f; "VELVET" -> 3f; "DROPSY" -> 4f; else -> 0f
                }
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uDisease"), disCode)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uTailBeat"), if (f.aiState == "FLARE_LATERAL") 1f else if (f.isFlaring) 0.45f else 0f)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uPitchLag"), vs.smoothPitchLag)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uScullPhase"), vs.scullPhase)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uRarityAura"), if (mythicElemCode > 0.5f) 0.45f else SpeciesCatalog.getRarityDef(f.rarity).auraLevel)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(fishProg, "uSelected"), if (isSelected) 1f else 0f)
                mesh.draw()

                if (mythicElemCode > 0.5f && mythicElemKey != null) {
                    vs.mythicTrailTimer += frameDt
                    if (vs.mythicTrailTimer >= 0.90f && fxParticles.size < 48) {
                        vs.mythicTrailTimer = 0f
                        val dirX = if (vs.visualFlipX >= 0f) 1f else -1f
                        val tailOff = (0.20f + Random.nextFloat() * 0.14f) * vs.lastScale
                        val wispRgb = when (f.mutationId) {
                            "mythic_leviathan" -> floatArrayOf(0.85f, 0.96f, 1f)
                            "mythic_celestial" -> floatArrayOf(1f, 0.96f, 0.84f)
                            else -> floatArrayOf(1f, 0.92f, 0.86f)
                        }
                        fxParticles.add(
                            FxParticle(
                                kind = "MYTHIC_WISP",
                                x = wx - dirX * tailOff,
                                y = wy + (Random.nextFloat() - 0.5f) * 0.12f * vs.lastScale,
                                z = wz + (Random.nextFloat() - 0.5f) * 0.04f,
                                vx = -dirX * (0.03f + Random.nextFloat() * 0.04f),
                                vy = 0.025f + Random.nextFloat() * 0.04f,
                                maxLife = 0.62f + Random.nextFloat() * 0.18f,
                                baseOpacity = if (mythicElemKey == "abyssal") 0.04f else 0.05f,
                                colorRgb = wispRgb,
                                elemKey = mythicElemKey,
                                rotZ = Random.nextFloat() * 360f,
                                sizeScale = (0.09f + Random.nextFloat() * 0.04f) * vs.lastScale
                            )
                        )
                        if (Random.nextFloat() < 0.12f) {
                            fxParticles.add(
                                FxParticle(
                                    kind = "MYTHIC_UNIQUE",
                                    x = wx + (Random.nextFloat() - 0.5f) * 0.24f * vs.lastScale,
                                    y = wy + (Random.nextFloat() - 0.5f) * 0.15f * vs.lastScale,
                                    z = wz + 0.04f,
                                    vx = -dirX * (0.025f + Random.nextFloat() * 0.03f),
                                    vy = 0.03f + Random.nextFloat() * 0.03f,
                                    maxLife = 0.58f + Random.nextFloat() * 0.16f,
                                    baseOpacity = 0.05f,
                                    colorRgb = wispRgb,
                                    elemKey = mythicElemKey,
                                    rotZ = Random.nextFloat() * 360f,
                                    sizeScale = (0.10f + Random.nextFloat() * 0.04f) * vs.lastScale
                                )
                            )
                        }
                    }
                }

                // Twin gill-beard flaps parented to fish chin/opercle with (-0.042, -0.062, 0) hinge offset
                val turnVis = ((abs(vs.visualFlipX) - 0.25f) / 0.75f).coerceAtLeast(0f)
                if (vs.smoothGillFlare > 0.08f && turnVis > 0.1f) {
                    GLES30.glDepthMask(false)
                    val pulse = 0.86f + 0.16f * sin(elapsed * 8.2f + idx)
                    val flareS = (0.58f + 0.58f * vs.smoothGillFlare) * pulse * turnVis
                    val rxDeg = (0.20f + 0.24f * vs.smoothGillFlare) * 57.3f
                    val ryDeg = (0.26f + 0.42f * vs.smoothGillFlare) * 57.3f
                    val bzOff = 0.026f + 0.032f * vs.smoothGillFlare
                    for (sideSign in intArrayOf(1, -1)) {
                        GlMatrix.setIdentityM(childMatrix, 0)
                        GlMatrix.scaleM(childMatrix, 0, fishParentMatrix, 0, vs.visualFlipX * scale, scale, scale)
                        GlMatrix.translateM(childMatrix, 0, 0.26f, -0.09f, sideSign * bzOff)
                        GlMatrix.rotateM(childMatrix, 0, sideSign * rxDeg, 1f, 0f, 0f)
                        GlMatrix.rotateM(childMatrix, 0, sideSign * ryDeg, 0f, 1f, 0f)
                        GlMatrix.rotateM(childMatrix, 0, -8.6f, 0f, 0f, 1f)
                        GlMatrix.scaleM(childMatrix, 0, flareS, flareS, 1f)
                        GlMatrix.translateM(childMatrix, 0, -0.042f, -0.062f, 0f)
                        drawUnlitMatrix(beardPlane, beardTexId, childMatrix, 1f, 1f, 1f, 0.94f, additive = false)
                    }
                    GLES30.glDepthMask(true)
                }
            }
        }

        // 4. Translucent Glass, Meniscus, Bubbles, Nest, Bokeh, FX
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        GLES30.glDepthMask(false)

        drawUnlit(surfaceLineMesh, 0, 0f, 1.48f, -0.5f, 0f, 0f, 0f, 1f, 1f, 1f, 0.87f, 0.98f, 1.0f, 0.42f, false)

        if (snap.showMirror) {
            drawUnlit(boxMesh, 0, mirrorX, 0f, 0.05f, 0f, -12f, 0f, 0.04f, 1.32f, 0.82f, 0.73f, 0.91f, 0.97f, 0.74f, false)
        }
        if (snap.tankId == "breeding_tank") {
            val adultCount = snap.fishes.count { it.stage == "ADULT" }
            val hasBrood = snap.fishes.any { it.stage == "FRY" || it.stage == "JUVENILE" }
            val breedingActive = when (snap.breedingPhase) {
                "SEPARATED_CHIMNEY", "READY_TO_RELEASE" -> adultCount >= 2
                "SPAWNING_EMBRACE", "INCUBATING" -> adultCount >= 1
                "FRY_FREE_SWIM" -> hasBrood
                else -> false
            }
            val isSeparated = (snap.breedingPhase == "SEPARATED_CHIMNEY" || snap.breedingPhase == "READY_TO_RELEASE") && adultCount >= 2
            val nestX = if (isSeparated) (if (isPortrait) -0.44f else -0.68f) else 0f

            if (breedingActive && snap.breedingStrategy != "MOUTHBROODER" && snap.nestSize > 8f) {
                val nScale = 0.55f + (snap.nestSize / 100f) * 0.55f
                val (nestPath, nestW, nestH) = when {
                    snap.breedingPhase == "FRY_FREE_SWIM" -> Triple("game/env/nest_fry.png", 1.04f, 0.34f)
                    snap.breedingPhase == "INCUBATING" -> Triple("game/env/nest_eggs.png", 1.00f, 0.39f)
                    snap.nestSize >= 70f -> Triple("game/env/nest_large.png", 0.92f, 0.38f)
                    snap.nestSize >= 35f -> Triple("game/env/nest_medium.png", 0.84f, 0.25f)
                    else -> Triple("game/env/nest_start.png", 0.72f, 0.17f)
                }
                val nestTex = texIds[nestPath] ?: texIds["game/env/bubble_nest.png"] ?: 0
                drawUnlit(unitPlane, nestTex, nestX, 1.35f, -0.22f, -14f, 0f, 0f, nestW * nScale, nestH * nScale, 1f, 1f, 1f, 1f, 0.95f, false)
                // Subtle 3D foam highlights around the nest base
                for (i in 0 until 8) {
                    val ang = i * 0.78f
                    val r = (0.08f + ((i % 3) * 0.09f)) * nScale
                    val fs = (0.75f + (i % 3) * 0.30f) * nScale.coerceIn(0.6f, 1.1f)
                    drawUnlit(
                        bubbleSphere, 0,
                        nestX + cos(ang) * r, 1.39f + (i % 2) * 0.012f, -0.20f + sin(ang) * r * 0.45f,
                        0f, 0f, 0f, fs, fs, fs,
                        0.96f, 0.99f, 1.0f, 0.62f, false
                    )
                }
            }
            if (isSeparated) {
                // Main frosted acrylic divider pane
                drawUnlit(boxMesh, 0, 0f, 0.02f, 0.08f, 0f, 0f, 0f, 0.036f, 2.72f, 1.56f, 0.78f, 0.95f, 1.0f, 0.28f, false)
                // Specular front rim highlight
                drawUnlit(boxMesh, 0, 0f, 0.02f, 0.87f, 0f, 0f, 0f, 0.042f, 2.72f, 0.028f, 0.94f, 0.99f, 1.0f, 0.68f, false)
                // 5 perforated circulation louver ribs across divider depth
                for (lz in listOf(-0.56f, -0.28f, 0f, 0.28f, 0.56f)) {
                    drawUnlit(boxMesh, 0, 0f, 0.02f, 0.08f + lz, 0f, 0f, 0f, 0.052f, 2.52f, 0.024f, 0.90f, 0.98f, 1.0f, 0.44f, false)
                }
                // Teak & Brass top/bottom clamp rails + side suction pads
                drawUnlit(boxMesh, 0, 0f, 1.40f, 0.08f, 0f, 0f, 0f, 0.095f, 0.075f, 1.64f, 0.34f, 0.23f, 0.16f, 0.92f, false)
                drawUnlit(boxMesh, 0, 0f, 1.44f, 0.08f, 0f, 0f, 0f, 0.105f, 0.022f, 1.66f, 0.83f, 0.61f, 0.21f, 0.95f, false)
                drawUnlit(boxMesh, 0, 0f, -1.36f, 0.08f, 0f, 0f, 0f, 0.095f, 0.070f, 1.64f, 0.34f, 0.23f, 0.16f, 0.90f, false)
                for (sz in listOf(-0.62f, 0.78f)) {
                    drawUnlit(boxMesh, 0, 0f, 0.65f, sz, 0f, 0f, 0f, 0.075f, 0.12f, 0.12f, 0.85f, 0.92f, 0.96f, 0.55f, false)
                    drawUnlit(boxMesh, 0, 0f, -0.65f, sz, 0f, 0f, 0f, 0.075f, 0.12f, 0.12f, 0.85f, 0.92f, 0.96f, 0.55f, false)
                }
            }
            if (breedingActive && snap.breedingPhase == "INCUBATING" && snap.breedingStrategy != "MOUTHBROODER") {
                val es = 0.94f + 0.06f * sin(elapsed * 4f)
                for (i in 0 until 18) {
                    val a = i * 2.39996f
                    val r = 0.04f + sqrt(i / 18f) * 0.24f
                    drawUnlit(bubbleSphere, 0, nestX + cos(a) * r * es, 1.27f - (i % 3) * 0.01f, -0.22f + sin(a) * r * 0.48f * es, 0f, 0f, 0f, 0.65f, 0.65f, 0.65f, 1f, 0.97f, 0.86f, 0.92f, false)
                }
            }
        }
        if (isKiosk && kioskSlots > 0) {
            val leftEdge = -kioskSpan * 0.5f
            val jarH = kioskJarH
            val jarY = kioskJarY
            val botY = jarY - jarH * 0.5f
            val topY = jarY + jarH * 0.5f
            // Teak & brass showcase base plinth + top brass rail centered in middle zone
            drawUnlit(boxMesh, 0, 0f, botY - 0.06f, -0.18f, 0f, 0f, 0f, kioskSpan + 0.18f, 0.11f, 1.10f, 0.28f, 0.19f, 0.13f, 0.96f, false)
            drawUnlit(boxMesh, 0, 0f, botY + 0.005f, 0.38f, 0f, 0f, 0f, kioskSpan + 0.20f, 0.028f, 0.04f, 0.83f, 0.61f, 0.21f, 0.95f, false)
            drawUnlit(boxMesh, 0, 0f, topY + 0.02f, 0.34f, 0f, 0f, 0f, kioskSpan + 0.18f, 0.04f, 0.055f, 0.83f, 0.61f, 0.21f, 0.88f, false)

            // Individual compartment backdrop glow for focused fish
            for ((si, kf) in kioskSorted.withIndex()) {
                val cx = kioskSlotCenters[kf.id] ?: continue
                val isFocused = kf.id == snap.selectedFishId
                val bgAlpha = if (isFocused) 0.36f else 0.16f
                val bgR = if (isFocused) 0.24f else 0.10f
                val bgG = if (isFocused) 0.64f else 0.30f
                val bgB = if (isFocused) 0.78f else 0.42f
                drawUnlit(boxMesh, 0, cx, jarY, -0.66f, 0f, 0f, 0f, kioskSlotW * 0.90f, jarH * 0.94f, 0.03f, bgR, bgG, bgB, bgAlpha, false)
            }

            // Frosted glass compartment dividers + brass corner clips
            for (i in 0..kioskSlots) {
                val dx = leftEdge + i * kioskSlotW
                drawUnlit(boxMesh, 0, dx, jarY, -0.18f, 0f, 0f, 0f, 0.024f, jarH, 1.04f, 0.85f, 0.97f, 1.0f, 0.28f, false)
                drawUnlit(boxMesh, 0, dx, jarY, 0.34f, 0f, 0f, 0f, 0.028f, jarH, 0.024f, 0.95f, 0.99f, 1.0f, 0.62f, false)
                drawUnlit(boxMesh, 0, dx, topY + 0.01f, 0.34f, 0f, 0f, 0f, 0.050f, 0.055f, 0.065f, 0.83f, 0.61f, 0.21f, 0.92f, false)
            }
        }

        for (b in midBubbles) {
            b.y += 0.014f * b.speed
            val bx = b.x + sin(elapsed * 2f + b.y * 3f) * 0.04f
            if (b.y > 1.6f) b.y = -1.35f
            drawUnlit(bubbleSphere, 0, bx, b.y, b.z, 0f, 0f, 0f, b.scale, b.scale, b.scale, 0.90f, 0.98f, 1.0f, 0.52f, false)
        }
        for (fg in fgBokeh) {
            fg.y += 0.008f * fg.speed
            val fx = fg.x + cos(elapsed * 1.1f + fg.z * 2f) * 0.02f
            if (fg.y > 1.35f) fg.y = -1.2f
            drawUnlit(bubbleSphere, 0, fx, fg.y, fg.z, 0f, 0f, 0f, fg.scale * 0.75f, fg.scale * 0.75f, fg.scale * 0.75f, 0.75f, 0.96f, 1.0f, 0.11f, false)
        }

        if (!isKiosk) {
            // Suspended micro-plankton / organic water motes drifting in current
            for ((di, md) in midDust.withIndex()) {
                md.x += sin(elapsed * 0.45f + di * 0.7f) * 0.0014f
                md.y += md.speed * frameDt * 0.14f
                if (md.y > 1.34f) md.y = -1.36f
                if (md.x > 2.7f) md.x = -2.7f else if (md.x < -2.7f) md.x = 2.7f
                val moteA = 0.08f + 0.07f * sin(elapsed * 1.9f + di * 1.3f)
                drawUnlit(bubbleSphere, 0, md.x, md.y, md.z, 0f, 0f, 0f, md.scale, md.scale, md.scale, 0.78f, 0.95f, 1.0f, moteA.coerceIn(0.03f, 0.16f), false)
            }

            // 3D animated water surface meniscus
            if (waterSurfaceProg != 0) {
                GlMatrix.setIdentityM(modelMatrix, 0)
                GlMatrix.translateM(modelMatrix, 0, 0f, 1.44f, -0.35f)
                GlMatrix.rotateM(modelMatrix, 0, -88f, 1f, 0f, 0f)
                GlMatrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
                GLES30.glUseProgram(waterSurfaceProg)
                GLES30.glUniformMatrix4fv(GLES30.glGetUniformLocation(waterSurfaceProg, "uMVP"), 1, false, mvpMatrix, 0)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(waterSurfaceProg, "uTime"), elapsed)
                GLES30.glUniform1f(GLES30.glGetUniformLocation(waterSurfaceProg, "uKetapang"), ketapangNorm)
                waterSurfaceMesh.draw()
            }
        }

        // Drain and step FX particles
        while (true) {
            val ev = pendingFx.poll() ?: break
            spawnFxParticle(ev)
        }
        val pIt = fxParticles.iterator()
        while (pIt.hasNext()) {
            val pt = pIt.next()
            pt.life += frameDt
            val t = pt.life / pt.maxLife
            if (t >= 1f) {
                pIt.remove()
                continue
            }
            if (pt.kind == "BUBBLE") {
                pt.x += pt.vx * frameDt
                pt.y += pt.vy * frameDt
                drawUnlit(bubbleSphere, 0, pt.x, pt.y, pt.z, 0f, 0f, 0f, 0.85f, 0.85f, 0.85f, pt.colorRgb[0], pt.colorRgb[1], pt.colorRgb[2], 0.78f * (1f - t), false)
            } else if (pt.kind == "MYTHIC_WISP" || pt.kind == "MYTHIC_UNIQUE") {
                pt.x += pt.vx * frameDt
                pt.y += pt.vy * frameDt
                pt.rotZ += 18f * frameDt
                val fade = (1f - t) * (1f - t)
                val suffix = if (pt.kind == "MYTHIC_UNIQUE") "unique" else "particles"
                val texId = if (pt.elemKey.isNotEmpty()) texIds["game/aura/aura_${pt.elemKey}_$suffix.png"] ?: 0 else 0
                if (texId != 0) {
                    val ws = pt.sizeScale * (0.85f + t * 0.55f)
                    drawUnlit(
                        unitPlane, texId,
                        pt.x, pt.y, pt.z,
                        0f, 0f, pt.rotZ,
                        ws * 1.4f, ws, 1f,
                        pt.colorRgb[0], pt.colorRgb[1], pt.colorRgb[2],
                        pt.baseOpacity * fade,
                        additive = pt.elemKey != "abyssal"
                    )
                } else {
                    val ws = 0.70f + t * 1.55f
                    drawUnlit(bubbleSphere, 0, pt.x, pt.y, pt.z, 0f, 0f, 0f, ws, ws, ws, pt.colorRgb[0], pt.colorRgb[1], pt.colorRgb[2], pt.baseOpacity * 0.3f * fade, false)
                }
            } else {
                val rs = 1f + t * 3.4f
                drawUnlit(rippleRing, 0, pt.x, pt.y, pt.z, if (pt.rotY == 0f) -90f else 0f, pt.rotY, 0f, rs, rs, 1f, 0.87f, 0.98f, 1f, pt.baseOpacity * (1f - t), false)
            }
        }

        GLES30.glDepthMask(true)
        GLES30.glDisable(GLES30.GL_BLEND)
    }

    private fun spawnFxParticle(ev: FxEvent) {
        val wx = (ev.x - 0.5f) * worldSpanX
        val wy = (ev.y - 0.5f) * worldSpanY
        val wz = (ev.z - 0.5f) * 1.4f
        val dir = if (ev.facing >= 0) 1f else -1f
        when (ev.type) {
            "AIR_GULP", "BUBBLE_SPIT" -> {
                val count = if (ev.type == "AIR_GULP") 4 else 3
                repeat(count) {
                    fxParticles.add(FxParticle("BUBBLE", wx + dir * (0.28f + Random.nextFloat() * 0.08f), wy + 0.04f, wz + 0.05f, (Random.nextFloat() - 0.5f) * 0.14f, 0.48f + Random.nextFloat() * 0.25f, maxLife = 1.1f + Random.nextFloat() * 0.4f, baseOpacity = 0.78f))
                }
                fxParticles.add(FxParticle("RIPPLE", wx + dir * 0.25f, 1.46f, wz, 0f, 0f, maxLife = 0.85f, baseOpacity = 0.65f))
            }
            "TAIL_SHOCK" -> {
                fxParticles.add(FxParticle("RIPPLE", wx - dir * 0.36f, wy, wz + 0.02f, 0f, 0f, maxLife = 0.55f, baseOpacity = 0.42f, rotY = 90f))
            }
            "TAP_RIPPLE" -> {
                fxParticles.add(FxParticle("RIPPLE", wx, wy, 0.35f, 0f, 0f, maxLife = 0.70f, baseOpacity = 0.62f, rotY = 0.01f))
                repeat(3) {
                    fxParticles.add(FxParticle("BUBBLE", wx + (Random.nextFloat() - 0.5f) * 0.16f, wy, 0.30f, (Random.nextFloat() - 0.5f) * 0.12f, 0.35f + Random.nextFloat() * 0.25f, maxLife = 0.90f, baseOpacity = 0.70f))
                }
            }
            "SPAWN_EGGS", "PACKING_DONE" -> {
                val col = if (ev.type == "PACKING_DONE") floatArrayOf(0.97f, 0.81f, 0.28f) else floatArrayOf(1f, 0.97f, 0.86f)
                repeat(8) {
                    fxParticles.add(FxParticle("BUBBLE", wx + (Random.nextFloat() - 0.5f) * 0.55f, wy + (Random.nextFloat() - 0.5f) * 0.25f, wz + 0.12f, (Random.nextFloat() - 0.5f) * 0.35f, 0.35f + Random.nextFloat() * 0.3f, maxLife = 0.95f, baseOpacity = 0.85f, colorRgb = col))
                }
            }
        }
    }

    private fun drawLitProp(
        mesh: GpuMesh,
        texId: Int?,
        tx: Float, ty: Float, tz: Float,
        rxDeg: Float, ryDeg: Float, rzDeg: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float, a: Float,
        alphaTest: Float = 0f,
        uvRepX: Float = 1f,
        uvRepY: Float = 1f,
        uvRot: Float = 0f,
        lightBoost: Float = 0f
    ) {
        GlMatrix.setIdentityM(modelMatrix, 0)
        GlMatrix.translateM(modelMatrix, 0, tx, ty, tz)
        if (rzDeg != 0f) GlMatrix.rotateM(modelMatrix, 0, rzDeg, 0f, 0f, 1f)
        if (ryDeg != 0f) GlMatrix.rotateM(modelMatrix, 0, ryDeg, 0f, 1f, 0f)
        if (rxDeg != 0f) GlMatrix.rotateM(modelMatrix, 0, rxDeg, 1f, 0f, 0f)
        GlMatrix.scaleM(modelMatrix, 0, sx, sy, sz)
        GlMatrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        extractNormalMatrix(modelMatrix, normalMatrix)

        GLES30.glUseProgram(litPropProg)
        val hasTex = texId != null && texId != 0
        if (hasTex) {
            GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texId!!)
            GLES30.glUniform1i(GLES30.glGetUniformLocation(litPropProg, "uMap"), 0)
        }
        GLES30.glUniform1f(GLES30.glGetUniformLocation(litPropProg, "uUseTex"), if (hasTex) 1f else 0f)
        GLES30.glUniform4f(GLES30.glGetUniformLocation(litPropProg, "uColor"), r, g, b, a)
        GLES30.glUniform1f(GLES30.glGetUniformLocation(litPropProg, "uAlphaTest"), alphaTest)
        GLES30.glUniform1f(GLES30.glGetUniformLocation(litPropProg, "uLightBoost"), lightBoost)
        GLES30.glUniform1f(GLES30.glGetUniformLocation(litPropProg, "uTime"), currentElapsed)
        GLES30.glUniform1f(GLES30.glGetUniformLocation(litPropProg, "uKetapang"), currentKetapang)
        GLES30.glUniform2f(GLES30.glGetUniformLocation(litPropProg, "uUvRepeat"), uvRepX, uvRepY)
        GLES30.glUniform1f(GLES30.glGetUniformLocation(litPropProg, "uUvRotate"), uvRot)
        GLES30.glUniformMatrix4fv(GLES30.glGetUniformLocation(litPropProg, "uModel"), 1, false, modelMatrix, 0)
        GLES30.glUniformMatrix4fv(GLES30.glGetUniformLocation(litPropProg, "uMVP"), 1, false, mvpMatrix, 0)
        GLES30.glUniformMatrix3fv(GLES30.glGetUniformLocation(litPropProg, "uNormalMat"), 1, false, normalMatrix, 0)
        mesh.draw()
    }

    private fun drawUnlit(
        mesh: GpuMesh,
        texId: Int,
        tx: Float, ty: Float, tz: Float,
        rxDeg: Float, ryDeg: Float, rzDeg: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float, a: Float,
        additive: Boolean
    ) {
        if (additive) GLES30.glBlendFunc(GLES30.GL_ONE, GLES30.GL_ONE)
        else GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)

        GlMatrix.setIdentityM(modelMatrix, 0)
        GlMatrix.translateM(modelMatrix, 0, tx, ty, tz)
        if (rzDeg != 0f) GlMatrix.rotateM(modelMatrix, 0, rzDeg, 0f, 0f, 1f)
        if (ryDeg != 0f) GlMatrix.rotateM(modelMatrix, 0, ryDeg, 0f, 1f, 0f)
        if (rxDeg != 0f) GlMatrix.rotateM(modelMatrix, 0, rxDeg, 1f, 0f, 0f)
        GlMatrix.scaleM(modelMatrix, 0, sx, sy, sz)
        GlMatrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        drawUnlitMvp(mesh, texId, mvpMatrix, r, g, b, a, additive)
    }

    private fun drawUnlitMatrix(
        mesh: GpuMesh,
        texId: Int,
        mat: FloatArray,
        r: Float, g: Float, b: Float, a: Float,
        additive: Boolean
    ) {
        if (additive) GLES30.glBlendFunc(GLES30.GL_ONE, GLES30.GL_ONE)
        else GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        GlMatrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, mat, 0)
        drawUnlitMvp(mesh, texId, mvpMatrix, r, g, b, a, additive)
    }

    private fun drawUnlitMvp(
        mesh: GpuMesh,
        texId: Int,
        mvp: FloatArray,
        r: Float, g: Float, b: Float, a: Float,
        @Suppress("UNUSED_PARAMETER") additive: Boolean
    ) {
        GLES30.glUseProgram(unlitProg)
        val hasTex = texId != 0
        if (hasTex) {
            GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texId)
            GLES30.glUniform1i(GLES30.glGetUniformLocation(unlitProg, "uMap"), 0)
        }
        GLES30.glUniform1f(GLES30.glGetUniformLocation(unlitProg, "uUseTex"), if (hasTex) 1f else 0f)
        GLES30.glUniform4f(GLES30.glGetUniformLocation(unlitProg, "uColor"), r, g, b, a)
        GLES30.glUniformMatrix4fv(GLES30.glGetUniformLocation(unlitProg, "uMVP"), 1, false, mvp, 0)
        mesh.draw()
    }

    private fun extractNormalMatrix(m: FloatArray, out: FloatArray) {
        out[0] = m[0]; out[1] = m[1]; out[2] = m[2]
        out[3] = m[4]; out[4] = m[5]; out[5] = m[6]
        out[6] = m[8]; out[7] = m[9]; out[8] = m[10]
    }

    private fun getTailRuffle(tail: String): Float = when (tail) {
        "ROSETAIL", "FEATHER_OVERHM", "SERAPHIM_CROWN" -> 0.72f
        "HALFMOON", "DOUBLETAIL", "VEILTAIL", "PLUME_RIBBON" -> 0.38f
        "CROWNTAIL", "HALFSUN", "SPADE_DRAGONSPIKE", "ROYAL_CRESCENT_COMB" -> 0.30f
        else -> 0.12f
    }
}
