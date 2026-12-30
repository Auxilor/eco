package wiki.ecohub.modules.recipe.workstation

import org.bukkit.entity.AbstractVillager
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.entity.Villager
import org.bukkit.entity.WanderingTrader
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockCookEvent
import org.bukkit.event.inventory.BrewEvent
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryOpenEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.event.inventory.PrepareAnvilEvent
import org.bukkit.event.inventory.PrepareGrindstoneEvent
import org.bukkit.event.inventory.PrepareSmithingEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.MerchantRecipe
import org.bukkit.inventory.meta.Damageable
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.data.pdc.getPersistentData
import wiki.ecohub.data.pdc.removePersistentData
import wiki.ecohub.data.pdc.setPersistentData
import wiki.ecohub.game.item.legacyDisplayName
import wiki.ecohub.game.entity.merchantRecipe
import wiki.ecohub.ui.text.formatEco

/**
 * Applies eco workstation recipes: cooking, brewing, grindstone, anvil, smithing and villager trades.
 *
 * @param plugin The plugin, used for scheduling.
 */
class WorkstationRecipeListener(private val plugin: EcoPlugin) : Listener {

    // Furnace / smoker / blast furnace / campfire cooking
    //
    // FurnaceSmeltEvent extends BlockCookEvent but doesn't override getHandlers(), so it
    // shares BlockCookEvent's HandlerList - registering separate handlers for each type
    // means both fire for every cook event. Merged into one to avoid that trap.

