package com.willfp.eco.internal.items.templates

import com.willfp.eco.core.items.Items
import com.willfp.eco.core.items.args.LookupArgParser
import java.util.function.Predicate
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta

/**
 * Sets a data component from a `flag:value` argument, or a bare `flag` when [parse] accepts null.
 *
 * Does nothing on versions without the component.
 */
abstract class ComponentArgParser(
    private val flag: String,
    private val component: String
) : LookupArgParser {
    /**
     * The component value for the text after `flag:`, null for a bare flag, or null if invalid.
     */
    abstract fun parse(value: String?): Any?

    override fun parseArguments(args: Array<out String>, meta: ItemMeta): Predicate<ItemStack>? = null

    override fun modifyItem(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        val argument = args.firstOrNull {
            it.equals(flag, ignoreCase = true) || it.startsWith("$flag:", ignoreCase = true)
        }

        val value = argument?.let { parse(if (":" in it) it.substringAfter(":") else null) }
        val result = value?.let { Items.withComponents(item, mapOf(component to it)) }

        if (result == null || !result.isSuccessful) {
            return null
        }

        item.itemMeta = result.item.itemMeta
        val expected = Items.getComponent(item, component)

        return Predicate { Items.getComponent(it, component) == expected }
    }

    override fun isKeptBy(original: ItemStack, resolved: ItemStack): Boolean =
        Items.getComponent(original, component) == Items.getComponent(resolved, component)
}
