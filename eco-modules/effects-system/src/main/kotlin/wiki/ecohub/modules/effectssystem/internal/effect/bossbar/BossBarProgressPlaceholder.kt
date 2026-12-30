package wiki.ecohub.modules.effectssystem.internal.effect.bossbar

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.ui.display.bossbar.PlayerBossBars
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.type.DynamicPlaceholderTemplate
import java.util.regex.Pattern

private const val PERCENT = 100

/**
 * Placeholder `boss_bar_<id>_progress` for the progress of a boss bar, as a percentage.
 *
 * @param plugin The plugin that owns the placeholder.
 */
class BossBarProgressPlaceholder(
    plugin: EcoPlugin,
) : DynamicPlaceholderTemplate(plugin, Pattern.compile("boss_bar_[a-z0-9-_]+_progress")) {
    /**
     * Get the progress of the first boss bar with the ID in the placeholder.
     *
     * @param p0 The matched placeholder text.
     * @param p1 The placeholder context.
     * @return The progress from 0 to 100, or null if no boss bar has the ID.
     */
    override fun getValue(p0: String, p1: PlaceholderContext): String? {
        val id = p0.removePrefix("boss_bar_").removeSuffix("_progress")
        val bossBars = PlayerBossBars.getByID(id)

        return if (bossBars.isEmpty()) {
            null
        } else {
            (bossBars[0].bossBar.progress() * PERCENT).toNiceString()
        }
    }
}
