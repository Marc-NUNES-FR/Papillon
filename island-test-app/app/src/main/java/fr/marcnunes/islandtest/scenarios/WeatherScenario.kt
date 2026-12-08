package fr.marcnunes.islandtest.scenarios

import android.content.Context
import fr.marcnunes.islandtest.Scenario

/**
 * Alerte météo ponctuelle (style CARROT Weather) : apparition automatique
 * d'une alerte temporaire qui disparaît d'elle-même via `duration_ms` —
 * aucun nettoyage manuel nécessaire côté API.
 */
class WeatherScenario(context: Context) : Scenario(context, "🌧 Alerte météo") {

    override val tickIntervalMs: Long = 1_000L

    override fun onStart() {
        push("🌧 Pluie dans 12 min", "45 min de précipitations · prends un parapluie", 8_000L)
    }

    override fun onTick(currentTick: Int) {
        stop()
    }
}
