package wiki.ecohub.modules.effectssystem.internal.trigger.combat

import org.bukkit.event.entity.EntityShootBowEvent
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin.startup.Prerequisite

private const val MAX_SPEED_FORCE = 3f

private val isForceDrawStrength =
    Platform.current.isPaper && Prerequisite.hasVersion(major = 1, minor = 21, patch = 5).isMet

/**
 * How far the bow was drawn, from 0 to 1. The force of a full draw is 1 on Paper 1.21.5+, and 3, the speed of
 * the arrow, on Spigot and older Paper.
 */
internal val EntityShootBowEvent.charge: Float
    get() = if (isForceDrawStrength) this.force else this.force / MAX_SPEED_FORCE
