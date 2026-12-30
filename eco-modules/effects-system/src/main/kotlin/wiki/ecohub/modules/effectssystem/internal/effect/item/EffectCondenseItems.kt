package wiki.ecohub.modules.effectssystem.internal.effect.item

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.PlayerInventory
import org.bukkit.inventory.Recipe
import org.bukkit.inventory.ShapedRecipe
import org.bukkit.inventory.ShapelessRecipe
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

private const val GRID_SIZE = 9

/**
 * Condenses items in the player's inventory into their storage blocks, e.g. iron ingots into iron
 * blocks.
 */
object EffectCondenseItems : Effect<NoCompileData>("condense_items") {
    override val description =
        "Condenses items in the player's inventory into their storage blocks, e.g. iron ingots into iron blocks."
    override val categories = setOf("player", "inventory")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    /*
    Ingredient material -> how many of it are needed, and what they turn into.

    Only round-trip recipes are kept: the server must have both a recipe turning N of the
    ingredient into the result, and one turning the result back into N of the ingredient.
    That admits ingots to blocks and wheat to hay bales, while rejecting things like four
    planks to a crafting table, which is a craft rather than a condense.
     */
    private val condensable by lazy { findCondensableRecipes() }

    @Suppress("DEPRECATION")
    private fun ingredientsOf(recipe: Recipe): List<ItemStack>? = when (recipe) {
        is ShapedRecipe -> recipe.shape
            .flatMap { row -> row.toCharArray().toList() }
            .mapNotNull { recipe.ingredientMap[it] }

        is ShapelessRecipe -> recipe.ingredientList.toList()
        else -> null
    }

    private fun findCondensableRecipes(): Map<Material, Pair<Int, ItemStack>> {
        val packing = mutableMapOf<Material, Pair<Int, ItemStack>>()
        val unpacking = mutableMapOf<Material, Pair<Material, Int>>()

        val iterator = Bukkit.recipeIterator()

        while (iterator.hasNext()) {
            val recipe = iterator.next()
            val result = runCatching { recipe.result }.getOrNull()
            val ingredients = ingredientsOf(recipe).orEmpty().filter { !it.type.isAir }
            val ingredient = ingredients.map { it.type }.distinct().singleOrNull()

            if (result != null && ingredient != null && result.type != ingredient) {
                recordPacking(packing, ingredient, ingredients.size, result)

                if (ingredients.size == 1 && result.amount > 1) {
                    unpacking[ingredient] = result.type to result.amount
                }
            }
        }

        return packing.filter { (material, entry) ->
            unpacking[entry.second.type] == material to entry.first
        }
    }

    private fun recordPacking(
        packing: MutableMap<Material, Pair<Int, ItemStack>>,
        ingredient: Material,
        size: Int,
        result: ItemStack
    ) {
        val existing = packing[ingredient]

        val isLargest = existing == null || size > existing.first

        if (size in 2..GRID_SIZE && result.amount == 1 && isLargest) {
            packing[ingredient] = size to result
        }
    }

    /**
     * Implementation notes:
     * - `val slots = (0..35).filter`: Only plain items are condensed, so custom items keep their metadata.
     */
    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        return condensable.count { (material, entry) -> condense(player, material, entry.first, entry.second) } > 0
    }

    private fun condense(player: Player, material: Material, required: Int, result: ItemStack): Boolean {
        val inventory = player.inventory

        val slots = (0..35).filter { element ->
            val item = inventory.getItem(element)
            item != null && item.type == material && !item.hasItemMeta()
        }

        val produced = slots.sumOf { inventory.getItem(it)?.amount ?: 0 } / required

        if (produced <= 0) {
            return false
        }

        takeItems(inventory, slots, produced * required)

        stacksOf(result, produced * result.amount).flatMap { inventory.addItem(it).values }.forEach { leftover ->
            player.world.dropItem(player.location, leftover)
        }

        return true
    }

    private fun takeItems(inventory: PlayerInventory, slots: List<Int>, amount: Int) {
        var toTake = amount

        for (slot in slots) {
            val item = inventory.getItem(slot)
            val taken = minOf(a = toTake, b = item?.amount ?: 0)

            if (item != null && taken > 0) {
                item.amount -= taken
                inventory.setItem(slot, if (item.amount <= 0) null else item)
                toTake -= taken
            }
        }
    }

    private fun stacksOf(item: ItemStack, amount: Int): Array<ItemStack> {
        val maxStackSize = item.maxStackSize
        val stackCount = (amount + maxStackSize - 1) / maxStackSize

        return Array(stackCount) { index ->
            item.clone().apply { this.amount = minOf(a = amount - index * maxStackSize, b = maxStackSize) }
        }
    }
}
