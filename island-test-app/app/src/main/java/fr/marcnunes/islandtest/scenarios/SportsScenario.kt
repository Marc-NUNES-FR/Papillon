package fr.marcnunes.islandtest.scenarios

import android.content.BroadcastReceiver
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import fr.marcnunes.islandtest.Scenario
import fr.marcnunes.islandtest.api.IslandApi

/**
 * Score sportif en direct, style Apple Sports : score compact avec abréviations
 * d'équipes et chrono qui tourne, vue étendue avec noms complets, stade,
 * dernier fait de jeu et événement marquant déclenchable (But !).
 *
 * Vue étendue (API v2) : boutons « ⚽ But » et « 🏁 Fin du match », éléments
 * décoratifs aux couleurs des deux équipes. Swipe ⬇️ / ⬆️ pour basculer.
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
    private var matchSeconds = 38 * 60 + 52
    private var lastPlay = latestPlays.first()
    private var actionReceiver: BroadcastReceiver? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    override val tickIntervalMs: Long = 2_000L

    override val actions: List<Pair<String, () -> Unit>> = listOf(
        "⚽ But !" to { celebrateGoal() }
    )

    override fun onStart() {
        registerActionListener()
        pushState()
    }

    override fun onTick(currentTick: Int) {
        matchSeconds += 2
        if (matchSeconds >= 90 * 60) {
            stop("🏁 Match terminé", "Score final $scoreHome - $scoreAway")
            return
        }
        lastPlay = latestPlays[currentTick % latestPlays.size]
        pushState()
    }

    override fun onStop() {
        unregisterActionListener()
    }

    private fun registerActionListener() {
        if (actionReceiver != null) return
        actionReceiver = IslandApi.registerActionListener(context) { index, _ ->
            mainHandler.post {
                when (index) {
                    0 -> celebrateGoal()
                    1 -> stop("🏁 Match terminé", "Score final $scoreHome - $scoreAway")
                }
            }
        }
    }

    private fun unregisterActionListener() {
        actionReceiver?.let {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.unregisterReceiver(it)
                } else {
                    @Suppress("DEPRECATION")
                    context.unregisterReceiver(it)
                }
            }
            actionReceiver = null
        }
    }

    private fun celebrateGoal() {
        if (!isRunning) return
        scoreHome++
        pushState(highlight = "BUT de LOUISON ! ÉGALISATION")
    }

    private fun clock(): String {
        val m = matchSeconds / 60
        val s = matchSeconds % 60
        return "%d:%02d".format(m, s)
    }

    private fun pushState(highlight: String? = null) {
        push(
            title = "⚽ CIN $scoreHome - $scoreAway NYC",
            text = "${clock()} · ${highlight ?: lastPlay}",
            expandedTitle = "⚽ FC Cincinnati — New York City FC",
            expandedText = "MLS · TQL Stadium\nScore : $scoreHome - $scoreAway · ${clock()}\n" +
                "${highlight ?: lastPlay}",
            actions = listOf("⚽ But", "🏁 Fin du match"),
            elements = listOf(
                IslandApi.ElementSpec(IslandApi.IslandShape.CIRCLE, 0xFFFE5000.toInt(), 14f),
                IslandApi.ElementSpec(IslandApi.IslandShape.CIRCLE, 0xFF003DA5.toInt(), 14f),
                IslandApi.ElementSpec(IslandApi.IslandShape.CIRCLE, 0xFF6CACE4.toInt(), 14f),
                IslandApi.ElementSpec(IslandApi.IslandShape.CIRCLE, 0xFF11294B.toInt(), 14f)
            )
        )
    }
}
