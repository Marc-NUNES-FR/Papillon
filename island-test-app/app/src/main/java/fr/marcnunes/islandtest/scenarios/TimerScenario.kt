package fr.marcnunes.islandtest.scenarios

import android.content.Context
import fr.marcnunes.islandtest.Scenario
import java.util.Locale

/**
 * Minuteur (style Horloge) : décompte temps réel dans la pilule, ajouts de
 * minute, état final "Terminé" et fermeture automatique.
 */
class TimerScenario(context: Context) : Scenario(context, "⏱ Minuteur") {
    override val sessionId: String? = "timer"


    override val tickIntervalMs: Long = 1_000L
    override val pausable: Boolean = true

    private var remainingSeconds = 20

    override val actions: List<Pair<String, () -> Unit>> = listOf(
        "+1 min" to { addMinute() }
    )

    override fun onStart() {
        push("⏱ Minuteur Thé", "${format(remainingSeconds)} restant")
    }

    override fun onTick(currentTick: Int) {
        remainingSeconds--
        if (remainingSeconds <= 0) {
            stop("✅ Terminé", "Le minuteur Thé est écoulé")
            return
        }
        push("⏱ Minuteur Thé", "${format(remainingSeconds)} restant")
    }

    override fun onPause() {
        push("⏱ Minuteur en pause", "${format(remainingSeconds)} restant", 3_000L)
    }

    override fun onResume() {
        push("⏱ Minuteur Thé", "${format(remainingSeconds)} restant", 3_000L)
    }

    private fun addMinute() {
        if (!isRunning) return
        remainingSeconds += 60
        push("⏱ Minuteur +1 min", "${format(remainingSeconds)} restant", 3_000L)
    }

    private fun format(seconds: Int): String =
        String.format(Locale.FRANCE, "%02d:%02d", seconds / 60, seconds % 60)
}
