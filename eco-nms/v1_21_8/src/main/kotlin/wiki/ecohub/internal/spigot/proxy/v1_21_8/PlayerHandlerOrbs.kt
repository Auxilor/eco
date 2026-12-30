package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.EntitySpawnReason
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.ExperienceOrb

/**
 * A new, unspawned experience orb in [level].
 */
fun newExperienceOrb(level: ServerLevel): ExperienceOrb? = EntityType.EXPERIENCE_ORB.create(level, EntitySpawnReason.COMMAND)
