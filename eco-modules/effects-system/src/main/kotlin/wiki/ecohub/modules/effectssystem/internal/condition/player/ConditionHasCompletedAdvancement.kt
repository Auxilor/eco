package wiki.ecohub.modules.effectssystem.internal.condition.player

import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player has completed the specified advancement.
 *
 * Registered as the `has_completed_advancement` condition. Reads `advancement`.
 */
object ConditionHasCompletedAdvancement : Condition<NoCompileData>("has_completed_advancement") {
    override val description = "Passes when the player has completed the specified advancement."
    override val categories = setOf("player")

    override val arguments = arguments {
        require(
            name = "advancement",
            message = "You must specify the advancement!",
            description = "The namespaced key of the advancement (e.g. minecraft:story/mine_stone).",
            type = ArgType.STRING,
            example = "minecraft:story/mine_stone"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return hasCompletedAdvancement(player, config.getString("advancement"))
    }

    private fun hasCompletedAdvancement(player: Player, key: String): Boolean {
        val namespacedKey = NamespacedKey.fromString(key) ?: return false
        val advancement = player.server.getAdvancement(namespacedKey) ?: return false
        return player.getAdvancementProgress(advancement).isDone
    }
}
