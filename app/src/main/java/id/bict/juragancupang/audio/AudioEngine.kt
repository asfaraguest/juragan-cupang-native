package id.bict.juragancupang.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

data class BgmThemeDef(
    val id: String,
    val label: String,
    val bpm: Int,
    val chords: List<List<Int>>,
    val melody: List<Int?>,
    val bass: List<Int?>,
    val leadWave: String,
    val padWave: String,
    val padLevel: Float,
    val leadLevel: Float,
    val bassLevel: Float,
    val filterHz: Float
)

object BgmCatalog {

    val BGM_THEMES: Map<String, BgmThemeDef> = linkedMapOf(
        "MENU" to BgmThemeDef(
            "MENU", "Cozy Lounge Studio", 92,
            listOf(listOf(60, 64, 67, 71), listOf(57, 60, 64, 67), listOf(53, 57, 60, 64), listOf(55, 59, 62, 64)),
            listOf(76, null, 79, 76, 72, null, 74, 72, 71, null, 72, 74, 76, null, 74, null),
            listOf(48, null, null, 48, 45, null, null, 45, 41, null, null, 41, 43, null, 47, null),
            "sine", "triangle", 0.022f, 0.044f, 0.036f, 3200f
        ),
        "SOLITER" to BgmThemeDef(
            "SOLITER", "Lofi Rak Soliter", 82,
            listOf(listOf(53, 57, 60, 64), listOf(50, 53, 57, 60), listOf(58, 62, 65, 69), listOf(60, 64, 67, 69)),
            listOf(72, null, 76, null, 77, null, 76, 74, 72, null, 69, null, 72, 74, 72, null),
            listOf(41, null, 41, null, 38, null, 38, null, 46, null, 46, null, 48, null, 43, null),
            "triangle", "sine", 0.024f, 0.036f, 0.030f, 2500f
        ),
        "DISPLAY" to BgmThemeDef(
            "DISPLAY", "Zen Aquascape", 76,
            listOf(listOf(55, 59, 62, 66), listOf(52, 55, 59, 62), listOf(60, 64, 67, 71), listOf(50, 54, 57, 59)),
            listOf(79, null, null, 78, 74, null, 76, null, 72, null, 74, null, 71, null, null, 74),
            listOf(43, null, null, null, 40, null, null, null, 48, null, null, null, 38, null, 45, null),
            "sine", "sine", 0.028f, 0.038f, 0.026f, 2400f
        ),
        "BREEDING" to BgmThemeDef(
            "BREEDING", "Kolam Pemijahan Harmonis", 84,
            listOf(listOf(62, 66, 69, 73), listOf(59, 62, 66, 69), listOf(55, 59, 62, 66), listOf(57, 61, 64, 66)),
            listOf(74, 78, 81, null, 78, 74, 73, null, 71, 74, 78, null, 76, 73, 69, null),
            listOf(50, null, null, 50, 47, null, null, 47, 43, null, null, 43, 45, null, null, 45),
            "sine", "triangle", 0.025f, 0.038f, 0.028f, 2900f
        ),
        "KIOS" to BgmThemeDef(
            "KIOS", "Pasar Kios Cupang", 108,
            listOf(listOf(60, 64, 67, 69), listOf(55, 59, 62, 65), listOf(57, 60, 64, 67), listOf(53, 57, 60, 64)),
            listOf(72, 76, 79, null, 76, 79, 81, null, 79, 76, 74, 72, 74, null, 76, null),
            listOf(48, null, 55, null, 43, null, 50, null, 45, null, 52, null, 41, null, 48, 55),
            "triangle", "triangle", 0.018f, 0.044f, 0.040f, 3600f
        ),
        "CONTEST" to BgmThemeDef(
            "CONTEST", "Arena Kontes IBCA", 118,
            listOf(listOf(62, 66, 69), listOf(57, 61, 64), listOf(59, 62, 66), listOf(55, 59, 62)),
            listOf(74, null, 78, 81, 86, null, 81, 78, 76, null, 78, 81, 79, 76, 74, null),
            listOf(50, 50, null, 50, 45, 45, null, 45, 47, 47, null, 47, 43, null, 45, null),
            "triangle", "sawtooth", 0.014f, 0.048f, 0.044f, 3800f
        ),
        "EXPEDITION_MAP" to BgmThemeDef(
            "EXPEDITION_MAP", "Peta Jelajah Rimba", 98,
            listOf(listOf(55, 59, 62), listOf(50, 54, 57), listOf(52, 55, 59), listOf(48, 52, 55)),
            listOf(74, null, 79, 78, 74, null, 71, 74, 76, null, 79, 76, 74, null, 72, null),
            listOf(43, null, 50, null, 38, null, 45, null, 40, null, 47, null, 48, null, 43, null),
            "triangle", "sine", 0.020f, 0.042f, 0.036f, 3100f
        ),
        "EXPEDITION_TRAVEL" to BgmThemeDef(
            "EXPEDITION_TRAVEL", "Berlayar ke Habitat", 116,
            listOf(listOf(57, 60, 64), listOf(53, 57, 60), listOf(60, 64, 67), listOf(55, 59, 62)),
            listOf(76, 79, 81, null, 79, 76, 72, null, 74, 76, 79, null, 81, 79, 76, null),
            listOf(45, null, 52, null, 41, null, 48, null, 48, null, 55, null, 43, null, 50, 55),
            "triangle", "sine", 0.020f, 0.046f, 0.042f, 3400f
        ),
        "EXPEDITION_POND" to BgmThemeDef(
            "EXPEDITION_POND", "Kolam Habitat Alam", 94,
            listOf(listOf(52, 55, 59), listOf(48, 52, 55), listOf(57, 60, 64), listOf(59, 62, 66)),
            listOf(76, null, 74, 71, 72, null, 74, null, 76, null, 79, 76, 74, 71, 67, null),
            listOf(40, null, null, 47, 48, null, null, 48, 45, null, null, 45, 47, null, 43, null),
            "sine", "triangle", 0.022f, 0.042f, 0.034f, 2700f
        )
    )

