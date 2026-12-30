package wiki.ecohub.modules.progression.command

import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.progression.level.LevelType
import wiki.ecohub.modules.progression.level.LevelTypes
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.modules.progression.item.levels

private const val AMOUNT_ARGUMENT = 3

/** `item_level give_xp` and `give_level`: gives XP or levels to a player's held item. */
internal fun CommandBuilder<CommandSender>.itemLevelCommand() =
    subcommand(name = "item_level", permission = "eco.command.item_level") {
        itemLevelChange(name = "give_xp", message = "item-level-xp-given", amountSuggestions = listOf("1", "5", "10", "100", "1000"), amount = { double(2) }) {
            item, levelType, amount, player -> item.levels.gainXP(levelType, amount, player)
        }

        itemLevelChange(name = "give_level", message = "item-level-given", amountSuggestions = listOf("1", "2", "3", "5", "10"), amount = { int(2) }) {
            item, levelType, amount, player -> item.levels.gainLevels(levelType, amount, player)
        }
    }

private fun <T : Number> CommandBuilder<CommandSender>.itemLevelChange(
    name: String,
    message: String,
    amountSuggestions: List<String>,
    amount: CommandContext<CommandSender>.() -> T,
    change: (ItemStack, LevelType, T, Player) -> Unit
) = subcommand(name, "eco.command.item_level.$name") {
    executes {
        val player = player(0)
        val levelId = argument(1, "must-specify-level-id")
        val levelType = LevelTypes[levelId] ?: fail("invalid-level-id")
        val value = amount()

        player.runOwned {
            val item = player.inventory.getItem(EquipmentSlot.HAND)

            if (item == null || item.type.isAir) {
                reply("must-have-item")
            } else {
                change(item, levelType, value, player)

                reply(
                    message,
                    "playername" to player.name,
                    "level" to levelId,
                    "amount" to value.toNiceString()
                )
            }
        }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> LevelTypes.values().map { it.id }
            AMOUNT_ARGUMENT -> amountSuggestions
            else -> emptyList()
        }
    }
}
