package wiki.ecohub.rules.holder

import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.core.stdlib.mapToPlaceholders
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.copy
import wiki.ecohub.ui.placeholder.type.StaticPlaceholder
import wiki.ecohub.ui.text.StringUtils
import wiki.ecohub.ui.text.formatEco
import java.util.concurrent.ConcurrentHashMap

/**
 * A [config] that uses a provided [holder] as a source of placeholders.
 *
 * This allows for item placeholders to be used in config values. The holder's placeholders are
 * kept here rather than on the shared [config], so effects that keep this config and read it later
 * always see their own holder's values.
 */
private class ProvidedHolderConfig(
    private val config: Config,
    private val holder: ProvidedHolder
) : Config {
    private val injections = ConcurrentHashMap<String, InjectablePlaceholder>()

    private fun wrap(child: Config): Config =
        ProvidedHolderConfig(child, holder).apply { addInjectablePlaceholder(this@ProvidedHolderConfig.injections.values.toMutableList()) }

    override fun getDoubleFromExpression(path: String, context: PlaceholderContext): Double {
        return NumberUtils.evaluateExpression(
            this.getString(path),
            context.withInjectableContext(this).copy(item = holder.getProvider())
        )
    }

    override fun getFormattedStringOrNull(path: String, context: PlaceholderContext): String? {
        val string = this.getStringOrNull(path) ?: return null
        return string.formatEco(context.withInjectableContext(this).copy(item = holder.getProvider()))
    }

    override fun getFormattedStringsOrNull(path: String, context: PlaceholderContext): List<String>? {
        val strings = this.getStringsOrNull(path) ?: return null
        return strings.formatEco(context.withInjectableContext(this).copy(item = holder.getProvider()))
    }

    override fun clone(): Config = wrap(config.clone())

    override fun toPlaintext(): String = config.toPlaintext()

    override fun has(path: String): Boolean = config.has(path)

    override fun getKeys(deep: Boolean): List<String> = config.getKeys(deep)

    override fun get(path: String): Any? = config[path]

    override fun set(path: String, obj: Any?) = config.set(path, obj)

    override fun getSubsectionOrNull(path: String): Config? = config.getSubsectionOrNull(path)?.let { wrap(it) }

    override fun getIntOrNull(path: String): Int? = config.getIntOrNull(path)

    override fun getIntsOrNull(path: String): List<Int>? = config.getIntsOrNull(path)

    override fun getBoolOrNull(path: String): Boolean? = config.getBoolOrNull(path)

    override fun getBoolsOrNull(path: String): List<Boolean>? = config.getBoolsOrNull(path)

    override fun getStringOrNull(path: String, format: Boolean, option: StringUtils.FormatOption): String? =
        config.getStringOrNull(path, format, option)

    override fun getStringsOrNull(
        path: String, format: Boolean, option: StringUtils.FormatOption
    ): List<String>? = config.getStringsOrNull(path, format, option)

    override fun getDoubleOrNull(path: String): Double? = config.getDoubleOrNull(path)

    override fun getDoublesOrNull(path: String): List<Double>? = config.getDoublesOrNull(path)

    override fun getSubsectionsOrNull(path: String): List<Config>? =
        config.getSubsectionsOrNull(path)?.map { wrap(it) }

    override fun getType(): ConfigType = config.getType()

    override fun injectPlaceholders(vararg placeholders: InjectablePlaceholder) =
        addInjectablePlaceholder(placeholders.toMutableList())

    override fun injectPlaceholders(vararg placeholders: StaticPlaceholder) =
        addInjectablePlaceholder(placeholders.toMutableList<InjectablePlaceholder>())

    override fun addInjectablePlaceholder(placeholders: Iterable<InjectablePlaceholder>) {
        for (placeholder in placeholders) {
            injections[placeholder.getPatternString()] = placeholder
        }
    }

    override fun getPlaceholderInjections(): List<InjectablePlaceholder> {
        val base = config.getPlaceholderInjections()

        if (injections.isEmpty()) {
            return base
        }

        return base.filter { !injections.containsKey(it.getPatternString()) } + injections.values
    }

    override fun clearInjectedPlaceholders() =
        injections.clear()
}

/**
 * Wrap this config so it resolves the placeholders of a provided holder for a dispatcher.
 *
 * Uses the dispatcher's cached holder placeholders when it is tracked.
 *
 * @param providedHolder The provided holder.
 * @param dispatcher The dispatcher.
 * @return The wrapped config.
 */
fun Config.applyHolder(providedHolder: ProvidedHolder, dispatcher: Dispatcher<*>): Config =
    ProvidedHolderConfig(this, providedHolder).apply {
        addInjectablePlaceholder(
            HolderReads.cachedPlaceholders(dispatcher, providedHolder.holder)
                ?: providedHolder.generatePlaceholders(dispatcher).mapToPlaceholders()
        )
    }
