package wiki.ecohub.game.item

import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.text.StringUtils

/**
 * Set the name of this item from config text, with everything MiniMessage can express.
 *
 * Text that needs no component is stored exactly as [legacyDisplayName] stores it, so the item still stacks with
 * and matches items named that way.
 *
 * @param text The text, with colour codes, MiniMessage tags and placeholders.
 * @param player The player to translate placeholders for. Without one, placeholders that need a player are kept.
 */
fun ItemStack.setNameText(text: String, player: Player? = null) {
    if (isEcoEmpty) {
        return
    }

    val context = placeholderContext(player = player)
    val component = StringUtils.formatToRichComponentOrNull(text, context)

    if (component == null) {
        legacyDisplayName = StringUtils.format(text, context)
    } else {
        fast().setDisplayName(component)
    }
}

/**
 * Set the lore of this item from config text, with everything MiniMessage can express.
 *
 * @param lines The lines, with colour codes, MiniMessage tags and placeholders.
 * @param player The player to translate placeholders for. Without one, placeholders that need a player are kept.
 */
fun ItemStack.setLoreText(lines: List<String>, player: Player? = null) {
    if (!isEcoEmpty) {
        fast().setLoreComponents(lines.toLoreComponents(player))
    }
}

/**
 * Add lines from config text below the lore of this item, with everything MiniMessage can express.
 *
 * @param lines The lines, with colour codes, MiniMessage tags and placeholders.
 * @param player The player to translate placeholders for. Without one, placeholders that need a player are kept.
 */
fun ItemStack.addLoreText(lines: List<String>, player: Player? = null) {
    if (!isEcoEmpty) {
        val item = fast()
        item.setLoreComponents(item.getLoreComponents() + lines.toLoreComponents(player))
    }
}

/**
 * If an item made from a lookup string keeps the name of this item, when legacy text can't hold all of the name.
 *
 * @param resolved The item the lookup string resolves to.
 * @return If the name is the same, or fits legacy text.
 */
internal fun ItemStack.isNameKeptBy(resolved: ItemStack): Boolean {
    if (!hasLegacyDisplayName()) {
        return true
    }

    val name = fast().getDisplayNameComponent()

    return StringUtils.fitsLegacy(name) || name == resolved.fast().getDisplayNameComponent()
}

private fun List<String>.toLoreComponents(player: Player?): List<Component> {
    val context = placeholderContext(player = player)

    return map { it.toLoreComponent(context) }
}

private fun String.toLoreComponent(context: PlaceholderContext): Component =
    StringUtils.formatToRichComponentOrNull(this, context) ?: StringUtils.formatToComponent(this, context)
