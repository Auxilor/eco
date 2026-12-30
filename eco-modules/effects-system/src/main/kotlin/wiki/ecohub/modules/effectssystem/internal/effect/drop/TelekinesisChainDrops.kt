package wiki.ecohub.modules.effectssystem.internal.effect.drop

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.ItemSpawnEvent
import org.bukkit.event.player.PlayerHarvestBlockEvent
import wiki.ecohub.core.plugin
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.drop.TelekinesisUtils
import wiki.ecohub.modules.effectssystem.internal.trigger.block.BlockCascades
import wiki.ecohub.provider.protection.ExternalAntigriefService
import java.time.Duration
import java.util.UUID

/**
 * Telekinesis for drops that no player break event covers: blocks that break
 * in a cascade after the broken block, and right click harvests.
 */
internal object TelekinesisChainDrops : Listener {
    private val chainBrokenBlocks = EcoCache.builder<Location, UUID>()
        .expireAfterWrite(Duration.ofSeconds(5))
        .maxSize(10_000)
        .build()

    /**
     * Remember the blocks that will break in a cascade after a block so their drops go to the player.
     *
     * @param player The player who broke the block.
     * @param broken The broken block.
     */
    fun track(player: Player, broken: Block) {
        for (block in BlockCascades.dependents(broken)) {
            chainBrokenBlocks.put(block.location, player.uniqueId)
        }
    }

    /**
     * Sends items spawned at tracked cascade blocks to the player.
     *
     * @param event The item spawn event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onItemSpawn(event: ItemSpawnEvent) {
        val location = event.location.block.location
        val player = chainBrokenBlocks[location]?.let { Bukkit.getServer().getPlayer(it) }

        if (player == null || !TelekinesisUtils.testPlayer(player)) {
            return
        }

        val drop = event.entity.itemStack
        event.isCancelled = true

        plugin.scheduler.onEntity(player).run {
            DropQueue(player)
                .setLocation(location)
                .addItems(listOf(drop))
                .forceTelekinesis()
                .push()
        }
    }

    /**
     * Sends right click harvest drops to the player.
     *
     * @param event The harvest event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onHarvest(event: PlayerHarvestBlockEvent) {
        val player = event.player
        val drops = event.itemsHarvested.toList()

        if (drops.isEmpty()
            || !TelekinesisUtils.testPlayer(player)
            || !ExternalAntigriefService.canBreakBlock(player, event.harvestedBlock)
        ) {
            return
        }

        DropQueue(player)
            .setLocation(event.harvestedBlock.location)
            .addItems(drops)
            .forceTelekinesis()
            .push()

        event.itemsHarvested.clear()
    }
}
