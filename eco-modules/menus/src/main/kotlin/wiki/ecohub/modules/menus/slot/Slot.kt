package wiki.ecohub.modules.menus.slot

import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.modules.menus.component.GUIComponent
import wiki.ecohub.modules.menus.menu.Menu
import java.util.function.Function

/**
 * A slot is an item in a GUI that can handle clicks.
 *
 * While you can create custom Slot implementations directly from this class,
 * it's heavily encouraged to extend [CustomSlot], which will abstract
 * internal functionality away.
 *
 * A lot of methods here are marked as default as in 6.43.0 the GUI system
 * was overhauled, but to preserve backwards compatibility, the new methods
 * had to be marked default, and many old methods became deprecated.
 */
interface Slot : GUIComponent {
    /**
     * Get the ItemStack that would be shown to a player.
     *
     * @param player The player.
     * @return The ItemStack.
     */
    fun getItemStack(player: Player): ItemStack

    /**
     * If the slot is captive. (Can items be placed in it).
     *
     * @param player The player.
     * @param menu   The menu.
     * @return If captive.
     */
    fun isCaptive(
        player: Player,
        menu: Menu
    ): Boolean = false

    /**
     * If the slot allows a certain item to be placed in it.
     *
     * @param player    The player.
     * @param menu      The menu.
     * @param itemStack The item; use null if the item is unknown.
     * @return If the item is allowed.
     */
    fun isAllowedCaptive(
        player: Player,
        menu: Menu,
        itemStack: ItemStack?
    ): Boolean = this.isCaptive(player, menu)

    /**
     * Get the actionable slot to be shown.
     *
     * This is mostly internal, if you want to implement custom slots you should
     * turn to [CustomSlot] or [ReactiveSlot], which abstract this
     * behaviour away.
     *
     * **Never** return `this` from this method. Always make sure that your
     * slots eventually delegate to a slot created by [Slot.builder].
     *
     * `this` is returned by default for backwards-compatibility.
     *
     * @param player The player.
     * @param menu   The menu.
     * @return The slot.
     */
    fun getActionableSlot(
        player: Player,
        menu: Menu
    ): Slot = this

    /**
     * If the slot is captive from empty.
     * If true, a captive item will be returned even if the item is the same as the rendered item.
     *
     * @return If captive from empty.
     */
    fun isCaptiveFromEmpty(): Boolean = false

    /**
     * If the slot should re-render the menu if clicked.
     *
     * @return If the slot should re-render.
     */
    @Deprecated("Use shouldRenderOnClick(ClickType) instead.")
    fun shouldRenderOnClick(): Boolean = shouldRenderOnClick(ClickType.LEFT)

    /**
     * If the slot should re-render the menu if clicked.
     *
     * @param clickType The click type.
     * @return If the slot should re-render.
     */
    fun shouldRenderOnClick(clickType: ClickType): Boolean = true

    override fun getRows(): Int = 1

    override fun getColumns(): Int = 1

    override fun getSlotAt(
        row: Int,
        column: Int
    ): Slot = this

    /**
     * Factories for slot builders.
     */
    companion object {
        /**
         * Create a builder for an empty (air) ItemStack.
         *
         * @return The builder.
         */
        @JvmStatic
        fun builder(): SlotBuilder = builder(SlotProvider { _, _ -> ItemStack(Material.AIR) })

        /**
         * Create a builder for an ItemStack.
         *
         * @param itemStack The ItemStack.
         * @return The builder.
         */
        @JvmStatic
        fun builder(itemStack: ItemStack): SlotBuilder = builder(SlotProvider { _, _ -> itemStack })

        /**
         * Create a builder for a TestableItem.
         *
         * @param item The item.
         * @return The builder.
         */
        @JvmStatic
        fun builder(item: TestableItem): SlotBuilder = builder(SlotProvider { _, _ -> item.getItem() })

        /**
         * Create a builder for a player-specific ItemStack.
         *
         * @param provider The provider.
         * @return The builder.
         */
        @JvmStatic
        @Deprecated("This method was written incorrectly, should have been a Player + Menu function. Use builder(SlotProvider) instead.")
        fun builder(provider: Function<Player, ItemStack>): SlotBuilder = builder(SlotProvider { player, _ -> provider.apply(player) })

        /**
         * Create a builder for a player-specific ItemStack.
         *
         * @param provider The provider.
         * @return The builder.
         */
        @JvmStatic
        fun builder(provider: SlotProvider): SlotBuilder = EcoSlotBuilder(provider)
    }
}
