package wiki.ecohub.modules.progression.level

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.Triggers
import wiki.ecohub.ui.placeholder.PlaceholderContext

/**
 * A [LevelType] read from config.
 *
 * Reads `xp-formula` or `requirements`, `max-level` and `level-up-effects`. The level-up effects run through the `level_up_item` trigger.
 *
 * @param id The ID.
 * @param config The config.
 * @param plugin The plugin, used for logging problems and compiling effects.
 */
class ConfiguredLevelType(
    id: String,
    config: Config,
    plugin: EcoPlugin
) : LevelType(
    id,
    config.getStringOrNull("xp-formula"),
    config.getDoublesOrNull("requirements"),
    config.getIntOrNull("max-level"),
    { expression, level ->
        NumberUtils.evaluateExpression(
            expression,
            PlaceholderContext.EMPTY.withInjectableContext(LevelInjectable(level - 1))
        )
    }
) {
    // Compiled on first use, as level types load before plugins register their own effects.
    private val levelUpEffects by lazy {
        Effects.compileChain(
            config.getSubsections("level-up-effects"),
            ViolationContext(plugin, "level $id level-up-effects")
        )
    }

    init {
        for (problem in problems) {
            plugin.logger.warning("Level type $id: ${problem.path} - ${problem.message}")
        }
    }

    /**
     * Implementation notes:
     * - `LevelUpDispatcher.dispatch`: Shared so %level% and its siblings mean the same thing in every level-up-effects
     *   block. This gains %previous_level% and %previous_level_numeral%, which item levels
     *   did not previously offer; the trigger is deliberately not dispatched globally,
     *   matching what this block did before.
     * - `Triggers[LEVEL_UP_ITEM_TRIGGER]`: The trigger lives in the effects-system module; without it nothing
     *   runs level-up-effects, so a level up skips them.
     */
    override fun onLevelUp(level: Int, itemStack: ItemStack, player: Player) {
        val trigger = Triggers[LEVEL_UP_ITEM_TRIGGER] ?: return

        LevelUpDispatcher.dispatch(
            player.toDispatcher(),
            trigger,
            levelUpEffects,
            level,
            TriggerData(
                player = player,
                item = itemStack,
                value = level.toDouble(),
                text = this.id
            ),
            type = "level"
        )
    }

    private companion object {
        const val LEVEL_UP_ITEM_TRIGGER = "level_up_item"
    }
}
