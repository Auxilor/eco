package wiki.ecohub.modules.recipe.workstation

import org.bukkit.Location
import org.bukkit.block.BrewingStand
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.BrewingStandFuelEvent
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.nms.packet.WorkstationPacketProxy
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.EcoTask
import wiki.ecohub.game.block.container
import wiki.ecohub.game.item.locationOrNull
import java.util.concurrent.ConcurrentHashMap

private const val INGREDIENT_SLOT = 3

/**
 * Lets players place eco brewing ingredients and bases into brewing stands, and runs eco brews.
 *
 * Handles clicks on brewing stand slots itself, since vanilla refuses items that are not valid brewing ingredients,
 * and schedules the brew with its progress animation.
 *
 * @param plugin The plugin, used for scheduling and the packet proxy.
 */
class BrewingListener(private val plugin: EcoPlugin) : Listener {

    private val pendingBrews = ConcurrentHashMap<Location, EcoTask>()
    private val progressTasks = ConcurrentHashMap<Location, EcoTask>()

    private val fuel = BrewingFuel(plugin)

    init {
        WorkstationRecipes.registerBrewCancelHook { cancelBrew(it) }
    }

    /**
     * Start an eco brew when a player shift-clicks an ingredient, or clicks fuel, into a brewing stand.
     *
     * @param event The click event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onShiftClickIngredient(event: InventoryClickEvent) {
        if (event.inventory.type != InventoryType.BREWING) return
        if (!event.isShiftClick && event.rawSlot != FUEL_SLOT) return
        val player = event.whoClicked as? Player ?: return
        val location = event.inventory.locationOrNull ?: return
        if (pendingBrews.containsKey(location)) return
        plugin.scheduler.atLocation(location).run {
            scheduleReadyBrew(location, player)
        }
    }

    /**
     * Place the item on the cursor when a player clicks a slot that an eco brew takes it in.
     *
     * @param event The click event.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onPlace(event: InventoryClickEvent) {
        val player = event.whoClicked as? Player
        val cursor = event.cursor
        if (player == null || !event.isPlacing(InventoryType.BREWING)) return

        val recipes = WorkstationRecipes.getAll(BrewingRecipe::class.java)
        val slot = event.rawSlot
        val recipe = when (slot) {
            INGREDIENT_SLOT -> recipes.firstOrNull { it.ingredient.matches(cursor) }
            FUEL_SLOT -> recipes.firstOrNull { it.requiredFuel?.matches(cursor) == true }
            else -> recipes.firstOrNull { it.base.matches(cursor) }
        } ?: return

        event.isCancelled = true
        plugin.scheduler.onEntity(player).run {
            val held = player.itemOnCursor
            when {
                !held.isSimilar(cursor) -> Unit
                slot == INGREDIENT_SLOT -> placeIngredient(player, held, recipe)
                slot == FUEL_SLOT -> placeFuel(player, held)
                else -> placeBase(player, held, slot)
            }
        }
    }

    private fun placeIngredient(player: Player, cursor: ItemStack, recipe: BrewingRecipe) {
        val topInventory = player.openInventory.topInventory
        if (topInventory.type != InventoryType.BREWING) return

        player.placeOneFromCursor(cursor, topInventory, INGREDIENT_SLOT)
        val isPlaced = recipe.ingredient.matches(topInventory.getItem(INGREDIENT_SLOT))
        val location = topInventory.takeIf { isPlaced }?.locationOrNull?.run { block.location } ?: return
        scheduleReadyBrew(location, player)
    }

    private fun placeFuel(player: Player, cursor: ItemStack) {
        val topInventory = player.openInventory.topInventory
        if (topInventory.type != InventoryType.BREWING || !topInventory.isSlotEmpty(FUEL_SLOT)) return

        topInventory.setItem(FUEL_SLOT, cursor.clone())
        player.setItemOnCursor(null)
        player.updateInventory()
        val location = topInventory.locationOrNull?.run { block.location } ?: return
        if (!pendingBrews.containsKey(location)) {
            scheduleReadyBrew(location, player)
        }
    }

    private fun placeBase(player: Player, cursor: ItemStack, slot: Int) {
        val topInventory = player.openInventory.topInventory
        if (topInventory.type != InventoryType.BREWING || !topInventory.isSlotEmpty(slot)) return

        player.placeOneFromCursor(cursor, topInventory, slot)
        val location = topInventory.locationOrNull?.run { block.location } ?: return
        if (!pendingBrews.containsKey(location)) {
            scheduleReadyBrew(location, player)
        }
    }

    /**
     * Cancel any pending brew and progress animation at a brewing stand.
     *
     * @param location The brewing stand location.
     */
    fun cancelBrew(location: Location) {
        pendingBrews.remove(location)?.cancel()
        progressTasks.remove(location)?.cancel()
    }

