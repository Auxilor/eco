package wiki.ecohub.modules.effectssystem.internal.effect.control

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.trigger.TriggerGroupCustom
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import java.util.concurrent.ConcurrentHashMap

/**
 * Dispatches a named custom trigger, which can activate other effect chains listening for that trigger
 * ID.
 *
 * Reads `trigger` and `value`.
 */
object EffectTriggerCustom : Effect<NoCompileData>("trigger_custom") {
    override val description = "Dispatches a named custom trigger, which can activate other effect chains listening for that trigger ID."
    override val categories = setOf("meta")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "trigger",
            message = "You must specify the custom trigger ID!",
            description = "The ID of the custom trigger to dispatch.",
            type = ArgType.STRING
        )
        optional(
            "value",
            description = "An optional value to pass to the dispatched trigger. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "0"
        )
    }

    private val activeDispatches = ThreadLocal.withInitial { ConcurrentHashMap.newKeySet<Int>() }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val trigger = TriggerGroupCustom.create(config.getFormattedString("trigger", data))
        val dispatchData = data.copy(value = config.getDoubleFromExpression("value", data))
        val dispatchKey = trigger.hashCode() shl 5 xor dispatchData.hashCode()
        val active = activeDispatches.get()

        if (!active.add(dispatchKey)) {
            return true
        }

        try {
            trigger.dispatch(data.dispatcher, dispatchData, allowDuplicates = true)
        } finally {
            active.remove(dispatchKey)
        }

        return true
    }
}
