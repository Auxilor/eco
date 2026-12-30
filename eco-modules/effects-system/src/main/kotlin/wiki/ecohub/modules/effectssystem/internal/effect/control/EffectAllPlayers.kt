package wiki.ecohub.modules.effectssystem.internal.effect.control

import org.bukkit.Bukkit
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.chain.ChainExecutors
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Runs a set of effects on every online player.
 *
 * Reads `effects` and `run-type`.
 */
object EffectAllPlayers : Effect<Chain?>("all_players") {
    override val description = "Runs a set of effects on every online player."
    override val categories = setOf("meta")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "effects",
            message = "You must specify the effects!",
            description = "The effects to run on every online player.",
            type = ArgType.EFFECT_LIST
        )
        optional(
            "run-type",
            description = "The chain executor to use.",
            type = ArgType.STRING,
            choices = listOf("normal", "cycle", "random")
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: Chain?): Boolean {
        for (player in Bukkit.getServer().onlinePlayers) {
            player.runOwned {
                compileData?.trigger(
                    data.copy(player = player)
                        .dispatch(player.toDispatcher()),
                )
            }
        }

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): Chain? {
        return Effects.compileChain(
            config.getSubsections("effects"),
            ChainExecutors.getByID(config.getStringOrNull("run-type")),
            context.with("all_players effects")
        )
    }
}
