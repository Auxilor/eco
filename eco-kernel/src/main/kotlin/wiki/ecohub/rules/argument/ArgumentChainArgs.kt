package wiki.ecohub.rules.argument

import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.ui.placeholder.placeholderContext

/**
 * The `chain_args` argument.
 *
 * Always met. Adds every key in the `chain-args` section as a placeholder on the trigger,
 * both as written and with underscores removed, so a chain can read its inputs.
 */
object ArgumentChainArgs : EffectArgument<NoCompileData>("chain_args") {
    // Misusing arguments a bit here but it's surprisingly clean
    override fun isMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData) = true

    override fun ifMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData) {
        val config = element.config.getSubsection("chain-args")

        for (arg in config.getKeys(false)) {
            trigger.addPlaceholder(
                NamedValue(
                    listOf(arg, arg.replace(oldValue = "_", newValue = "")),
                    config.getFormattedString(arg, placeholderContext(
                        player = trigger.dispatcher.get(),
                    ))
                )
            )
        }
    }
}