    /**
     * Record the fuel a brewing stand refills itself with, so a required fuel can pay for an eco brew.
     *
     * @param event The fuel event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onFuel(event: BrewingStandFuelEvent) {
        fuel.recordRefill(event)
    }

    private fun scheduleReadyBrew(location: Location, player: Player) {
        val brewer = (location.block.container as? BrewingStand)?.inventory ?: return
        WorkstationRecipes.getAll(BrewingRecipe::class.java)
            .firstOrNull { recipe ->
                brewer.ingredient?.let { recipe.ingredient.matches(it) } == true &&
                    (0..2).any { slot -> recipe.base.matches(brewer.getItem(slot)) }
            }
            ?.let { scheduleBrew(location, it, player) }
    }

    private fun scheduleBrew(location: Location, recipe: BrewingRecipe, animPlayer: Player? = null) {
        cancelBrew(location)

        val stand = location.block.container as? BrewingStand ?: return
        if (!fuel.canBrew(stand, recipe)) return
        val brewTime = fuel.brewTime(stand, recipe)
        if (animPlayer != null) {
            startProgress(location, animPlayer, brewTime)
        }

        pendingBrews[location] = plugin.scheduler.atLocation(location).runLater(brewTime.toLong()) {
            pendingBrews.remove(location)
            progressTasks.remove(location)?.cancel()
            completeBrew(location, recipe)
        }
    }

    private fun completeBrew(location: Location, recipe: BrewingRecipe) {
        val state = location.block.container as? BrewingStand ?: return
        val brewer = state.inventory
        val ingredient = brewer.ingredient ?: return
        if (!recipe.ingredient.matches(ingredient)) return

        val matchedSlots = (0..2).filter { recipe.base.matches(brewer.getItem(it)) }
        if (matchedSlots.isEmpty() || !fuel.canBrew(state, recipe)) return
        if (!WorkstationRecipes.isBrewAllowed(location, recipe, matchedSlots)) return
        fuel.consume(state, recipe)
        brewer.useOneIngredient(ingredient)

        val item = recipe.output?.clone() ?: return
        matchedSlots.forEach { brewer.setItem(it, item.clone()) }
        WorkstationRecipes.fireBrewCompleted(location, recipe, matchedSlots)
    }

    private fun startProgress(location: Location, player: Player, brewTime: Int) {
        val nmsPacket = plugin.getProxy(WorkstationPacketProxy::class.java)
        val containerId = nmsPacket.getOpenContainerId(player)

        if (containerId < 0) {
            return
        }

        val totalSteps = (brewTime / 10).coerceAtLeast(1)
        var step = 0
        var progressTask: EcoTask? = null
        progressTask = plugin.scheduler.atLocation(location).runTimer(delay = 0L, repeat = 10L) {
            step++
            if (step > totalSteps || player.openInventory.topInventory.type != InventoryType.BREWING) {
                progressTask?.cancel()
                progressTasks.remove(location)
            } else {
                val normalized = (FULL_PROGRESS * (totalSteps - step) / totalSteps).coerceAtLeast(0)
                nmsPacket.sendContainerDataPacket(player, containerId, normalized)
            }
        }
        progressTasks[location] = progressTask
    }

    private companion object {
        const val FUEL_SLOT = 4
        const val FULL_PROGRESS = 400
    }
}
