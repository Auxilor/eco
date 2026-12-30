package wiki.ecohub.modules.effectssystem.internal.effect.item

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.player.getItemCooldown
import wiki.ecohub.game.entity.player.setItemCooldown
import wiki.ecohub.game.entity.player.useCooldownItem
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import kotlin.math.roundToInt

/**
 * Starts, sets, extends or reduces the player's use cooldown, from the use_cooldown item component.
 *
 * Reads `seconds`, `group` and `mode`.
 */
object EffectSetUseCooldown : Effect<NoCompileData>("set_use_cooldown") {
    override val description = "Starts, sets, extends or reduces the player's use cooldown, from the use_cooldown item component."
    override val categories = setOf("player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "seconds",
            message = "You must specify the seconds!",
            description = "The cooldown time in seconds. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "2 * %level%"
        )
        optional(
            "group",
            description = "The cooldown group to change, as namespace:id. Defaults to the cooldown of the held item: the main hand item, or the offhand item when that item provides the effect and has a use_cooldown component.",
            type = ArgType.STRING,
            example = "myserver:dash"
        )
        optional(
            "mode",
            description = "Set replaces the time left, add extends it and reduce shortens it.",
            type = ArgType.STRING,
            default = "set",
            choices = listOf("set", "add", "reduce")
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val ticks = (config.getDoubleFromExpression("seconds", data) * 20).roundToInt().coerceAtLeast(0)

        val item = player.useCooldownItem(config.getStringOrNull("group"), data.holder)

        item?.let { cooldownItem ->
            player.setItemCooldown(
                cooldownItem,
                when (config.getStringOrNull("mode")?.lowercase()) {
                    "add" -> player.getItemCooldown(cooldownItem) + ticks
                    "reduce" -> (player.getItemCooldown(cooldownItem) - ticks).coerceAtLeast(0)
                    else -> ticks
                }
            )
        }

        return item != null
    }
}
