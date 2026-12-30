package wiki.ecohub.modules.effectssystem.internal.effect.drop

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.data.type.Leaves
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.LeavesDecayEvent
import org.bukkit.event.entity.ItemSpawnEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.drop.TelekinesisUtils
import wiki.ecohub.game.item.isTagged
import java.time.Duration
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Telekinesis for drops from leaves that decay after a player cuts a tree,
 * through vanilla decay or through datapacks that remove the leaves themselves.
 */
internal object TelekinesisLeafDecay : Listener {
    private const val LEAF_RADIUS = 6

    private val players = ConcurrentHashMap<UUID, MutableList<UUID>>()

    private val playerCutLeaves = EcoCache.builder<Location, UUID>()
        .expireAfterWrite(Duration.ofMinutes(10))
        .maxSize(100_000)
        .build()

    private val pushingOwnDrops = ThreadLocal.withInitial { false }

    /**
     * Mark a telekinesis effect as active for a player.
     *
     * @param player The player UUID.
     * @param effect The effect instance UUID.
     */
    fun enable(player: UUID, effect: UUID) {
        players.getOrPut(player) { CopyOnWriteArrayList() }.add(effect)
    }

    /**
     * Mark a telekinesis effect as no longer active for a player.
     *
     * @param player The player UUID.
     * @param effect The effect instance UUID.
     */
    fun disable(player: UUID, effect: UUID) {
        players[player]?.remove(effect)
    }

    /**
     * Remember the non-persistent leaves around a broken log so their decay drops go to the player.
     *
     * @param player The player who broke the log.
     * @param broken The broken block.
     */
    fun track(player: Player, broken: Block) {
        if (!broken.type.isTagged("minecraft:logs") || players[player.uniqueId].isNullOrEmpty()) {
            return
        }

        for (x in -LEAF_RADIUS..LEAF_RADIUS) {
            for (y in -LEAF_RADIUS..LEAF_RADIUS) {
                for (z in -LEAF_RADIUS..LEAF_RADIUS) {
                    val leaf = broken.getRelative(x, y, z)
                    if ((leaf.blockData as? Leaves)?.isPersistent == false) {
                        playerCutLeaves.put(leaf.location, player.uniqueId)
                    }
                }
            }
        }
    }

    /**
     * Sends decay drops of tracked leaves to the player who cut the tree.
     *
     * @param event The leaf decay event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onLeafDecay(event: LeavesDecayEvent) {
        val block = event.block
        val player = ownerOf(block)
        playerCutLeaves.invalidate(block.location)

        if (player == null) {
            return
        }

        val drops = block.getDrops()
        event.isCancelled = true
        block.setType(Material.AIR)

        send(player, block, drops)
    }

    /**
     * Sends items spawned at tracked leaves to the player who cut the tree.
     *
     * @param event The item spawn event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onItemSpawn(event: ItemSpawnEvent) {
        val block = event.location.block

        if (pushingOwnDrops.get() || (block.blockData as? Leaves)?.isPersistent != false) {
            return
        }

        val player = ownerOf(block) ?: return
        event.isCancelled = true

        send(player, block, listOf(event.entity.itemStack))
    }

    private fun ownerOf(block: Block): Player? = playerCutLeaves[block.location]
        ?.let { Bukkit.getServer().getPlayer(it) }
        ?.takeIf { !players[it.uniqueId].isNullOrEmpty() && TelekinesisUtils.testPlayer(it) }

    private fun send(player: Player, block: Block, drops: Collection<ItemStack>) {
        plugin.scheduler.onEntity(player).run {
            pushingOwnDrops.set(true)
            try {
                DropQueue(player)
                    .setLocation(block.location)
                    .addItems(drops)
                    .forceTelekinesis()
                    .push()
            } finally {
                pushingOwnDrops.set(false)
            }
        }
    }
}
