package wiki.ecohub.ui.placeholder

import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.LibreforgeDeprecations
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.provider.ExternalPlaceholderService
import wiki.ecohub.ui.text.StringUtils
import java.time.Duration

/*

A lot of methods here are centered around minimising calls to getPlaceholderInjections,
which tends to be slow for things like configs. This was optimised with ListViewOfCollection,
but it's still best to minimise the memory overhead.

 */

/**
 * Translates placeholders and math expressions in text.
 *
 * @param progressBarCharacter The character a progress bar is drawn with.
 * @param progressBarBars The number of characters in a progress bar.
 * @param progressBarCompleteFormat The format of the complete part of a progress bar.
 * @param progressBarInProgressFormat The format of the bar at the progress point.
 * @param progressBarIncompleteFormat The format of the incomplete part of a progress bar.
 */
class PlaceholderParser(
    private val progressBarCharacter: Char = '|',
    private val progressBarBars: Int = 10,
    private val progressBarCompleteFormat: String = "&a",
    private val progressBarInProgressFormat: String = "&a",
    private val progressBarIncompleteFormat: String = "&7"
) {
    private val placeholderRegex = Regex("%([^% ]+)%")
    private val prettyMathExpressionRegex = Regex("\\{\\^\\{(.+?)}}")
    private val mathExpressionRegex = Regex("\\{\\{(.+?)}}")
    private val progressBarExpressionRegex = Regex("\\{#\\{(.+?)}}")

    private val placeholderLookupCache = EcoCache.builder<PlaceholderLookup, Placeholder?>()
        .expireAfterWrite(Duration.ofSeconds(1))
        .build()

    /**
     * Translate every placeholder in text, using the injections of the context.
     *
     * @param text The text.
     * @param context The placeholder context.
     * @return The translated text.
     */
    fun translatePlacholders(text: String, context: PlaceholderContext): String = translatePlacholders(text, context, context.injectableContext.getPlaceholderInjections())

    // Implementation notes:
    // - `processed = injections.fold(processed) { acc, injection ->`: Why am I doing injections at the start, and again at the end?
    //
    //   Additional players let you use something like victim as a player to parse in relation to,
    //   for example doing %victim_player_health%, which would parse the health of the victim.
    //
    //   However, something like the effects system will also inject %victim_max_health%, which is unrelated
    //   to additional players, and instead holds a constant value. So, eco saw this, smartly thought
    //   "ah, it's an additional player, let's parse it", and then tried to parse %max_health% with
    //   relation to the victim, which resolved to zero. So, we have to parse statics and player statics
    //   that might include a prefix first, then additional players, then player statics with the support
    //   of additional players.
    //
    //   This was a massive headache and took so many reports before I clocked what was going on.
    //
    //   Oh well, at least it's fixed now.
    // - `if (context.additionalPlayers.isNotEmpty())`: Prevent running 2 scans if there are no additional players.
    private fun translatePlacholders(
        text: String,
        context: PlaceholderContext,
        injections: Collection<InjectablePlaceholder>,
        translateEcoPlaceholders: Boolean = true
    ): String {
        var processed = translateExpressions(text, context)

        processed = injections.fold(processed) { acc, injection ->
            injection.tryTranslateQuickly(acc, context)
        }

        if (context.additionalPlayers.isNotEmpty()) {
            val found = PlaceholderManager.findPlaceholdersIn(text)
            for (additionalPlayer in context.additionalPlayers) {
                val prefix = "%${additionalPlayer.identifier}_"
                processed = found.fold(processed) { acc, placeholder ->
                    if (placeholder.startsWith(prefix)) {
                        val newPlaceholder = "%${StringUtils.removePrefix(placeholder, prefix)}"
                        val translation = translatePlacholders(
                            newPlaceholder,
                            context.copyWithPlayer(additionalPlayer.player),
                            injections
                        )
                        acc.replace(oldValue = placeholder, newValue = translation)
                    } else {
                        acc
                    }
                }
            }
        }

        if (translateEcoPlaceholders) {
            processed = translateEcoPlaceholdersIn(processed, context, injections)
        }

        processed = ExternalPlaceholderService.getImmutableProviders().fold(processed) { acc, integration ->
            if (context.player == null) integration.translateKeepingEmpty(acc) else integration.translate(acc, context.player)
        }

        return injections.fold(processed) { acc, injection ->
            injection.tryTranslateQuickly(acc, context)
        }
    }

    // Implementation notes:
    // - `if ('{' in processed)`: Only evaluate math expressions if there might be any
    //   Checking { as a char is faster than checking a string sequence,
    //   even if it might lead to false positives.
    // - `processed = progressBarExpressionRegex.replace(processed) { matchResul...`: Evaluate progress bar expressions; the expression must evaluate to a
    //   percentage between 0 and 100, e.g. {#{%eco_item_progress_example%}}
    /**
     * Evaluate the expressions in text.
     *
     * Handles `{^{...}}` pretty math, `{{...}}` math and `{#{...}}` progress bars, where a progress bar expression is a percentage from 0 to 100.
     *
     * Without a player, an expression with a placeholder that has no value is left as it is, so it can still be evaluated once the player is known.
     *
     * @param text The text.
     * @param context The placeholder context.
     * @return The text with every expression replaced by its result.
     */
    fun translateExpressions(text: String, context: PlaceholderContext): String {
        var processed = text

        if ('{' in processed) {
            if ('^' in processed) {
                processed = prettyMathExpressionRegex.replaceEvaluable(processed, context) { expression ->
                    evaluateExpression(expression, context).toNiceString()
                }
            }

            processed = mathExpressionRegex.replaceEvaluable(processed, context) { expression ->
                val result: Double = evaluateExpression(expression, context)
                result.toString()
            }

            if ('#' in processed) {
                processed = progressBarExpressionRegex.replaceEvaluable(processed, context) { expression ->
                    val percentage = evaluateExpression(expression, context)
                    val progress = (percentage / 100.0).coerceIn(minimumValue = 0.0, maximumValue = 1.0)
                    StringUtils.createProgressBar(
                        character = progressBarCharacter,
                        bars = progressBarBars,
                        progress,
                        completeFormat = progressBarCompleteFormat,
                        inProgressFormat = progressBarInProgressFormat,
                        incompleteFormat = progressBarIncompleteFormat
                    )
                }
            }
        }

        return processed
    }

    private fun Regex.replaceEvaluable(
        text: String,
        context: PlaceholderContext,
        evaluate: (String) -> String
    ): String = replace(text) { matchResult ->
        val expression = matchResult.groupValues[1]

        if (context.player == null && placeholderRegex.containsMatchIn(translatePlacholders(expression, context))) {
            matchResult.value
        } else {
            evaluate(expression)
        }
    }

    /**
     * Implementation notes:
     * - `val injections = if (plugin == null) context.injectableContext.getPlac...`: Only scan for injections if plugin is null.
     */
    fun getPlaceholderResult(
        plugin: EcoPlugin?,
        args: String,
        context: PlaceholderContext
    ): String? {
        val injections = if (plugin == null) context.injectableContext.getPlaceholderInjections() else null

        return doGetResult(plugin, args, injections, context)
    }

    // Injections are sent separately here to prevent multiple calls to getPlaceholderInjections
    private fun doGetResult(
        plugin: EcoPlugin?,
        args: String?,
        injections: Collection<InjectablePlaceholder>?,
        context: PlaceholderContext
    ): String? {
        if (args == null) {
            return null
        }

        val lookup = PlaceholderLookup(args, plugin, injections)

        val placeholder = if (injections.isNullOrEmpty()) {
            placeholderLookupCache.get(lookup) { it.findMatchingPlaceholder() }
        } else {
            lookup.findMatchingPlaceholder()
        }

        return placeholder?.getValue(args, context)
    }

    private fun translateEcoPlaceholdersIn(
        text: String,
        context: PlaceholderContext,
        injections: Collection<InjectablePlaceholder>
    ): String {
        val output = StringBuilder()
        var lastAppendPosition = 0

        for (matchResult in placeholderRegex.findAll(text)) {
            val match = matchResult.value
            val placeholder = match.substring(startIndex = 1, endIndex = match.length - 1)

            val injectableResult = doGetResult(null, placeholder, injections, context)

            val underscoreIndex = placeholder.indexOf('_')

            var result: String? = null

            if (injectableResult != null) {
                result = injectableResult
            } else if (underscoreIndex != -1) {
                val plugin = EcoPlugin.getPlugin(placeholder.substring(startIndex = 0, endIndex = underscoreIndex))
                warnIfLegacy(placeholder, underscoreIndex)

                if (plugin != null) {
                    result = doGetResult(plugin, placeholder.substring(underscoreIndex + 1), null, context)
                }
            }

            output.append(text.substring(startIndex = lastAppendPosition, endIndex = matchResult.range.first))

            output.append(result ?: matchResult.value)

            lastAppendPosition = matchResult.range.last + 1
        }

        output.append(text.substring(lastAppendPosition))
        return output.toString()
    }

    /**
     * Parse placeholders in each string, one string at a time.
     *
     * Each string is first tried as a single eco placeholder, then has every placeholder in it translated.
     *
     * Default to slower translation.
     *
     * @param strings The strings.
     * @param context The placeholder context.
     * @return The parsed strings, in the same order.
     */
    fun parseIndividualPlaceholders(strings: Collection<String>, context: PlaceholderContext): Collection<String> {
        val injections = context.injectableContext.getPlaceholderInjections()

        return strings.map { entry ->
            parseIndividualEcoPlaceholder(entry, context, injections)
                ?: translatePlacholders(
                    entry,
                    context,
                    injections,
                    translateEcoPlaceholders = false
                )
        }
    }

    private fun parseIndividualEcoPlaceholder(
        string: String,
        context: PlaceholderContext,
        injections: Collection<InjectablePlaceholder>
    ): String? {
        val placeholder = string.substring(startIndex = 1, endIndex = string.length - 1)

        val injectableResult = doGetResult(null, placeholder, injections, context)

        if (injectableResult != null) {
            return injectableResult
        }

        val underscoreIndex = placeholder.indexOf('_')

        if (underscoreIndex != -1) {
            val plugin = EcoPlugin.getPlugin(placeholder.substring(startIndex = 0, endIndex = underscoreIndex))
            warnIfLegacy(placeholder, underscoreIndex)

            if (plugin != null) {
                return doGetResult(plugin, placeholder.substring(underscoreIndex + 1), null, context)
            }
        }

        return null
    }

    private fun warnIfLegacy(placeholder: String, underscoreIndex: Int) {
        if (placeholder.substring(startIndex = 0, endIndex = underscoreIndex).equals(LibreforgeDeprecations.PLACEHOLDER_PREFIX, ignoreCase = true)) {
            LibreforgeDeprecations.warnPlaceholder(Eco.get().getEcoPlugin().logger, placeholder.substring(underscoreIndex + 1))
        }
    }
}
