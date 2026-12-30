package wiki.ecohub.modules.menus.view

import org.bukkit.inventory.view.builder.InventoryViewBuilder
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.ui.text.toComponent
import java.lang.reflect.Method

/** Sets the title of an inventory view builder. */
internal interface ViewTitle {
    /** Sets [title] on [handle]. */
    fun apply(handle: InventoryViewBuilder<*>, title: String): InventoryViewBuilder<*>
}

private object PaperViewTitle : ViewTitle {
    override fun apply(handle: InventoryViewBuilder<*>, title: String): InventoryViewBuilder<*> =
        handle.title(title.toComponent())
}

private object SpigotViewTitle : ViewTitle {
    // Resolved against the interface rather than the CraftBukkit implementation class, which
    // isn't public and so can't be invoked reflectively.
    private val method: Method by lazy {
        InventoryViewBuilder::class.java.getMethod("title", String::class.java)
    }

    override fun apply(handle: InventoryViewBuilder<*>, title: String): InventoryViewBuilder<*> =
        method.invoke(handle, title) as InventoryViewBuilder<*>
}

/** Sets view builder titles the way the server supports: a component on Paper, a string on Spigot. */
internal object ViewTitles {
    private val impl: ViewTitle =
        if (Platform.current.isPaper) PaperViewTitle else SpigotViewTitle

    /** Sets [title] on [handle], or leaves it alone when [title] is null. */
    @Suppress("UNCHECKED_CAST")
    fun <B : InventoryViewBuilder<*>> apply(handle: B, title: String?): B =
        if (title == null) handle else impl.apply(handle, title) as B
}
