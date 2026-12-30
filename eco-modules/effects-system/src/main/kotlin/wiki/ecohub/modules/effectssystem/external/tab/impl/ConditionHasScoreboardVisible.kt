package wiki.ecohub.modules.effectssystem.external.tab.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.tab.tabApiOrNull
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Condition `has_scoreboard_visible`.
 *
 * Passes when the player has the TAB scoreboard visible.
 */
object ConditionHasScoreboardVisible: Condition<NoCompileData>("has_scoreboard_visible") {
    override val description = "Passes when the player has the TAB scoreboard visible."
    override val categories = setOf("player")
    override val additionalInfo = listOf("Requires the TAB plugin.")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val bukkit = dispatcher.get<Player>() ?: return false
        val tab = tabApiOrNull() ?: return false
        val player = tab.getPlayer(bukkit.uniqueId) ?: return false

        return tab.scoreboardManager?.hasScoreboardVisible(player) == true
    }
}
