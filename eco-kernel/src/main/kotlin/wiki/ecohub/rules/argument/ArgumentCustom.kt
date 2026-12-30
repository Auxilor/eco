package wiki.ecohub.rules.argument

import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.math.evaluateExpressionOrNull
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.ui.placeholder.PlaceholderContext

/**
 * An argument that runs a custom argument from `arguments`, keyed `custom_<id>` in config.
 *
 * Every key in the argument's section is added as a placeholder, evaluated as an expression
 * when it contains operators.
 *
 * @param customID The ID of the custom argument to run.
 */
class ArgumentCustom(private val customID: String) : EffectArgument<CustomEffectArgument?>("custom_$customID") {
    private fun DispatchedTrigger.addCustomPlaceholders(element: ConfigurableElement) {
        val argSection = element.config.getSubsection(id)
        val context = element.config.toPlaceholderContext(data)
        for (key in argSection.getKeys(true)) {
            this.addPlaceholder(NamedValue(identifier = key, value = argSection.getString(key).evaluateIfExpression(context)))
        }
    }

    private fun String.evaluateIfExpression(context: PlaceholderContext): String {
        if (this.replace(PLACEHOLDER, "").none { it in EXPRESSION_OPERATORS }) {
            return this
        }

        return evaluateExpressionOrNull(this, context)?.toNiceString() ?: this
    }

    private companion object {
        private const val EXPRESSION_OPERATORS = "+-*/%^()<>=!&|"

        private val PLACEHOLDER = Regex("%[^% ]+%")
    }

    override fun isMet(
        element: ConfigurableElement,
        trigger: DispatchedTrigger,
        compileData: CustomEffectArgument?
    ): Boolean {
        compileData ?: return false

        trigger.addCustomPlaceholders(element)

        for (config in compileData.conditionConfigsToInject) {
            config.addInjectablePlaceholder(trigger.placeholders)
        }

        return compileData.metConditions.areMetAndTrigger(trigger)
    }


    override fun ifMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: CustomEffectArgument?) {
        trigger.addCustomPlaceholders(element)

        compileData?.ifMet?.trigger(trigger)
    }

    override fun ifNotMet(
        element: ConfigurableElement,
        trigger: DispatchedTrigger,
        compileData: CustomEffectArgument?
    ) {
        trigger.addCustomPlaceholders(element)

        compileData?.ifNotMet?.trigger(trigger)
    }

    override fun makeCompileData(config: Config, context: ViolationContext): CustomEffectArgument? = CustomEffectArguments[customID]
}
