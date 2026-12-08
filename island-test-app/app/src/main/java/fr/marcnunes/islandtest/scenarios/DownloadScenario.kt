package fr.marcnunes.islandtest.scenarios

import android.content.Context
import fr.marcnunes.islandtest.Scenario
import java.util.Locale

/**
 * Téléchargement (style Safari / AirDrop) : progression continue 0 -> 100 %,
 * pause / reprise, fin propre. Exerce la barre de progression de l'API
 * (extra `progress`) et les mises à jour fluides en place (500 ms).
 */
class DownloadScenario(context: Context) : Scenario(context, "⬇️ Téléchargement") {
    override val sessionId: String? = "download"


    override val tickIntervalMs: Long = 500L
    override val pausable: Boolean = true

    private var percent = 0

    override fun onStart() {
        push("⬇️ rapport-annual.pdf", "0 % · démarrage…", progress = 0)
    }

    override fun onTick(currentTick: Int) {
        percent += 1
        if (percent >= 100) {
            stop("✅ Téléchargement terminé", "rapport-annual.pdf · 18,4 Mo")
            return
        }
        val speed = String.format(Locale.FRANCE, "%.1f", 2.4 - percent / 100.0)
        push("⬇️ rapport-annual.pdf", "$percent % · $speed Mo/s", progress = percent)
    }

    override fun onPause() {
        push("⏸ Téléchargement en pause", "$percent %", 3_000L)
    }

    override fun onResume() {
        push("▶️ Téléchargement repris", "$percent %", 3_000L)
    }
}
