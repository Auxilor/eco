package wiki.ecohub.rules.argument

import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.trigger.DispatchedTrigger

/**
 * The `chance` argument.
 *
 * Met when a random roll from 0 to 100 is at or below `chance`.
 */
object ArgumentChance : EffectArgument<NoCompileData>("chance") {
    override fun isMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData): Boolean = NumberUtils.randFloat(min = 0.0, max = 100.0) <= element.config.getDoubleFromExpression("chance", trigger.data)
}
