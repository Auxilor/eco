package wiki.ecohub.modules.effectssystem.internal.effect.bossbar

import net.kyori.adventure.bossbar.BossBar
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.display.bossbar.PlayerBossBars
import wiki.ecohub.ui.display.bossbar.bossBarColorOf
import wiki.ecohub.ui.display.bossbar.bossBarOverlayOf
import wiki.ecohub.ui.text.toComponent
import wiki.ecohub.ui.text.translatePlaceholders

private const val MAX_PERCENT = 100.0

/**
 * Updates the properties of an existing boss bar created by create_boss_bar.
 *
 * Reads `id`, `progress`, `name`, `color` and `style`.
 */
object EffectUpdateBossBar : Effect<NoCompileData>("update_boss_bar") {
    override val description = "Updates the properties of an existing boss bar created by create_boss_bar."
    override val categories = setOf("visual")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "id",
            message = "You must specify the id of the boss bar!",
            description = "The ID of the boss bar to update.",
            type = ArgType.STRING,
            example = "boss_%player_name%"
        )
        optional(
            "progress",
            description = "The new progress value (0–100). Supports expressions.",
            type = ArgType.EXPRESSION,
            default = ""
        )
        optional(
            "name",
            description = "The new display name of the boss bar. Supports placeholders.",
            type = ArgType.STRING,
            default = "",
            example = "%player_name%'s Boss"
        )
        optional(
            "color",
            description = "The new color of the boss bar.",
            type = ArgType.STRING,
            default = "",
            example = "RED",
            enumClass = BossBar.Color::class
        )
        optional(
            "style",
            description = "The new overlay style of the boss bar.",
            type = ArgType.STRING,
            default = "",
            example = "NOTCHED_10",
            enumClass = BossBar.Overlay::class
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val id = config.getString("id").translatePlaceholders(config.toPlaceholderContext(data))

        if (config.has("progress")) {
            PlayerBossBars.update(id) { playerBossBar ->
                playerBossBar.progress(
                    (config.getDoubleFromExpression("progress", data).coerceIn(minimumValue = 0.0, maximumValue = MAX_PERCENT) / MAX_PERCENT).toFloat()
                )
            }
        }

        if (config.has("name")) {
            PlayerBossBars.update(
                id
            ) {
                it.name(config.getFormattedString("name", data).toComponent())
            }
        }

        if (config.has("color")) {
            val color = bossBarColorOf(config.getFormattedString("color", data))

            if (color != null) {
                PlayerBossBars.update(id) {
                    it.color(color)
                }
            }
        }

        if (config.has("style")) {
            val style = bossBarOverlayOf(config.getFormattedString("style", data))

            if (style != null) {
                PlayerBossBars.update(id) {
                    it.overlay(style)
                }
            }
        }

        return true
    }
}
