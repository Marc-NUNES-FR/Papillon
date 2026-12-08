package fr.marcnunes.islandtest.scenarios

import android.content.Context
import fr.marcnunes.islandtest.Scenario
import java.util.Locale

/**
 * Session vocale / enregistrement (style Dictaphone) : chronomètre + état,
 * pause / reprise / arrêt propre.
 */
class VoiceSessionScenario(context: Context) : Scenario(context, "🎙 Enregistrement") {
    override val sessionId: String? = "voice"


    override val tickIntervalMs: Long = 1_000L
    override val pausable: Boolean = true

    private var elapsedSeconds = 0

    override fun onStart() {
        push("🎙 Enregistrement", "00:00 · micro actif")
    }

    override fun onTick(currentTick: Int) {
        elapsedSeconds++
        push("🎙 Enregistrement", "${format(elapsedSeconds)} · micro actif")
    }

    override fun onPause() {
        push("🎙 En pause", "${format(elapsedSeconds)} · reprendre dans l'app", 3_000L)
    }

    override fun onResume() {
        push("🎙 Enregistrement", "${format(elapsedSeconds)} · reprise", 3_000L)
    }

    override fun onStop() {
        push("⏹ Enregistré", "Durée ${format(elapsedSeconds)}", 3_000L)
    }

    private fun format(seconds: Int): String =
        String.format(Locale.FRANCE, "%02d:%02d", seconds / 60, seconds % 60)
}
