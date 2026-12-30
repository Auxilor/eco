@file:JvmName("ConfigGUIHelperExtensions")

package wiki.ecohub.modules.menus.helper

import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.modules.menus.menu.MenuBuilder
import wiki.ecohub.modules.menus.menu.MenuType
import wiki.ecohub.modules.menus.page.PageBuilder
import wiki.ecohub.modules.menus.slot.ConfigSlot
import wiki.ecohub.modules.menus.slot.mask.FillerMask
import wiki.ecohub.modules.menus.slot.mask.MaskItems

/** The string at [path], or null when there is none or it is a section. */
internal fun Config.getPlainStringOrNull(path: String): String? =
    if (getSubsectionOrNull(path) == null) getStringOrNull(path) else null

/**
 * Get a GUI item from a config section.
 *
 * The item lookup string is `item.<state>` when [state] is set, then `item`, then `material`,
 * then [defaultItem]. The name is [name], else `name.<state>`, else `name`. The lore is [lore],
 * else `lore.<state>`, else `lore`. The looked up item is used as it is when no name and no lore
 * apply, and built with [ItemStackBuilder] otherwise.
 *
 * @param defaultItem The item lookup string used when the config sets none, or null.
 * @param name The name to use over any in the config, or null.
 * @param lore The lore to use over any in the config, or null.
 * @param state The state selecting the `<state>` keys, or null.
 * @param invalidItem The item lookup string used when the configured item does not resolve, or null.
 * @param format Applied to the item lookup string and to every name and lore line read from config.
 * @return The item.
 */
fun Config.getConfigItem(
    defaultItem: String? = null,
    name: String? = null,
    lore: List<String>? = null,
    state: String? = null,
    invalidItem: String? = null,
    format: (String) -> String = { it }
): ItemStack {
    val lookup = Items.lookup(
        format(getStateString("item", state) ?: getStringOrNull("material") ?: defaultItem.orEmpty())
    )
    val base = if (lookup is EmptyTestableItem && invalidItem != null) Items.lookup(invalidItem).getItem() else lookup.getItem()
    val displayName = name ?: getStateString("name", state)?.let(format)
    val loreLines = lore ?: getStateLore(state)?.map(format)

    if (displayName == null && loreLines == null) {
        return base
    }

    val builder = ItemStackBuilder(base)

    if (displayName != null) {
        builder.setDisplayName(displayName)
    }

    if (loreLines != null) {
        builder.addLoreLines(loreLines)
    }

    return builder.build()
}

private fun Config.getStateString(key: String, state: String?): String? =
    state?.let { getPlainStringOrNull("$key.$it") } ?: getPlainStringOrNull(key)

private fun Config.getStateLore(state: String?): List<String>? = when {
    state != null && has("lore.$state") -> getStrings("lore.$state")
    has("lore") -> getStrings("lore")
    else -> null
}

/**
 * Get a filler mask from a config section.
 *
 * Reads `path.mask.items`, falling back to the older `path.mask.materials`, and `path.mask.pattern`.
 *
 * @param path The path of the section holding `mask`, or empty for this config itself.
 * @return The filler mask.
 */
fun Config.getFillerMask(path: String = ""): FillerMask {
    val prefix = if (path.isEmpty()) "" else "$path."

    val items = MaskItems
        .fromItemNames(getStrings("${prefix}mask.items")
        .ifEmpty { getStrings("${prefix}mask.materials") })
    val patterns = getStrings("${prefix}mask.pattern").toTypedArray()
    return FillerMask(items = items, pattern = patterns)
}

/**
 * Get the rows of a menu from a config section.
 *
 * Reads `path.rows` when it is set, so configs written before the pattern set the rows keep
 * working. Otherwise the rows are the number of lines in `path.mask.pattern`, or, for a paged
 * menu with a mask on each page, the most lines in any `path.pages` entry's `mask.pattern`.
 *
 * @param path The path of the section holding `rows` and `mask`, or empty for this config itself.
 * @param default The rows when neither `rows` nor a pattern is set.
 * @return The rows.
 */
fun Config.getGUIRows(path: String = "", default: Int = MenuType.NORMAL.defaultRows): Int {
    val prefix = if (path.isEmpty()) "" else "$path."

    return getIntOrNull("${prefix}rows")
        ?: getStrings("${prefix}mask.pattern").size.takeIf { it > 0 }
        ?: getSubsections("${prefix}pages").maxOfOrNull { it.getStrings("mask.pattern").size }?.takeIf { it > 0 }
        ?: default
}

/**
 * Set the background mask from a config section.
 *
 * @see getFillerMask
 */
fun MenuBuilder.setMask(config: Config, path: String = ""): MenuBuilder =
    this.setMask(config.getFillerMask(path))

/**
 * Set the background mask from a config section.
 *
 * @see getFillerMask
 */
fun PageBuilder.setMask(config: Config, path: String = ""): PageBuilder =
    this.setMask(config.getFillerMask(path))

/**
 * Add a custom slot from a config section.
 *
 * One [ConfigSlot] is built from [slotConfig] and placed at every location from [getSlotLocations].
 *
 * @param slotConfig The config of the slot.
 * @return The builder.
 */
fun MenuBuilder.addCustomSlot(slotConfig: Config): MenuBuilder {
    val slot = ConfigSlot(slotConfig)

    for ((row, column) in slotConfig.getSlotLocations()) {
        addComponent(row, column, slot)
    }

    return this
}

/**
 * Add a custom slot from a config section.
 *
 * One [ConfigSlot] is built from [slotConfig] and placed at every location from [getSlotLocations].
 *
 * @param slotConfig The config of the slot.
 * @return The builder.
 */
fun PageBuilder.addCustomSlot(slotConfig: Config): PageBuilder {
    val slot = ConfigSlot(slotConfig)

    for ((row, column) in slotConfig.getSlotLocations()) {
        addComponent(row, column, slot)
    }

    return this
}

/**
 * Add every custom slot listed under `path.custom-slots`.
 *
 * @param config The config holding the section.
 * @param path The path of the section holding `custom-slots`, or empty for the config itself.
 * @return The builder.
 * @see addCustomSlot
 */
fun MenuBuilder.addCustomSlots(config: Config, path: String): MenuBuilder {
    val prefix = if (path.isEmpty()) "" else "$path."

    for (slotConfig in config.getSubsections("${prefix}custom-slots")) {
        addCustomSlot(slotConfig)
    }

    return this
}

/**
 * Add every custom slot listed under `path.custom-slots`.
 *
 * @param config The config holding the section.
 * @param path The path of the section holding `custom-slots`, or empty for the config itself.
 * @return The builder.
 * @see addCustomSlot
 */
fun PageBuilder.addCustomSlots(config: Config, path: String): PageBuilder {
    val prefix = if (path.isEmpty()) "" else "$path."

    for (slotConfig in config.getSubsections("${prefix}custom-slots")) {
        addCustomSlot(slotConfig)
    }

    return this
}
