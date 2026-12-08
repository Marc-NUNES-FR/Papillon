package fr.marcnunes.islandtest.scenarios

import android.content.Context
import fr.marcnunes.islandtest.Scenario

/**
 * Navigation / itinéraire (style Maps) : prochaine manœuvre + distance
 * condensée dans la pilule, ETA inclus, fin propre à l'arrivée.
 */
class NavigationScenario(
    context: Context,
    initialRemainingMeters: Int = 4_200
) : Scenario(context, "🧭 Navigation") {
    override val sessionId: String? = "nav"

    private val maneuvers = listOf(
        "Tournez à droite",
        "Continuez tout droit",
        "Au rond-point, 2e sortie",
        "Tournez à gauche",
        "Empruntez la sortie"
    )

    private var remainingMeters = initialRemainingMeters

    override fun onStart() {
        push("🧭 ${maneuvers.first()}", "500 m · ${kmLabel()} restants · ETA ${etaLabel()}")
    }

    override fun onTick(currentTick: Int) {
        remainingMeters -= 420
        if (remainingMeters <= 0) {
            stop("🏁 Arrivée", "Vous êtes arrivé à destination")
            return
        }
        val maneuver = maneuvers[(currentTick / 3) % maneuvers.size]
        push("🧭 $maneuver", "500 m · ${kmLabel()} restants · ETA ${etaLabel()}")
    }

    private fun kmLabel(): String =
        String.format(java.util.Locale.FRANCE, "%.1f km", remainingMeters / 1000f)

    private fun etaLabel(): String = "${remainingMeters / 350 + 1} min"
}
