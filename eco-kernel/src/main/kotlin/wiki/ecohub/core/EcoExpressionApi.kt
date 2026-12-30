package wiki.ecohub.core

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.math.expression.ExpressionEnvironment
import wiki.ecohub.ui.placeholder.PlaceholderContext

/**
 * Evaluates expressions and placeholders.
 */
interface EcoExpressionApi {
    /**
     * Evaluate an expression.
     *
     * @param expression The expression.
     * @param context    The context.
     * @return The value of the expression, or null if invalid.
     */
    fun evaluate(expression: String, context: PlaceholderContext): Double?

    /**
     * Create a builder for a new expression environment.
     *
     * Use this to compile an expression once and evaluate it many times over varying numeric
     * inputs, without routing through the placeholder pipeline.
     *
     * @return The builder.
     */
    fun createExpressionEnvironment(): ExpressionEnvironment.Builder

    /**
     * Translate placeholders in a string.
     *
     * @param text    The text.
     * @param context The context.
     * @return The translated text.
     */
    fun translatePlaceholders(text: String, context: PlaceholderContext): String

    /**
     * Evaluate the math and progress bar expressions in a string, leaving placeholders outside
     * them untranslated.
     *
     * @param text    The text.
     * @param context The context.
     * @return The text with its expressions evaluated.
     */
    fun translateExpressions(text: String, context: PlaceholderContext): String

    /**
     * Get the value of a placeholder.
     *
     * @param plugin  The plugin that owns the placeholder.
     * @param args    The placeholder arguments.
     * @param context The context.
     * @return The value, or null if invalid.
     */
    fun getPlaceholderValue(
        plugin: EcoPlugin?,
        args: String,
        context: PlaceholderContext
    ): String?
}
