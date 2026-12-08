package fr.marcnunes.islandtest.scenarios

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import fr.marcnunes.islandtest.Scenario
import fr.marcnunes.islandtest.api.IslandApi

/**
 * Livraison / commande (style Uber Eats) : transitions d'états successifs
 * (Acceptée -> En préparation -> En approche -> Livrée) avec mise à jour
 * visible à chaque étape.
 *
 * Démontre la vue étendue de l'API v2 : titre/texte détaillés, boutons
 * d'action (« Avancer », « Terminer ») avec retour broadcast, et éléments
 * décoratifs (rond, rectangle, étoile). Swipe ⬇️ sur l'îlot compact pour
 * ouvrir la vue étendue, ⬆️ pour revenir. Le scénario se met en attente sur
 * « En approche » : la grande île reste affichée pour tester les boutons.
 */
class DeliveryScenario(context: Context) : Scenario(context, "📦 Livraison") {
    override val sessionId: String? = "delivery"


    private val phases = listOf(
        "Acceptée" to "Le restaurant prépare votre commande",
        "En préparation" to "2 articles · prêt dans ~4 min",
        "En approche" to "Le livreur arrive · 400 m restants",
        "Livrée" to "Bonne dégustation !"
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
        val (status, detail) = phases[phaseIndex]
        val title = if (status == "Livrée") "✅ Livrée" else "📦 $status"
        val finished = status == "Livrée"
        push(
            title = title,
            text = detail,
            expandedTitle = "Commande Uber Eats",
            expandedText = "Statut : $status\n$detail",
            actions = if (finished) emptyList() else listOf("Avancer", "Terminer"),
            elements = listOf(
                IslandApi.ElementSpec(IslandApi.IslandShape.CIRCLE, 0xFF4CAF50.toInt(), 14f),
                IslandApi.ElementSpec(IslandApi.IslandShape.RECTANGLE, 0xFF2196F3.toInt(), 40f, 10f),
                IslandApi.ElementSpec(IslandApi.IslandShape.STAR, 0xFFFFC107.toInt(), 18f)
            )
        )
        if (finished) {
            stop()
        }
    }
}
