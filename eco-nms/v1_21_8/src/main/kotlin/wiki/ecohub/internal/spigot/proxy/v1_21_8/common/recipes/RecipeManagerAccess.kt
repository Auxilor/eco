package wiki.ecohub.internal.spigot.proxy.v1_21_8.common.recipes

import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeHolder
import net.minecraft.world.item.crafting.RecipeInput
import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import org.bukkit.craftbukkit.CraftServer
import org.bukkit.craftbukkit.inventory.CraftRecipe

private val recipeManager
    get() = (Bukkit.getServer() as CraftServer).server.recipeManager

/**
 * The server's id for the recipe with [key].
 */
fun recipeId(key: NamespacedKey): ResourceKey<Recipe<*>> = CraftRecipe.toMinecraft(key)

/**
 * Removes a recipe from the server without resending recipes to players.
 */
@Suppress("UNCHECKED_CAST")
fun removeServerRecipe(id: ResourceKey<Recipe<*>>): Boolean =
    recipeManager.recipes.removeRecipe(id as ResourceKey<Recipe<RecipeInput>>)

/**
 * Adds a recipe to the server, replacing any recipe with the same id, without resending recipes.
 */
fun addServerRecipe(recipe: RecipeHolder<*>) {
    removeServerRecipe(recipe.id)
    recipeManager.recipes.addRecipe(recipe)
}

/**
 * Rebuilds the server's recipe lookups after recipes were added or removed.
 */
val recipeFinalizer: () -> Unit = { recipeManager.finalizeRecipeLoading() }

/**
 * The ingredient list a shapeless recipe takes.
 */
fun shapelessIngredients(ingredients: List<Ingredient>): List<Ingredient> = ingredients
