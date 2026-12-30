package wiki.ecohub.rules.argument

import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.core.registry.Compilable
import wiki.ecohub.rules.effect.RunOrder
import wiki.ecohub.rules.trigger.DispatchedTrigger

/**
 * An argument that gates whether an element runs, such as a cost, chance or cooldown.
 *
 * @param T The compile data type.
 * @property id The argument ID, as used in the `args` section.
 */
open class EffectArgument<T> protected constructor(
    override val id: String
) : Compilable<T>() {
    /**
     * The run order.
     */
    open val runOrder = RunOrder.NORMAL

    /**
     * Check if the argument is met.
     *
     * @param element The element.
     * @param trigger The trigger.
     * @param compileData The compile data.
     * @return If met.
     */
    open fun isMet(
        element: ConfigurableElement,
        trigger: DispatchedTrigger,
        compileData: T
    ) = true

    /**
     * If the argument is met, this will run.
     *
     * @param element The element.
     * @param trigger The trigger.
     * @param compileData The compile data.
     */
    open fun ifMet(
        element: ConfigurableElement,
        trigger: DispatchedTrigger,
        compileData: T
    ) {
    }

    /**
     * If the argument is not met, this will run.
     *
     * @param element The element.
     * @param trigger The trigger.
     * @param compileData The compile data.
     */
    open fun ifNotMet(
        element: ConfigurableElement,
        trigger: DispatchedTrigger,
        compileData: T
    ) {
    }
}
