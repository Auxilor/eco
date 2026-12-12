package com.willfp.eco.internal.spigot.recipes.workstation

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.packet.PacketEvent
import com.willfp.eco.core.packet.PacketListener
import com.willfp.eco.core.recipe.workstation.BrewingRecipe
import com.willfp.eco.core.recipe.workstation.WorkstationRecipes
import com.willfp.eco.core.scheduling.EcoTask
import com.willfp.eco.internal.spigot.proxies.WorkstationPacketProxy
import org.bukkit.Location
import org.bukkit.block.BrewingStand
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.BrewingStandFuelEvent
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryType
import java.util.concurrent.ConcurrentHashMap

class BrewingPacketHandler(private val plugin: EcoPlugin) : PacketListener, Listener {

    private val pendingBrews = ConcurrentHashMap<Location, EcoTask>()
    private val progressTasks = ConcurrentHashMap<Location, EcoTask>()

    private val fuel = BrewingFuel(plugin)

    init {
        WorkstationRecipes.registerBrewCancelHook { cancelBrew(it) }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onShiftClickIngredient(event: InventoryClickEvent) {
        if (event.inventory.type != InventoryType.BREWING) return
        if (!event.isShiftClick && event.rawSlot != FUEL_SLOT) return
        val player = event.whoClicked as? Player ?: return
        val location = event.inventory.location ?: return
        if (pendingBrews.containsKey(location)) return
        plugin.scheduler.at(location).run {
            scheduleReadyBrew(location, player)
        }
    }

    override fun onReceive(event: PacketEvent) {
        val slotNum = plugin.getProxy(WorkstationPacketProxy::class.java)
            .getContainerClickSlot(event.packet) ?: return

        val player = event.player
        if (player.openInventory.topInventory.type != InventoryType.BREWING) return

        val cursor = player.itemOnCursor
        if (cursor == null || cursor.type.isAir) return

        if (slotNum == 3) {
            val recipe = WorkstationRecipes.getAll(BrewingRecipe::class.java)
                .firstOrNull { it.ingredient.matches(cursor) } ?: return
            event.isCancelled = true
            plugin.scheduler.on(player).run {
                val topInventory = player.openInventory.topInventory
                if (topInventory.type != InventoryType.BREWING) return@run
                val toPlace = cursor.clone().apply { amount = 1 }
                topInventory.setItem(3, toPlace)
                if (cursor.amount <= 1) player.setItemOnCursor(null)
                else cursor.amount--
                player.updateInventory()
                val location = topInventory.location?.block?.location ?: return@run
                scheduleBrew(location, recipe, player)
            }
        } else if (slotNum == FUEL_SLOT) {
            val isRequiredFuel = WorkstationRecipes.getAll(BrewingRecipe::class.java)
                .any { it.requiredFuel?.matches(cursor) == true }
            if (!isRequiredFuel) return
            event.isCancelled = true
            plugin.scheduler.on(player).run {
                val topInventory = player.openInventory.topInventory
                if (topInventory.type != InventoryType.BREWING) return@run
                val current = topInventory.getItem(FUEL_SLOT)
                if (current != null && !current.type.isAir) return@run
                topInventory.setItem(FUEL_SLOT, cursor.clone())
                player.setItemOnCursor(null)
                player.updateInventory()
                val location = topInventory.location?.block?.location ?: return@run
                if (!pendingBrews.containsKey(location)) {
                    scheduleReadyBrew(location, player)
                }
            }
        } else if (slotNum in 0..2) {
            val matches = WorkstationRecipes.getAll(BrewingRecipe::class.java)
                .any { it.base.matches(cursor) }
            if (!matches) return
            event.isCancelled = true
            plugin.scheduler.on(player).run {
                val topInventory = player.openInventory.topInventory
                if (topInventory.type != InventoryType.BREWING) return@run
                val current = topInventory.getItem(slotNum)
                if (current != null && !current.type.isAir) return@run
                val toPlace = cursor.clone().apply { amount = 1 }
                topInventory.setItem(slotNum, toPlace)
                if (cursor.amount <= 1) player.setItemOnCursor(null)
                else cursor.amount--
                player.updateInventory()
            }
        }
    }

    fun cancelBrew(location: Location) {
        pendingBrews.remove(location)?.cancel()
        progressTasks.remove(location)?.cancel()
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onFuel(event: BrewingStandFuelEvent) {
        fuel.recordRefill(event)
    }

    private fun scheduleReadyBrew(location: Location, player: Player) {
        val brewer = (location.block.state as? BrewingStand)?.inventory ?: return
        WorkstationRecipes.getAll(BrewingRecipe::class.java)
            .firstOrNull { recipe ->
                brewer.ingredient?.let { recipe.ingredient.matches(it) } == true &&
                    (0..2).any { slot -> recipe.base.matches(brewer.getItem(slot)) }
            }
            ?.let { scheduleBrew(location, it, player) }
    }

    private fun scheduleBrew(location: Location, recipe: BrewingRecipe, animPlayer: Player? = null) {
        cancelBrew(location)

        val stand = location.block.state as? BrewingStand ?: return
        if (!fuel.canBrew(stand, recipe)) return
        val brewTime = fuel.brewTime(stand, recipe)
        if (animPlayer != null) {
            startProgress(location, animPlayer, brewTime)
        }

        pendingBrews[location] = plugin.scheduler.at(location).runLater(brewTime.toLong()) {
            pendingBrews.remove(location)
            progressTasks.remove(location)?.cancel()

            val state = location.block.state as? BrewingStand ?: return@runLater
            val brewer = state.inventory
            val ingredient = brewer.ingredient ?: return@runLater
            if (!recipe.ingredient.matches(ingredient)) return@runLater

            val matchedSlots = (0..2).filter { recipe.base.matches(brewer.getItem(it)) }
            if (matchedSlots.isEmpty()) return@runLater
            if (!fuel.canBrew(state, recipe)) return@runLater
            fuel.consume(state, recipe)

            val remainingIngredient = ingredient.clone()
            if (remainingIngredient.amount <= 1) brewer.ingredient = null
            else { remainingIngredient.amount--; brewer.ingredient = remainingIngredient }

            val item = recipe.output?.clone() ?: return@runLater
            matchedSlots.forEach { brewer.setItem(it, item.clone()) }
            WorkstationRecipes.fireBrewCompleted(location, recipe, matchedSlots)
        }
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
        progressTask = plugin.scheduler.at(location).runTimer(0L, 10L) {
            step++
            if (step > totalSteps || player.openInventory.topInventory.type != InventoryType.BREWING) {
                progressTask?.cancel()
                progressTasks.remove(location)
                return@runTimer
            }
            val normalized = (400 * (totalSteps - step) / totalSteps).coerceAtLeast(0)
            nmsPacket.sendContainerDataPacket(player, containerId, normalized)
        }
        progressTasks[location] = progressTask!!
    }

    private companion object {
        const val FUEL_SLOT = 4
    }
}
