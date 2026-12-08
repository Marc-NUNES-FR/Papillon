package fr.marcnunes.islandtest.scenarios

import android.content.BroadcastReceiver
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import fr.marcnunes.islandtest.Scenario
import fr.marcnunes.islandtest.api.IslandApi
import java.util.Locale

/**
 * Minuteur de préparation, style minuteur café Apple : décompte temps réel,
 * barre de progression qui se remplit, contrôles Pause / Reprendre / Arrêter
 * directement sur la grande île, état final « Café prêt » et fermeture propre.
 *
 * Vue étendue (API v2) : boutons avec retour broadcast. Swipe ⬇️ / ⬆️.
 */
class TimerScenario(context: Context) : Scenario(context, "☕ Espresso") {
    override val sessionId: String? = "timer"

    private var totalPlanned = 20
    private var remainingSeconds = 20
    private var actionReceiver: BroadcastReceiver? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    override val tickIntervalMs: Long = 1_000L
    override val pausable: Boolean = true

    override val actions: List<Pair<String, () -> Unit>> = listOf(
        "+1 min" to { addMinute() }
    )

    override fun onStart() {
        registerActionListener()
        pushState()
    }

    override fun onTick(currentTick: Int) {
        remainingSeconds--
        if (remainingSeconds <= 0) {
            stop("✅ Café prêt", "Votre Espresso est prêt")
            return
        }
        pushState()
    }

    override fun onPause() {
        pushState(paused = true, durationMs = 60_000L)
    }

    override fun onResume() {
        pushState(durationMs = 3_000L)
    }

    override fun onStop() {
        unregisterActionListener()
    }

    private fun registerActionListener() {
        if (actionReceiver != null) return
        actionReceiver = IslandApi.registerActionListener(context) { index, _ ->
            mainHandler.post {
                when (index) {
                    0 -> if (isRunning) pause()
                    1 -> if (isRunning) resume()
                    2 -> if (isRunning) stop("⏹ Minuteur arrêté", "Il restait ${format(remainingSeconds)}")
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

    private fun addMinute() {
        if (!isRunning) return
        remainingSeconds += 60
        totalPlanned += 60
        pushState(durationMs = 3_000L)
    }

    private fun pushState(paused: Boolean = false, durationMs: Long = tickIntervalMs + 3_000) {
        val elapsed = (totalPlanned - remainingSeconds).coerceAtLeast(0)
        val progress = elapsed * 100 / totalPlanned
        push(
            title = "☕ Espresso",
            text = when {
                paused -> "⏸ ${format(remainingSeconds)} restant"
                else -> "${format(elapsed)} / ${format(totalPlanned)}"
            },
            durationMs = durationMs,
            progress = progress.coerceIn(0, 100),
            expandedTitle = "☕ Espresso",
            expandedText = when {
                paused -> "Minuteur en pause\n${format(remainingSeconds)} restant"
                else -> "Extraction en cours\n${format(remainingSeconds)} restant"
            },
            actions = listOf("⏸ Pause", "▶️ Reprendre", "⏹ Arrêter"),
            elements = listOf(
                IslandApi.ElementSpec(IslandApi.IslandShape.CIRCLE, 0xFFFF9F0A.toInt(), 16f)
            )
        )
    }

    private fun format(seconds: Int): String =
        String.format(Locale.FRANCE, "%02d:%02d", seconds / 60, seconds % 60)
}
