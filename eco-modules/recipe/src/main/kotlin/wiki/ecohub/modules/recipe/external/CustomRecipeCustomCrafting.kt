package wiki.ecohub.modules.recipe.external

import me.wolfyscript.customcrafting.CustomCrafting
import org.bukkit.entity.Player
import wiki.ecohub.modules.recipe.crafting.CraftingRecipeListener
import wiki.ecohub.modules.recipe.crafting.GenericCraftEvent
import wiki.ecohub.modules.recipe.crafting.RecipeValidator
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.provider.ExternalProvider

/**
 * Recipe validator for CustomCrafting.
 *
 * Lets crafts through without eco's checks while CustomCrafting is handling a craft for the player.
 */
class CustomRecipeCustomCrafting : RecipeValidator, ExternalProvider {
    override fun validate(event: GenericCraftEvent): Boolean {
        val player = event.inventory.viewers.getOrNull(0) as? Player ?: return false
        return CustomCrafting.inst().craftManager.has(player.uniqueId)
    }

    override fun onLoad(plugin: BaseEcoPlugin) {
        CraftingRecipeListener.registerValidator(this)
    }
}
