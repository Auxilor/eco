package wiki.ecohub.modules.effectssystem.internal.filter.entity

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.data.pdc.getPersistentData
import wiki.ecohub.game.entity.isFromMobSpawner
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the victim was (or was not) spawned by a mob spawner.
 *
 * Registered as the `from_spawner` filter; its value is read from the `from_spawner` key.
 */
object FilterFromSpawner : Filter<NoCompileData, Boolean>("from_spawner") {
    override val description = "Matches when the victim was (or was not) spawned by a mob spawner."
    override val categories = setOf("entity")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf("Passes automatically when no victim is present in the trigger data.")

    private const val fromSpawnerKey = "ecomobs:from_spawner"

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val victim = data.victim ?: return true

        val isFromSpawner = victim.getPersistentData(fromSpawnerKey, Byte::class) != null
            || Platform.current.isPaper && victim.isFromMobSpawner

        return value == isFromSpawner
    }
}