    fun resolveSceneBgmKey(
        mode: String = "",
        activeTankId: String = "soliter_rack",
        modalTag: String? = null,
        expSubView: String = "",
        expPhase: String = ""
    ): String {
        val m = mode.lowercase()
        val sub = expSubView.lowercase()
        val phase = expPhase.uppercase()
        if (m == "menu") return "MENU"
        if (m == "expedition") {
            return if (sub == "play") {
                if (phase == "TRAVEL") "EXPEDITION_TRAVEL" else "EXPEDITION_POND"
            } else "EXPEDITION_MAP"
        }
        if (modalTag == "CONTEST") return "CONTEST"
        if (modalTag == "SHOP") return "KIOS"
        return when (activeTankId) {
            "display_tank" -> "DISPLAY"
            "breeding_tank" -> "BREEDING"
            "sell_tank" -> "KIOS"
            else -> "SOLITER"
        }
    }
}

class AudioEngine {

    private companion object {
        const val SAMPLE_RATE = 44100
        const val BUFFER_FRAMES = 1024
        fun midiToHz(midi: Int): Float = (440.0 * 2.0.pow((midi - 69) / 12.0)).toFloat()
    }

    private data class Voice(
        val wave: String,
        val freqStart: Float,
        val freqEnd: Float,
        val level: Float,
        val durSamples: Int,
        val attackSamples: Int,
        val isBgm: Boolean,
        var ageSamples: Int = 0,
        var phase: Float = 0f
    )

    @Volatile var enabled: Boolean = true
    @Volatile var musicEnabled: Boolean = true
    @Volatile var isPaused: Boolean = false
    @Volatile var currentBgm: String? = null
        private set
    @Volatile var currentVariant: String? = null
        private set

    private val bgmVoices = mutableListOf<Voice>()
    private val sfxQueue = ConcurrentLinkedQueue<Voice>()
    private val sfxVoices = mutableListOf<Voice>()

    private var stepIndex = 0
    private var samplesUntilNextStep = 0
    private var targetBgmGain = 1f
    private var currentBgmGain = 0f
    private var targetFilterHz = 3200f
    private var currentFilterHz = 3200f

    // 2nd-order Biquad lowpass state
    private var lpX1 = 0f; private var lpX2 = 0f
    private var lpY1 = 0f; private var lpY2 = 0f

    @Volatile private var running = false
    @Volatile private var lifecyclePaused = false
    private var workerThread: Thread? = null

    fun start() {
        if (running) return
        running = true
        workerThread = Thread({ runAudioLoop() }, "BettaAudioSynth").apply {
            priority = Thread.MAX_PRIORITY - 1
            isDaemon = true
            start()
        }
    }

    fun setMusicEnabledState(enable: Boolean) {
        musicEnabled = enable
        targetBgmGain = if (enable) (if (isPaused) 0.28f else 1.0f) else 0f
        if (!enable) bgmVoices.clear()
    }

    fun setPausedState(paused: Boolean) {
        isPaused = paused
        val theme = BgmCatalog.BGM_THEMES[currentBgm] ?: BgmCatalog.BGM_THEMES.getValue("SOLITER")
        targetBgmGain = if (musicEnabled) (if (paused) 0.28f else 1.0f) else 0f
        targetFilterHz = if (paused) 680f else theme.filterHz
    }

