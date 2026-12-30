package wiki.ecohub.internal.spigot.proxy.common.ai

import net.minecraft.world.entity.LivingEntity
import java.util.function.Predicate

/**
 * A target selector for goals and targeting conditions.
 *
 * 1.21.1 copy: selectors are plain predicates on this version.
 */
fun targetSelector(test: (LivingEntity) -> Boolean) = Predicate<LivingEntity> { test(it) }
