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
 * Picks a random online player and runs the specified effects targeting them.
 *
 * Reads `effects` and `run-type`.
 */
object EffectRandomPlayer : Effect<Chain?>("random_player") {
    override val description = "Picks a random online player and runs the specified effects targeting them."
    override val categories = setOf("meta")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "effects",
            message = "You must specify the effects!",
            description = "The list of effects to run on the randomly selected player.",
            type = ArgType.EFFECT_LIST
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: Chain?): Boolean {
        Bukkit.getServer().onlinePlayers.randomOrNull()?.let { player ->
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
            context.with("random_player effects")
        )
    }
}
