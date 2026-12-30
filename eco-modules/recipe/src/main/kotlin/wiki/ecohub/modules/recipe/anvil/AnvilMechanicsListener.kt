package wiki.ecohub.modules.recipe.anvil

import org.bukkit.ChatColor
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.PrepareAnvilEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.inventory.AnvilInventory
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.recipe.workstation.AnvilRecipe
import wiki.ecohub.modules.recipe.workstation.WorkstationRecipes
import wiki.ecohub.core.nms.ProxyConstants
import wiki.ecohub.core.nms.item.AnvilRepairProxy
import wiki.ecohub.core.nms.server.OpenInventoryProxy
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.addStoredEnchantment
import wiki.ecohub.game.item.durabilityDamage
import wiki.ecohub.game.item.fast
import wiki.ecohub.game.item.hasLegacyDisplayName
import wiki.ecohub.game.item.keyString
import wiki.ecohub.game.item.legacyDisplayName
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.game.item.removeStoredEnchantment
import wiki.ecohub.game.item.storedEnchantments
import wiki.ecohub.math.infiniteIfNegative
import wiki.ecohub.ui.text.StringUtils
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.max

/** Outcome of an anvil merge: null [result]/[xp] fields aren't set unless a merge succeeded. */
private data class AnvilResult(val result: ItemStack?, val xp: Int?)

/** Sentinel [AnvilResult] returned by [AnvilMechanicsListener.doMerge] when no valid merge exists. */
private val FAIL = AnvilResult(null, null)

/**
 * Drives the eco anvil shell: replaces vanilla's result-slot preview with one computed via
 * [AnvilHandlers], and blocks stale previews from being taken once a newer merge is pending.
 */
