package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.ExperienceOrb

/**
 * A new, unspawned experience orb in [level].
 *
 * 1.21.1 copy: entities are created without a spawn reason on this version.
 */
fun newExperienceOrb(level: ServerLevel): ExperienceOrb? = EntityType.EXPERIENCE_ORB.create(level)
