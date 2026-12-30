@file:Suppress("UnstableApiUsage")

package wiki.ecohub.modules.menus.helper

import org.bukkit.entity.Player
import org.bukkit.inventory.InventoryView
import org.bukkit.inventory.MenuType
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.menu.MenuUtils
import wiki.ecohub.modules.menus.menu.RenderedInventory
import wiki.ecohub.modules.menus.menu.trackedForceRendered
import wiki.ecohub.modules.menus.view.EcoWorkstation
import wiki.ecohub.modules.menus.view.defaultTitle

private val hasMenuTypes: Boolean =
    runCatching { Class.forName("org.bukkit.inventory.MenuType") }.isSuccess

/**
 * Open a workstation menu not tied to any block.
 */
fun Player.openWorkstation(workstation: EcoWorkstation): InventoryView =
    if (hasMenuTypes) {
        MenuTypeWorkstations.open(this, workstation)
    } else {
        PaperWorkstations.open(this, workstation)
    }

private object MenuTypeWorkstations {
    fun open(player: Player, workstation: EcoWorkstation): InventoryView {
        val menuType = when (workstation) {
            EcoWorkstation.ANVIL -> MenuType.ANVIL
            EcoWorkstation.CARTOGRAPHY_TABLE -> MenuType.CARTOGRAPHY_TABLE
            EcoWorkstation.CRAFTING_TABLE -> MenuType.CRAFTING
            EcoWorkstation.GRINDSTONE -> MenuType.GRINDSTONE
            EcoWorkstation.LOOM -> MenuType.LOOM
            EcoWorkstation.SMITHING_TABLE -> MenuType.SMITHING
            EcoWorkstation.STONECUTTER -> MenuType.STONECUTTER
        }
        val view = menuType.create(player, menuType.defaultTitle)
        player.openInventory(view)
        return view
    }
}

/**
 * Opens workstations on Paper 1.21, which has no [MenuType] but has a method for each of them.
 */
private object PaperWorkstations {
    fun open(player: Player, workstation: EcoWorkstation): InventoryView {
        val view = when (workstation) {
            EcoWorkstation.ANVIL -> player.openAnvil(null, true)
            EcoWorkstation.CARTOGRAPHY_TABLE -> player.openCartographyTable(null, true)
            EcoWorkstation.CRAFTING_TABLE -> player.openWorkbench(null, true)
            EcoWorkstation.GRINDSTONE -> player.openGrindstone(null, true)
            EcoWorkstation.LOOM -> player.openLoom(null, true)
            EcoWorkstation.SMITHING_TABLE -> player.openSmithingTable(null, true)
            EcoWorkstation.STONECUTTER -> player.openStonecutter(null, true)
        }
        return view ?: error("Could not open $workstation")
    }
}

/**
 * The eco [Menu] this player currently has open, or null if the player has no eco menu open.
 *
 * Inventories that are not eco menus are not reported here.
 *
 * @see MenuUtils.getOpenMenu
 */
val Player.openMenu: Menu?
    get() = MenuUtils.getOpenMenu(this)

/**
 * Stop forcing a rendered menu to be treated as open for this player.
 */
fun Player.removeForcedRenderedInventory() {
    trackedForceRendered.remove(this.uniqueId)
}

/**
 * The rendered menu this player has open, or null if none.
 *
 * A menu forced open before its inventory is shown takes priority over the open top inventory.
 */
val Player.renderedInventory: RenderedInventory?
    get() = trackedForceRendered[this.uniqueId]
        ?: this.openInventory.topInventory.asRenderedInventory()
