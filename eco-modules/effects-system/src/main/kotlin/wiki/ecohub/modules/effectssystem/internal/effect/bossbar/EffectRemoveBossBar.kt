package wiki.ecohub.modules.effectssystem.internal.effect.bossbar

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.display.bossbar.PlayerBossBars
import wiki.ecohub.ui.text.translatePlaceholders

/**
 * Removes a boss bar by its ID for the player, or for everyone when there is no player.
 *
 * Reads `id`.
 */
object EffectRemoveBossBar : Effect<NoCompileData>("remove_boss_bar") {
    override val description = "Removes a boss bar by its ID for the player, or for everyone when there is no player."
    override val categories = setOf("visual")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "id",
            message = "You must specify the id of the boss bar!",
            description = "The unique ID of the boss bar to remove. Supports placeholders.",
            type = ArgType.STRING,
            example = "boss_%player_name%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val id = config.getString("id").translatePlaceholders(config.toPlaceholderContext(data))
        val player = data.player

        if (player == null) {
            PlayerBossBars.remove(id)
        } else {
            PlayerBossBars.remove(id, player.uniqueId)
        }

        return true
    }
}
