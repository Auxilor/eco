package wiki.ecohub.modules.menus.view

import org.bukkit.Location
import org.bukkit.entity.HumanEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.InventoryView
import org.bukkit.inventory.MenuType
import org.bukkit.inventory.Merchant
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.ui.text.toComponent

/**
 * Builders for servers before 1.21.4, which have no Bukkit view builders. Views are created
 * with [MenuType.Typed.create], so they are always virtual: a location is ignored.
 */
internal open class LegacyViewBuilder<V : InventoryView>(
    /** The menu type to create. */
    protected val type: MenuType.Typed<*, *>,
    /** The title, or null for the default. */
    protected var title: String? = null
) : ViewBuilder<V> {
    override fun title(title: String?): ViewBuilder<V> = apply {
        this.title = title
    }

    @Suppress("UNCHECKED_CAST")
    override fun build(player: Player): V = LegacyViewTitles.create(type, player, title) as V

    override fun copy(): ViewBuilder<V> = LegacyViewBuilder(type, title)
}

/** A [LegacyViewBuilder] for location views; the location and reach check are ignored. */
internal class LegacyLocationViewBuilder<V : InventoryView>(
    type: MenuType.Typed<*, *>,
    title: String? = null
) : LegacyViewBuilder<V>(type, title), LocationViewBuilder<V> {
    override fun title(title: String?): LocationViewBuilder<V> = apply {
        this.title = title
    }

    override fun location(location: Location): LocationViewBuilder<V> = this

    override fun checkReachable(checkReachable: Boolean): LocationViewBuilder<V> = this

    override fun copy(): LocationViewBuilder<V> = LegacyLocationViewBuilder(type, title)
}

/**
 * Before 1.21.4 a merchant view can only be made by opening it, so [build] opens the view too,
 * with the merchant's own title.
 */
internal class LegacyMerchantViewBuilder(
    private var merchant: Merchant? = null
) : MerchantViewBuilder<InventoryView> {
    override fun title(title: String?): MerchantViewBuilder<InventoryView> = this

    override fun merchant(merchant: Merchant): MerchantViewBuilder<InventoryView> = apply {
        this.merchant = merchant
    }

    override fun checkReachable(checkReachable: Boolean): MerchantViewBuilder<InventoryView> = this

    override fun build(player: Player): InventoryView =
        player.openMerchant(requireNotNull(merchant) { "No merchant set" }, true)
            ?: error("Could not open merchant view")

    override fun open(player: Player): InventoryView = build(player)

    override fun copy(): MerchantViewBuilder<InventoryView> = LegacyMerchantViewBuilder(merchant)
}

private interface LegacyViewTitle {
    fun create(type: MenuType.Typed<*, *>, player: HumanEntity, title: String): InventoryView
}

private object PaperLegacyViewTitle : LegacyViewTitle {
    override fun create(type: MenuType.Typed<*, *>, player: HumanEntity, title: String): InventoryView =
        type.create(player, title.toComponent())
}

private object SpigotLegacyViewTitle : LegacyViewTitle {
    @Suppress("DEPRECATION")
    override fun create(type: MenuType.Typed<*, *>, player: HumanEntity, title: String): InventoryView =
        type.create(player, title)
}

private object LegacyViewTitles {
    private val impl: LegacyViewTitle =
        if (Platform.current.isPaper) PaperLegacyViewTitle else SpigotLegacyViewTitle

    @Suppress("DEPRECATION")
    fun create(type: MenuType.Typed<*, *>, player: HumanEntity, title: String?): InventoryView =
        if (title == null) type.create(player, type.defaultTitle) else impl.create(type, player, title)
}