    /**
     * Replace the result of a furnace, smoker, blast furnace or campfire cook with the matching eco smelting recipe's output.
     *
     * @param event The cook event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onCook(event: BlockCookEvent) {
        val recipe = WorkstationRecipes.getSmeltingRecipe(event.source, event.block.type) ?: return
        event.result = recipe.output?.clone() ?: return
    }

    // Brewing stand

    /**
     * Run a matching eco brewing recipe in place of the vanilla brew.
     *
     * Uses one ingredient and replaces every matching base with the output.
     *
     * @param event The brew event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onBrew(event: BrewEvent) {
        val brewer = event.contents
        val ingredientSlot = brewer.ingredient ?: return

        val recipe = WorkstationRecipes.getAll(BrewingRecipe::class.java)
            .firstOrNull { r ->
                r.ingredient.matches(ingredientSlot) &&
                (0..2).any { slot -> r.base.matches(brewer.getItem(slot)) }
            }
            ?: return

        val matchedSlots = (0..2).filter { recipe.base.matches(brewer.getItem(it)) }
        if (matchedSlots.isEmpty()) return

        event.isCancelled = true

        brewer.useOneIngredient(ingredientSlot)

        val item = recipe.output?.clone() ?: return
        matchedSlots.forEach { brewer.setItem(it, item.clone()) }
    }

    // Grindstone

    /**
     * Set the grindstone result to the matching eco grindstone recipe's output.
     *
     * @param event The prepare event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onPrepareGrindstone(event: PrepareGrindstoneEvent) {
        val player = event.view.player as? Player ?: return
        val inventory = event.inventory
        val recipe = WorkstationRecipes.getAll(GrindstoneRecipe::class.java)
            .firstOrNull { element ->
                element.item1.matches(inventory.getItem(0)) &&
                element.item2?.matches(inventory.getItem(1)) != false
            }
            ?: return
        event.result = recipe.output?.clone()
        WorkstationRecipes.setPendingRecipe(player.uniqueId, recipe)
        plugin.scheduler.onEntity(player).run { player.updateInventory() }
    }

    // Anvil

    /**
     * Set the anvil result, name and repair cost from the matching eco anvil recipe.
     *
     * @param event The prepare event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onPrepareAnvil(event: PrepareAnvilEvent) {
        val player = event.view.player as? Player ?: return
        val inventory = event.inventory
        val recipe = WorkstationRecipes.getAll(AnvilRecipe::class.java)
            .firstOrNull { element ->
                element.base.matches(inventory.getItem(0)) &&
                element.material?.matches(inventory.getItem(1)) != false
            }
            ?: return

        val result = recipe.output?.clone() ?: return
        recipe.resultName?.let { name ->
            result.legacyDisplayName = name.formatEco()
        }
        event.result = result
        event.inventory.repairCost = recipe.repairCost
        WorkstationRecipes.setPendingRecipe(player.uniqueId, recipe)
    }

    // Smithing table

    /**
     * Set the smithing result from the matching eco smithing recipe, keeping the base item's data.
     *
     * A registered recipe whose base only matches by material gives nothing.
     *
     * @param event The prepare event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onPrepareSmithing(event: PrepareSmithingEvent) {
        val inventory = event.inventory
        val base = inventory.getItem(SMITHING_BASE_SLOT) ?: return
        val matching = WorkstationRecipes.getAll(SmithingRecipe::class.java)
            .firstOrNull { recipe ->
                recipe.template.matches(inventory.getItem(SMITHING_TEMPLATE_SLOT)) &&
                    recipe.base.matches(base) &&
                    recipe.addition.matches(inventory.getItem(SMITHING_ADDITION_SLOT))
            }

        if (matching == null && WorkstationRecipes.isTracked(inventory.recipe)) {
            event.result = null
        }

        event.result = smithingResult(base, matching?.output ?: return)
    }

    // Vanilla carries the base item's data (damage, enchantments, trims) onto the result.
    private fun smithingResult(base: ItemStack, output: ItemStack): ItemStack {
        if (Prerequisite.HAS_PAPER.isMet && Prerequisite.hasVersion(major = 1, minor = 21, patch = 4).isMet) {
            return PaperSmithing.result(base, output)
        }
        return output.clone().also { result -> copyDamageAndEnchants(base, result) }
    }

    private fun copyDamageAndEnchants(base: ItemStack, result: ItemStack) {
        val baseMeta = base.itemMeta ?: return
        val resultMeta = result.itemMeta ?: return
        if (resultMeta is Damageable && baseMeta is Damageable) {
            resultMeta.damage = baseMeta.damage
        }
        baseMeta.enchants.forEach { (enchantment, level) -> resultMeta.addEnchant(enchantment, level, true) }
        result.itemMeta = resultMeta
    }

    // Villager / merchant

    // These rolls used to be stored under a "recipebook" namespace, which nothing else in eco
    // or EcoCrafting looked at - EcoCrafting's stale-key cleanup scans "ecocrafting", so the old
    // entries were never pruned. Move a villager's existing roll over the first time it's opened
    // so trades that were already decided stay decided, rather than being re-rolled.
    private fun migrateLegacyTradeKey(
        entity: Entity,
        recipeKey: String,
        newKey: String
    ) {
        val legacyKey = "recipebook:vr_$recipeKey"
        val legacy = entity.getPersistentData(legacyKey, Byte::class) ?: return
        if (entity.getPersistentData(newKey, Byte::class) == null) {
            entity.setPersistentData(newKey, Byte::class, legacy)
        }
        entity.removePersistentData(legacyKey)
    }

    /**
     * Implementation notes:
     * - `val old = existing[matchIndex]`: Villagers persist their trades (and the result ItemStack's full NBT) to disk,
     *   so a trade added by an older plugin version - e.g. one that used to stamp a
     *   PDC tag onto the result - keeps that stale item forever unless we rebuild the
     *   entry here. MerchantRecipe has no setResult, so preserve the trade's economy
     *   state and swap in a fresh result item whenever it no longer matches.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onMerchantOpen(event: InventoryOpenEvent) {
        if (event.inventory.type != InventoryType.MERCHANT) return
        if (event.player !is Player) return
        val merchant = event.inventory.holder as? AbstractVillager ?: return

        val filteredRecipes = WorkstationRecipes.getAll(VillagerRecipe::class.java)
            .filter { villagerRecipe ->
                migrateLegacyTradeKey(
                    entity = merchant,
                    recipeKey = villagerRecipe.key.key,
                    newKey = "ecocrafting:vr_${villagerRecipe.key.key}"
                )
                villagerRecipe.isOfferedBy(merchant) && isIncluded(villagerRecipe, merchant)
            }

        val existing = merchant.recipes.toMutableList()

        existing.removeIf { merchantRecipe ->
            val matched = WorkstationRecipes.getAll(VillagerRecipe::class.java)
                .firstOrNull { it.matchesExisting(merchantRecipe) }
            matched != null && filteredRecipes.none { it.key == matched.key }
        }

        for (villagerRecipe in filteredRecipes) {
            villagerRecipe.output?.let { addOrRefresh(existing, villagerRecipe, it.clone()) }
        }
        merchant.recipes = existing
    }

    private fun addOrRefresh(existing: MutableList<MerchantRecipe>, villagerRecipe: VillagerRecipe, resultItem: ItemStack) {
        val matchIndex = existing.indexOfFirst { villagerRecipe.matchesExisting(it) }

        if (matchIndex < 0) {
            existing.add(newTrade(villagerRecipe, resultItem))
            return
        }

        val old = existing[matchIndex]
        if (!old.result.isSimilar(resultItem)) {
            existing[matchIndex] = merchantRecipe(
                result = resultItem, ingredients = old.ingredients, maxUses = old.maxUses, uses = old.uses, givesExperience = old.hasExperienceReward(),
                villagerExperience = old.villagerExperience, priceMultiplier = old.priceMultiplier, demand = old.demand, specialPrice = old.specialPrice
            )
        }
    }

    private fun newTrade(villagerRecipe: VillagerRecipe, resultItem: ItemStack): MerchantRecipe {
        val ingredients = mutableListOf((villagerRecipe.input1Display ?: villagerRecipe.input1.getItem()).clone())
        villagerRecipe.input2?.let { secondInput ->
            ingredients.add((villagerRecipe.input2Display ?: secondInput.getItem()).clone())
        }

        return merchantRecipe(
            resultItem,
            ingredients,
            Int.MAX_VALUE,
            givesExperience = villagerRecipe.villagerXp > 0,
            villagerExperience = villagerRecipe.villagerXp
        )
    }

    private fun VillagerRecipe.isOfferedBy(merchant: AbstractVillager): Boolean {
        if (isWanderingTrader || merchant is WanderingTrader) {
            return isWanderingTrader && merchant is WanderingTrader
        }

        if (profession == null && minLevel <= 0) {
            return true
        }

        val villager = merchant as? Villager ?: return false

        return (profession == null || professionKey(villager) == profession) &&
            (minLevel <= 0 || villager.villagerLevel >= minLevel)
    }

    private fun isIncluded(villagerRecipe: VillagerRecipe, merchant: AbstractVillager): Boolean {
        val pdcKey = "ecocrafting:vr_${villagerRecipe.key.key}"
        val stored = merchant.getPersistentData(pdcKey, Byte::class)

        if (stored != null) {
            return stored == 1.toByte()
        }

        val include = villagerRecipe.chance >= 1.0 || Math.random() <= villagerRecipe.chance
        merchant.setPersistentData(pdcKey, Byte::class, if (include) 1.toByte() else 0.toByte())

        return include
    }

    private fun VillagerRecipe.matchesExisting(merchantRecipe: MerchantRecipe): Boolean {
        val ingredients = merchantRecipe.ingredients
        val secondInput = input2

        return when {
            ingredients.isEmpty() || !input1.matches(ingredients[0]) -> false
            secondInput == null -> ingredients.size <= 1
            else -> ingredients.size > 1 && secondInput.matches(ingredients[1])
        }
    }

    // Result slot click (grindstone / anvil / merchant)

    /**
     * Clear the player's pending workstation recipe when they take a grindstone, anvil or merchant result.
     *
     * @param event The click event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onResultClick(event: InventoryClickEvent) {
        val player = event.whoClicked as? Player ?: return

        if (event.inventory.type !in RESULT_SLOT_INVENTORIES || event.rawSlot != 2) return

        WorkstationRecipes.clearPendingRecipe(player.uniqueId)
    }

    /**
     * The namespaced key of [villager]'s job, such as `minecraft:librarian`.
     */
    private fun professionKey(villager: Villager): String = villager.profession.key.toString()
}

private val RESULT_SLOT_INVENTORIES = setOf(InventoryType.GRINDSTONE, InventoryType.ANVIL, InventoryType.MERCHANT)
private const val SMITHING_TEMPLATE_SLOT = 0
private const val SMITHING_BASE_SLOT = 1
private const val SMITHING_ADDITION_SLOT = 2
