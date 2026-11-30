package id.bict.juragancupang.data

import id.bict.juragancupang.domain.model.GameState
import id.bict.juragancupang.domain.sim.GameSimulation
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class SaveRepository(private val saveDir: File) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    private val saveFile = File(saveDir, "betta_tycoon_v1_save.json")
    private val tmpFile = File(saveDir, "betta_tycoon_v1_save.json.tmp")
    private val bakFile = File(saveDir, "betta_tycoon_v1_save.json.bak")

    fun load(): GameState? {
        val candidates = listOf(saveFile, bakFile)
        for (file in candidates) {
            if (!file.exists()) continue
            try {
                val raw = file.readText(Charsets.UTF_8)
                if (raw.isBlank()) continue
                val decoded = json.decodeFromString<GameState>(raw)
                return GameSimulation.ensureStateSchema(decoded)
            } catch (_: Exception) {
            }
        }
        return null
    }

    fun save(state: GameState) {
        try {
            state.lastSavedAt = System.currentTimeMillis()
            writeSerialized(json.encodeToString(state))
        } catch (_: Exception) {
        }
    }

    fun writeSerialized(serialized: String) {
        try {
            if (!saveDir.exists()) saveDir.mkdirs()
            tmpFile.writeText(serialized, Charsets.UTF_8)
            if (saveFile.exists()) {
                saveFile.copyTo(bakFile, overwrite = true)
            }
            if (!tmpFile.renameTo(saveFile)) {
                saveFile.writeText(serialized, Charsets.UTF_8)
                tmpFile.delete()
            }
        } catch (_: Exception) {
        }
    }

    fun clear() {
        runCatching { saveFile.delete() }
        runCatching { bakFile.delete() }
        runCatching { tmpFile.delete() }
    }
}
