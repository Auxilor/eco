package wiki.ecohub.modules.effectssystem.internal.filter.entity

import org.bukkit.entity.Tameable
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
 * Matches when the victim is a tamed entity of one of the given types.
 *
 * Registered as the `tamed_entity` filter; its value is read from the `tamed_entity` key.
 */
object FilterTamedEntity : Filter<Collection<TestableEntity>, List<String>>("tamed_entity") {
    override val description = "Matches when the victim is a tamed entity of one of the given types."
    override val categories = setOf("entity")
    override val valueType = ArgType.ENTITY_LIST

    override fun getValue(config: Config, data: TriggerData?, key: String): List<String> = EnumNames(config.getStrings(key))

    override fun isMet(data: TriggerData, value: List<String>, compileData: Collection<TestableEntity>): Boolean {
        val victim = data.victim ?: return false

        if (victim !is Tameable || !victim.isTamed) return false

        return value.hasEnumName(victim.typeKey.substringAfter(':'))
                || compileData.any { it.matches(victim) }
    }

    override fun makeCompileData(
        config: Config,
        context: ViolationContext,
        values: List<String>
    ): Collection<TestableEntity> = values.map { Entities.lookup(it) }
}
