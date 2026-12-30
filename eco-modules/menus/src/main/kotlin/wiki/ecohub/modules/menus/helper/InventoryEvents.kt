package wiki.ecohub.modules.menus.helper

import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryClickEvent

/** Shorthand for the `event.whoClicked as Player` pattern used everywhere. */
val InventoryClickEvent.player: Player
    get() = this.whoClicked as Player
