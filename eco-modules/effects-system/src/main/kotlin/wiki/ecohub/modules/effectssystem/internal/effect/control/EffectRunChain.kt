package wiki.ecohub.modules.effectssystem.internal.effect.control

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.math.evaluateExpressionOrNull
import wiki.ecohub.rules.chain.ChainExecutor
import wiki.ecohub.rules.chain.ChainExecutors
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.formatEco

/**
 * Runs a named chain of effects defined in `plugins/eco/chains.yml`.
 *
 * Reads `chain`, `chain_args` and `run-type`.
 */
object EffectRunChain : Effect<ChainExecutor>("run_chain") {
    override val description = "Runs a named chain of effects defined in `plugins/eco/chains.yml`."
    override val categories = setOf("meta")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "chain",
            message = "You must specify the chain to run!",
            description = "The ID of the chain to execute.",
            type = ArgType.STRING
        )
        optional(
            "chain_args",
            description = "A subsection of key-value pairs to expose as placeholders within the chain.",
            type = ArgType.MAP,
            mapKeyType = ArgType.STRING,
            mapValueType = ArgType.STRING
        )
        optional(
            "run-type",
            description = "The chain executor type to use when running the chain.",
            type = ArgType.STRING,
            choices = listOf("normal", "cycle", "random")
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: ChainExecutor): Boolean {
        val dispatch = data.dispatch(data.dispatcher)

        val args = config.getSubsection("chain_args")

        val context = config.toPlaceholderContext(data)

        for (key in args.getKeys(false)) {
            val raw = args.getString(key)
            val value = evaluateExpressionOrNull(raw, context)
                ?.takeIf { it.isFinite() }
                ?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }
                ?: raw.formatEco(context)
            dispatch.addPlaceholder(
                NamedValue(
                    listOf(key, key.replace(oldValue = "_", newValue = "")),
                    value
                )
            )
        }

        val chain = Effects.getChainByID(config.getFormattedString("chain", data)) ?: return false

        return chain.trigger(dispatch, compileData)
    }

    // Kept between runs, so a cycle carries on where it left off.
    override fun makeCompileData(config: Config, context: ViolationContext): ChainExecutor =
        ChainExecutors.getByID(config.getStringOrNull("run-type"))
}
