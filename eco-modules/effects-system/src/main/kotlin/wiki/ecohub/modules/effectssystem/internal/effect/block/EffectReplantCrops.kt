package wiki.ecohub.modules.effectssystem.internal.effect.block

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.block.BlockFace
import org.bukkit.block.data.BlockData
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.block.age
import wiki.ecohub.game.block.isAgeable
import wiki.ecohub.game.block.maximumAge
import wiki.ecohub.game.block.setAge
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Automatically replants harvested crops at age 0 when the player breaks them.
 *
 * Reads `consume_seeds` and `only_fully_grown`.
 */
object EffectReplantCrops : Effect<NoCompileData>("replant_crops") {
    private val NOT_REPLANTED = listOf(
        "minecraft:glow_berries",
        "minecraft:sweet_berry_bush",
        "minecraft:cactus",
        "minecraft:bamboo",
        "minecraft:chorus_flower",
        "minecraft:sugar_cane"
    )

    private val SEEDS = mapOf(
        "minecraft:wheat" to "minecraft:wheat_seeds",
        "minecraft:potatoes" to "minecraft:potato",
        "minecraft:carrots" to "minecraft:carrot",
        "minecraft:beetroots" to "minecraft:beetroot_seeds",
        "minecraft:cocoa" to "minecraft:cocoa_beans"
    )

    override val description = "Automatically replants harvested crops at age 0 when the player breaks them."
    override val categories = setOf("world")

    override val arguments = arguments {
        require(
            name = "consume_seeds",
            message = "You must specify if seeds should be consumed!",
            description = "Whether seeds should be taken from the player's inventory when replanting.",
            type = ArgType.BOOLEAN
        )
        require(
            name = "only_fully_grown",
            message = "You must specify if only fully grown crops should be replanted!",
            description = "Whether to only replant crops that are fully grown.",
            type = ArgType.BOOLEAN
        )
    }

    private val players = ConcurrentHashMap<UUID, MutableList<ReplantConfig>>()

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        players.getOrPut(dispatcher.uuid) { CopyOnWriteArrayList() }.add(ReplantConfig(
            uuid = identifiers.uuid,
            consumeSeeds = config.getBool("consume_seeds"),
            onlyFullyGrown = config.getBool("only_fully_grown")
        ))
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        players[dispatcher.uuid]?.removeIf { it.uuid == identifiers.uuid }
    }

    @EventHandler(
        ignoreCancelled = true
    )
    /**
     * Implementation notes:
     * - `Bukkit.getPluginManager().callEvent`: Improves compatibility with other plugins.
     */
    fun handle(event: BlockBreakEvent) {
        val player = event.player

        if (players[player.uniqueId].isNullOrEmpty()) {
            return
        }

        val block = event.block
        val type = block.type
        val data = block.blockData

        if (!isReplantable(type, data) || !ExternalAntigriefService.canPlaceBlock(player, block)) {
            return
        }

        val playerConfigs = players[player.uniqueId].orEmpty()
        val isFullyGrown = data.age == data.maximumAge

        if (!isFullyGrown && playerConfigs.all { it.onlyFullyGrown }) {
            return
        }

        if (playerConfigs.any { it.consumeSeeds } && !hasTakenSeeds(player, type)) {
            return
        }

        if (!isFullyGrown) {
            event.isDropItems = false
            event.expToDrop = 0
        }

        data.setAge(0)

        plugin.scheduler.atLocation(block.location).run {
            block.setType(type)
            block.setBlockData(data)

            Bukkit.getPluginManager().callEvent(
                BlockPlaceEvent(
                    event.block,
                    event.block.state,
                    event.block.getRelative(BlockFace.DOWN),
                    event.player.inventory.itemInMainHand,
                    event.player,
                    true,
                    EquipmentSlot.HAND
                )
            )
        }
    }

    private fun isReplantable(type: Material, data: BlockData): Boolean =
        data.isAgeable && type !in NOT_REPLANTED.map { materialOf(it) }

    private fun hasTakenSeeds(player: Player, crop: Material): Boolean {
        val seeds = SEEDS.entries.firstOrNull { (key, _) -> materialOf(key) == crop }?.let { materialOf(it.value) } ?: crop

        return player.inventory.removeItem(ItemStack(seeds)).isEmpty()
    }

    private data class ReplantConfig(
        val uuid: UUID,
        val consumeSeeds: Boolean,
        val onlyFullyGrown: Boolean
    )
}
