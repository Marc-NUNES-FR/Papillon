package fr.marcnunes.islandtest.api

import android.content.Context
import android.content.Intent

/**
 * Client de l'API Andronomic Island (copie adaptée du module `island-api`
 * de https://github.com/Marc-NUNES-FR/Andonamic-island, PR #1).
 *
 * L'API est un broadcast Android : `SHOW_ISLAND` avec les extras
 * `title`, `text`, `pkg`, `duration_ms` et `progress`.
 */
object IslandApi {

    const val ISLAND_PACKAGE = "fr.marcnunes.andronomicisland"
    const val ACTION_SHOW = "$ISLAND_PACKAGE.action.SHOW_ISLAND"
    const val PERMISSION_SHOW_ISLAND = "$ISLAND_PACKAGE.permission.SHOW_ISLAND"

    const val EXTRA_TITLE = "title"
    const val EXTRA_TEXT = "text"
    const val EXTRA_PACKAGE = "pkg"
    const val EXTRA_DURATION_MS = "duration_ms"
    const val EXTRA_PROGRESS = "progress"

    const val DEFAULT_DURATION_MS = 5_000L
    const val MIN_DURATION_MS = 1_000L
    const val MAX_DURATION_MS = 60_000L

    /**
     * Affiche un contenu dans la pilule de l'Island.
     *
     * @param progress Progression optionnelle (0–100) affichée en barre ; négatif = pas de barre.
     * @return true si le broadcast a bien été envoyé.
     */
    fun show(
        context: Context,
        title: String,
        text: String,
        durationMs: Long = DEFAULT_DURATION_MS,
        progress: Int = -1
    ): Boolean {
        val trimmedTitle = title.trim()
        val trimmedText = text.trim()
        if (trimmedTitle.isEmpty() && trimmedText.isEmpty()) return false

        val intent = Intent(ACTION_SHOW).apply {
            setPackage(ISLAND_PACKAGE)
            putExtra(EXTRA_TITLE, trimmedTitle)
            putExtra(EXTRA_TEXT, trimmedText)
            putExtra(EXTRA_PACKAGE, context.packageName)
            putExtra(EXTRA_DURATION_MS, durationMs.coerceIn(MIN_DURATION_MS, MAX_DURATION_MS))
            if (progress in 0..100) putExtra(EXTRA_PROGRESS, progress)
            addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES)
        }

        return runCatching { context.sendBroadcast(intent) }.isSuccess
    }

    /** Indique si Andronomic Island est installée sur l'appareil. */
    fun isIslandInstalled(context: Context): Boolean = runCatching {
        context.packageManager.getPackageInfo(ISLAND_PACKAGE, 0)
        true
    }.getOrDefault(false)
}
