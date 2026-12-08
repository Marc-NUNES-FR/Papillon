package fr.marcnunes.islandtest.scenarios

import android.content.BroadcastReceiver
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import fr.marcnunes.islandtest.Scenario
import fr.marcnunes.islandtest.api.IslandApi

/**
 * Livraison de repas, style Uber Eats : « Commande dans X min » avec décompte,
 * détail de la commande, étapes de progression (préparation / prise en charge /
 * approche / livrée) et barre de progression.
 *
 * Vue étendue (API v2) : boutons « Avancer » et « Terminer » avec retour
 * broadcast. Le scénario se met en attente sur « En approche » pour laisser
 * tester la grande île. Swipe ⬇️ / ⬆️ pour basculer.
 */
class DeliveryScenario(context: Context) : Scenario(context, "📦 Livraison") {
    override val sessionId: String? = "delivery"

    private data class Phase(val status: String, val detail: String, val minutesLeft: Int, val progress: Int)

    private val phases = listOf(
        Phase("Acceptée", "Le restaurant prépare votre commande", 8, 15),
        Phase("En préparation", "1x Salade César · prêt dans ~4 min", 6, 40),
        Phase("En approche", "Le livreur arrive · 400 m restants", 2, 80),
        Phase("Livrée", "Bonne dégustation !", 0, 100)
    )

    private var phaseIndex = -1
    private var actionReceiver: BroadcastReceiver? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    override val tickIntervalMs: Long = 5_000L

    override fun onStart() {
        registerActionListener()
        advance()
    }

    override fun onTick(currentTick: Int) {
        if (phaseIndex < 2) advance()
    }

    override fun onStop() {
        unregisterActionListener()
    }

    private fun registerActionListener() {
        if (actionReceiver != null) return
        actionReceiver = IslandApi.registerActionListener(context) { index, label ->
            mainHandler.post {
                when {
                    label == "Terminer" || index == 1 -> {
                        phaseIndex = phases.lastIndex
                        advance()
                    }
                    index == 0 -> advance()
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

    private fun advance() {
        phaseIndex = (phaseIndex + 1).coerceAtMost(phases.lastIndex)
        val phase = phases[phaseIndex]
        val finished = phaseIndex == phases.lastIndex
        push(
            title = if (finished) "✅ Commande livrée" else "🛵 Commande dans ${phase.minutesLeft} min",
            text = if (finished) "Bonne dégustation !" else "1x Salade César · ${phase.status}",
            progress = phase.progress,
            expandedTitle = "🛵 Commande dans ${phase.minutesLeft} min",
            expandedText = "1x Salade César\nÉtape : ${phase.status}\n${phase.detail}",
            actions = if (finished) emptyList() else listOf("Avancer", "Terminer"),
            elements = listOf(
                IslandApi.ElementSpec(IslandApi.IslandShape.CIRCLE, 0xFF06C167.toInt(), 14f),
                IslandApi.ElementSpec(IslandApi.IslandShape.RECTANGLE, 0xFFFFFFFF.toInt(), 34f, 8f),
                IslandApi.ElementSpec(IslandApi.IslandShape.STAR, 0xFFFFC107.toInt(), 18f)
            )
        )
        if (finished) {
            stop()
        }
    }
}
