package wiki.ecohub.internal.spigot.proxy.v1_21_8.common.recipes

import net.minecraft.core.NonNullList
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeHolder
import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import org.bukkit.craftbukkit.CraftServer
import org.bukkit.craftbukkit.util.CraftNamespacedKey

private val recipeManager
    get() = (Bukkit.getServer() as CraftServer).server.recipeManager

/**
 * The server's id for the recipe with [key].
 *
 * 1.21.1 copy: recipes are keyed by a plain location on this version.
 */
fun recipeId(key: NamespacedKey): ResourceLocation = CraftNamespacedKey.toMinecraft(key)

/**
 * Removes a recipe from the server without resending recipes to players.
 */
fun removeServerRecipe(id: ResourceLocation): Boolean = recipeManager.removeRecipe(id)

/**
 * Adds a recipe to the server, replacing any recipe with the same id, without resending recipes.
 */
fun addServerRecipe(recipe: RecipeHolder<*>) {
    removeServerRecipe(recipe.id)
    recipeManager.addRecipe(recipe)
}

/**
 * Rebuilds the server's recipe lookups after recipes were added or removed.
 *
 * 1.21.1 copy: the lookups are updated as each recipe is added, so there is nothing to rebuild.
 */
val recipeFinalizer: () -> Unit = {}

/**
 * The ingredient list a shapeless recipe takes.
 */
fun shapelessIngredients(ingredients: List<Ingredient>): NonNullList<Ingredient> =
    NonNullList.create<Ingredient>().apply { addAll(ingredients) }
