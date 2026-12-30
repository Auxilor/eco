package wiki.ecohub.provider.gameplay

import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.provider.ExternalProvider
import wiki.ecohub.rules.argument.EffectArgument
import wiki.ecohub.rules.argument.EffectArguments
import wiki.ecohub.rules.DisabledComponents
import wiki.ecohub.rules.RequiresModule
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.Mutators
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.Triggers
import wiki.ecohub.rules.trigger.placeholder.TriggerPlaceholder
import wiki.ecohub.rules.trigger.placeholder.TriggerPlaceholders

/**
 * An integration that adds to the effects system.
 *
 * Everything returned is registered into its registry when this provider loads.
 */
interface EffectsSystemProvider : ExternalProvider {
    /**
     * Get the effects to register.
     *
     * @return The effects.
     */
    fun getEffects(): List<Effect<*>> = emptyList()

    /**
     * Get the effect arguments to register.
     *
     * @return The effect arguments.
     */
    fun getEffectArguments(): List<EffectArgument<*>> = emptyList()

    /**
     * Get the triggers to register.
     *
     * @return The triggers.
     */
    fun getTriggers(): List<Trigger> = emptyList()

    /**
     * Get the filters to register.
     *
     * @return The filters.
     */
    fun getFilters(): List<Filter<*, *>> = emptyList()

    /**
     * Get the conditions to register.
     *
     * @return The conditions.
     */
    fun getConditions(): List<Condition<*>> = emptyList()

    /**
     * Get the mutators to register.
     *
     * @return The mutators.
     */
    fun getMutators(): List<Mutator<*>> = emptyList()

    /**
     * Get the trigger placeholders to register.
     *
     * @return The trigger placeholders.
     */
    fun getTriggerPlaceholders(): List<TriggerPlaceholder> = emptyList()

    /**
     * Registers everything this provider returns into its registry, leaving out what needs a
     * module that is not running (see [RequiresModule]). What needs a module that stops later is
     * taken back out when it stops.
     */
    override fun onLoad(plugin: BaseEcoPlugin) {
        val disabled = LinkedHashMap<String, MutableList<String>>()

        DisabledComponents.registerEnabled(getEffects(), disabled, register = { Effects.register(it) }, unregister = { Effects.remove(it) })
        DisabledComponents.registerEnabled(getEffectArguments(), disabled, register = { EffectArguments.register(it) }, unregister = { EffectArguments.remove(it) })
        DisabledComponents.registerEnabled(getTriggers(), disabled, register = { Triggers.register(it) }, unregister = { Triggers.remove(it) })
        DisabledComponents.registerEnabled(getFilters(), disabled, register = { Filters.register(it) }, unregister = { Filters.remove(it) })
        DisabledComponents.registerEnabled(getConditions(), disabled, register = { Conditions.register(it) }, unregister = { Conditions.remove(it) })
        DisabledComponents.registerEnabled(getMutators(), disabled, register = { Mutators.register(it) }, unregister = { Mutators.remove(it) })
        DisabledComponents.registerEnabled(getTriggerPlaceholders(), disabled, register = { TriggerPlaceholders.register(it) }, unregister = { TriggerPlaceholders.remove(it) })

        DisabledComponents.logDisabled(plugin, disabled)
    }
}
