package wiki.ecohub.ui.placeholder.custom

import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.math.evaluateExpressionOrNull
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.RegistrablePlaceholder
import wiki.ecohub.ui.text.formatEco

/**
 * A placeholder defined in a placeholders.yml.
 *
 * @property id The placeholder ID.
 */
abstract class CustomPlaceholder(
    override val id: String
) : KRegistrable {
    /**
     * The placeholder registered for this custom placeholder.
     */
    abstract val placeholder: RegistrablePlaceholder

    /**
     * Evaluate a value as a math expression, or format it as text if it is not one.
     *
     * @param expression The value.
     * @param ctx The placeholder context.
     * @return The result.
     */
    protected fun parseValue(expression: String, ctx: PlaceholderContext): String {
        val asNumber = evaluateExpressionOrNull(
            expression,
            ctx
        )

        return asNumber?.toNiceString() ?: expression.formatEco(ctx)
    }

    override fun onRegister() {
        placeholder.register()
    }
}
