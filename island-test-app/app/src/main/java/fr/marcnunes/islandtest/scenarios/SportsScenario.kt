package fr.marcnunes.islandtest.scenarios

import android.content.Context
import fr.marcnunes.islandtest.Scenario

/**
 * Score sportif en direct (style Apple Sports) : score concis + minute dans
 * la pilule, dernier fait de jeu, événement marquant déclenchable (But !),
 * bascule de contenu lors d'un point.
 */
class SportsScenario(context: Context) : Scenario(context, "⚽ Score live") {
    override val sessionId: String? = "sports"


    private val latestPlays = listOf(
        "Frappe de LOUISON captée",
        "Corner obtenu",
        "Occasion de TRESSE",
        "Tacle de MERCIER"
    )

    private var scoreHome = 1
    private var scoreAway = 2
    private var minute = 68

    override val tickIntervalMs: Long = 2_000L

    override val actions: List<Pair<String, () -> Unit>> = listOf(
        "⚽ But !" to { celebrateGoal() }
    )

    override fun onStart() {
        push("⚽ OL 1 - 2 PSG", "$minute' · live")
    }

    override fun onTick(currentTick: Int) {
        minute++
        if (minute >= 90) {
            stop("🏁 Match terminé", "Score final $scoreHome - $scoreAway")
            return
        }
        val play = latestPlays[currentTick % latestPlays.size]
        push("⚽ $scoreHome - $scoreAway", "$minute' · $play")
    }

    private fun celebrateGoal() {
        if (!isRunning) return
        scoreHome++
        push("⚽ BUT ! $scoreHome - $scoreAway", "$minute' · ÉGALISATION !")
    }
}
