@file:Suppress("DEPRECATION")

package wiki.ecohub.rules.effect

import wiki.ecohub.rules.DisabledComponents
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ConfigWarning
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.section.separatorAmbivalent
import wiki.ecohub.core.enumValueOfOrNull
import wiki.ecohub.core.registry.AliasedRegistry
import wiki.ecohub.core.stdlib.deprecationMessage
import wiki.ecohub.core.stdlib.toWeightedList
import wiki.ecohub.rules.argument.EffectArguments
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.chain.ChainElement
import wiki.ecohub.rules.chain.ChainExecutor
import wiki.ecohub.rules.chain.ChainExecutors
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.chain.RichChain
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.holder.EffectAddHolder
import wiki.ecohub.rules.holder.EffectAddHolderToVictim
import wiki.ecohub.rules.mutator.Mutators
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.Triggers
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * The registry of effects, which also compiles effect blocks and chains and holds chains
 * registered by ID.
 */
object Effects : AliasedRegistry<Effect<*>>() {
    private val identifiedChains = ConcurrentHashMap<String, Chain>()

    /**
     * Get a chain by [id].
     */
    fun getChainByID(id: String): Chain? = identifiedChains[id]

    /**
     * Register a new [chain] with a certain [id].
     */
    fun register(id: String, chain: Chain) {
        identifiedChains[id] = chain
    }

    /**
     * Compile a list of [configs] into an EffectList in a given [context].
     */
    fun compile(configs: Collection<Config>, context: ViolationContext): EffectList =
        EffectList(configs.mapNotNull { compile(it, context) })

    /**
     * Compile a [cfg] into an EffectBlock in a given [context].
     */
    fun compile(cfg: Config, context: ViolationContext): EffectBlock? {
        val config = cfg.separatorAmbivalent()

        val args = config.getSubsection("args")

        val elements = compileEffectContext(config, context)

        val triggers = config.getStrings("triggers").mapNotNull {
            Triggers.get(it, context, "triggers")
        }.toSet()

        val effectConfigs = if (config.has("id")) {
            listOf(config)
        } else {
            config.getSubsections("effects")
        }

        val directIDSpecified = config.has("id")

        val executor = ChainExecutors.getByID(args.getStringOrNull("run-type"))

        val chain = compileChain(effectConfigs, executor, context, directIDSpecified) ?: return null

        val permanentEffects = chain.filter { it.effect.isPermanent }
        val triggeredEffects = chain.filterNot { it.effect.isPermanent }

        if (!areTriggersAllowed(triggers, permanentEffects, triggeredEffects, context)) {
            return null
        }

        triggers.forEach { warnIfDeprecated(it, context) }

        val unsupported = chain.flatMap { element ->
            triggers.filterNot { element.effect.supportsTrigger(it, elements.mutators) }.map { element to it }
        }

        for ((element, trigger) in unsupported) {
            context.log(
                ConfigViolation(
                    param = "triggers",
                    message = "${element.effect.id} does not support trigger ${trigger.id}"
                )
            )
        }

        if (unsupported.isNotEmpty()) {
            return null
        }

        return EffectBlock(
            UUID.randomUUID(),
            args,
            chain,
            triggers,
            elements.arguments,
            elements.conditions,
            elements.mutators,
            elements.filters,
            directIDSpecified
        )
    }

    /**
     * Compile a list of [configs] into a Chain in a given [context] with a normal executor.
     */
    fun compileChain(
        configs: Collection<Config>,
        context: ViolationContext
    ) = compileChain(configs, NormalExecutorFactory.create(), context)

    /**
     * Compile a list of [configs] and an [executor] into a Chain in a given [context].
     */
    fun compileChain(
        configs: Collection<Config>,
        executor: ChainExecutor,
        context: ViolationContext,
    ): Chain? = compileChain(configs, executor, context, false)

    /**
     * Compile a [config] into a Rich Chain in a given [context].
     */
    fun compileRichChain(
        config: Config,
        context: ViolationContext
    ): RichChain? {
        val args = config.getSubsection("args")

        val chain = compileChain(
            config.getSubsections("effects"),
            ChainExecutors.getByID(args.getStringOrNull("run-type")),
            context.with("effects")
        ) ?: return null

        val elements = compileEffectContext(config, context)

        return RichChain(
            UUID.randomUUID(),
            args,
            chain,
            elements.arguments,
            elements.conditions,
            elements.mutators,
            elements.filters,
        )
    }

