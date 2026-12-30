package wiki.ecohub.modules.effectssystem.internal.effect.drop

import io.lumine.mythic.bukkit.MythicBukkit
import io.papermc.paper.event.block.PlayerShearBlockEvent
import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.entity.Entity
import org.bukkit.entity.Item
import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import org.bukkit.entity.Tameable
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockDropItemEvent
import org.bukkit.event.player.PlayerFishEvent
import org.bukkit.event.player.PlayerShearEntityEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.event.EntityDeathByEntityEvent
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.drop.TelekinesisUtils
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.provider.DisabledIntegrations
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Automatically sends all drops and XP from blocks, entities, and fishing directly to the player's
 * inventory, including plants that break along with the block and right click harvests such as
 * berries. With on_leaf_decay, drops from leaves that decay after the player cuts a tree are sent too.
 *
 * Reads `on_tamed_mob_kills` and `on_leaf_decay`.
 */
object EffectTelekinesis : Effect<NoCompileData>("telekinesis") {
    override val description = "Automatically sends all drops and XP from blocks, entities, and fishing directly to the player's inventory, including plants that break along with the block and right click harvests such as berries. With on_leaf_decay, drops from leaves that decay after the player cuts a tree are sent too."
    override val categories = setOf("inventory")

    override val arguments = arguments {
        optional(
            "on_tamed_mob_kills",
            description = "If true, telekinesis also applies when a tamed mob kills an entity.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "on_leaf_decay",
            description = "If true, drops from leaves that decay after the player cuts a tree are also sent to the player, for up to 10 minutes after the cut.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    private val players = ConcurrentHashMap<UUID, MutableList<UUID>>()

    private val tamedMobPlayers = ConcurrentHashMap<UUID, MutableList<UUID>>()

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        players.getOrPut(dispatcher.uuid) { CopyOnWriteArrayList() }.add(identifiers.uuid)

        if (config.getBoolOrNull("on_tamed_mob_kills") == true) {
            tamedMobPlayers.getOrPut(dispatcher.uuid) { CopyOnWriteArrayList() }.add(identifiers.uuid)
        }
        if (config.getBoolOrNull("on_leaf_decay") == true) {
            TelekinesisLeafDecay.enable(player = dispatcher.uuid, effect = identifiers.uuid)
        }
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        players[dispatcher.uuid]?.remove(identifiers.uuid)
        tamedMobPlayers[dispatcher.uuid]?.remove(identifiers.uuid)
        TelekinesisLeafDecay.disable(player = dispatcher.uuid, effect = identifiers.uuid)
    }

    override fun postRegister() {
        TelekinesisUtils.registerTest { !players[it.uniqueId].isNullOrEmpty() }
    }

    /**
     * Sends block drops to the player through a drop queue.
     *
     * @param event The block drop event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: BlockDropItemEvent) {
        val player = event.player
        val block = event.block

        if (!plugin.configYml.getBool("effects.telekinesis.always-process-blocks")
            && !TelekinesisUtils.testPlayer(player)) {
            return
        }

        if (!ExternalAntigriefService.canBreakBlock(player, block)) {
            return
        }

        val drops = event.items.map { it.itemStack }
        event.items.clear()

        DropQueue(player)
            .setLocation(block.location)
            .addItems(drops)
            .push()
    }

    @EventHandler(
        priority = EventPriority.HIGH,
        ignoreCancelled = true
    )
    /**
     * Implementation notes:
     * - `if (block.type == materialOf("minecraft:spawner"))`: Filter out telekinesis spawner xp to prevent dupe
     */
    fun handle(event: BlockBreakEvent) {
        val player = event.player
        val block = event.block

        if (!TelekinesisUtils.testPlayer(player)) {
            return
        }

        if (!ExternalAntigriefService.canBreakBlock(player, block)) {
            return
        }

        if (player.gameMode == GameMode.CREATIVE || player.gameMode == GameMode.SPECTATOR) {
            return
        }

        TelekinesisLeafDecay.track(player, block)
        TelekinesisChainDrops.track(player, block)

        if (block.type == materialOf("minecraft:spawner")) {
            event.expToDrop = 0
        }

        DropQueue(player)
            .setLocation(block.location)
            .addXP(event.expToDrop)
            .push()

        event.expToDrop = 0
    }

    /**
     * Implementation notes:
     * - `val xp = event.deathEvent.droppedExp`: Read the live droppedExp rather than the EntityDeathByEntityEvent.xp
     *   snapshot so that modifications from earlier handlers (e.g. the
     *   entity_xp_drop trigger) are respected.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: EntityDeathByEntityEvent) {
        val victim = event.victim

        if (DisabledIntegrations.isEnabled("MythicMobs") && MythicBukkit.inst().mobManager.isMythicMob(victim)) {
            return
        }

        if (victim is Player && !plugin.configYml.getBool("effects.telekinesis.on-players")) {
            return
        }

        val player = creditedPlayer(event.killer) ?: return

        if (!TelekinesisUtils.testPlayer(player)) {
            return
        }

        val xp = event.deathEvent.droppedExp
        val drops = event.drops.filterNotNull()

        DropQueue(player)
            .setLocation(victim.location)
            .addItems(drops)
            .addXP(xp)
            .forceTelekinesis()
            .push()

        event.deathEvent.droppedExp = 0
        event.deathEvent.drops.clear()
    }

    /**
     * Get if kills by the tamed mobs of [player] also send drops to them.
     */
    fun takesTamedMobKills(player: Player): Boolean = !tamedMobPlayers[player.uniqueId].isNullOrEmpty()

    private fun creditedPlayer(killer: Entity): Player? = when (killer) {
        is Player -> killer
        is Projectile -> killer.shooter as? Player
        is Tameable -> ownerOf(killer)?.takeIf { killer.isTamed && takesTamedMobKills(it) }
        else -> null
    }

    private fun ownerOf(pet: Tameable): Player? {
        val ownerId = if (Platform.current.isPaper) pet.ownerUniqueId else pet.owner?.uniqueId

        return ownerId?.let { Bukkit.getServer().getPlayer(it) }
    }

    /**
     * Implementation notes:
     * - `if (!Platform.current.isPaper)`: Spigot's shear event has no drops to redirect
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: PlayerShearEntityEvent) {
        if (!Platform.current.isPaper) {
            return
        }

        val victim = event.entity

        if (DisabledIntegrations.isEnabled("MythicMobs") && MythicBukkit.inst().mobManager.isMythicMob(victim)) {
            return
        }

        val player = event.player

        if (!TelekinesisUtils.testPlayer(player)) {
            return
        }

        val drops = event.drops.toList()

        if (drops.isEmpty()) {
            return
        }

        DropQueue(player)
            .setLocation(victim.location)
            .addItems(drops)
            .forceTelekinesis()
            .push()

        event.drops = emptyList()
    }

    // Fires at HIGH so TriggerCatchFish (NORMAL) has already applied modifiers
    // and updated the caught entity's stack before we read it.
    /**
     * Implementation notes:
     * - `val stack = caught.itemStack`: getItemStack() returns a defensive copy - that's fine, we just need the data.
     * - `caught.remove()`: Remove the entity so it doesn't also fly to the player naturally.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: PlayerFishEvent) {
        if (event.state != PlayerFishEvent.State.CAUGHT_FISH) return

        val player = event.player

        if (!TelekinesisUtils.testPlayer(player)) {
            return
        }

        val caught = event.caught as? Item ?: return

        val stack = caught.itemStack

        DropQueue(player)
            .setLocation(event.hook.location)
            .addItems(listOf(stack))
            .forceTelekinesis()
            .push()

        caught.remove()
    }

    /** Listeners for Paper-only events, registered only on Paper. */
    internal object PaperExclusiveListeners : Listener {
        /**
         * Sends drops from shearing a block to the player through a drop queue.
         *
         * @param event The shear block event.
         */
        @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
        fun handle(event: PlayerShearBlockEvent) {
            val player = event.player
            val block = event.block

            val drops = event.drops.toList()
            val enabled = plugin.configYml.getBool("effects.telekinesis.always-process-blocks")
                || TelekinesisUtils.testPlayer(player)

            if (!enabled || !ExternalAntigriefService.canBreakBlock(player, block) || drops.isEmpty()) {
                return
            }

            DropQueue(player)
                .setLocation(block.location)
                .addItems(drops)
                .push()

            event.drops.clear()
        }
    }
}
