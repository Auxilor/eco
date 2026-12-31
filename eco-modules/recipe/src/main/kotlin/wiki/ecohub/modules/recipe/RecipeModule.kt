package wiki.ecohub.modules.recipe

import org.bukkit.event.Listener
import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext
import wiki.ecohub.core.extension.ExtensionManager
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.modules.recipe.anvil.AnvilMechanicsListener
import wiki.ecohub.modules.recipe.anvil.SpigotAnvilCostListener
import wiki.ecohub.modules.recipe.crafting.BukkitRecipeChangeListener
import wiki.ecohub.modules.recipe.crafting.ComplexInComplex
import wiki.ecohub.modules.recipe.crafting.ComplexInVanilla
import wiki.ecohub.modules.recipe.crafting.CraftingRecipeListener
import wiki.ecohub.modules.recipe.crafting.PaperBukkitRecipeChangeListener
import wiki.ecohub.modules.recipe.crafting.RecipeDiscoveryListener
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.modules.recipe.crafting.ShapedCraftingRecipeStackHandler
import wiki.ecohub.modules.recipe.crafting.ShapelessCraftingRecipeStackHandler
import wiki.ecohub.modules.recipe.crafting.StackedRecipeListener
import wiki.ecohub.modules.recipe.external.CustomRecipeCustomCrafting
import wiki.ecohub.modules.recipe.workstation.AutocrafterPatch
import wiki.ecohub.modules.recipe.workstation.BrewingListener
import wiki.ecohub.modules.recipe.workstation.GrindstoneListener
import wiki.ecohub.modules.recipe.workstation.SmeltingFuelListener
import wiki.ecohub.modules.recipe.workstation.WorkstationRecipeListener
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.IntegrationInfo

/**
 * Crafting, workstation and anvil recipes, bundled as a module.
 *
 * @param context The context, given by the [ExtensionManager].
 */
class RecipeModule(context: ExtensionContext) : Extension(context) {
    override fun handleLoad() {
        CraftingRecipeListener.registerListener(ComplexInComplex)
        CraftingRecipeListener.registerListener(ComplexInVanilla)

        StackedRecipeListener.registerHandler(ShapedCraftingRecipeStackHandler)
        StackedRecipeListener.registerHandler(ShapelessCraftingRecipeStackHandler)
    }

    override fun handleEnable() {
        plugin.externalProviderManager.load(
            listOf(@IntegrationInfo(category = "items") ExternalProviderLoader("CustomCrafting") { CustomRecipeCustomCrafting() })
        )
    }

    override fun createTasks() {
        plugin.scheduler.global().runTimer(delay = 1L, repeat = 20L) {
            Recipes.checkBatching()
        }
    }

    override fun getListeners(): Collection<Listener> = buildList {
        add(AnvilMechanicsListener(plugin))
        add(CraftingRecipeListener(plugin))
        add(StackedRecipeListener(plugin))
        add(BukkitRecipeChangeListener)
        add(WorkstationRecipeListener(plugin))
        add(SmeltingFuelListener())
        add(BrewingListener(plugin))
        add(GrindstoneListener(plugin))
        add(AutocrafterPatch)
        add(RecipeDiscoveryListener)

        if (Platform.current.isPaper) {
            add(PaperBukkitRecipeChangeListener)
        } else {
            add(SpigotAnvilCostListener(plugin))
        }
    }
}
