package wiki.ecohub.rules.trigger

import wiki.ecohub.rules.holder.Dispatcher
import java.util.concurrent.ConcurrentHashMap

/**
 * The `custom` trigger group, for triggers dispatched by other effects or plugins.
 */
object TriggerGroupCustom : TriggerGroup("custom") {
    private val registry = ConcurrentHashMap<String, TriggerCustom>()

    /**
     * The values of every custom trigger created so far.
     */
    val knownTriggers: Set<String>
        get() = registry.keys

    override fun create(value: String): TriggerCustom = registry.computeIfAbsent(value) { TriggerCustom(value) }

    /**
     * A custom trigger, with the ID `custom_<id>`.
     *
     * @param id The custom trigger value.
     */
    class TriggerCustom(id: String) : Trigger("custom_$id") {
        override val description = "A custom trigger dispatched manually by other effects or plugins."

        override val categories = setOf("meta")

        override val parameterDescriptions = mapOf(
            TriggerParameter.VICTIM to "The victim entity, if provided by the dispatcher.",
            TriggerParameter.BLOCK to "The block, if provided by the dispatcher.",
            TriggerParameter.LOCATION to "The location, if provided by the dispatcher.",
            TriggerParameter.VELOCITY to "The velocity, if provided by the dispatcher.",
            TriggerParameter.ITEM to "The item, if provided by the dispatcher."
        )

        override val parameters = setOf(
            TriggerParameter.PLAYER,
            TriggerParameter.VICTIM,
            TriggerParameter.BLOCK,
            TriggerParameter.LOCATION,
            TriggerParameter.VELOCITY,
            TriggerParameter.ITEM
        )

        /**
         * Dispatch the trigger.
         *
         * @param dispatcher The dispatcher.
         * @param data The trigger data.
         */
        fun dispatch(dispatcher: Dispatcher<*>, data: TriggerData) {
            super.dispatch(
                dispatcher,
                data,
                null,
                false
            )
        }
    }
}