    fun setBgm(sceneKey: String, variant: String? = null) {
        val key = if (sceneKey in BgmCatalog.BGM_THEMES) sceneKey else "MENU"
        if (currentBgm == key && currentVariant == variant) return
        currentBgm = key
        currentVariant = variant
        stepIndex = 0
        samplesUntilNextStep = 0
        val theme = BgmCatalog.BGM_THEMES.getValue(key)
        targetFilterHz = if (isPaused) 680f else theme.filterHz
        targetBgmGain = if (musicEnabled) (if (isPaused) 0.28f else 1.0f) else 0f
        currentBgmGain = minOf(currentBgmGain, 0.18f)
    }

    fun playSfx(type: String) {
        if (!enabled) return
        when (type) {
            "click" -> sfxQueue.add(Voice("triangle", 520f, 340f, 0.14f, (0.06f * SAMPLE_RATE).toInt(), (0.004f * SAMPLE_RATE).toInt(), isBgm = false))
            "splash" -> sfxQueue.add(Voice("sine", 360f, 760f, 0.16f, (0.13f * SAMPLE_RATE).toInt(), (0.005f * SAMPLE_RATE).toInt(), isBgm = false))
            "coin" -> {
                sfxQueue.add(Voice("sine", 880f, 880f, 0.16f, (0.07f * SAMPLE_RATE).toInt(), (0.004f * SAMPLE_RATE).toInt(), isBgm = false))
                sfxQueue.add(Voice("sine", 1180f, 1180f, 0.16f, (0.12f * SAMPLE_RATE).toInt(), (0.004f * SAMPLE_RATE).toInt(), isBgm = false, ageSamples = -(0.07f * SAMPLE_RATE).toInt()))
            }
            "fanfare" -> {
                sfxQueue.add(Voice("triangle", 523f, 523f, 0.17f, (0.10f * SAMPLE_RATE).toInt(), (0.004f * SAMPLE_RATE).toInt(), isBgm = false))
                sfxQueue.add(Voice("triangle", 659f, 659f, 0.17f, (0.10f * SAMPLE_RATE).toInt(), (0.004f * SAMPLE_RATE).toInt(), isBgm = false, ageSamples = -(0.09f * SAMPLE_RATE).toInt()))
                sfxQueue.add(Voice("triangle", 784f, 784f, 0.18f, (0.19f * SAMPLE_RATE).toInt(), (0.004f * SAMPLE_RATE).toInt(), isBgm = false, ageSamples = -(0.18f * SAMPLE_RATE).toInt()))
            }
        }
    }

    fun onAppPause() {
        lifecyclePaused = true
    }

    fun onAppResume() {
        lifecyclePaused = false
    }

    fun release() {
        running = false
        workerThread?.interrupt()
        workerThread = null
    }

    private fun tickBgmStep() {
        val key = currentBgm ?: return
        val theme = BgmCatalog.BGM_THEMES[key] ?: return
        val s = stepIndex % 16
        val transpose = when (currentVariant) {
            "BLACKWATER_PEAT" -> -3
            "FOREST_STREAM_KARST" -> 2
            else -> 0
        }
        val chordIdx = (s / 4) % theme.chords.size
        if (s % 4 == 0) {
            for (n in theme.chords[chordIdx]) {
                bgmVoices.add(
                    Voice(
                        wave = theme.padWave,
                        freqStart = midiToHz(n + transpose),
                        freqEnd = midiToHz(n + transpose),
                        level = theme.padLevel * 0.85f,
                        durSamples = (1.55f * SAMPLE_RATE).toInt(),
                        attackSamples = (0.14f * SAMPLE_RATE).toInt(),
                        isBgm = true
                    )
                )
            }
        }
        theme.bass[s]?.let { b ->
            bgmVoices.add(
                Voice(
                    wave = "triangle",
                    freqStart = midiToHz(b + transpose),
                    freqEnd = midiToHz(b + transpose),
                    level = theme.bassLevel * 1.2f,
                    durSamples = (0.34f * SAMPLE_RATE).toInt(),
                    attackSamples = (0.015f * SAMPLE_RATE).toInt(),
                    isBgm = true
                )
            )
        }
        theme.melody[s]?.let { m ->
            val hz = midiToHz(m + transpose) * 1.0023f
            bgmVoices.add(
                Voice(
                    wave = theme.leadWave,
                    freqStart = hz,
                    freqEnd = hz,
                    level = theme.leadLevel * 1.25f,
                    durSamples = (0.42f * SAMPLE_RATE).toInt(),
                    attackSamples = (0.016f * SAMPLE_RATE).toInt(),
                    isBgm = true
                )
            )
        }
        stepIndex = (stepIndex + 1) % 64
    }

