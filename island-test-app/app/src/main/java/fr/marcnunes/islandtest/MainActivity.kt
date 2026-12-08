package fr.marcnunes.islandtest

import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import fr.marcnunes.islandtest.api.IslandApi

class MainActivity : AppCompatActivity() {

    private lateinit var manager: ScenarioManager
    private lateinit var rowsLayout: LinearLayout
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        manager = ScenarioManager(this)
        rowsLayout = findViewById(R.id.rows)
        statusText = findViewById(R.id.status)

        refreshStatus()

        if (!IslandApi.isIslandInstalled(this)) {
            Toast.makeText(this, R.string.toast_island_missing, Toast.LENGTH_LONG).show()
        }

        findViewById<Button>(R.id.stop_all).setOnClickListener {
            manager.stopAll()
            refreshStatus()
            Toast.makeText(this, R.string.toast_all_stopped, Toast.LENGTH_SHORT).show()
        }

        manager.scenarios.forEach { buildRow(it) }
    }

    private fun buildRow(scenario: Scenario) {
        val nameView = TextView(this).apply {
            text = scenario.name
            textSize = 17f
            setPadding(0, dp(20), 0, dp(6))
        }
        rowsLayout.addView(nameView)

        val buttonsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.FILL_HORIZONTAL
        }
        rowsLayout.addView(buttonsRow)

        fun addButton(label: String, onClick: () -> Unit) {
            val button = Button(this).apply {
                text = label
                isAllCaps = false
                setOnClickListener { onClick() }
            }
            buttonsRow.addView(
                button,
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginEnd = dp(8)
                }
            )
        }

        addButton(getString(R.string.action_start)) {
            scenario.start()
            refreshStatus()
        }

        if (scenario.pausable) {
            addButton(getString(R.string.action_pause)) { scenario.pause() }
            addButton(getString(R.string.action_resume)) { scenario.resume() }
        }

        scenario.actions.forEach { (label, action) ->
            addButton(label) { action(); refreshStatus() }
        }

        addButton(getString(R.string.action_stop)) {
            scenario.stop()
            refreshStatus()
        }
    }

    private fun refreshStatus() {
        statusText.text = when {
            !IslandApi.isIslandInstalled(this) -> getString(R.string.status_island_missing)
            manager.activeCount == 0 -> getString(R.string.status_ready)
            else -> resources.getQuantityString(
                R.plurals.status_active,
                manager.activeCount,
                manager.activeCount
            )
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
