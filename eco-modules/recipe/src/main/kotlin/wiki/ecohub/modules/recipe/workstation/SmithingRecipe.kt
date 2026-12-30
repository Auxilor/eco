package wiki.ecohub.modules.recipe.workstation

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.RecipeChoice
import org.bukkit.inventory.SmithingTransformRecipe
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.modules.recipe.crafting.BukkitRecipeResults
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.modules.recipe.workstation.SmithingRecipe.Companion.builder
import wiki.ecohub.game.item.lookup.TestableItem

/**
 * A custom smithing table recipe.
 *
 * Mirrors the three-slot layout of a vanilla smithing table: template (top-left),
 * base (centre), and addition (top-right). Each slot is validated at runtime via
 * a [TestableItem] predicate. When display items
 * are provided for all three slots, and the recipe has an output, a
 * [SmithingTransformRecipe] is also registered with Bukkit so the recipe appears
 * in the recipe book.
 *
 * All three slots must be set via
 * [Builder.template],
 * [Builder.base] and
 * [Builder.addition] before calling [Builder.build].
 *
 * Use [builder] to construct instances.
 *
 * @constructor Create a new smithing recipe.
 * @param key             Unique recipe identifier.
 * @param output          The item produced, or null.
 * @param permission      The permission required to use this recipe, or null.
 * @property template        The template item predicate.
 * @property templateDisplay The display item for the template slot, or null.
 * @property base            The base item predicate.
 * @property baseDisplay     The display item for the base slot, or null.
 * @property addition        The addition item predicate.
 * @property additionDisplay The display item for the addition slot, or null.
 */
class SmithingRecipe private constructor(
    key: NamespacedKey,
    output: ItemStack?,
    permission: String?,

    /**
     * The template item predicate (top-left smithing slot).
     */
    val template: TestableItem,

    /**
     * The display item for the template slot registered with Bukkit, or null if not set.
     */
    val templateDisplay: ItemStack?,

    /**
     * The base item predicate (centre smithing slot).
     */
    val base: TestableItem,

    /**
     * The display item for the base slot registered with Bukkit, or null if not set.
     */
    val baseDisplay: ItemStack?,

    /**
     * The addition item predicate (top-right smithing slot).
     */
    val addition: TestableItem,

    /**
     * The display item for the addition slot registered with Bukkit, or null if not set.
     */
    val additionDisplay: ItemStack?
) : WorkstationRecipe(key, output, permission) {
    override fun register() {
        WorkstationRecipes.register(this)

        val output = output ?: return
        if (templateDisplay == null || baseDisplay == null || additionDisplay == null) {
            return
        }

        val bukkitRecipe = SmithingTransformRecipe(
            key,
            BukkitRecipeResults.resultOf(output),
            RecipeChoice.ExactChoice(templateDisplay),
            baseChoice(baseDisplay),
            RecipeChoice.ExactChoice(additionDisplay)
        )

        Recipes.queueBukkitRecipe(bukkitRecipe)
        WorkstationRecipes.trackBukkitKey(key)
    }

    // Spigot only prepares a result once vanilla finds a recipe, and an exact choice refuses a damaged or
    // enchanted base. Before 1.21.2 such a base can't even be put in the slot. The listener checks the base
    // itself, so any item of the material is let through.
    private fun baseChoice(display: ItemStack): RecipeChoice =
        if (Prerequisite.HAS_PAPER.isMet && Prerequisite.hasVersion(major = 1, minor = 21, patch = 2).isMet) {
            RecipeChoice.ExactChoice(display)
        } else {
            RecipeChoice.MaterialChoice(display.type)
        }

    /**
     * Builder for [SmithingRecipe].
     *
     * All three slots must be configured via [template],
     * [base] and [addition]
     * before calling [build].
     *
     * @constructor Create a new builder.
     * @param key    Unique recipe identifier.
     * @param output The item produced, or null.
     */
    class Builder internal constructor(
        /**
         * The unique recipe identifier.
         */
        private val key: NamespacedKey,

        /**
         * The item produced, or null.
         */
        private val output: ItemStack?
    ) {
        /**
         * The permission required to use the recipe.
         */
        private var permission: String? = null

        /**
         * The template item predicate.
         */
        private var template: TestableItem? = null

        /**
         * The display item for the template slot.
         */
        private var templateDisplay: ItemStack? = null

        /**
         * The base item predicate.
         */
        private var base: TestableItem? = null

        /**
         * The display item for the base slot.
         */
        private var baseDisplay: ItemStack? = null

        /**
         * The addition item predicate.
         */
        private var addition: TestableItem? = null

        /**
         * The display item for the addition slot.
         */
        private var additionDisplay: ItemStack? = null

        /**
         * Set the template slot ingredient.
         *
         * @param template        The item predicate.
         * @param templateDisplay The display item for Bukkit registration, or null.
         * @return This builder.
         */
        fun template(template: TestableItem, templateDisplay: ItemStack?): Builder {
            this.template = template
            this.templateDisplay = templateDisplay
            return this
        }

        /**
         * Set the base slot ingredient.
         *
         * @param base        The item predicate.
         * @param baseDisplay The display item for Bukkit registration, or null.
         * @return This builder.
         */
        fun base(base: TestableItem, baseDisplay: ItemStack?): Builder {
            this.base = base
            this.baseDisplay = baseDisplay
            return this
        }

        /**
         * Set the addition slot ingredient.
         *
         * @param addition        The item predicate.
         * @param additionDisplay The display item for Bukkit registration, or null.
         * @return This builder.
         */
        fun addition(addition: TestableItem, additionDisplay: ItemStack?): Builder {
            this.addition = addition
            this.additionDisplay = additionDisplay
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
         * Build the [SmithingRecipe].
         *
         * @return The constructed recipe.
         * @throws IllegalStateException If template, base, or addition have not been set.
         */
        fun build(): SmithingRecipe {
            val template = template
            val base = base
            val addition = addition
            check(template != null && base != null && addition != null) {
                "SmithingRecipe requires template, base, and addition to be set"
            }
            return SmithingRecipe(key, output, permission, template, templateDisplay, base, baseDisplay, addition, additionDisplay)
        }
    }

    /**
     * Builders and defaults for [SmithingRecipe].
     */
    companion object {
        /**
         * Create a new builder for a [SmithingRecipe].
         *
         * @param key    Unique recipe identifier.
         * @param output The item produced, or null.
         * @return A new builder.
         */
        @JvmStatic
        fun builder(key: NamespacedKey, output: ItemStack?): Builder = Builder(key, output)
    }
}
