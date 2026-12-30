package wiki.ecohub.modules.recipe.crafting

import org.bukkit.Material
import org.bukkit.entity.HumanEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.PrepareItemCraftEvent
import org.bukkit.inventory.CraftingInventory
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.isEcoEmpty
import wiki.ecohub.game.item.lookup.GroupedTestableItems
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.item.lookup.TestableStack
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.math.max
import kotlin.math.min

private const val GRID_SIZE = 9

/**
 * Handles eco recipes that need more than one item in a slot, taking the right amount from each slot and multiplying the result on shift-click.
 *
 * @param plugin The plugin, used for scheduling.
 */
class StackedRecipeListener(
    private val plugin: EcoPlugin
) : Listener {
    private val shiftCrafting: MutableSet<UUID> = ConcurrentHashMap.newKeySet()

    /**
     * Vanilla repeats a shift-click craft while the result matches, taking one item per slot each time.
     * The stacked craft has already been paid for, so clear the result to end that loop.
     * Runs at MONITOR so a plugin setting the result at HIGHEST cannot restart the loop.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun stopShiftCraftRepeat(event: PrepareItemCraftEvent) {
        if (event.viewers.none { it.uniqueId in shiftCrafting }) {
            return
        }

        event.inventory.result = null
    }

    /*
    If you think you can fix this code, you're wrong.
    Or, pray to whatever god you have that you can figure it out.
    Best of luck, you're going to need it.
     */
    /**
     * Implementation notes:
     * - `var maxCraftable = Math.floorDiv(output.maxStackSize, output.amount).coerceAtLeast(1)`: Don't allow crafting above the max stack size of the output
     * - `val existingResult = inventory.result`: Run this first before the deduction or shift-clicking breaks
     * - `inventory.setItem(index + 1, item.clone())`: Everything below this point is unreadable garbage
     *   If you want to modify the behaviour of stacked recipes, then
     *   change the code above. The code after this just sets the items
     *   in the inventory, despite bridge trying to stop me.
     * - `inventory.setItem(index + 1, item.clone())`: Do it twice because bridge hates me
     *   Everything has to be cloned because the inventory changes the item
     * - `inventory.matrix = inventory.matrix.also { it[index] = newItem }`: Just use every method possible to set the item
     * - `if (inventory.matrix[index] != null)`: Just to be safe, modify the instance (safe check) Using ?. causes a warning.
     * - `existingResult ?: return`: Multiply the result by the amount to craft if shift-clicking
     *
     * Use un-cloned version first.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handleStacks(event: InventoryClickEvent) {
        val inventory = event.clickedInventory as? CraftingInventory ?: return
        if (event.slot != 0 || inventory.getItem(event.slot).isEcoEmpty) {
            return
        }

        val recipe = Recipes.getMatch(inventory.matrix) ?: return
        val handler = handlers.firstOrNull { recipe::class.java.isAssignableFrom(it.recipeType) } ?: return
        val maxCraftable = countMaxCraftable(inventory, recipe, handler) ?: return

        val existingResult = inventory.result

        if (event.isShiftClick) {
            stopRepeatThisTick(event.whoClicked)
        }

        val timesCrafted = if (event.isShiftClick) maxCraftable else 1
        val deductionData = handler.makeData(recipe)

        for (i in 0 until GRID_SIZE) {
            val item = inventory.matrix.getOrNull(i) ?: continue

            findPart(recipe, handler, i, item, deductionData)?.let { part ->
                deduct(inventory, event.whoClicked, i, item, part.getItem().amount * timesCrafted)
            }
        }

        existingResult ?: return

        existingResult.amount *= timesCrafted
        inventory.result = existingResult
    }

    private fun stopRepeatThisTick(player: HumanEntity) {
        val playerId = player.uniqueId

        shiftCrafting.add(playerId)
        plugin.scheduler.onEntity(player)
            .onRetired { shiftCrafting.remove(playerId) }
            .run { shiftCrafting.remove(playerId) }
    }

    /**
     * How many times [recipe] can be crafted from [inventory], or null if it has no stacked parts.
     */
    private fun countMaxCraftable(inventory: CraftingInventory, recipe: CraftingRecipe, handler: StackedRecipeHandler): Int? {
        val data = handler.makeData(recipe)
        val output = recipe.getOutput()
        var isStackedRecipe = false
        var maxCraftable = Math.floorDiv(output.maxStackSize, output.amount).coerceAtLeast(1)

        for (i in 0 until GRID_SIZE) {
            val item = inventory.matrix.getOrNull(i) ?: continue

            findPart(recipe, handler, i, item, data)?.let { part ->
                isStackedRecipe = isStackedRecipe || part is TestableStack
                maxCraftable = min(a = maxCraftable, b = Math.floorDiv(item.amount, part.getItem().amount))
            }
        }

        return maxCraftable.takeIf { isStackedRecipe }
    }

    private fun findPart(
        recipe: CraftingRecipe,
        handler: StackedRecipeHandler,
        index: Int,
        item: ItemStack,
        data: Any?
    ): TestableItem? {
        val part = handler.getPart(recipe, index, item, data)

        return if (part is GroupedTestableItems) part.getMatchingChild(item) else part
    }

    private fun deduct(inventory: CraftingInventory, player: HumanEntity, index: Int, item: ItemStack, used: Int) {
        val amount = max(a = item.amount - used, b = 0)

        if (amount == 0) {
            @Suppress("DEPRECATION")
            item.type = Material.AIR
        }
        item.amount = amount

        inventory.setItem(index + 1, item.clone())
        runTwice(player) {
            val newItem = item.clone()
            inventory.matrix = inventory.matrix.also { it[index] = newItem }
            inventory.setItem(index + 1, newItem)
            @Suppress("SENSELESS_COMPARISON")
            if (inventory.matrix[index] != null) {
                inventory.matrix[index]?.amount = amount
            }
        }
    }

    private fun runTwice(player: HumanEntity, block: () -> Unit) {
        block()
        plugin.scheduler.onEntity(player).run(block)
    }

    /**
     * The registered stacked recipe handlers.
     */
    companion object {
        private val handlers = CopyOnWriteArrayList<StackedRecipeHandler>()

        /**
         * Register a handler for a recipe type.
         *
         * @param handler The handler.
         */
        fun registerHandler(handler: StackedRecipeHandler) {
            handlers.add(handler)
        }
    }
}

/**
 * Reads the parts of one type of crafting recipe for stacked crafting.
 */
interface StackedRecipeHandler {
    /**
     * Make per-craft data, such as matching state, before the parts are read.
     *
     * @param recipe The recipe.
     * @return The data, passed to [getPart].
     */
    fun makeData(recipe: CraftingRecipe): Any?
    /**
     * Get the part of the recipe matching an item in the grid.
     *
     * @param recipe The recipe.
     * @param position The grid position.
     * @param item The item in the grid.
     * @param data The data from [makeData].
     * @return The part, or null if there is none.
     */
    fun getPart(recipe: CraftingRecipe, position: Int, item: ItemStack, data: Any?): TestableItem?
    /**
     * The recipe type this handler reads.
     */
    val recipeType: Class<out CraftingRecipe>
}