    private fun areTriggersAllowed(
        triggers: Set<Trigger>,
        permanentEffects: List<ChainElement<*>>,
        triggeredEffects: List<ChainElement<*>>,
        context: ViolationContext
    ): Boolean {
        val message = when {
            triggers.isNotEmpty() && permanentEffects.isNotEmpty() ->
                "Triggers are not allowed on permanent effects: ${permanentEffects.joinToString(", ") { it.effect.id }}!"

            triggers.isEmpty() && triggeredEffects.isNotEmpty() ->
                "You must specify at least one trigger for triggered effects: ${triggeredEffects.joinToString(", ") { it.effect.id }}!"

            else -> return true
        }

        context.log(ConfigViolation(param = "triggers", message = message))
        return false
    }

    private fun warnIfDeprecated(trigger: Trigger, context: ViolationContext) {
        val message = trigger.deprecationMessage ?: return

        context.log(
            ConfigWarning(
                param = "triggers",
                message = "Trigger ${trigger.id} is deprecated: $message. It will be removed in the future."
            )
        )
    }

    private fun compileEffectContext(
        config: Config,
        context: ViolationContext
    ): EffectContext {
        val arguments = EffectArguments.compile(config.getSubsection("args"), context.with("args"))
        val conditions = Conditions.compile(config.getSubsections("conditions"), context.with("conditions"))
        val mutators = Mutators.compile(config.getSubsections("mutators"), context.with("mutators"))
        val filters = Filters.compile(config.getSubsection("filters"), context.with("filters"))

        return EffectContext(
            arguments,
            conditions,
            mutators,
            filters
        )
    }

    private fun compileChain(
        configs: Collection<Config>,
        executor: ChainExecutor,
        context: ViolationContext,
        // If it's configured with 'id', rather than 'effects'.
        directIDSpecified: Boolean
    ): Chain? {
        val elements = configs
            .map { it.separatorAmbivalent() }
            .mapNotNull { compileElement(it, context) }
            .toWeightedList()

        if ((elements.size > 1 || !directIDSpecified) && elements.any { it.effect.isPermanent }) {
            context.log(
                ConfigViolation(
                    param = "effects",
                    message = "Permanent effects (${
                        elements.filter { it.effect.isPermanent }.joinToString(", ") { it.effect.id }
                    }) are not allowed in chains!")
            )
            return null
        }

        return Chain(elements, executor)
    }

    private fun compileElement(config: Config, context: ViolationContext): ChainElement<*>? {
        if (config.has("effects")) {
            return compileNestedChain(config, context)
        }

        val id = config.getString("id")
        val effect = this[id]

        if (effect == null) {
            context.log(ConfigViolation(param = "id", message = DisabledComponents.message("Effect", id) ?: "Invalid effect ID specified: ${id}!"))
            return null
        }

        if (effect.deprecationMessage != null) {
            context.log(
                ConfigWarning(
                    param = "id",
                    message = "Effect $id is deprecated: ${effect.deprecationMessage.orEmpty()}. It will be removed in the future."
                )
            )
        }

        return makeElement(effect, config, context)
    }

    private fun compileNestedChain(config: Config, context: ViolationContext): ChainElement<RichChain?>? {
        val compileData = EffectTriggerNestedChain.makeCompileData(config, context)

        return makeElement(
            EffectTriggerNestedChain,
            config,
            context,
            forceCompileData = compileData
        )
    }

    private fun <T> makeElement(
        effect: Effect<T>,
        config: Config,
        context: ViolationContext,

        // For nested chains
        forceCompileData: T? = null
    ): ChainElement<T>? {
        val args = config.getSubsection("args")

        if (!effect.checkConfig(args, context.with("args"))) {
            return null
        }

        val compileData = forceCompileData ?: effect.makeCompileData(args, context.with("args"))

        val elements = compileEffectContext(config, context)

        val weight = if (config.has("weight")) {
            runCatching {
                config.getDoubleFromExpression("weight", null)
            }.getOrDefault(1.0)
        } else {
            1.0
        }

        val forceRunOrder = if (args.has("run_order")) {
            enumValueOfOrNull<RunOrder>(args.getString("run_order").uppercase())
        } else {
            null
        }

        return ChainElement(
            effect,
            config = args,
            elementConfig = config,
            compileData,
            elements.arguments,
            elements.conditions,
            elements.mutators,
            elements.filters,
            weight,
            forceRunOrder
        )
    }

    init {
        register(EffectAddHolder)
        register(EffectAddHolderToVictim)
    }
}
