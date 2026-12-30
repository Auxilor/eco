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
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.ui.display.bossbar.PlayerBossBars
import wiki.ecohub.ui.display.bossbar.RegistrableBossBar
import wiki.ecohub.ui.display.bossbar.bossBarColorOf
import wiki.ecohub.ui.display.bossbar.bossBarOverlayOf
import wiki.ecohub.ui.text.toComponent
import wiki.ecohub.ui.text.translatePlaceholders

/**
 * Creates and displays a boss bar for the player.
 *
 * Reads `id`, `name`, `color`, `style` and `progress`.
 */
object EffectCreateBossBar : Effect<NoCompileData>("create_boss_bar") {
    override val description = "Creates and displays a boss bar for the player."
    override val categories = setOf("visual")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "id",
            message = "You must specify the id of the boss bar!",
            description = "A unique identifier used to reference this boss bar with update_boss_bar or remove_boss_bar.",
            type = ArgType.STRING
        )
        require(
            name = "name",
            message = "You must specify the name of the boss bar!",
            description = "The display text shown on the boss bar. Supports placeholders.",
            type = ArgType.STRING,
            example = "&6%player%'s Charge"
        )
        require(name = "color", message = "You must specify a valid boss bar color!", getter = Config::getFormattedString) {
            bossBarColorOf(it) != null
        }
        describe(
            "color",
            description = "The boss bar color.",
            type = ArgType.STRING,
            enumClass = BossBar.Color::class
        )
        require(name = "style", message = "You must specify a valid boss bar style!", getter = Config::getFormattedString) {
            bossBarOverlayOf(it) != null
        }
        describe(
            "style",
            description = "The boss bar overlay style.",
            type = ArgType.STRING,
            enumClass = BossBar.Overlay::class
        )
        require(
            name = "progress",
            message = "You must specify the boss bar progress percentage!",
            description = "The fill percentage of the boss bar, from 0 to 100. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "50 + %level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val name = config.getFormattedString("name", data)
        val color = bossBarColorOf(config.getFormattedString("color", data)) ?: return false
        val style = bossBarOverlayOf(config.getFormattedString("style", data)) ?: return false
        val progress = config.getDoubleFromExpression("progress", data).coerceIn(minimumValue = 0.0, maximumValue = 100.0).toFloat() / 100f

        val bossBar = BossBar.bossBar(
            name.toComponent(),
            progress,
            color,
            style
        )

        PlayerBossBars.register(
            RegistrableBossBar(
                config.getString("id").translatePlaceholders(config.toPlaceholderContext(data)),
                bossBar,
                player.uniqueId
            )
        )

        return true
    }
}
