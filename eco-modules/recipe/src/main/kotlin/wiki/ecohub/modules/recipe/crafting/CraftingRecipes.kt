package wiki.ecohub.modules.recipe.crafting

import org.bukkit.Keyed
import org.bukkit.Material
import org.bukkit.event.Event
import org.bukkit.event.inventory.CraftItemEvent
import org.bukkit.event.inventory.PrepareItemCraftEvent
import org.bukkit.inventory.CraftingInventory
import org.bukkit.inventory.ItemStack

/**
 * Lets a craft through without eco's custom item checks.
 */
interface RecipeValidator {
    /**
     * Check whether a craft should bypass eco's checks.
     *
     * @param event The craft.
     * @return If the craft is handled elsewhere and should be left alone.
     */
    fun validate(event: GenericCraftEvent): Boolean
}

/**
 * Reacts to crafts being prepared or completed.
 */
interface RecipeListener {
    /**
     * Handle a craft.
     *
     * @param event The craft.
     */
    fun handle(event: GenericCraftEvent)
}

/**
 * A craft being prepared or completed, wrapped so listeners handle both the same way.
 */
interface GenericCraftEvent {
    /**
     * The crafting inventory.
     */
    val inventory: CraftingInventory
    /**
     * The recipe being crafted.
     */
    val recipe: Keyed

    /**
     * Allow the craft, setting the result to the recipe's output.
     *
     * @param recipe The eco recipe that matched.
     */
    fun allow(recipe: CraftingRecipe)
    /**
     * Deny the craft, clearing the result.
     */
    fun deny()
}

/**
 * A [GenericCraftEvent] for a [PrepareItemCraftEvent].
 *
 * @param event The wrapped event.
 * @property recipe The recipe being prepared.
 */
class WrappedPrepareItemCraftEvent(
    private val event: PrepareItemCraftEvent,
    override val recipe: Keyed
) : GenericCraftEvent {
    override val inventory: CraftingInventory
        get() = event.inventory

    override fun allow(recipe: CraftingRecipe) {
        this.inventory.result = recipe.getOutput()
    }

    override fun deny() {
        this.inventory.result = ItemStack(Material.AIR)
    }
}

/**
 * A [GenericCraftEvent] for a [CraftItemEvent].
 *
 * Denying also cancels the event.
 *
 * @param event The wrapped event.
 */
class WrappedCraftItemEvent(
    private val event: CraftItemEvent
) : GenericCraftEvent {
    override val inventory: CraftingInventory
        get() = event.inventory

    override val recipe: Keyed
        get() = event.recipe as Keyed

    override fun allow(recipe: CraftingRecipe) {
        this.inventory.result = recipe.getOutput()
    }

    override fun deny() {
        this.inventory.result = ItemStack(Material.AIR)
        event.result = Event.Result.DENY
        event.isCancelled = true
    }
}
