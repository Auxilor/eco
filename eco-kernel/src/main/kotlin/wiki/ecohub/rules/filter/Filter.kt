package wiki.ecohub.rules.filter

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.registry.Compilable
import wiki.ecohub.core.registry.InvalidCompileDataException
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.RunOrder
import wiki.ecohub.rules.trigger.TriggerData
import kotlin.reflect.KClass

/**
 * A filter on trigger data, configured by its ID as a key in the `filters` section.
 *
 * Prefixing the key with `not_` inverts it.
 *
 * @param T The compile data type.
 * @param V The type of the value read from config.
 * @property id The filter ID, used as the config key.
 */
abstract class Filter<T, V>(
    override val id: String
) : Compilable<T>() {
    /**
     * The run order.
     */
    open val runOrder = RunOrder.NORMAL

    /**
     * The type of value this filter reads from config, used for wiki documentation
     * and interactive config builders. Filters do not use arguments blocks —
     * the filter ID is the config key and this field declares what value type it expects.
     */
    open val valueType: ArgType = ArgType.ANY

    /**
     * For filters whose value is the constant(s) of an enum (usually a Bukkit enum such as
     * org.bukkit.event.entity.EntityDamageEvent.DamageCause): the enum the value belongs to.
     * Documentation-only — the wiki links to the enum's JavaDoc rather than listing constants,
     * which drift between Minecraft versions. See ArgumentMeta.Regular.enumClass, the
     * equivalent for arguments blocks.
     */
    open val valueEnumClass: KClass<out Enum<*>>? = null

    /**
     * If [getValue] depends on the trigger data only through placeholders and expressions in the
     * config value at its key, so a value with neither can be read once. True for eco's
     * own filters; filters from other plugins must opt in.
     */
    open val isValueCacheable: Boolean
        get() = this.javaClass.classLoader === Filter::class.java.classLoader

    /**
     * Fetch value from config.
     *
     * [data] is null when generating compile data.
     */
    abstract fun getValue(config: Config, data: TriggerData?, key: String): V

    /**
     * Filter the trigger data.
     *
     * @param data The data.
     * @param config The config.
     * @return The modified data.
     */
    fun isMet(
        data: TriggerData,
        config: FilterBlock<T, V>
    ): Boolean {
        val value = config.valueFor(data)

        return if (config.isInverted) {
            !isMet(data, value, config.compileData)
        } else {
            isMet(data, value, config.compileData)
        }
    }

    /**
     * Filter the trigger data.
     *
     * Return true if allowed, false if not.
     *
     * @param data The data.
     * @param value The value from config.
     * @param compileData The compile data.
     * @return The modified data.
     */
    protected abstract fun isMet(
        data: TriggerData,
        value: V,
        compileData: T
    ): Boolean

    /*

    This really isn't the best way of doing this, but it's probably better
    than duplicating the compilable code, and it helps with compatibility.

    It's not like makeCompileData is ever used in a generic context anyway?
    It's there more as a template, like the rest of Compilable.

     */

    final override fun makeCompileData(config: Config, context: ViolationContext): T {
        throw UnsupportedOperationException("Use makeCompileData(Config, ViolationContext, V) instead!")
    }

    /**
     * @param config The config.
     * @param context The context to log violations for.
     * @param values The value read from the config by [getValue].
     * @return The compile data.
     */
    open fun makeCompileData(config: Config, context: ViolationContext, values: V): T {
        @Suppress("UNCHECKED_CAST")
        return NoCompileData as? T
            ?: throw InvalidCompileDataException(
                "You must override makeCompileData or use NoCompileData as the type!"
            )
    }
}
