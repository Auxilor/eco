package wiki.ecohub.rules.holder.slot

import org.bukkit.Bukkit
import org.bukkit.inventory.ItemStack
import java.lang.reflect.Field

/**
 * The server stack behind an item mirror. Mirrors are new objects on every read, so two reads of
 * one slot only show the same stack through its handle. Copies, such as mob equipment, have none.
 */
internal object ItemHandles {
    private val handleField: Field? = runCatching {
        Class.forName("${Bukkit.getServer().javaClass.`package`.name}.inventory.CraftItemStack")
            .getDeclaredField("handle")
            .apply { isAccessible = true }
    }.getOrNull()

    /**
     * The stack [item] mirrors, or null when it mirrors nothing.
     */
    fun handleOf(item: ItemStack): Any? =
        handleField?.takeIf { it.declaringClass.isInstance(item) }?.get(item)
}
