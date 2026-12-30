package wiki.ecohub.modules.effectssystem.internal.filter.combat

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.lookup.TestableEntity
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the projectile type matches one of the given entity types.
 *
 * Registered as the `projectiles` filter; its value is read from the `projectiles` key.
 */
object FilterProjectiles : Filter<Collection<TestableEntity>, List<String>>("projectiles") {
    override val description = "Matches when the projectile type matches one of the given entity types."
    override val categories = setOf("combat")
    override val valueType = ArgType.ENTITY_LIST
    override val additionalInfo = listOf("Passes automatically when no projectile is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): List<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: List<String>, compileData: Collection<TestableEntity>): Boolean {
        val projectile = data.projectile ?: return true
        return compileData.any { test -> test.matches(projectile) }
    }

    override fun makeCompileData(
        config: Config,
        context: ViolationContext,
        values: List<String>
    ): Collection<TestableEntity> = values.map { lookup -> Entities.lookup(lookup) }
}
