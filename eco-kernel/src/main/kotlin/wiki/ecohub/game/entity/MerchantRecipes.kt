package wiki.ecohub.game.entity

import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.MerchantRecipe

/**
 * A villager trade giving [result] for [ingredients], usable [maxUses] times.
 */
fun merchantRecipe(
    result: ItemStack,
    ingredients: List<ItemStack>,
    maxUses: Int,
    uses: Int = 0,
    givesExperience: Boolean = false,
    villagerExperience: Int = 0,
    priceMultiplier: Float = 0f,
    demand: Int = 0,
    specialPrice: Int = 0
): MerchantRecipe = MerchantRecipe(
    result,
    uses,
    maxUses,
    givesExperience,
    villagerExperience,
    priceMultiplier,
    demand,
    specialPrice
).apply { setIngredients(ingredients) }