class AnvilMechanicsListener(
    private val plugin: EcoPlugin
) : Listener {
    /**
     * With `use-vanilla-item-name-format` off (default), FastItemStack blanket-forces italics
     * off on every name/lore component, so a legacy `§o` has to be injected here to keep
     * anvil-renamed names italic like vanilla. With it on, names are left as bare components
     * and pick up vanilla's implicit italic automatically, so no injection is needed.
     */
    private fun withAnvilRenameItalics(name: String): String {
        return if (plugin.configYml.getBool("use-vanilla-item-name-format")) {
            name
        } else {
            "§o$name"
        }
    }

    /** Per-player counter bumped on every [onAnvilPrepare], used to invalidate in-flight previews. */
    private val latestPreviewGeneration = ConcurrentHashMap<UUID, Int>()

    /** Per-player generation of the preview actually rendered into the result slot. */
    private val renderedPreviewGeneration = ConcurrentHashMap<UUID, Int>()

    /**
     * The result eco expects to find on the anvil prepare currently being handled: vanilla's own
     * result up until [onAnvilPrepare] clears it, null after. Anything else means another plugin
     * claimed the result. Thread-local because Folia fires anvil events on region threads rather
     * than a single main thread.
     */
    private val expectedResult = ThreadLocal<ItemStack?>()

    /**
     * Snapshots vanilla's result so [onAnvilPrepare] can tell a plain vanilla merge apart from one
     * another plugin has already claimed. Cloned, so a plugin mutating the result in place is
     * detected as well as one calling `setResult`. Runs before every other listener, save any also
     * at [EventPriority.LOWEST] that Bukkit happened to register first.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    fun onAnvilPrepareLowest(event: PrepareAnvilEvent) {
        expectedResult.set(event.result?.clone())
    }

    private val anvilGuiClass: Class<*>? = try {
        Class.forName(
            "net.wesjd.anvilgui.version.Wrapper" +
                    ProxyConstants.NMS_VERSION.substring(1) +
                    "\$AnvilContainer"
        )
    } catch (_: ClassNotFoundException) {
        null
    }

    private fun openMenuClass(player: Player): Class<*> =
        plugin.getProxy(OpenInventoryProxy::class.java).getOpenInventory(player)::class.java

    /** Prevents taking a stale preview result before its async computation has finished rendering. */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onAnvilResultClick(event: InventoryClickEvent) {
        if (AnvilHandlers.handler() == null) return
        val player = event.whoClicked as? Player ?: return
        val inventory = event.view.topInventory as? AnvilInventory ?: return
        if (event.rawSlot != 2) return
        if (openMenuClass(player) == anvilGuiClass) return

        val latestGeneration = latestPreviewGeneration[player.uniqueId] ?: return
        val renderedGeneration = renderedPreviewGeneration[player.uniqueId]
        if (latestGeneration == renderedGeneration) return

        event.isCancelled = true
        event.currentItem = null
        inventory.setItem(2, null)
    }

    /** Clears preview-tracking state for the player when they close the anvil. */
    @EventHandler
    fun onAnvilClose(event: InventoryCloseEvent) {
        val player = event.player as? Player ?: return
        latestPreviewGeneration.remove(player.uniqueId)
        renderedPreviewGeneration.remove(player.uniqueId)
    }

    /** Clears preview-tracking state for the player when they disconnect. */
    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        latestPreviewGeneration.remove(event.player.uniqueId)
        renderedPreviewGeneration.remove(event.player.uniqueId)
    }

    /**
     * Suppresses vanilla's anvil result, then asynchronously computes the eco merge result
     * via [doMerge] and renders it into the result slot if it's still the latest preview
     * requested for the player (guards against overlapping edits producing stale previews).
     *
     * Implementation notes:
     * - `hasCustomRecipe(leftItem, rightItem)`: A matching custom AnvilRecipe (WorkstationRecipeListener, lower priority) has already
     *   set event.result. Defer to it entirely, clearing any stale preview-generation state
     *   from prior vanilla-merge use, so the enchant-merge shell doesn't clobber it and the
     *   result-click guard stays inert.
     * - `val hasForeignResult = event.result != expected`: Same deal for a third-party plugin that already set its own result: it no longer matches
     *   what vanilla computed, so it belongs to that plugin. Deferring is the only way it can win
     *   - the render below happens in a scheduled task that runs after the event has finished, so
     *   it would otherwise overwrite the plugin's result whatever priority it listened at.
     * - `val priorWorkCost = repairCostOf(leftItem) + repairCostOf(rightItem)`: Only the prior-work penalties the inputs carry. Vanilla's own view cost also prices the
     *   merge (enchant levels, repair units), which doMerge computes again, so using it as the
     *   base charged twice for the same work.
     * - `if (event.result != null)`: The result was cleared above, so anything in it now was put there by another plugin
     *   listening after us - at HIGHEST but registered later, or at MONITOR. Those run once
     *   the event has already passed us, so this is the only place they can be noticed.
     *   Drop the preview state as well, so the result-click guard doesn't cancel taking it.
     */
    @Suppress("UnstableApiUsage")
    @EventHandler(priority = EventPriority.HIGHEST)
    fun onAnvilPrepare(event: PrepareAnvilEvent) {
        val expected = expectedResult.get()

        val handler = AnvilHandlers.handler() ?: return
        val settings = AnvilHandlers.settings() ?: return

        val leftItem = event.inventory.getItem(0)
        val rightItem = event.inventory.getItem(1)
        val viewer = event.viewers.getOrNull(0) as? Player

        val hasForeignResult = event.result != expected

        if (hasForeignResult || hasCustomRecipe(left = leftItem, right = rightItem)) {
            viewer?.let { forgetPreview(it) }
            return
        }

        val player = viewer ?: return
        val generation = (latestPreviewGeneration[player.uniqueId] ?: 0) + 1
        latestPreviewGeneration[player.uniqueId] = generation
        renderedPreviewGeneration.remove(player.uniqueId)

        if (handler.isBlocked(left = leftItem, right = rightItem)) {
            clearResult(event)
            return
        }

        if (openMenuClass(player) == anvilGuiClass) return

        val priorWorkCost = repairCostOf(leftItem) + repairCostOf(rightItem)
        clearResult(event)

        expectedResult.set(null)

        plugin.scheduler.onEntity(player).run {
            if (latestPreviewGeneration[player.uniqueId] == generation) {
                renderPreview(event, player, handler, settings, priorWorkCost)
            }
        }
    }

    private fun hasCustomRecipe(left: ItemStack?, right: ItemStack?): Boolean =
        WorkstationRecipes.getAll(AnvilRecipe::class.java).any {
            it.base.matches(left) && it.material?.matches(right) != false
        }

    private fun forgetPreview(player: Player) {
        latestPreviewGeneration.remove(player.uniqueId)
        renderedPreviewGeneration.remove(player.uniqueId)
    }

    private fun clearResult(event: PrepareAnvilEvent) {
        event.result = null
        event.inventory.setItem(2, null)
    }

    private fun repairCostOf(item: ItemStack?): Int = item?.run { fast().getRepairCost() } ?: 0

    /** Computes the merge of the items now in the anvil, and shows it with its cost if it is a valid one. */
    @Suppress("UnstableApiUsage")
    private fun renderPreview(
        event: PrepareAnvilEvent,
        player: Player,
        handler: AnvilHandler,
        settings: AnvilSettings,
        priorWorkCost: Int
    ) {
        if (event.result != null) {
            forgetPreview(player)
            return
        }

        val old = event.inventory.getItem(0)?.clone() ?: return
        val right = event.inventory.getItem(1)?.clone()

        @Suppress("REMOVAL", "DEPRECATION")
        val renameText = event.inventory.renameText.orEmpty()
        val result = doMerge(old.clone(), right, renameText, player, handler, settings)
        val outItem = result.result ?: return
        val price = result.xp ?: 0

        clearResult(event)

        if (outItem == old && price == 0) return

        val isOnlyRenaming = price == 0 && old.fast().getEnchants(true) == outItem.fast().getEnchants(true) &&
            old.durabilityDamage == outItem.durabilityDamage
        val renameCost = if (old.fast().getDisplayName() != outItem.fast().getDisplayName()) 1 else 0
        val cost = previewCost(computeAnvilCost(priorWorkCost, renameCost, price), isOnlyRenaming, settings)
        if (cost <= 0) return

        if (settings.useReworkPenalty) {
            val priorWork = max(a = repairCostOf(outItem), b = repairCostOf(right))
            outItem.fast().setRepairCost(if (isOnlyRenaming) priorWork else applyReworkPenalty(priorWork))
        }

        showPreview(event, player, settings, outItem, cost)
    }

    private fun previewCost(mergeCost: Int, isOnlyRenaming: Boolean, settings: AnvilSettings): Int =
        if (isOnlyRenaming && settings.maxRepairCost > 0) {
            mergeCost.coerceAtMost(settings.maxRepairCost - 1)
        } else {
            mergeCost
        }

    @Suppress("UnstableApiUsage")
    private fun showPreview(event: PrepareAnvilEvent, player: Player, settings: AnvilSettings, outItem: ItemStack, cost: Int) {
        val maxRepairCost = settings.maxRepairCost

        event.view.maximumRepairCost = maxRepairCost
        event.view.repairCost = if (settings.clampRepairCost) cost.coerceAtMost(maxRepairCost) else cost

        if (!settings.clampRepairCost && maxRepairCost > 0 && cost >= maxRepairCost) return

        event.result = outItem
        event.inventory.setItem(2, outItem)
        latestPreviewGeneration[player.uniqueId]?.let { renderedPreviewGeneration[player.uniqueId] = it }
    }

    /**
     * Computes the eco anvil merge of [left] (result item) and [right] (sacrifice/material)
     * per [handler]/[settings], applying rename, unit-repair, enchant-merge and durability-merge
     * rules. Returns [FAIL] if the inputs can't be merged (e.g. empty left, incompatible right).
     *
     * Implementation notes:
     * - `if (!rename.keepsCurrentName)`: The client fills the rename box with the current name as plain text, so an untouched box keeps the formatting
     */
    private fun doMerge(
        left: ItemStack,
        right: ItemStack?,
        itemName: String,
        player: Player,
        handler: AnvilHandler,
        settings: AnvilSettings
    ): AnvilResult {
        if (left.type.isAir) return FAIL

        val rename = readRename(left, itemName, settings.colorNameAllowed(player))
        if (right == null || right.type.isAir) return renameOnly(left, rename)

        val unitRepairCost = repairWithMaterial(left, right) ?: return FAIL
        val leftEnchants = left.fast().getEnchants(true)
        val merged = mergeEnchants(left, right, handler, settings) ?: return FAIL
        val combineRepairCost = if (unitRepairCost == 0) repairByCombining(left, right) else 0

        setEnchants(left, merged.enchants)

        if (!rename.keepsCurrentName) {
            setName(left, rename.name)
        }

        val enchantLevelDiff = computeEnchantLevelDiff(before = leftEnchants, after = merged.enchants, handler::anvilCost)
            .takeIf { it > 0 }
            ?: merged.appliedLevels
        val xpCost = computeXpCost(enchantLevelDiff, unitRepairCost + combineRepairCost, settings.costExponent)
        return AnvilResult(left, xpCost)
    }

    private class Rename(val name: String?, val keepsCurrentName: Boolean)

    private class MergedEnchants(val enchants: Map<Enchantment, Int>, val appliedLevels: Long)

    @Suppress("DEPRECATION")
    private fun readRename(item: ItemStack, itemName: String, isColorAllowed: Boolean): Rename {
        val formattedName = if (isColorAllowed) StringUtils.format(itemName) else ChatColor.stripColor(itemName)

        return Rename(
            name = formattedName.takeUnless { it.isNullOrBlank() }?.let { withAnvilRenameItalics(it) },
            keepsCurrentName = itemName.isNotBlank() && ChatColor.stripColor(item.fast().getDisplayName()) == itemName
        )
    }

    private fun setName(item: ItemStack, name: String?) {
        if (name == null) {
            item.legacyDisplayName = null
        } else {
            item.fast().setDisplayName(name)
        }
    }

    private fun renameOnly(left: ItemStack, rename: Rename): AnvilResult {
        val isUnchanged = if (rename.name == null) {
            left.hasLegacyDisplayName() != true
        } else {
            left.fast().getDisplayName() == rename.name
        }

        if (rename.keepsCurrentName || isUnchanged) return FAIL

        setName(left, rename.name)
        return AnvilResult(left, 0)
    }

    /** Repairs [left] with units of [right], returning the units used, or null if the two items can't be combined at all. */
    private fun repairWithMaterial(left: ItemStack, right: ItemStack): Int? {
        if (left.type == right.type) return 0

        val unitRepair = plugin.getProxy(AnvilRepairProxy::class.java).unitRepair(item = left, repairMaterial = right)
            ?: return if (right.type == materialOf("minecraft:enchanted_book")) 0 else null

        left.durabilityDamage = unitRepair.damage
        right.amount -= unitRepair.units

        return unitRepair.units
    }

    /** Repairs [left] with the durability left on [right], returning the cost. */
    private fun repairByCombining(left: ItemStack, right: ItemStack): Int {
        if (right.type.keyString == "minecraft:enchanted_book") return 0

        left.durabilityDamage = plugin.getProxy(AnvilRepairProxy::class.java).combineRepair(item = left, sacrifice = right)
            ?: return 0

        return COMBINE_REPAIR_COST
    }

    /** The enchantments of [left] with those of [right] added, or null if [right] has some and none can be added. */
    private fun mergeEnchants(left: ItemStack, right: ItemStack, handler: AnvilHandler, settings: AnvilSettings): MergedEnchants? {
        val incoming = right.fast().getEnchants(true)
        val merged = left.fast().getEnchants(true).toMutableMap()
        var appliedLevels = 0L
        var rejectedEnchants = 0

        for ((enchant, level) in incoming) {
            val currentLevel = merged[enchant]
            val mergedLevel = when {
                currentLevel != null -> mergeEnchantLevel(existing = currentLevel, incoming = level, maxLevel = handler.maxLevel(enchant))
                handler.canCombine(enchant, level, left, merged.keys) &&
                    merged.size < settings.enchantLimit.infiniteIfNegative() -> level
                else -> null
            }

            if (mergedLevel == null) {
                rejectedEnchants++
            } else {
                merged[enchant] = mergedLevel
                appliedLevels += mergedLevel.toLong() * handler.anvilCost(enchant)
            }
        }

        return if (rejectedEnchants > 0 && rejectedEnchants == incoming.size) null else MergedEnchants(merged, appliedLevels)
    }

    private fun setEnchants(item: ItemStack, enchants: Map<Enchantment, Int>) {
        if (item.type.keyString == "minecraft:enchanted_book") {
            item.storedEnchantments.keys.toSet().forEach { item.removeStoredEnchantment(it) }
            enchants.forEach { (enchant, level) -> item.addStoredEnchantment(enchant, level) }
        } else {
            item.enchantments.keys.toSet().forEach { item.removeEnchantment(it) }
            enchants.forEach { (enchant, level) -> item.addUnsafeEnchantment(enchant, level) }
        }
    }
}
