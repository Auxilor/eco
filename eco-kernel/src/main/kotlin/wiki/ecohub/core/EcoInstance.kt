package wiki.ecohub.core

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.trigger.DispatchedTriggerFactory
import wiki.ecohub.ui.display.actionbar.PersistentActionBarService
import wiki.ecohub.ui.display.experiencebar.ExperienceBarService

/**
 * The eco plugin instance, set by the plugin on construction.
 */
lateinit var plugin: EcoPlugin

/**
 * Whether eco has finished its first load, set by the plugin.
 */
@Volatile
var hasLoaded = false

/**
 * Prevents identical triggers from being dispatched more than once in the same tick.
 */
val dispatchedTriggerFactory by lazy { DispatchedTriggerFactory(plugin) }

/**
 * The persistent action bars shown to players.
 */
val persistentActionBars by lazy { PersistentActionBarService(plugin.logger) }

/**
 * What every player's experience bar shows.
 */
val experienceBars by lazy { ExperienceBarService(plugin.logger) }

/**
 * Run a runnable when the plugin is enabled.
 */
fun runWhenEnabled(runnable: () -> Unit) {
    if (hasLoaded) {
        runnable()
    } else {
        plugin.onCreateTasks(runnable)
    }
}
