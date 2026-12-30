package wiki.ecohub.modules.effectssystem.external.plotsquared

import com.google.common.eventbus.Subscribe
import com.plotsquared.core.events.PlayerEnterPlotEvent
import com.plotsquared.core.events.PlayerLeavePlotEvent
import com.plotsquared.core.events.PlotClaimedNotifyEvent
import com.plotsquared.core.events.PlotEvent
import com.plotsquared.core.events.post.PostPlayerAutoPlotEvent
import com.plotsquared.core.events.post.PostPlayerBuyPlotEvent
import com.plotsquared.core.events.post.PostPlayerPlotAddRemoveEvent
import com.plotsquared.core.events.post.PostPlayerPlotAddedEvent
import com.plotsquared.core.events.post.PostPlayerPlotTrustedEvent
import com.plotsquared.core.events.post.PostPlotClearEvent
import com.plotsquared.core.events.post.PostPlotMergeEvent
import com.plotsquared.core.events.post.PostPlotUnlinkEvent
import com.plotsquared.core.player.PlotPlayer
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsAddedToPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsBuyPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsClaimPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsClearPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsEnterPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsLeavePlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsMergePlots
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsTrustedOnPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsUnlinkPlots
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import java.util.UUID

/**
 * PlotSquared events are dispatched through its own event bus rather than through Bukkit,
 * so they cannot be listened to with @EventHandler on the triggers themselves. Instead,
 * everything is subscribed to here and fanned out to the triggers.
 *
 * Some PlotSquared events are fired off the main thread, so every dispatch is passed to
 * the player's thread first, as effects are not thread-safe.
 */
internal object PlotSquaredEventListener {
    /*
    Auto claims are handled separately, as claiming several plots at once with
    /plot auto fires this before the plots are given an owner.
     */
    /**
     * Dispatches `ps_claim_plot` to the plot owner when a plot is claimed, skipping auto claims.
     *
     * @param event The event.
     */
    @Subscribe
    fun onClaim(event: PlotClaimedNotifyEvent) {
        if (event.wasAuto()) {
            return
        }

        dispatchForUuid(event.plot.owner, event, TriggerPsClaimPlot)
    }

    /**
     * Dispatches `ps_claim_plot` to the player after an auto claim.
     *
     * @param event The event.
     */
    @Subscribe
    fun onAutoClaim(event: PostPlayerAutoPlotEvent) {
        dispatchForPlotPlayer(event.plotPlayer, event, TriggerPsClaimPlot)
    }

    /**
     * Dispatches `ps_merge_plots` to the player, with the number of connected plots as the value.
     *
     * @param event The event.
     */
    @Subscribe
    fun onMerge(event: PostPlotMergeEvent) {
        dispatchForPlotPlayer(
            event.plotPlayer,
            event,
            TriggerPsMergePlots,
            value = event.plot.connectedPlots.size.toDouble()
        )
    }

    /**
     * Dispatches `ps_unlink_plots` to the plot owner when plots are unlinked.
     *
     * @param event The event.
     */
    @Subscribe
    fun onUnlink(event: PostPlotUnlinkEvent) {
        dispatchForUuid(event.plot.owner, event, TriggerPsUnlinkPlots)
    }

    /**
     * Dispatches `ps_enter_plot` to the player entering a plot.
     *
     * @param event The event.
     */
    @Subscribe
    fun onEnter(event: PlayerEnterPlotEvent) {
        dispatchForPlotPlayer(event.plotPlayer, event, TriggerPsEnterPlot)
    }

    /**
     * Dispatches `ps_leave_plot` to the player leaving a plot.
     *
     * @param event The event.
     */
    @Subscribe
    fun onLeave(event: PlayerLeavePlotEvent) {
        dispatchForPlotPlayer(event.plotPlayer, event, TriggerPsLeavePlot)
    }

    /**
     * Dispatches `ps_clear_plot` to the player who cleared a plot.
     *
     * @param event The event.
     */
    @Subscribe
    fun onClear(event: PostPlotClearEvent) {
        dispatchForPlotPlayer(event.plotPlayer, event, TriggerPsClearPlot)
    }

    /**
     * Dispatches `ps_buy_plot` to the player, with the price as the value.
     *
     * @param event The event.
     */
    @Subscribe
    fun onBuy(event: PostPlayerBuyPlotEvent) {
        dispatchForPlotPlayer(event.plotPlayer, event, TriggerPsBuyPlot, value = event.price())
    }

    /**
     * Dispatches `ps_trusted_on_plot` to the player who was trusted on a plot, with the initiator as the victim.
     *
     * @param event The event.
     */
    @Subscribe
    fun onTrusted(event: PostPlayerPlotTrustedEvent) {
        handleAddRemove(event, TriggerPsTrustedOnPlot, event.plot.trusted)
    }

    /**
     * Dispatches `ps_added_to_plot` to the player who was added to a plot, with the initiator as the victim.
     *
     * @param event The event.
     */
    @Subscribe
    fun onAdded(event: PostPlayerPlotAddedEvent) {
        handleAddRemove(event, TriggerPsAddedToPlot, event.plot.members)
    }

    // PlotSquared 7.6.1 passes added = false for /plot trust and /plot add, so the plot is checked as well.
    private fun handleAddRemove(event: PostPlayerPlotAddRemoveEvent, trigger: Trigger, current: Collection<UUID>) {
        if (!event.added() && event.player !in current) {
            return
        }

        dispatchForUuid(
            event.player,
            event,
            trigger,
            victim = event.initiator?.platformPlayer as? Player
        )
    }

    private fun dispatchForPlotPlayer(
        plotPlayer: PlotPlayer<*>?,
        event: PlotEvent,
        trigger: Trigger,
        value: Double = 1.0
    ) = dispatchForUuid(plotPlayer?.uuid, event, trigger, value = value)

    private fun dispatchForUuid(
        uuid: UUID?,
        event: PlotEvent,
        trigger: Trigger,
        victim: Player? = null,
        value: Double = 1.0
    ) {
        val player = Bukkit.getServer().getPlayer(uuid ?: return) ?: return

        plugin.scheduler.onEntity(player).run {
            trigger.dispatch(
                player.toDispatcher(),
                TriggerData(
                    player = player,
                    victim = victim,
                    location = player.location,
                    event = PlotSquaredEventWrapper(event),
                    text = event.plot?.run { id.toString() },
                    value = value
                )
            )
        }
    }
}
