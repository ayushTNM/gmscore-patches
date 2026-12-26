package io.github.ayushtnm.microg.core

import org.w3c.dom.Document

internal const val INFO_CATEGORY = "android.intent.category.INFO"

/**
 * Takes the only launcher entry off the home screen and the app list. The activity itself stays, so other apps can still open it.
 *
 * Android 10 and later show a replacement icon for an app that has a launcher entry in its manifest and disables it. An app
 * without one gets none, so the entry has to go from the manifest.
 *
 * The entry becomes an INFO entry, as in MicroG RE without its icon. Launchers don't list that one, but Android starts it from
 * Open on the app info page.
 */
internal fun hideLauncherIcon(manifest: Document) {
    val launcher = manifest.allElements().filter { it.tagName == "activity" || it.tagName == "activity-alias" }.filter(::isLauncher).singleOrNull()
    val categories =
        launcher?.childElements("intent-filter").orEmpty().flatMap { it.childElements("category") }
            .filter { it.attributeOrNull("android:name") == LAUNCHER_CATEGORY }
    require(categories.size == 1) { "Expected one launcher entry" }
    categories.single().setAttribute("android:name", INFO_CATEGORY)
}
