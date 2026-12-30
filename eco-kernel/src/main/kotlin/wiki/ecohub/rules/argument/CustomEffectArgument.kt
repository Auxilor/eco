package wiki.ecohub.rules.argument

import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.file.DynamicConfigs
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects

/**
 * A custom argument loaded from the `arguments` config category.
 *
 * @property id The argument ID.
 * @param config The config to compile from.
 * @param plugin The plugin that owns the config.
 */
class CustomEffectArgument(
    override val id: String,
    config: Config,
    plugin: EcoPlugin
): KRegistrable {
    private val baseContext = ViolationContext(plugin, "custom effect argument $id")

    /**
     * The conditions from `is-met` that decide if the argument is met.
     */
    val metConditions = Conditions.compile(
        config.getSubsections("is-met"),
        baseContext.with("is-met")
    )

    /**
     * The condition configs that hold placeholders, so trigger placeholders must be injected into them.
     */
    val conditionConfigsToInject: List<Config> = metConditions.map { it.config }.filter { DynamicConfigs.hasPlaceholder(it) }

    /**
     * The chain from `if-met`, run when the argument is met.
     */
    val ifMet = Effects.compileChain(
        config.getSubsections("if-met"),
        baseContext.with("if-met")
    )

    /**
     * The chain from `if-not-met`, run when the argument is not met.
     */
    val ifNotMet = Effects.compileChain(
        config.getSubsections("if-not-met"),
        baseContext.with("if-not-met")
    )
}
