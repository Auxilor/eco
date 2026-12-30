package wiki.ecohub.modules.effectssystem.internal.filter.entity

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the victim entity meets all of the given conditions.
 *
 * Registered as the `victim_conditions` filter; its value is read from the `victim_conditions` key.
 */
object FilterVictimConditions : Filter<ConditionList, Collection<Config>>("victim_conditions") {
    override val description = "Matches when the victim entity meets all of the given conditions."
    override val categories = setOf("entity")
    override val valueType = ArgType.ANY
    override val additionalInfo = listOf("Fails (does not pass) when no victim is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<Config> = config.getSubsections(key)

    override fun isMet(data: TriggerData, value: Collection<Config>, compileData: ConditionList): Boolean {
        val victim = data.victim ?: return false

        return compileData.areMet(victim.toDispatcher(), data.holder)
    }

    override fun makeCompileData(config: Config, context: ViolationContext, values: Collection<Config>): ConditionList = Conditions.compile(values, context.with("victim conditions"))
}
