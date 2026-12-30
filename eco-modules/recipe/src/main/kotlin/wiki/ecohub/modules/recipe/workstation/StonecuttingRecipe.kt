package wiki.ecohub.modules.recipe.workstation

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.RecipeChoice
import wiki.ecohub.modules.recipe.crafting.BukkitRecipeResults
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.modules.recipe.workstation.StonecuttingRecipe.Companion.builder
import wiki.ecohub.game.item.lookup.TestableItem
import org.bukkit.inventory.StonecuttingRecipe as BukkitStonecuttingRecipe

/**
 * A custom stonecutter recipe.
 *
 * When both an output and an [inputDisplay] item are provided,
 * a Bukkit [BukkitStonecuttingRecipe] is also registered so the
 * recipe appears in the stonecutter UI. The [TestableItem]
 * predicate is evaluated at runtime to support custom item matching.
 *
 * Use [builder] to construct instances.
 *
 * @constructor Create a new stonecutting recipe.
 * @param key          Unique recipe identifier.
 * @param output       The item produced, or null.
 * @param permission   The permission required to use this recipe, or null.
 * @property input        The input item predicate.
 * @property inputDisplay The display item registered with Bukkit, or null.
 */
class StonecuttingRecipe private constructor(
    key: NamespacedKey,
    output: ItemStack?,
    permission: String?,

    /**
     * The input item predicate used to match the ingredient at runtime.
     */
    val input: TestableItem,

    /**
     * The display item registered with Bukkit's stonecutter recipe system.
     *
     * If null, or if the recipe has no output, no Bukkit recipe is registered and the
     * recipe will not appear in the stonecutter UI.
     */
    val inputDisplay: ItemStack?
) : WorkstationRecipe(key, output, permission) {
    override fun register() {
        WorkstationRecipes.register(this)

        val output = output ?: return
        val inputDisplay = inputDisplay ?: return

        val bukkitRecipe = BukkitStonecuttingRecipe(
            key,
            BukkitRecipeResults.resultOf(output),
            RecipeChoice.ExactChoice(inputDisplay)
        )

        Recipes.queueBukkitRecipe(bukkitRecipe)
        WorkstationRecipes.trackBukkitKey(key)
    }

    /**
     * Builder for [StonecuttingRecipe].
     *
     * @constructor Create a new builder.
     * @param key    Unique recipe identifier.
     * @param output The item produced, or null.
     * @param input  The input item predicate.
     */
    class Builder internal constructor(
        /**
         * The unique recipe identifier.
         */
        private val key: NamespacedKey,

        /**
         * The item produced, or null.
         */
        private val output: ItemStack?,

        /**
         * The input item predicate.
         */
        private val input: TestableItem
    ) {
        /**
         * The display item registered with Bukkit.
         */
        private var inputDisplay: ItemStack? = null

        /**
         * The permission required to use the recipe.
         */
        private var permission: String? = null

        /**
         * Set the display item registered with Bukkit's stonecutter recipe system.
         *
         * Required for the recipe to appear in the stonecutter UI.
         *
         * @param inputDisplay The display item.
         * @return This builder.
         */
        fun inputDisplay(inputDisplay: ItemStack): Builder {
            this.inputDisplay = inputDisplay
            return this
        }

        /**
         * Set the permission required to use this recipe.
         *
         * @param permission The permission node.
         * @return This builder.
         */
        fun permission(permission: String): Builder {
            this.permission = permission
            return this
        }

        /**
         * Build the [StonecuttingRecipe].
         *
         * @return The constructed recipe.
         */
        fun build(): StonecuttingRecipe = StonecuttingRecipe(key, output, permission, input, inputDisplay)
    }

    /**
     * Builders and defaults for [StonecuttingRecipe].
     */
    companion object {
        /**
         * Create a new builder for a [StonecuttingRecipe].
         *
         * @param key    Unique recipe identifier.
         * @param output The item produced, or null.
         * @param input  The input item predicate.
         * @return A new builder.
         */
        @JvmStatic
        fun builder(
            key: NamespacedKey,
            output: ItemStack?,
            input: TestableItem
        ): Builder = Builder(key, output, input)
    }
}
