package wiki.ecohub.commands

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickEvent
import net.kyori.adventure.text.event.HoverEvent
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.platform.asAudience
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.item.isEcoEmpty
import wiki.ecohub.game.item.toSNBT
import wiki.ecohub.rules.holder.slot.SlotType
import wiki.ecohub.rules.holder.slot.SlotTypes

private const val FIRST_PRINTABLE = 0x20

/** `/ecocore getitemdata <player> <slot>`: shows the SNBT of the items in a player's slot. */
internal fun CommandBuilder<CommandSender>.getItemDataCommand() =
    subcommand(name = "getitemdata", permission = "eco.command.getitemdata") {
        executes {
            val player = player(0)
            val slotString = argument(1, "must-specify-slot")
            val slotType = SlotTypes[slotString.lowercase()]

            if (slotType == null) {
                reply("invalid-slot", "slot" to slotString)
            } else {
                player.runOwned { replyItemData(player, slotString, slotType) }
            }
        }

        completes {
            when (args.size) {
                1 -> playerNames()
                2 -> COMMON_SLOT_SUGGESTIONS
                else -> emptyList()
            }
        }
    }

private fun CommandContext<CommandSender>.replyItemData(player: Player, slotString: String, slotType: SlotType) {
    val items = slotType.getItemSlots(player).asSequence()
        .distinct()
        .sorted()
        .map { slot -> slot to player.inventory.getItem(slot) }
        .filterNot { (_, item) -> item.isEcoEmpty }
        .toList()

    if (items.isEmpty()) {
        reply("empty-slot", "player" to player.name, "slot" to slotString)
        return
    }

    reply("item-data-header", "player" to player.name, "slot" to slotType.id)

    val audience = sender.asAudience()

    for ((slot, item) in items) {
        val escapedSnbt = escapeAsJsonStringLiteral(
            compactOutsideStrings(removeRootField(snbt = checkNotNull(item).toSNBT(), fieldName = "DataVersion"))
        )

        audience.sendMessage(
            Component.text("[$slot] ", NamedTextColor.GRAY)
                .append(
                    Component.text(escapedSnbt, NamedTextColor.YELLOW)
                        .clickEvent(ClickEvent.copyToClipboard(escapedSnbt))
                        .hoverEvent(HoverEvent.showText(Component.text("Click to copy", NamedTextColor.GRAY)))
                )
        )
    }
}

// Implementation notes:
// - `' ', '\n', '\r', '\t' ->`: Drop formatting whitespace outside strings so SNBT stays one-line.
private fun compactOutsideStrings(snbt: String): String {
    val quotes = QuoteTracker()

    return snbt.filter { character -> quotes.isInsideString(character) || character !in SNBT_WHITESPACE }
}

/** Follows characters of SNBT in order, to tell which are part of a quoted string. */
private class QuoteTracker {
    private var isInString = false
    private var isEscaping = false

    fun isInsideString(character: Char): Boolean {
        val wasInString = isInString

        when {
            isEscaping -> isEscaping = false
            character == '\\' -> isEscaping = isInString
            character == '"' -> isInString = !isInString
        }

        return wasInString
    }
}

private fun escapeAsJsonStringLiteral(string: String): String {
    val result = StringBuilder(string.length + 2)
    result.append('"')

    for (character in string) {
        when (character) {
            '\\' -> {
                result.append("\\\\")
            }

            '"' -> {
                result.append("\\\"")
            }

            '\b' -> {
                result.append("\\b")
            }

            '\u000C' -> {
                result.append("\\f")
            }

            '\n' -> {
                result.append("\\n")
            }

            '\r' -> {
                result.append("\\r")
            }

            '\t' -> {
                result.append("\\t")
            }

            else -> {
                if (character.code < FIRST_PRINTABLE) {
                    val hex = character.code.toString(16).padStart(4, '0')
                    result.append("\\u").append(hex)
                } else {
                    result.append(character)
                }
            }
        }
    }

    result.append('"')
    return result.toString()
}

private fun removeRootField(snbt: String, fieldName: String): String {
    val trimmed = snbt.trim()

    if (!trimmed.startsWith('{') || !trimmed.endsWith('}')) {
        return trimmed
    }

    return splitRootEntries(trimmed.substring(startIndex = 1, endIndex = trimmed.length - 1))
        .filterNot { entry ->
            val colonIndex = entry.indexOf(':')
            if (colonIndex == -1) {
                false
            } else {
                entry.substring(startIndex = 0, endIndex = colonIndex).trim().removeSurrounding("\"") == fieldName
            }
        }
        .joinToString(prefix = "{", postfix = "}", separator = ", ")
}

private fun splitRootEntries(body: String): List<String> {
    val quotes = QuoteTracker()
    var depth = 0
    var start = 0
    val entries = mutableListOf<String>()

    for ((index, character) in body.withIndex()) {
        if (quotes.isInsideString(character)) {
            continue
        }

        if (character in "{[(") {
            depth++
        } else if (character in "}])") {
            depth--
        } else if (character == ',' && depth == 0) {
            entries += body.substring(startIndex = start, endIndex = index)
            start = index + 1
        }
    }

    entries += body.substring(start)

    return entries.map { it.trim() }.filter { it.isNotEmpty() }
}

private const val SNBT_WHITESPACE = " \n\r\t"

private val COMMON_SLOT_SUGGESTIONS = listOf(
    "mainhand",
    "offhand",
    "helmet",
    "chestplate",
    "leggings",
    "boots",
)
