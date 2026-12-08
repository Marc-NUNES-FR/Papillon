package fr.marcnunes.islandtest.scenarios

import android.content.BroadcastReceiver
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import fr.marcnunes.islandtest.Scenario
import fr.marcnunes.islandtest.api.IslandApi

/**
 * Suivi de vol en direct, style Apple : aéroports de départ et d'arrivée,
 * compagnie, horaires, porte, distance restante et barre de progression du vol.
 *
 * Vue étendue (API v2) : bouton « 🛬 Atterrir » (démo) avec retour broadcast,
 * éléments décoratifs figurant la trajectoire. Swipe ⬇️ / ⬆️ pour basculer.
 */
class FlightScenario(context: Context) : Scenario(context, "✈️ Vol") {
    override val sessionId: String? = "flight"

    private var progress = 8
    private var kmRemaining = 2_580
    private var actionReceiver: BroadcastReceiver? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    override val tickIntervalMs: Long = 3_000L

    override fun onStart() {
        registerActionListener()
        pushState()
    }

    override fun onTick(currentTick: Int) {
        progress = (progress + 3).coerceAtMost(100)
        kmRemaining = (2_800 * (100 - progress) / 100).coerceAtLeast(0)
        if (progress >= 100) {
            land()
            return
        }
        pushState()
    }

    override fun onStop() {
        unregisterActionListener()
    }

    private fun registerActionListener() {
        if (actionReceiver != null) return
        actionReceiver = IslandApi.registerActionListener(context) { index, _ ->
            mainHandler.post {
                if (index == 0) land()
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

    private fun land() {
        if (!isRunning) return
        stop("🛬 Atterri à IAH", "AeroWay 602 · Terminal C · 16:55")
    }

    private fun pushState() {
        push(
            title = "✈️ SFO → IAH",
            text = "En vol · ${progress}%",
            progress = progress,
            expandedTitle = "✈️ SFO → IAH · AeroWay 602",
            expandedText = "Décollage 11:04 · Porte C12\nAtterrissage 16:55 · Terminal C\n" +
                "$kmRemaining km restants",
            actions = listOf("🛬 Atterrir"),
            elements = listOf(
                IslandApi.ElementSpec(IslandApi.IslandShape.CIRCLE, 0xFF0A84FF.toInt(), 12f),
                IslandApi.ElementSpec(IslandApi.IslandShape.RECTANGLE, 0xFF5E5CE6.toInt(), 44f, 6f),
                IslandApi.ElementSpec(IslandApi.IslandShape.CIRCLE, 0xFF30D158.toInt(), 12f)
            )
        )
    }
}
