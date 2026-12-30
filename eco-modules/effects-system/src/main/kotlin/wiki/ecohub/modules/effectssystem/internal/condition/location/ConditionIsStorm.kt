package wiki.ecohub.modules.effectssystem.internal.condition.location

import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.weather.WeatherChangeEvent
import wiki.ecohub.config.Config
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.updateEffects

/**
 * Passes when the world is experiencing a storm.
 *
 * Registered as the `is_storm` condition.
 */
object ConditionIsStorm: Condition<NoCompileData>("is_storm") {
    override val description = "Passes when the world is experiencing a storm."
    override val categories = setOf("world")
    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val location = dispatcher.location ?: return false
        return location.world.hasStorm()
    }

    /**
     * Re-evaluates effects for every entity in the world when its weather changes.
     *
     * On Folia only online players in that world are updated.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: WeatherChangeEvent) {
        val world = event.world
        val entities = if (Platform.current.isFolia) {
            Bukkit.getServer().onlinePlayers.filter { it.world.name == world.name }
        } else {
            world.entities
        }

        for (entity in entities) {
            entity.toDispatcher().updateEffects()
        }
    }
}
