package wiki.ecohub.modules.effectssystem.internal.effect.player.menu

import org.bukkit.Bukkit
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.ui.text.toComponent

/**
 * Opens a disposal GUI for the player, discarding anything left inside when it is closed.
 *
 * Reads `rows` and `title`.
 */
object EffectOpenDisposal : Effect<NoCompileData>("open_disposal") {
    override val description = "Opens a disposal GUI for the player, discarding anything left inside when it is closed."
    override val categories = setOf("player", "inventory")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        optional(
            "rows",
            description = "The number of rows in the disposal GUI (1-6). Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "3",
            example = "6"
        )
        optional(
            "title",
            description = "The title shown at the top of the disposal GUI.",
            type = ArgType.STRING,
            default = "Disposal",
            example = "&cDisposal"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val rows = (if (config.has("rows")) config.getIntFromExpression("rows", data) else 3).coerceIn(minimumValue = 1, maximumValue = 6)
        val title = if (config.has("title")) config.getFormattedString("title", data) else "Disposal"

        val inventory = if (Platform.current.isPaper) {
            Bukkit.createInventory(null, rows * 9, title.toComponent())
        } else {
            @Suppress("DEPRECATION")
            Bukkit.createInventory(null, rows * 9, title)
        }

        player.openInventory(inventory)

        return true
    }
}
