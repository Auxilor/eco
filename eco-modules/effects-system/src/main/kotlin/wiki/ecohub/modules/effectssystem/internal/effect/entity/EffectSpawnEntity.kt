package wiki.ecohub.modules.effectssystem.internal.effect.entity

import org.bukkit.entity.Tameable
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.lookup.TestableEntity
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Spawns an entity at the trigger location.
 *
 * Reads `entity` and `owner`.
 */
object EffectSpawnEntity : Effect<TestableEntity>("spawn_entity") {
    override val description = "Spawns an entity at the trigger location."
    override val categories = setOf("entity")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "entity",
            message = "You must specify the mob to spawn!",
            description = "The entity type to spawn at the trigger location.",
            type = ArgType.ENTITY
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: TestableEntity): Boolean {
        val location = data.location ?: return false
        val spawned = compileData.spawn(location)

        if (config.getBool("owner") && spawned is Tameable) {
            spawned.owner = data.player
        }

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): TestableEntity = Entities.lookup(config.getString("entity"))
}
