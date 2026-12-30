package wiki.ecohub.modules.effectssystem.external.worldguard.impl

import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldguard.WorldGuard
import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerMoveEvent
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `enter_region`.
 *
 * Fires when the player enters a WorldGuard region.
 */
object TriggerEnterRegion : Trigger("enter_region") {
    override val description = "Fires when the player enters a WorldGuard region."

    override val categories = setOf("movement")

    override val additionalInfo = listOf("Requires WorldGuard to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location in the region."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION
    )

    private val regionContainer by lazy { WorldGuard.getInstance().platform.regionContainer }

    /**
     * Dispatches this trigger from [PlayerMoveEvent].
     *
     * Compares the WorldGuard regions at the from and to locations. Fires this trigger once per region entered and
     * `leave_region` once per region left. On Paper, skips moves that stay in the same block.
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: PlayerMoveEvent) {
        val player = event.player

        if (Platform.current.isPaper && !event.hasChangedBlock()) {
            return
        }

        @Suppress("USELESS_ELVIS")
        val to = event.to ?: return
        val from = event.from

        val old = mutableSetOf<String>()
        val new = mutableSetOf<String>()


        val wgTo = BukkitAdapter.adapt(to).toVector().toBlockPoint()
        val wgFrom = BukkitAdapter.adapt(from).toVector().toBlockPoint()

        if (event.from.world != null) {
            val world = BukkitAdapter.adapt(event.from.world)
            val manager = regionContainer[world] ?: return
            old.addAll(manager.getApplicableRegionsIDs(wgFrom))
        }

        if (event.to.world != null) {
            val world = BukkitAdapter.adapt(event.to.world)
            val manager = regionContainer[world] ?: return
            new.addAll(manager.getApplicableRegionsIDs(wgTo))
        }

        val entered = new - old
        val left = old - new

        for (region in entered) {
            this.dispatch(
                player.toDispatcher(),
                TriggerData(
                    player = player,
                    location = to,
                    event = RegionEvent(player, to, region)
                )
            )
        }

        for (region in left) {
            TriggerLeaveRegion.dispatch(
                player,
                RegionEvent(player, to, region)
            )
        }
    }
}
