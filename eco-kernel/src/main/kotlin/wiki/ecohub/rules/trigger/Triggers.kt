package wiki.ecohub.rules.trigger

import wiki.ecohub.rules.DisabledComponents
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.registry.AliasedRegistry
import wiki.ecohub.core.registry.Registry
import wiki.ecohub.game.drop.TriggerBlockItemDrop
import wiki.ecohub.game.drop.TriggerCatchFish
import wiki.ecohub.game.drop.TriggerEntityItemDrop
import wiki.ecohub.game.drop.TriggerShear
import wiki.ecohub.rules.mutator.MutatorList

/**
 * The registry of triggers and trigger groups.
 *
 * IDs that start with a group's prefix and an underscore are created by that group.
 */
object Triggers : AliasedRegistry<Trigger>() {
    private val groupRegistry = Registry<TriggerGroup>()

    /**
     * Get a trigger by [id].
     *
     * This will enable the trigger.
     */
    override fun get(id: String): Trigger? {
        return doGet(id)?.apply {
            enable()
        }
    }

    /**
     * Get a trigger by [id] for a config, logging a violation for [param] in [context] if
     * the trigger's [Trigger.option] is not enabled.
     *
     * This will enable the trigger if it can be used.
     */
    fun get(id: String, context: ViolationContext, param: String): Trigger? {
        val trigger = doGet(id)
        if (trigger == null) {
            DisabledComponents.message("Trigger", id)?.let { context.log(ConfigViolation(param, it)) }
            return null
        }
        val option = trigger.option

        if (option != null && !option.isEnabled) {
            context.log(
                ConfigViolation(
                    param,
                    "The $id trigger requires ${option.path} to be set to true in eco's config.yml!"
                )
            )

            return null
        }

        return trigger.apply {
            enable()
        }
    }

    /**
     * If a trigger exists with [id], without enabling it.
     */
    fun exists(id: String): Boolean = doGet(id) != null

    private fun doGet(id: String): Trigger? {
        for (group in groupRegistry.values()) {
            if (id.startsWith("${group.prefix}_")) {
                return group.create(id.removePrefix("${group.prefix}_"))
            }
        }

        return super[id]
    }

    /**
     * Register a trigger. An integration can replace a trigger with the same ID, such as
     * `catch_fish`, after effects started to use it, so the new trigger is enabled in its place.
     */
    override fun register(element: Trigger): Trigger {
        val replaced = super[element.id]?.takeIf { it !== element && it.id == element.id }
        val isInUse = replaced?.isEnabled == true
        replaced?.replace()

        super.register(element)
        element.restore()

        if (isInUse) {
            element.enable()
        }

        return element
    }

    /**
     * Register a new [triggerGroup].
     */
    fun register(triggerGroup: TriggerGroup) {
        groupRegistry.register(triggerGroup)
    }

    /**
     * Get a predicate requiring certain trigger parameters.
     */
    fun withParameters(parameters: Set<TriggerParameter>): (Trigger, MutatorList) -> Boolean {
        return { trigger, mutators ->
            mutators.transform(trigger.parameters.withInherited())
                .withInherited()
                .containsAll(parameters)
        }
    }

    init {
        register(TriggerGroupCustom)
        register(TriggerAltClick)
        register(TriggerBlockItemDrop)
        register(TriggerCatchFish)
        register(TriggerEntityItemDrop)
        register(TriggerLeave)
        register(TriggerShear)
    }
}
