package wiki.ecohub.rules.counter

import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.section.separatorAmbivalent
import wiki.ecohub.rules.argument.EffectArguments
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/**
 * Compiles counters from config.
 */
@Suppress("UNUSED")
object Counters {
    /**
     * Compile a counter from a [cfg] in a [context].
     *
     * Implementation notes:
     * - `val id = if (config.has("trigger")) config.getString("trigger") else c...`: Legacy support for 'id' instead of 'trigger'
     */
    @JvmStatic
    fun compile(
        cfg: Config,
        context: ViolationContext
    ): Counter? {
        val config = cfg.separatorAmbivalent()

        val id = if (config.has("trigger")) config.getString("trigger") else config.getString("id")

        if (!Triggers.exists(id)) {
            context.log(
                ConfigViolation(
                    param = "trigger",
                    message = "Invalid trigger ID specified!"
                )
            )

            return null
        }

        val trigger = Triggers.get(id, context, "trigger") ?: return null

        val conditions = Conditions.compile(
            config.getSubsections("conditions"),
            context.with("conditions")
        )

        val filters = Filters.compile(
            config.getSubsection("filters"),
            context.with("filters")
        )

        val args = config.getSubsection("args")
        val arguments = EffectArguments.compile(
            args,
            context.with("args")
        )

        val multiplierExpression = config.getStringOrNull("multiplier")

        val valueExpression = config.getStringOrNull("value")

        if (multiplierExpression != null && valueExpression != null) {
            context.log(
                ConfigViolation(
                    param = "value",
                    message = "Cannot specify both multiplier and value!"
                )
            )

            return null
        }

        return Counter(
            trigger,
            conditions,
            filters,
            args,
            arguments,
            multiplierExpression,
            valueExpression
        )
    }
}
