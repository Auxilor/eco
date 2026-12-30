package wiki.ecohub.ui.display

import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.fast

/**
 * A display module that adds the item flags in `display.item-flags` to every item, if `display.enabled` is set.
 *
 * The flags the item already had are stored in its PDC, so they can be restored on revert.
 *
 * @param plugin The plugin.
 */
class ItemFlagDisplay(
    private val plugin: EcoPlugin
) : DisplayModule(plugin, DisplayPriority.HIGHEST) {
    @Volatile
    private var flags = emptySet<ItemFlag>()

    @Volatile
    private var enabled = false

    private val pdcKey = namespacedKeyOf(namespace = "libreforge", key = "display_flags")

    init {
        reload()
    }

    /**
     * Read `display.enabled` and `display.item-flags` again, warning about invalid flags.
     */
    fun reload() {
        enabled = plugin.configYml.getBool("display.enabled")

        val newFlags = mutableSetOf<ItemFlag>()

        for (flagName in plugin.configYml.getStrings("display.item-flags")) {
            try {
                newFlags += ItemFlag.valueOf(flagName.uppercase())
            } catch (_: IllegalArgumentException) {
                plugin.logger.warning("Invalid item flag for display.item-flags: $flagName")
                plugin.logger.warning("Valid options are: ${ItemFlag.entries.joinToString(", ") { it.name.lowercase() }}")
            }
        }

        flags = newFlags
    }

    override fun display(context: DisplayContext) {
        if (!enabled) {
            return
        }

        val flags = flags
        val fis = context.getItemStack().fast()

        fis.persistentDataContainer.set(pdcKey, PersistentDataType.STRING, flags.joinToString(","))
        flags.forEach { fis.addItemFlags(it) }
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun revert(itemStack: ItemStack) {
        if (!enabled) {
            return
        }

        val fis = itemStack.fast()

        flags.forEach { fis.removeItemFlags(it) }

        val existingFlags = fis.persistentDataContainer.get(pdcKey, PersistentDataType.STRING) ?: return

        fis.persistentDataContainer.remove(pdcKey)

        existingFlags.split(",").forEach { fis.addItemFlags(ItemFlag.valueOf(it)) }
    }
}
