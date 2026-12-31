package wiki.ecohub.modules.menus.page

import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.fast
import wiki.ecohub.game.item.isEcoEmpty
import wiki.ecohub.game.sound.AbstractPlayableSound
import wiki.ecohub.modules.menus.component.GUIComponent
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.slot.Slot
import kotlin.math.max
import kotlin.math.min

/**
 * A page change button.
 *
 * Shows an active item while a turn is possible, and an optional inactive item
 * on the first or last page. If no inactive item is set the button is hidden,
 * which is the legacy behaviour. The placeholders `%page%` and
 * `%max_page%` in the item display name and lore are substituted with the
 * current page and max page on every render. An optional sound is played when
 * the page turns.
 */
class PageChanger private constructor(
    /**
     * The direction to turn the page.
     */
    private val direction: Direction,

    /**
     * The item shown while a turn is possible.
     */
    private val activeItem: ItemStack,

    /**
     * The item shown on the first or last page, or null to hide the button.
     */
    private val inactiveItem: ItemStack?,

    /**
     * The sound played when the page turns, or null for silent.
     */
    private val sound: AbstractPlayableSound<*>?
) : GUIComponent {
    /**
     * Create a new page change button with no inactive item and no sound.
     *
     * @param itemStack The ItemStack to show while a turn is possible.
     * @param direction The direction.
     */
    constructor(
        itemStack: ItemStack,
        direction: Direction
    ) : this(direction, itemStack, null, null)

    override fun getRows(): Int = 1

    override fun getColumns(): Int = 1

    override fun getSlotAt(
        row: Int,
        column: Int,
        player: Player,
        menu: Menu
    ): Slot? {
        val page = menu.getPage(player)
        val maxPage = menu.getMaxPage(player)

        val inactive = page <= 1 && this.direction == Direction.BACKWARDS
            || page >= maxPage && this.direction == Direction.FORWARDS

        if (inactive) {
            if (this.inactiveItem == null) {
                return null
            }

            return Slot.builder(withPagePlaceholders(this.inactiveItem, page, maxPage)).build()
        }

        return Slot.builder(withPagePlaceholders(this.activeItem, page, maxPage))
            .onLeftClick { event, _, clickedMenu ->
                val clicker = event.whoClicked as Player
                val current = clickedMenu.getPage(clicker)
                val newPage = max(
                    a = 1,
                    b = min(
                        a = current + direction.change,
                        b = clickedMenu.getMaxPage(clicker)
                    )
                )

                if (newPage != current) {
                    clickedMenu.setState(clicker, Page.PAGE_KEY, newPage)
                    clickedMenu.callEvent(clicker, PageChangeEvent(newPage, current))

                    this.sound?.playTo(clicker)
                }
            }
            .build()
    }

    /**
     * Builder for [PageChanger].
     *
     * @constructor Create a new builder.
     * @param direction The direction.
     */
    class Builder internal constructor(
        /**
         * The direction.
         */
        private val direction: Direction
    ) {
        /**
         * The active item.
         */
        private var activeItem: ItemStack? = null

        /**
         * The inactive item.
         */
        private var inactiveItem: ItemStack? = null

        /**
         * The sound.
         */
        private var sound: AbstractPlayableSound<*>? = null

        /**
         * Set the item shown while a turn is possible.
         *
         * @param item The item.
         * @return The builder.
         */
        fun active(item: ItemStack): Builder {
            this.activeItem = item
            return this
        }

        /**
         * Set the item shown on the first or last page.
         *
         * If null the button is hidden on that page, which is the default.
         *
         * @param item The item, or null to hide.
         * @return The builder.
         */
        fun inactive(item: ItemStack?): Builder {
            this.inactiveItem = item
            return this
        }

        /**
         * Set the sound played when the page turns.
         *
         * @param sound The sound, or null for silent.
         * @return The builder.
         */
        fun sound(sound: AbstractPlayableSound<*>?): Builder {
            this.sound = sound
            return this
        }

        /**
         * Build the page changer.
         *
         * @return The page changer.
         * @throws IllegalStateException If no active item has been set.
         */
        fun build(): PageChanger {
            val activeItem = checkNotNull(this.activeItem) { "active item must be set" }

            return PageChanger(this.direction, activeItem, this.inactiveItem, this.sound)
        }
    }

    /**
     * The direction to change the page.
     *
     * @constructor Create a new direction.
     * @property change The amount of pages to change by.
     */
    enum class Direction(
        /**
         * The amount of pages to change by.
         */
        val change: Int
    ) {
        /**
         * Increment the page by 1.
         */
        FORWARDS(1),

        /**
         * Decrement the page by 1.
         */
        BACKWARDS(-1)
    }

    /**
     * Helpers shared by page changers.
     */
    companion object {
        /**
         * Substitute the page placeholders in an item's display name and lore.
         *
         * The item is only cloned if it actually contains a placeholder; otherwise
         * the passed item is returned unchanged.
         *
         * @param item    The item.
         * @param page    The current page.
         * @param maxPage The max page.
         * @return The item with placeholders substituted.
         */
        private fun withPagePlaceholders(
            item: ItemStack,
            page: Int,
            maxPage: Int
        ): ItemStack {
            if (item.isEcoEmpty) {
                return item
            }

            val fast = item.fast()
            val name = fast.getDisplayNameComponent()
            val lore = fast.getLoreComponents()
            val newName = substitute(name, page, maxPage)
            val newLore = lore.map { substitute(it, page, maxPage) }

            if (newName == name && newLore == lore) {
                return item
            }

            return item.clone().fast().apply {
                if (newName != name) {
                    setDisplayName(newName)
                }

                if (newLore != lore) {
                    setLoreComponents(newLore)
                }
            }.unwrap()
        }

        /**
         * Substitute the page placeholders in a component.
         *
         * @param component The component.
         * @param page      The current page.
         * @param maxPage   The max page.
         * @return The substituted component.
         */
        private fun substitute(
            component: Component,
            page: Int,
            maxPage: Int
        ): Component = component
            .replaceText { it.matchLiteral("%page%").replacement(page.toString()) }
            .replaceText { it.matchLiteral("%max_page%").replacement(maxPage.toString()) }

        /**
         * Create a new page changer builder.
         *
         * @param direction The direction.
         * @return The builder.
         */
        @JvmStatic
        fun builder(direction: Direction): Builder = Builder(direction)
    }
}
