package id.bict.juragancupang.domain.sim

import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.model.FishEntity
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt

data class SwimTarget(
    val x: Float,
    val y: Float,
    val z: Float
)

data class SwimConfig(
    val minX: Float = 0.08f,
    val maxX: Float = 0.92f,
    val minY: Float = 0.14f,
    val maxY: Float = 0.88f,
    val minZ: Float = 0.14f,
    val maxZ: Float = 0.86f,
    val maxSpeed: Float = 0.14f,
    val maxTurnRate: Float = 2.65f,
    val isHover: Boolean = false,
    val isUrgent: Boolean = false,
    val faceYaw: Float? = null
)

object SwimKinematics {

    private fun wrapAngle(a: Float): Float {
        var r = a
        val twoPi = (PI * 2.0).toFloat()
        while (r > PI) r -= twoPi
        while (r < -PI) r += twoPi
        return r
    }

    fun stepSwimKinematics(f: FishEntity, target: SwimTarget, dt: Float, cfg: SwimConfig = SwimConfig()) {
        val stepDt = dt.coerceIn(0.001f, 0.1f)
        if (!f.yaw.isFinite()) {
            f.yaw = if (f.facing < 0) (-PI.toFloat() + 0.18f) else -0.18f
        }
        if (!f.yawRate.isFinite()) f.yawRate = 0f
        if (!f.pitch.isFinite()) f.pitch = 0f
        if (!f.pitchRate.isFinite()) f.pitchRate = 0f
        if (!f.forwardSpeed.isFinite()) f.forwardSpeed = hypot(f.vx, f.vy)

        val tx = target.x.coerceIn(cfg.minX + 0.02f, cfg.maxX - 0.02f)
        val ty = target.y.coerceIn(cfg.minY + 0.02f, cfg.maxY - 0.02f)
        val tz = target.z.coerceIn(cfg.minZ, cfg.maxZ)

        if (!f.smoothTx.isFinite()) f.smoothTx = tx
        if (!f.smoothTy.isFinite()) f.smoothTy = ty
        if (!f.smoothTz.isFinite()) f.smoothTz = tz

        val carrotRate = if (cfg.isUrgent) 8.5f else 4.2f
        val carrotK = min(1f, carrotRate * stepDt)
        f.smoothTx += (tx - f.smoothTx) * carrotK
        f.smoothTy += (ty - f.smoothTy) * carrotK
        f.smoothTz += (tz - f.smoothTz) * carrotK

        var curTx = f.smoothTx
        var curTy = f.smoothTy
        var curTz = f.smoothTz

        val edgePad = 0.11f
        val headCos = cos(f.yaw)
        val headSinZ = -sin(f.yaw)
        if (f.x < cfg.minX + edgePad && headCos < 0f) curTx = max(curTx, cfg.minX + 0.28f)
        else if (f.x > cfg.maxX - edgePad && headCos > 0f) curTx = min(curTx, cfg.maxX - 0.28f)
        if (f.y < cfg.minY + edgePad && f.vy < 0f) curTy = max(curTy, cfg.minY + 0.22f)
        else if (f.y > cfg.maxY - edgePad && f.vy > 0f) curTy = min(curTy, cfg.maxY - 0.22f)
        if (f.z < cfg.minZ + 0.065f && headSinZ < 0f) curTz = max(curTz, cfg.minZ + 0.24f)
        else if (f.z > cfg.maxZ - 0.065f && headSinZ > 0f) curTz = min(curTz, cfg.maxZ - 0.24f)

        val dx = curTx - f.x
        val dy = curTy - f.y
        val dz = (curTz - f.z) * 0.72f
        val horizDist = hypot(dx, dz)
        val dist = sqrt(dx * dx + dy * dy + dz * dz)

        val hasFaceYaw = cfg.faceYaw != null && cfg.faceYaw.isFinite()
        val desiredYaw = when {
            horizDist > 0.025f -> atan2(-dz, dx)
            hasFaceYaw -> cfg.faceYaw!!
            else -> f.yaw
        }

        var dYaw = wrapAngle(desiredYaw - f.yaw)
        if (abs(dYaw) > 2.30f && horizDist > 0.03f) {
            val frontBiasDir = if (f.yaw > -PI.toFloat() * 0.5f) -1f else 1f
            if (sign(dYaw) != frontBiasDir) {
                dYaw = frontBiasDir * ((PI * 2.0).toFloat() - abs(dYaw))
            }
        }

        val effTurnCap = if (cfg.isUrgent) min(cfg.maxTurnRate, 2.45f) else min(cfg.maxTurnRate, 1.90f)
        val canTurn = horizDist > 0.02f || hasFaceYaw
        val targetRate = if (canTurn) {
            (dYaw * (if (cfg.isUrgent) 2.4f else 1.95f)).coerceIn(-effTurnCap, effTurnCap)
        } else 0f
        f.yawRate += (targetRate - f.yawRate) * min(1f, 5.2f * stepDt)
        f.yaw = wrapAngle(f.yaw + f.yawRate * stepDt)

        val targetPitch = if (dist > 0.025f) {
            atan2(dy, max(0.055f, horizDist)).coerceIn(-0.42f, 0.45f)
        } else if (cfg.isHover) {
            sin(f.ageSeconds * 1.4f) * 0.07f + 0.04f
        } else 0f

        val prevPitch = f.pitch
        f.pitch += (targetPitch - f.pitch) * min(1f, 4.8f * stepDt)
        val rawPitchRate = (f.pitch - prevPitch) / stepDt
        f.pitchRate += (rawPitchRate - f.pitchRate) * min(1f, 9.0f * stepDt)

        val gaitSpeed = if (cfg.isUrgent) 2.25f else if (cfg.isHover) 0.55f else 0.72f
        f.gaitPhase = (f.gaitPhase + stepDt * gaitSpeed) % 1.0f
        val p = f.gaitPhase
        val kickPulse = if (p < 0.38f) {
            sin((p / 0.38f) * PI.toFloat())
        } else {
            max(0f, cos(((p - 0.38f) / 0.62f) * PI.toFloat() * 0.5f)) * 0.32f
        }
        val strokePulse = if (cfg.isUrgent) (0.72f + 0.38f * kickPulse) else (0.36f + 0.78f * kickPulse)
        f.glideFactor = strokePulse

        val turnFloor = if (hasFaceYaw && horizDist < 0.04f) 0.0f else 0.68f
        val turnBrake = max(turnFloor, 1.0f - min(1.0f, abs(dYaw) / 2.6f) * 0.28f)
        val arriveBrake = if (hasFaceYaw) min(1.0f, dist / 0.08f) else min(1.0f, dist / 0.14f)
        val desiredFwd = if (cfg.isHover) {
            min(0.016f, dist * 0.32f)
        } else {
            cfg.maxSpeed * arriveBrake * turnBrake * strokePulse
        }

        val accelRate = if (desiredFwd > f.forwardSpeed) (if (cfg.isUrgent) 5.8f else 4.2f) else 2.1f
        f.forwardSpeed += (desiredFwd - f.forwardSpeed) * min(1f, accelRate * stepDt)

        val cosP = cos(f.pitch)
        val tvx = cos(f.yaw) * cosP * f.forwardSpeed
        val hoverBob = sin(f.ageSeconds * 1.9f + f.swimCycle * 0.25f) * (if (cfg.isHover) 0.013f else 0.006f)
        val hoverSwayX = cos(f.ageSeconds * 1.15f + f.swimCycle * 0.18f) * (if (cfg.isHover) 0.008f else 0f)
        val tvy = sin(f.pitch) * f.forwardSpeed + hoverBob
        val tvz = -sin(f.yaw) * cosP * f.forwardSpeed * 0.72f

        val velAlign = min(1f, 14.0f * stepDt)
        f.vx += ((tvx + hoverSwayX) - f.vx) * velAlign
        f.vy += (tvy - f.vy) * velAlign
        f.vz += (tvz - f.vz) * velAlign

        f.x = (f.x + f.vx * stepDt).coerceIn(cfg.minX, cfg.maxX)
        f.y = (f.y + f.vy * stepDt).coerceIn(cfg.minY, cfg.maxY)
        f.z = (f.z + f.vz * stepDt).coerceIn(cfg.minZ, cfg.maxZ)

        val spdRatio = f.forwardSpeed / max(0.04f, cfg.maxSpeed)
        val effortCycle = if (cfg.isHover) {
            3.6f
        } else {
            4.4f + spdRatio * (if (cfg.isUrgent) 9.5f else 6.4f) + min(3.5f, abs(f.yawRate) * 1.4f)
        }
        f.swimCycle += stepDt * effortCycle
        f.facing = if (cos(f.yaw) >= 0f) 1 else -1
    }

