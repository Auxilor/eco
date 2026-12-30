package wiki.ecohub.modules.effectssystem.internal.effect.item

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerRespawnEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.PlayerInventory
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.game.entity.player.profile
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.isEcoEmpty
import wiki.ecohub.game.item.toSNBT
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.effect.ProviderBinding
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.slot.SlotItemProvidedHolder
import wiki.ecohub.rules.holder.slot.SlotType
import wiki.ecohub.rules.holder.slot.SlotTypes
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Keeps an item in the player's inventory when they die, instead of it being dropped.
 *
 * Reads `slot` and `chance`.
 */
object EffectKeepItem : Effect<NoCompileData>("keep_item") {
    private const val MAX_KEEP_CHANCE = 100.0
    private val INVENTORY_SLOTS = 0..40

    override val description = "Keeps an item in the player's inventory when they die, instead of it being dropped."
    override val categories = setOf("player", "inventory")

    override val providerBinding = ProviderBinding.ITEM

    override val arguments = arguments {
        optional(
            "slot",
            description = "The inventory slot of the item to keep, e.g. mainhand or slot_0. If omitted, the item providing this effect is kept.",
            type = ArgType.STRING,
            example = "mainhand"
        )

        optional(
            "chance",
            description = "The percent chance (0-100) that each item is kept on death. If omitted, the item is always kept. Supports expressions and placeholders.",
            type = ArgType.EXPRESSION,
            example = "50"
        )
    }

    private val players = ConcurrentHashMap<UUID, MutableList<KeepEntry>>()

    private val savedItemsKey by lazy {
        PersistentDataKey(
            namespacedKeyOf(namespace = "libreforge", key = "keep_item_slots"),
            PersistentDataKeyType.STRING_LIST,
            emptyList()
        )
    }

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        players.getOrPut(dispatcher.uuid) { CopyOnWriteArrayList() }.add(
            KeepEntry(
                identifiers.uuid,
                config,
                (holder.provider as? ItemStack)?.clone(),
                (holder as? SlotItemProvidedHolder<*>)?.slotType
            )
        )
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        players[dispatcher.uuid]?.removeAll { it.uuid == identifiers.uuid }
    }

    @EventHandler(
        priority = EventPriority.LOW,
        ignoreCancelled = true
    )
    /**
     * Saves the items to keep to the player's profile and removes them from the death drops.
     *
     * @param event The death event.
     */
    fun onDeath(event: PlayerDeathEvent) {
        if (event.keepInventory) {
            return
        }

        val player = event.entity

        val newEntries = player.keepConfigsBySlot()
            .mapNotNull { (slot, configs) -> event.keepItem(player, slot, configs) }

        if (newEntries.isNotEmpty()) {
            val existing = player.profile.read(savedItemsKey)
            player.profile.write(savedItemsKey, existing + newEntries)
        }
    }

    private fun Player.keepConfigsBySlot(): Map<Int, List<Config>> {
        val providerSlots = mutableSetOf<Int>()
        val configsBySlot = mutableMapOf<Int, MutableList<Config>>()

        for (entry in players[uniqueId].orEmpty()) {
            for (slot in slotsToKeep(entry, providerSlots)) {
                configsBySlot.getOrPut(slot) { mutableListOf() } += entry.config
            }
        }

        return configsBySlot
    }

    private fun PlayerDeathEvent.keepItem(player: Player, slot: Int, configs: List<Config>): String? {
        val item = player.inventory.getItem(slot)?.takeIf { slotItem ->
            !slotItem.isEcoEmpty && configs.any { config -> player.rollKeepChance(config) } && drops.remove(slotItem)
        } ?: return null

        return if (Platform.current.isPaper) {
            itemsToKeep += item
            null
        } else {
            player.inventory.setItem(slot, null)
            "$slot:${item.toSNBT()}"
        }
    }

    private fun Player.rollKeepChance(config: Config): Boolean {
        if (!config.has("chance")) {
            return true
        }

        return NumberUtils.randFloat(min = 0.0, max = MAX_KEEP_CHANCE) < config.getDoubleFromExpression("chance", this)
    }

    private fun Player.slotsToKeep(entry: KeepEntry, providerSlots: MutableSet<Int>): List<Int> {
        val slotName = entry.config.getString("slot")

        if (slotName.isNotEmpty()) {
            return SlotTypes[slotName]?.getItemSlots(this).orEmpty()
        }

        return listOfNotNull(
            findSimilarSlot(entry.providedItem, entry.slotType?.getItemSlots(this).orEmpty(), providerSlots)
                ?: findSimilarSlot(entry.providedItem, INVENTORY_SLOTS, providerSlots)
        ).onEach(providerSlots::add)
    }

    private fun Player.findSimilarSlot(providedItem: ItemStack?, slots: Iterable<Int>, providerSlots: Set<Int>): Int? {
        providedItem ?: return null

        val similarSlots = slots.filter { slot ->
            slot in INVENTORY_SLOTS &&
                slot !in providerSlots &&
                inventory.getItem(slot)?.isSimilar(providedItem) == true
        }

        return similarSlots.firstOrNull { inventory.getItem(it)?.amount == providedItem.amount }
            ?: similarSlots.firstOrNull()
    }

    /**
     * Gives saved items back to the player on respawn.
     *
     * @param event The respawn event.
     */
    @EventHandler
    fun onRespawn(event: PlayerRespawnEvent) {
        plugin.scheduler.onEntity(event.player).run { restoreItems(event.player) }
    }

    /**
     * Gives saved items back to the player on join.
     *
     * @param event The join event.
     */
    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        plugin.scheduler.onEntity(event.player).run { restoreItems(event.player) }
    }

    private fun restoreItems(player: Player) {
        val entries = player.profile.read(savedItemsKey)
        if (entries.isEmpty()) return

        player.profile.write(savedItemsKey, emptyList())

        for (entry in entries) {
            val slot = entry.substringBefore(delimiter = ':', missingDelimiterValue = "").toIntOrNull() ?: continue

            Items.fromSNBT(entry.substringAfter(':'))?.let { restoreItem(player.inventory, slot, it) }
        }
    }

    private fun restoreItem(inventory: PlayerInventory, slot: Int, item: ItemStack) {
        if (inventory.getItem(slot).isEcoEmpty) {
            inventory.setItem(slot, item)
        } else {
            inventory.addItem(item)
        }
    }

    private data class KeepEntry(
        val uuid: UUID,
        val config: Config,
        val providedItem: ItemStack?,
        val slotType: SlotType?
    )
}
