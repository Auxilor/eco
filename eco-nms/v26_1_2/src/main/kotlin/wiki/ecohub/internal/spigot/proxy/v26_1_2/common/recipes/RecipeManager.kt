package wiki.ecohub.internal.spigot.proxy.v26_1_2.common.recipes

import com.google.common.base.Function
import com.google.common.collect.Maps
import net.minecraft.core.registries.Registries
import net.minecraft.server.MinecraftServer
import net.minecraft.world.item.crafting.CraftingRecipe
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeHolder
import net.minecraft.world.item.crafting.ShapedRecipe
import net.minecraft.world.item.crafting.ShapedRecipePattern
import net.minecraft.world.item.crafting.ShapelessRecipe
import net.minecraft.world.item.crafting.StonecutterRecipe
import org.bukkit.Bukkit
import org.bukkit.Keyed
import org.bukkit.NamespacedKey
import org.bukkit.craftbukkit.inventory.CraftItemStack
import org.bukkit.craftbukkit.inventory.CraftRecipe
import org.bukkit.craftbukkit.inventory.CraftShapedRecipe
import org.bukkit.craftbukkit.inventory.CraftShapelessRecipe
import org.bukkit.craftbukkit.inventory.CraftStonecuttingRecipe
import org.bukkit.craftbukkit.util.CraftNamespacedKey
import java.util.Objects
import org.bukkit.inventory.Recipe as BukkitRecipe
import org.bukkit.inventory.RecipeChoice as BukkitRecipeChoice
import org.bukkit.inventory.ShapedRecipe as BukkitShapedRecipe
import org.bukkit.inventory.ShapelessRecipe as BukkitShapelessRecipe
import org.bukkit.inventory.StonecuttingRecipe as BukkitStonecuttingRecipe
import wiki.ecohub.core.platform.Platform

/**
 * Adds and removes server recipes without resending them to players.
 *
 * Uses NMS on Paper and the Bukkit API on Spigot.
 */
object RecipeManager {

    private fun getMinecraftRecipeManager() = MinecraftServer.getServer().resources.managers().recipeManager

    /**
     * Remove a recipe without resending recipes.
     *
     * @param recipeKey The recipe key.
     * @return If a recipe was removed.
     */
    fun removeRecipeNoResend(recipeKey: NamespacedKey): Boolean {
        if (!Platform.current.isPaper) {
            return Bukkit.removeRecipe(recipeKey)
        }

        val recipeManager = getMinecraftRecipeManager()
        return recipeManager.recipes.removeRecipe(CraftNamespacedKey.toResourceKey(Registries.RECIPE, recipeKey))
    }

    /**
     * Add a recipe without resending recipes, replacing any with the same key.
     *
     * @param recipe The recipe.
     * @return If the recipe was added.
     */
    fun addRecipeNoResend(recipe: BukkitRecipe): Boolean {
        if (!Platform.current.isPaper) {
            return addRecipeViaSpigot(recipe)
        }

        val recipeManager = getMinecraftRecipeManager()
        val toAdd: RecipeHolder<*> = recipe.toNMSEquivalent() ?: return addRecipeViaBukkit(recipe)
        recipeManager.recipes.removeRecipe(toAdd.id)
        recipeManager.recipes.addRecipe(toAdd)
        return true
    }

    /**
     * Register a recipe that has no direct NMS conversion here (cooking, smithing, transmute, and
     * anything else added later). Bukkit's own converter knows all of them, and passing false for
     * resendRecipes keeps the client update batched with everything else, matching this class.
     */
    private fun addRecipeViaBukkit(recipe: BukkitRecipe): Boolean {
        (recipe as? Keyed)?.let { removeRecipeNoResend(it.key) }
        return Bukkit.getServer().addRecipe(recipe, false)
    }

