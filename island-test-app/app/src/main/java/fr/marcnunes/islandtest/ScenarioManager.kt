package fr.marcnunes.islandtest

import android.content.Context
import fr.marcnunes.islandtest.scenarios.DeliveryScenario
import fr.marcnunes.islandtest.scenarios.DownloadScenario
import fr.marcnunes.islandtest.scenarios.FlightScenario
import fr.marcnunes.islandtest.scenarios.MultiSessionScenario
import fr.marcnunes.islandtest.scenarios.NavigationScenario
import fr.marcnunes.islandtest.scenarios.SportsScenario
import fr.marcnunes.islandtest.scenarios.TimerScenario
import fr.marcnunes.islandtest.scenarios.VoiceSessionScenario
import fr.marcnunes.islandtest.scenarios.WeatherScenario

class ScenarioManager(context: Context) {

    val scenarios: List<Scenario> = listOf(
        NavigationScenario(context),
        DeliveryScenario(context),
        FlightScenario(context),
        SportsScenario(context),
        DownloadScenario(context),
        VoiceSessionScenario(context),
        WeatherScenario(context),
        TimerScenario(context),
        MultiSessionScenario(context)
    )

    val activeCount: Int
        get() = scenarios.count { it.isRunning }

    fun stopAll() {
        scenarios.forEach { it.stop() }
    }
}
