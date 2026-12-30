package wiki.ecohub.rules.argument

import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.core.registry.Compiled
import wiki.ecohub.rules.trigger.DispatchedTrigger

/**
 * A single argument config block.
 */
class EffectArgumentBlock<T>(
    /**
     * The argument.
     */
    val argument: EffectArgument<T>,
    override val config: Config,
    override val compileData: T
) : Compiled<T> {
    /**
     * Check if the argument is met.
     *
     * @param element The element.
     * @param trigger The trigger.
     * @return If met.
     */
    fun isMet(
        element: ConfigurableElement,
        trigger: DispatchedTrigger
    ) = argument.isMet(element, trigger, this.compileData)

    /**
     * Run the argument's met behaviour.
     *
     * @param element The element.
     * @param trigger The trigger.
     */
    fun ifMet(
        element: ConfigurableElement,
        trigger: DispatchedTrigger
    ) {
        argument.ifMet(element, trigger, this.compileData)
    }

    /**
     * Run the argument's not-met behaviour.
     *
     * @param element The element.
     * @param trigger The trigger.
     */
    fun ifNotMet(
        element: ConfigurableElement,
        trigger: DispatchedTrigger
    ) {
        argument.ifNotMet(element, trigger, this.compileData)
    }
}
