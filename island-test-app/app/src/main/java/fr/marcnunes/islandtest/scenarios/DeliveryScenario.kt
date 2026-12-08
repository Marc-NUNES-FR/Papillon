package fr.marcnunes.islandtest.scenarios

import android.content.Context
import fr.marcnunes.islandtest.Scenario

/**
 * Livraison / commande (style Uber Eats) : transitions d'états successifs
 * (Acceptée -> En préparation -> En approche -> Livrée) avec mise à jour
 * visible à chaque étape.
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

    override val tickIntervalMs: Long = 5_000L

    override fun onStart() {
        advance()
    }

    override fun onTick(currentTick: Int) {
        advance()
    }

    private fun advance() {
        phaseIndex = (phaseIndex + 1).coerceAtMost(phases.lastIndex)
        val (status, detail) = phases[phaseIndex]
        val title = if (status == "Livrée") "✅ Livrée" else "📦 $status"
        push(title, detail)
        if (status == "Livrée") {
            stop()
        }
    }
}
