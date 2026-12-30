package wiki.ecohub.modules.effectssystem.internal.filter.entity

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.lookup.TestableEntity
import wiki.ecohub.game.entity.typeKey
import wiki.ecohub.rules.filter.EnumNames
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.hasEnumName

/**
 * Matches when the victim entity type is in the given list.
 *
 * Registered as the `entities` filter; its value is read from the `entities` key.
 */
object FilterEntities : Filter<Collection<TestableEntity>, List<String>>("entities") {
    override val description = "Matches when the victim entity type is in the given list."
    override val categories = setOf("entity")
    override val valueType = ArgType.ENTITY_LIST
    override val additionalInfo = listOf("Passes automatically when no victim is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): List<String> = EnumNames(config.getStrings(key))

    override fun isMet(data: TriggerData, value: List<String>, compileData: Collection<TestableEntity>): Boolean {
        val victim = data.victim ?: return true

        return value.hasEnumName(victim.typeKey.substringAfter(':'))
                || compileData.any { it.matches(victim) }
    }

    override fun makeCompileData(
        config: Config,
        context: ViolationContext,
        values: List<String>
    ): Collection<TestableEntity> = values.map { Entities.lookup(it) }
}
