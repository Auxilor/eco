package wiki.ecohub.modules.lookupsystems.entity

import io.lumine.mythic.bukkit.MythicBukkit
import org.bukkit.NamespacedKey
import wiki.ecohub.game.entity.CustomEntity
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.provider.content.CustomEntitiesProvider

/**
 * Custom entity provider for MythicMobs.
 *
 * Registers every MythicMobs mob as `mythicmobs:<id>`, matched and spawned by its internal name.
 */
class CustomEntitiesMythicMobs : CustomEntitiesProvider {
    override fun registerAllEntities() {
        val mobManager = MythicBukkit.inst().mobManager
        val api = MythicBukkit.inst().apiHelper

        for (id in mobManager.mobNames) {
            val key = NamespacedKey.fromString("mythicmobs:${id.lowercase()}")
            key ?: continue
            @LookupKey("mythicmobs:<id>", name = "MythicMobs")
            CustomEntity(
                key,
                { element ->
                    api.getMythicMobInstance(element)?.run { type?.internalName }.equals(id, ignoreCase = true)
                },
                {
                    api.spawnMythicMob(id, it)
                }
            ).register()
        }
    }
}
