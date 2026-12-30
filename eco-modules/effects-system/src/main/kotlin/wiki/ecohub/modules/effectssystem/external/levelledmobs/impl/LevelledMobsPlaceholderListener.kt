package wiki.ecohub.modules.effectssystem.external.levelledmobs.impl

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.data.pdc.getPersistentData
import wiki.ecohub.rules.trigger.TriggerDispatchEvent

/**
 * Adds the `victim_level` placeholder to dispatched triggers.
 */
object LevelledMobsPlaceholderListener : Listener {
    private val key = namespacedKeyOf(namespace = "levelledmobs", key = "level")

    /**
     * Adds the victim's LevelledMobs level, or 0 if it has none, as `victim_level`.
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: TriggerDispatchEvent) {
        val victim = event.trigger.data.victim ?: return
        val level = victim.getPersistentData(key.toString(), Int::class) ?: 0

        event.trigger.addPlaceholder(
            NamedValue(
                "victim_level",
                level
            )
        )
    }
}
