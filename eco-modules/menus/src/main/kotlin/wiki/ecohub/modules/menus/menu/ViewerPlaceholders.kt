package wiki.ecohub.modules.menus.menu

import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.game.item.isEcoEmpty
import wiki.ecohub.ui.text.StringUtils
import java.util.regex.Pattern

private val placeholder = Regex("%[^%_ ]+(?:_[^%]*)?%")
private val expressionOrPlaceholder = Pattern.compile("""\{[\^#]?\{.+?}}|%[^%_ ]+(?:_[^%]*)?%""")

/** This text with the placeholders of [player] replaced, or the same text if it has none. */
internal fun String.withPlaceholdersFor(player: Player): String =
    if (placeholder.containsMatchIn(this)) StringUtils.format(this, player) else this

/**
 * This item with the placeholders of [player] in its name and lore replaced.
 *
 * Slots can share one item between viewers, so a changed item is always a copy.
 */
internal fun ItemStack.withPlaceholdersFor(player: Player): ItemStack {
    if (this.isEcoEmpty) {
        return this
    }

    val original = FastItemStack.wrap(this)
    val name = original.getDisplayNameComponent()
    val lore = original.getLoreComponents()
    val shownName = name.withPlaceholdersFor(player)
    val shownLore = lore.map { it.withPlaceholdersFor(player) }

    if (shownName == name && shownLore == lore) {
        return this
    }

    val shown = FastItemStack.wrap(this.clone())

    if (shownName != name) {
        shown.setDisplayName(shownName)
    }

    if (shownLore != lore) {
        shown.setLoreComponents(shownLore)
    }

    return shown.unwrap()
}

/** Only the placeholders and expressions are replaced, so sprites, hover text and styles around them stay. */
private fun Component.withPlaceholdersFor(player: Player): Component = replaceText { config ->
    config.match(expressionOrPlaceholder).replacement { match, original ->
        val text = match.group()
        val shown = text.withPlaceholdersFor(player)

        if (shown == text) original else StringUtils.toComponent(shown)
    }
}
