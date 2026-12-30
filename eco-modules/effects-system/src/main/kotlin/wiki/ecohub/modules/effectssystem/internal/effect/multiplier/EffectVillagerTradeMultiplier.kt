package wiki.ecohub.modules.effectssystem.internal.effect.multiplier

import org.bukkit.Bukkit
import org.bukkit.entity.AbstractVillager
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerInteractEntityEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.entity.typeKey
import wiki.ecohub.rules.effect.MultiplierEffect
import wiki.ecohub.game.entity.merchantRecipe
import kotlin.math.ceil

/**
 * Multiplies the ingredient costs of villager trades when the player opens a merchant.
 *
 * Reads `multiplier`.
 */
object EffectVillagerTradeMultiplier : MultiplierEffect("villager_trade_multiplier"), Listener {
    override val description = "Multiplies the ingredient costs of villager trades when the player opens a merchant."
    override val categories = setOf("economy")

    /**
     * Opens a copy of the villager's trades with ingredient costs scaled by the multiplier.
     *
     * Cancels the original interaction. Does nothing when the multiplier is exactly 1.
     *
     * @param event The interact event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerInteractEntityEvent) {
        val player = event.player
        val villager = event.rightClicked as? AbstractVillager ?: return

        if (villager.recipes.isEmpty()) {
            return
        }

        val multiplier = getMultiplier(player.toDispatcher())

        if (multiplier == 1.0) {
            return
        }

        event.isCancelled = true

        val discountedRecipes = villager.recipes.map { original ->
            val discountedIngredients = original.ingredients.map { ingredient ->
                val reducedAmount = ceil(ingredient.amount * multiplier).coerceAtLeast(1.0).toInt()
                ingredient.clone().also { it.amount = reducedAmount }
            }

            merchantRecipe(
                original.result.clone(),
                discountedIngredients,
                original.maxUses,
                uses = original.uses,
                givesExperience = original.hasExperienceReward(),
                villagerExperience = original.villagerExperience,
                priceMultiplier = original.priceMultiplier
            )
        }

        val displayName = villager.customName ?: when (villager.typeKey) {
            "minecraft:villager" -> "Villager"
            "minecraft:wandering_trader" -> "Wandering Trader"
            else -> "Trader"
        }

        val merchant = Bukkit.getServer().createMerchant(displayName).apply {
            recipes = discountedRecipes
        }

        player.openMerchant(merchant, true)
    }
}
