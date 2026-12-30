package wiki.ecohub.rules.condition

import wiki.ecohub.rules.DisabledComponents
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ConfigWarning
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.section.separatorAmbivalent
import wiki.ecohub.core.registry.AliasedRegistry
import wiki.ecohub.core.stdlib.deprecationMessage
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.effect.Effects

/**
 * The registry of conditions, which also compiles condition configs.
 */
object Conditions : AliasedRegistry<Condition<*>>() {
    /**
     * Get a condition by [id].
     *
     * This will enable the condition.
     */
    override fun get(id: String): Condition<*>? {
        return super[id]?.apply {
            enable()
        }
    }

    /**
     * Compile a list of [configs] into a ConditionList in a given [context].
     */
    fun compile(configs: Collection<Config>, context: ViolationContext): ConditionList =
        ConditionList(configs.mapNotNull { compile(it, context) })

    /**
     * Compile a [cfg] into a ConditionBlock in a given [context].
     */
    fun compile(cfg: Config, context: ViolationContext): ConditionBlock<*>? {
        val config = cfg.separatorAmbivalent()

        val conditionID = config.getString("id")
        val condition = get(conditionID)

        if (condition == null) {
            context.log(
                ConfigViolation(
                    param = "id",
                    message = DisabledComponents.message(kind = "Condition", id = conditionID) ?: "Invalid condition ID specified!"
                )
            )
            return null
        }

        if (condition.deprecationMessage != null) {
            context.log(
                ConfigWarning(
                    param = "id",
                    message = "Condition ${condition.id} is deprecated: ${condition.deprecationMessage.orEmpty()}. It will be removed in the future."
                )
            )
        }

        val notMetEffects = Effects.compileChain(
            config.getSubsections("not-met-effects"),
            context.with("not-met-effects")
        )

        return makeBlock(condition, notMetEffects, config.getSubsection("args"), context.with("args"))
    }

    private fun <T> makeBlock(
        condition: Condition<T>,
        notMetEffects: Chain?,
        config: Config,
        context: ViolationContext
    ): ConditionBlock<T>? {
        if (!condition.checkConfig(config, context)) {
            return null
        }

        val compileData = condition.makeCompileData(config, context)

        return ConditionBlock(
            condition,
            config,
            compileData,
            notMetEffects,
            notMetLines = config.getStrings("not-met-lines"),
            forceShowNotMet = config.getBool("show-not-met"),
            isInverted = config.getBool("inverse")
        )
    }
}
