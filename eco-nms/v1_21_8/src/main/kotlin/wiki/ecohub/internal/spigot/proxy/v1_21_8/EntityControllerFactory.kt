package wiki.ecohub.internal.spigot.proxy.v1_21_8

import org.bukkit.entity.Mob
import wiki.ecohub.core.nms.entity.EntityControllerFactoryProxy
import wiki.ecohub.game.entity.ai.EntityController
import wiki.ecohub.internal.spigot.proxy.v1_21_8.entity.EcoEntityController

/**
 * This version's [EntityControllerFactoryProxy], creating [EcoEntityController]s.
 */
class EntityControllerFactory : EntityControllerFactoryProxy {
    override fun <T : Mob> createEntityController(entity: T): EntityController<T> = EcoEntityController(entity)
}
