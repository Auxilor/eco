package wiki.ecohub.rules.mutator

import wiki.ecohub.rules.DisabledComponents
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.registry.AliasedRegistry

/**
 * The registry of mutators, which also compiles mutator configs.
 */
object Mutators : AliasedRegistry<Mutator<*>>() {
    /**
     * Compile a list of [configs] into a MutatorList in a given [context].
     */
    fun compile(configs: Collection<Config>, context: ViolationContext): MutatorList =
        MutatorList(configs.mapNotNull { compile(it, context) })

    /**
     * Compile a [config] into a MutatorBlock in a given [context].
     */
    fun compile(config: Config, context: ViolationContext): MutatorBlock<*>? {
        val mutatorID = config.getString("id")
        val mutator = get(mutatorID)

        if (mutator == null) {
            context.log(ConfigViolation(param = "id", message = DisabledComponents.message(kind = "Mutator", id = mutatorID) ?: "Invalid mutator ID specified: ${mutatorID}!"))
            return null
        }

        return makeBlock(mutator, config.getSubsection("args"), context.with("args"))
    }

    private fun <T> makeBlock(
        mutator: Mutator<T>,
        config: Config,
        context: ViolationContext
    ): MutatorBlock<T>? {
        if (!mutator.checkConfig(config, context)) {
            return null
        }

        val compileData = mutator.makeCompileData(config, context)

        return MutatorBlock(
            mutator,
            config,
            compileData,
        )
    }
}