    /**
     * Register a recipe on Spigot, which converts recipes in Bukkit's own way and has no NMS
     * conversions or resend flag for this class to use. Spigot does not resend recipes here.
     */
    private fun addRecipeViaSpigot(recipe: BukkitRecipe): Boolean {
        (recipe as? Keyed)?.run { Bukkit.removeRecipe(key) }
        return Bukkit.addRecipe(recipe)
    }

    /**
     * Finalize recipe loading, so pending recipe changes take effect.
     */
    fun reloadRecipes() {
        val recipeManager = getMinecraftRecipeManager()
        recipeManager.finalizeRecipeLoading()
    }

    private fun replaceUndefinedIngredients(
        shape: Array<String>,
        ingredients: MutableMap<Char, BukkitRecipeChoice?>
    ): List<String> {
        for (i in shape.indices) {
            val row = shape[i]
            val filteredRow = StringBuilder(row.length)
            for (character in row.toCharArray()) {
                filteredRow.append(if (ingredients[character] == null) ' ' else character)
            }
            shape[i] = filteredRow.toString()
        }
        return shape.toList()
    }

    // Implementation notes:
    // - `return null`: Handled by Bukkit's converter instead, see addRecipeViaBukkit.
    private fun BukkitRecipe.toNMSEquivalent(): RecipeHolder<*>? {
        when (this) {
            is BukkitShapedRecipe -> {
                val craftRecipe = CraftShapedRecipe.fromBukkitRecipe(this)
                val ingredients: MutableMap<Char, BukkitRecipeChoice?> = craftRecipe.getChoiceMap().filterKeys { c: Char? -> c != null }.toMutableMap()
                val shape: List<String> = replaceUndefinedIngredients(craftRecipe.shape, ingredients)
                ingredients.values.removeIf { obj: BukkitRecipeChoice? -> Objects.isNull(obj) }
                val recipeConverter: Function<BukkitRecipeChoice?, Ingredient> = Function { bukkit: BukkitRecipeChoice? ->
                    CraftRecipe.toIngredient(bukkit, false)
                }
                val data: Map<Char, Ingredient> = Maps.transformValues(ingredients, recipeConverter)
                val pattern = ShapedRecipePattern.of(data, shape)
                val recipe = ShapedRecipe(
                    Recipe.CommonInfo(true),
                    CraftingRecipe.CraftingBookInfo(CraftRecipe.getCategory(this.category), this.group),
                    pattern,
                    CraftItemStack.asTemplate(this.result)
                )
                return RecipeHolder(
                    CraftNamespacedKey.toResourceKey(Registries.RECIPE, this.key),
                    recipe
                )
            }
            is BukkitShapelessRecipe -> {
                val craftRecipe = CraftShapelessRecipe.fromBukkitRecipe(this)
                val ingred: MutableList<BukkitRecipeChoice> = craftRecipe.getChoiceList()
                val data: MutableList<Ingredient> = ArrayList(ingred.size)
                for (i in ingred) {
                    data.add(CraftRecipe.toIngredient(i, true))
                }
                val recipe = ShapelessRecipe(
                    Recipe.CommonInfo(true),
                    CraftingRecipe.CraftingBookInfo(CraftRecipe.getCategory(this.category), this.group),
                    CraftItemStack.asTemplate(this.result),
                    data
                )
                return RecipeHolder(
                    CraftNamespacedKey.toResourceKey(Registries.RECIPE, this.key),
                    recipe
                )
            }
            is BukkitStonecuttingRecipe -> {
                val craftRecipe = CraftStonecuttingRecipe.fromBukkitRecipe(this)
                val recipe = StonecutterRecipe(
                    Recipe.CommonInfo(true),
                    CraftRecipe.toIngredient(craftRecipe.inputChoice, true),
                    CraftItemStack.asTemplate(craftRecipe.result)
                )
                return RecipeHolder(
                    CraftNamespacedKey.toResourceKey(Registries.RECIPE, this.key),
                    recipe
                )
            }
            else -> {
                return null
            }
        }
    }
}
