package wiki.ecohub.internal.spigot.proxy.v1_21_8

import org.bukkit.Location
import org.bukkit.craftbukkit.CraftWorld
import org.bukkit.entity.Entity
import org.bukkit.entity.Zombie
import wiki.ecohub.core.nms.entity.DummyEntityFactoryProxy
import wiki.ecohub.game.entity.EcoDummyEntity

/**
 * This version's [DummyEntityFactoryProxy], wrapping an unspawned zombie.
 */
class DummyEntityFactory : DummyEntityFactoryProxy {
    override fun createDummyEntity(location: Location): Entity {
        val world = location.world as CraftWorld
        return EcoDummyEntity(world.createEntity(location, Zombie::class.java))
    }
}
