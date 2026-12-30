package wiki.ecohub.rules.argument

import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.registry.Registry

/**
 * The registry of built-in arguments.
 *
 * Keys starting with `custom_` compile to an [ArgumentCustom] instead of a registry lookup.
 * A `price` that is not a section belongs to the effect itself, like `set_worth`'s.
 */
object EffectArguments : Registry<EffectArgument<*>>() {
    /**
     * Compile a [config] into an EffectArgumentList a given [context].
     */
    fun compile(config: Config, context: ViolationContext): EffectArgumentList =
        EffectArgumentList(config.getKeys(false).mapNotNull { compileBlock(it, config, context) })

    private fun compileBlock(key: String, config: Config, context: ViolationContext): EffectArgumentBlock<*>? {
        if (key.startsWith("custom_")) {
            return makeBlock(ArgumentCustom(key.removePrefix("custom_")), config.getSubsection(key), context.with(key))
        }

        return get(key)
            ?.takeUnless { it === ArgumentPrice && config.getSubsectionOrNull(key) == null }
            ?.let { makeBlock(it, config, context) }
    }

    private fun <T> makeBlock(
        argument: EffectArgument<T>,
        config: Config,
        context: ViolationContext
    ): EffectArgumentBlock<T>? {
        if (!argument.checkConfig(config, context)) {
            return null
        }

        val compileData = argument.makeCompileData(config, context)
        return EffectArgumentBlock(argument, config, compileData)
    }

    init {
        register(ArgumentChainArgs)
        register(ArgumentChance)
        register(ArgumentCooldown)
        register(ArgumentCost)
        register(ArgumentEvery)
        register(ArgumentPointCost)
        register(ArgumentPrice)
        register(ArgumentRequire)
        register(ArgumentUseLimit)
    }
}
