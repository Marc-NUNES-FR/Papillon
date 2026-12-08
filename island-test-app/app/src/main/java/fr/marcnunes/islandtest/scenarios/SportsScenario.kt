package fr.marcnunes.islandtest.scenarios

import android.content.BroadcastReceiver
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import fr.marcnunes.islandtest.Scenario
import fr.marcnunes.islandtest.api.IslandApi

/**
 * Score sportif en direct (style Apple Sports) : score concis + minute dans
 * la pilule, dernier fait de jeu, événement marquant déclenchable (But !),
 * bascule de contenu lors d'un point.
 *
 * Vue étendue (API v2) : score détaillé, dernier fait de jeu, boutons
 * « ⚽ But » (égalisation immédiate) et « 🏁 Fin du match », éléments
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
    private var minute = 68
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
        minute++
        if (minute >= 90) {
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

    private fun pushState(highlight: String? = null) {
        push(
            title = "⚽ OL $scoreHome - $scoreAway PSG",
            text = "$minute' · ${highlight ?: lastPlay}",
            expandedTitle = "⚽ OL — PSG · Ligue 1, en direct",
            expandedText = "Score : $scoreHome - $scoreAway ($minute')\n" +
                "Dernier fait de jeu : ${highlight ?: lastPlay}",
            actions = listOf("⚽ But", "🏁 Fin du match"),
            elements = listOf(
                IslandApi.ElementSpec(IslandApi.IslandShape.CIRCLE, 0xFF1D4ED8.toInt(), 14f),
                IslandApi.ElementSpec(IslandApi.IslandShape.RECTANGLE, 0xFFFFFFFF.toInt(), 34f, 8f),
                IslandApi.ElementSpec(IslandApi.IslandShape.CIRCLE, 0xFFDC2626.toInt(), 14f),
                IslandApi.ElementSpec(IslandApi.IslandShape.STAR, 0xFFFFC107.toInt(), 18f)
            )
        )
    }
}
