package wiki.ecohub.game.entity

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Spider
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.world.EntitiesLoadEvent
import wiki.ecohub.core.Eco
import wiki.ecohub.core.nms.entity.SpiderClimbingProxy
import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.data.pdc.hasPersistentData
import wiki.ecohub.data.pdc.setPersistentData

/**
 * Stops spiders from climbing walls, and keeps them stopped across chunk reloads.
 */
object SpiderClimbing : Listener {
    /** The persistent data key marking a spider that cannot climb. */
    val key = NamespacedKeyUtils.createEcoKey("no_climb")

    /**
     * Stop a spider from climbing walls, for as long as it lives. Has no effect if already stopped.
     *
     * @param spider The spider.
     */
    fun disable(spider: LivingEntity) {
        if (spider.hasPersistentData(key.toString())) {
            return
        }

        spider.setPersistentData(key.toString(), Boolean::class, true)
        preventClimbing(spider)
    }

    /**
     * Stop marked spiders from climbing again when they load.
     *
     * @param event The event.
     */
    @EventHandler
    fun handleEntitiesLoad(event: EntitiesLoadEvent) {
        event.entities
            .filterIsInstance<Spider>()
            .filter { it.hasPersistentData(key.toString()) }
            .forEach { preventClimbing(it) }
    }

    private fun preventClimbing(spider: LivingEntity) {
        val plugin = Eco.get().getEcoPlugin()
        val proxy = plugin.getProxy(SpiderClimbingProxy::class.java)

        proxy.disableWallPathing(spider)

        plugin.scheduler.onEntity(spider).runTimer({ task ->
            if (spider.isValid) {
                proxy.stopClimbing(spider)
            } else {
                task.cancel()
            }
        }, 1L, 1L)
    }
}
