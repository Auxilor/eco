package wiki.ecohub.internal.spigot.proxy.v1_21_11

import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation
import net.minecraft.world.entity.ai.navigation.PathNavigation
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation
import net.minecraft.world.entity.monster.spider.Spider
import org.bukkit.craftbukkit.entity.CraftLivingEntity
import org.bukkit.entity.LivingEntity
import wiki.ecohub.core.nms.entity.SpiderClimbingProxy
import java.lang.reflect.Field

/**
 * This version's [SpiderClimbingProxy], stopping spiders from climbing walls.
 */
class SpiderClimbing : SpiderClimbingProxy {
    override fun disableWallPathing(entity: LivingEntity) {
        val spider = (entity as CraftLivingEntity).handle as? Spider ?: return

        if (spider.navigation !is WallClimberNavigation) {
            return
        }

        spider.navigation.stop()
        navigationField.set(spider, GroundPathNavigation(spider, spider.level()))
    }

    override fun stopClimbing(entity: LivingEntity) {
        ((entity as CraftLivingEntity).handle as? Spider)?.isClimbing = false
    }

    /**
     * Reflective access to the mob navigation field.
     */
    companion object {
        private val navigationField: Field = Mob::class.java.declaredFields
            .first { it.type == PathNavigation::class.java }
            .apply { isAccessible = true }
    }
}
