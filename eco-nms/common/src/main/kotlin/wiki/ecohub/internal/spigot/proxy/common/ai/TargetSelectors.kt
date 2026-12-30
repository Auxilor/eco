package wiki.ecohub.internal.spigot.proxy.common.ai

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.targeting.TargetingConditions

/**
 * A target selector for goals and targeting conditions. Overridden on versions where the selector
 * does not take the level.
 */
fun targetSelector(test: (LivingEntity) -> Boolean) = TargetingConditions.Selector { entity, _ -> test(entity) }
