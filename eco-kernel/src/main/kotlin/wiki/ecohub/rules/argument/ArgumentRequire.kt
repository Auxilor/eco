package wiki.ecohub.rules.argument

import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.trigger.DispatchedTrigger

/**
 * The `require` argument.
 *
 * Met when the `require` expression evaluates to 1.
 */
object ArgumentRequire : EffectArgument<NoCompileData>("require") {
    override fun isMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData): Boolean = element.config.getDoubleFromExpression("require", trigger.data) == 1.0
}