    fun resolveFishSeparation(fishes: List<FishEntity>, dt: Float, worldSpanX: Float = 4.6f, worldSpanY: Float = 2.6f) {
        if (fishes.size <= 1) return
        val spriteFactor = if (worldSpanX < 2.8f) 0.78f else 0.94f
        val pushRate = (dt * 8.0f).coerceIn(0.08f, 1.0f)

        for (i in fishes.indices) {
            for (j in i + 1 until fishes.size) {
                val a = fishes[i]
                val b = fishes[j]
                val scA = if (a.stage == "FRY") 0.55f else max(0.85f, SpeciesCatalog.getSpecies(a.speciesId).bodyScale)
                val scB = if (b.stage == "FRY") 0.55f else max(0.85f, SpeciesCatalog.getSpecies(b.speciesId).bodyScale)
                val scale = (scA + scB) * 0.5f
                val rx = min(0.68f, (1.06f * scale * spriteFactor) / max(1.8f, worldSpanX))
                val ry = min(0.42f, (0.78f * scale * spriteFactor) / max(1.8f, worldSpanY))

                var dx = a.x - b.x
                var dy = a.y - b.y
                val distSq = (dx / rx) * (dx / rx) + (dy / ry) * (dy / ry)

                if (distSq < 1.0f) {
                    if (abs(dx) < 1e-4f && abs(dy) < 1e-4f) {
                        dx = (if (i % 2 == 0) 1f else -1f) * 0.04f
                        dy = (if (j % 2 == 0) 1f else -1f) * 0.06f
                    }
                    val dist = sqrt(distSq)
                    val overlap = 1.0f - dist
                    val nLen = hypot(dx, dy).takeIf { it > 0f } ?: 1.0f
                    val nx = dx / nLen
                    val ny = dy / nLen

                    val posShift = overlap * 0.14f * pushRate
                    a.x = (a.x + nx * posShift).coerceIn(0.09f, 0.91f)
                    b.x = (b.x - nx * posShift).coerceIn(0.09f, 0.91f)
                    a.y = (a.y + ny * posShift).coerceIn(0.15f, 0.87f)
                    b.y = (b.y - ny * posShift).coerceIn(0.15f, 0.87f)

                    val velForce = overlap * 0.65f
                    a.vx += nx * velForce * dt
                    a.vy += ny * velForce * dt
                    b.vx -= nx * velForce * dt
                    b.vy -= ny * velForce * dt

                    if (a.aiState !in setOf("CURIOUS", "FORAGE", "SURFACING")) {
                        a.targetX = (a.targetX + nx * 0.12f * overlap).coerceIn(0.11f, 0.89f)
                        a.targetY = (a.targetY + ny * 0.12f * overlap).coerceIn(0.18f, 0.85f)
                    }
                    if (b.aiState !in setOf("CURIOUS", "FORAGE", "SURFACING")) {
                        b.targetX = (b.targetX - nx * 0.12f * overlap).coerceIn(0.11f, 0.89f)
                        b.targetY = (b.targetY - ny * 0.12f * overlap).coerceIn(0.18f, 0.85f)
                    }
                }

                val dz = a.z - b.z
                val minDz = 0.18f
                if (abs(dz) < minDz) {
                    val s = if (dz == 0f) (if (i < j) -1f else 1f) else sign(dz)
                    val zPush = (minDz - abs(dz)) * 0.35f * pushRate
                    a.z = (a.z + s * zPush).coerceIn(0.10f, 0.90f)
                    b.z = (b.z - s * zPush).coerceIn(0.10f, 0.90f)
                }
            }
        }
    }
}
