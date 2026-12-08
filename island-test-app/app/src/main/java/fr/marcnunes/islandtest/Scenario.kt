package fr.marcnunes.islandtest

import android.content.Context
import android.os.Handler
import android.os.Looper
import fr.marcnunes.islandtest.api.IslandApi

/**
 * Scénario de test pilotant l'Island via des broadcasts périodiques.
 *
 * Chaque scénario pousse sur une session nommée ([sessionId]) : l'îlot est
 * mis à jour en place à chaque tick, sans voler le focus si l'utilisateur
 * regarde une autre session (navigable au swipe gauche/droite).
 */
abstract class Scenario(
    protected val context: Context,
    val name: String
) {
    private val handler = Handler(Looper.getMainLooper())

    var isRunning = false
        private set
    var isPaused = false
        private set

    protected var tick = 0
        private set

    /** Intervalle entre deux mises à jour de l'Island. */
    protected open val tickIntervalMs: Long = 2_000L

    /** Durée d'affichage de chaque mise à jour. */
    protected open val pushDurationMs: Long = tickIntervalMs + 3_000

    /** Indique si le scénario supporte Pause / Reprendre. */
    open val pausable: Boolean = false

    /** Session API nommée : les ticks mettent à jour le même îlot en place. */
    protected open val sessionId: String? = null

    /** Actions supplémentaires exposées dans le panneau de contrôle. */
    open val actions: List<Pair<String, () -> Unit>> = emptyList()

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (!isRunning || isPaused) return
            tick++
            onTick(tick)
            handler.postDelayed(this, tickIntervalMs)
        }
    }

    fun start() {
        if (isRunning) return
        isRunning = true
        isPaused = false
        tick = 0
        onStart()
        if (isRunning) {
            handler.postDelayed(tickRunnable, tickIntervalMs)
        }
    }

    fun pause() {
        if (!isRunning || isPaused) return
        isPaused = true
        handler.removeCallbacks(tickRunnable)
        onPause()
    }

    fun resume() {
        if (!isRunning || !isPaused) return
        isPaused = false
        onResume()
        handler.postDelayed(tickRunnable, tickIntervalMs)
    }

    /**
     * Arrête le scénario et, si un message final est fourni, affiche une
     * dernière Island pour signaler la fin propre de l'activité.
     */
    fun stop(finalTitle: String? = null, finalText: String? = null) {
        if (!isRunning) return
        isRunning = false
        isPaused = false
        handler.removeCallbacks(tickRunnable)
        onStop()
        if (finalTitle != null || finalText != null) {
            push(finalTitle ?: "", finalText ?: "", 3_000L)
        }
    }

    protected fun push(
        title: String,
        text: String,
        durationMs: Long = pushDurationMs,
        progress: Int = -1,
        expandedTitle: String? = null,
        expandedText: String? = null,
        actions: List<String> = emptyList(),
        elements: List<IslandApi.ElementSpec> = emptyList()
    ): Boolean =
        IslandApi.show(
            context,
            title,
            text,
            durationMs,
            progress,
            sessionId,
            expandedTitle = expandedTitle,
            expandedText = expandedText,
            actions = actions,
            elements = elements
        )

    protected abstract fun onStart()

    protected abstract fun onTick(tick: Int)

    protected open fun onPause() = Unit

    protected open fun onResume() = Unit

    protected open fun onStop() = Unit
}
