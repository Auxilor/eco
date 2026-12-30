package wiki.ecohub.modules.effectssystem.external.mythicmobs

import io.lumine.mythic.bukkit.MythicBukkit
import org.bukkit.entity.Entity
import wiki.ecohub.provider.DisabledIntegrations

/**
 * If this entity is a MythicMobs mob. False when MythicMobs is disabled.
 */
internal fun Entity.isMythicMob(): Boolean =
    DisabledIntegrations.isEnabled("MythicMobs") && MythicBukkit.inst().mobManager.isMythicMob(this)
