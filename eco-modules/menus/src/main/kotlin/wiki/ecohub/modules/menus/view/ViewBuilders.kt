package wiki.ecohub.modules.menus.view

import org.bukkit.inventory.InventoryView
import org.bukkit.inventory.view.MerchantView
import org.bukkit.inventory.MenuType
import org.bukkit.inventory.view.builder.InventoryViewBuilder
import org.bukkit.inventory.view.builder.LocationInventoryViewBuilder
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.modules.menus.menu.Menu

/**
 * Create [ViewBuilder]s: server-software-agnostic versions of Bukkit's
 * [InventoryViewBuilder]s.
 *
 * Use these instead of [MenuType.Typed.builder] directly - the Bukkit builders
 * take their title in a different type on Spigot than on Paper, so calling them from a
 * plugin compiled against one fails at runtime on the other.
 *
 * These builders are for vanilla-backed views (anvils, merchants, and the like).
 * For a regular chest-style GUI, use [Menu].
 *
 * Before 1.21.4, views are always virtual, so a location is ignored, and a merchant view
 * is opened as soon as it is built, with the merchant's own title.
 */
object ViewBuilders {
    private val hasBukkitBuilders: Boolean
        get() = Prerequisite.hasVersion(major = 1, minor = 21, patch = 4).isMet

    /**
     * Create a builder for any menu type.
     *
     * @param V    The type of eco view created by the builder.
     * @param BV   The type of Bukkit view backing it.
     * @param type The menu type.
     * @return The builder.
     */
    @JvmStatic
    fun <V : InventoryView, BV : InventoryView> from(
        type: MenuType.Typed<BV, out InventoryViewBuilder<BV>>
    ): ViewBuilder<V> =
        if (hasBukkitBuilders) BukkitViewBuilders.typed(type) else LegacyViewBuilder(type)

    /**
     * Create a builder for a menu type backed by a block in the world, for example
     * [MenuType.ANVIL] or [MenuType.ENCHANTMENT].
     *
     * @param V    The type of eco view created by the builder.
     * @param BV   The type of Bukkit view backing it.
     * @param type The menu type.
     * @return The builder.
     */
    @JvmStatic
    fun <V : InventoryView, BV : InventoryView> location(
        type: MenuType.Typed<BV, LocationInventoryViewBuilder<BV>>
    ): LocationViewBuilder<V> =
        if (hasBukkitBuilders) BukkitViewBuilders.location(type) else LegacyLocationViewBuilder(type)

    /**
     * Create a builder for [MenuType.MERCHANT], the villager trading screen.
     *
     * @return The builder.
     */
    @JvmStatic
    fun merchant(): MerchantViewBuilder<InventoryView> =
        if (hasBukkitBuilders) BukkitViewBuilders.merchant() else LegacyMerchantViewBuilder()
}

private object BukkitViewBuilders {
    fun <V : InventoryView, BV : InventoryView> typed(
        type: MenuType.Typed<BV, out InventoryViewBuilder<BV>>
    ): ViewBuilder<V> = EcoViewBuilder<V, BV, InventoryViewBuilder<BV>>(
        ViewTitles.apply(type.builder(), type.defaultTitle)
    )

    fun <V : InventoryView, BV : InventoryView> location(
        type: MenuType.Typed<BV, LocationInventoryViewBuilder<BV>>
    ): LocationViewBuilder<V> = EcoLocationViewBuilder<V, BV>(ViewTitles.apply(type.builder(), type.defaultTitle))

    fun merchant(): MerchantViewBuilder<InventoryView> =
        EcoMerchantViewBuilder<InventoryView, MerchantView>(
            ViewTitles.apply(MenuType.MERCHANT.builder(), MenuType.MERCHANT.defaultTitle)
        )
}
