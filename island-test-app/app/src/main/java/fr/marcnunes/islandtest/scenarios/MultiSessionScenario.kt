package fr.marcnunes.islandtest.scenarios

import android.content.Context
import fr.marcnunes.islandtest.Scenario

/**
 * Stress test multi-sessions : lance simultanément trois scénarios aux
 * rythmes différents (navigation 2 s, minuteur 1 s, téléchargement 0,5 s)
 * pour observer la rotation rapide des affichages, puis tout nettoyer d'un
 * coup.
 *
 * Limitation API : Andronomic Island ne gère pas de mode Minimal / cyclage
 * entre sessions côté API — chaque broadcast crée son propre affichage.
 * Ce scénario sert précisément à vérifier comment l'overlay encaisse des
 * émissions rapprochées puis un nettoyage global.
 */
class MultiSessionScenario(context: Context) : Scenario(context, "🔀 Multi-sessions") {

    private val navigation = NavigationScenario(context, initialRemainingMeters = 1_400)
    private val timer = TimerScenario(context)
    private val download = DownloadScenario(context)

    private val children = listOf(navigation, timer, download)

    override val tickIntervalMs: Long = 4_000L

    override fun onStart() {
        children.forEach { it.start() }
        push("🔀 3 sessions lancées", "Navigation + Minuteur + Téléchargement", 4_000L)
    }

    override fun onTick(currentTick: Int) {
        val active = children.count { it.isRunning }
        if (active == 0) {
            stop()
            return
        }
        if (currentTick % 3 == 0) {
            push("🔀 Multi-sessions", "$active scénario(s) actif(s)", 3_000L)
        }
    }

    override fun onStop() {
        children.forEach { it.stop() }
        push("🧹 Sessions fermées", "Toutes les Islands de test ont été nettoyées", 3_000L)
    }
}