    private fun sampleWave(wave: String, phase01: Float): Float {
        return when (wave) {
            "triangle" -> 4f * kotlin.math.abs(phase01 - 0.5f) - 1f
            "sawtooth" -> 2f * phase01 - 1f
            else -> sin(phase01 * (2f * PI.toFloat()))
        }
    }

    private fun runAudioLoop() {
        val minBuf = AudioTrack.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val bufBytes = maxOf(minBuf, BUFFER_FRAMES * 2 * 2)
        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (_: Exception) {
            return
        }

        val pcm = ShortArray(BUFFER_FRAMES)
        try {
            track.play()
            while (running) {
                if (lifecyclePaused) {
                    pcm.fill(0)
                    track.write(pcm, 0, pcm.size)
                    Thread.sleep(25)
                    continue
                }

                while (true) {
                    val v = sfxQueue.poll() ?: break
                    sfxVoices.add(v)
                }

                currentBgmGain += (targetBgmGain - currentBgmGain) * 0.04f
                currentFilterHz += (targetFilterHz - currentFilterHz) * 0.05f

                // Compute Biquad low-pass coefficients once per buffer
                val w0 = (2.0 * PI * currentFilterHz.coerceIn(200f, 18000f) / SAMPLE_RATE).toFloat()
                val cosW0 = cos(w0)
                val alpha = sin(w0) / (2f * 0.707f)
                val a0 = 1f + alpha
                val b0 = ((1f - cosW0) * 0.5f) / a0
                val b1 = (1f - cosW0) / a0
                val b2 = b0
                val a1 = (-2f * cosW0) / a0
                val a2 = (1f - alpha) / a0

                for (i in 0 until BUFFER_FRAMES) {
                    if (musicEnabled && currentBgm != null) {
                        if (samplesUntilNextStep <= 0) {
                            tickBgmStep()
                            val theme = BgmCatalog.BGM_THEMES[currentBgm]
                            val bpm = when (currentVariant) {
                                "BLACKWATER_PEAT" -> maxOf(76, (theme?.bpm ?: 92) - 8)
                                "FOREST_STREAM_KARST" -> (theme?.bpm ?: 92) + 6
                                else -> theme?.bpm ?: 92
                            }
                            samplesUntilNextStep = ((60.0 / bpm / 2.0) * SAMPLE_RATE).roundToInt()
                        }
                        samplesUntilNextStep--
                    }

                    var bgmMix = 0f
                    if (currentBgmGain > 0.002f) {
                        val bIt = bgmVoices.iterator()
                        while (bIt.hasNext()) {
                            val v = bIt.next()
                            if (v.ageSamples >= v.durSamples) {
                                bIt.remove()
                                continue
                            }
                            if (v.ageSamples >= 0) {
                                val env = if (v.ageSamples < v.attackSamples) {
                                    v.ageSamples.toFloat() / maxOf(1, v.attackSamples)
                                } else {
                                    val rel = (v.ageSamples - v.attackSamples).toFloat() / maxOf(1, v.durSamples - v.attackSamples)
                                    exp(-rel * 5.2f)
                                }
                                bgmMix += sampleWave(v.wave, v.phase) * v.level * env
                                v.phase = (v.phase + v.freqStart / SAMPLE_RATE) % 1.0f
                            }
                            v.ageSamples++
                        }
                    }

                    // Filter BGM bus
                    val filteredBgm = b0 * bgmMix + b1 * lpX1 + b2 * lpX2 - a1 * lpY1 - a2 * lpY2
                    lpX2 = lpX1; lpX1 = bgmMix
                    lpY2 = lpY1; lpY1 = filteredBgm

                    var sfxMix = 0f
                    val sIt = sfxVoices.iterator()
                    while (sIt.hasNext()) {
                        val v = sIt.next()
                        if (v.ageSamples >= v.durSamples) {
                            sIt.remove()
                            continue
                        }
                        if (v.ageSamples >= 0) {
                            val t = v.ageSamples.toFloat() / maxOf(1, v.durSamples)
                            val freq = v.freqStart * (v.freqEnd / v.freqStart).pow(t)
                            val env = if (v.ageSamples < v.attackSamples) {
                                v.ageSamples.toFloat() / maxOf(1, v.attackSamples)
                            } else {
                                exp(-t * 4.5f)
                            }
                            sfxMix += sampleWave(v.wave, v.phase) * v.level * env
                            v.phase = (v.phase + freq / SAMPLE_RATE) % 1.0f
                        }
                        v.ageSamples++
                    }

                    val total = (filteredBgm * currentBgmGain + sfxMix).coerceIn(-0.98f, 0.98f)
                    pcm[i] = (total * 32767f).toInt().toShort()
                }
                track.write(pcm, 0, pcm.size)
            }
        } catch (_: InterruptedException) {
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }
}
