package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import net.skinsrestorer.api.event.SkinApplyEvent
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.currentSkinApplyEvent
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.invalidateSkinCache
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.skinsRestorer
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.textureHash
import wiki.ecohub.game.entity.isOwned
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

private const val DISPATCH_TIMEOUT_MILLIS = 1000L

/**
 * Fires when SkinsRestorer applies a skin to a player.
 *
 * Registered as the `sr_apply_skin` trigger.
 */
object TriggerSrApplySkin : Trigger("sr_apply_skin") {
    override val description = "Fires when SkinsRestorer applies a skin to a player."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "cancel_event does not work here, because SkinApplyEvent is not a bukkit event. " +
            "Use sr_cancel_skin_apply instead."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.TEXT to "The texture hash of the skin being applied."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.TEXT
    )

    @Volatile
    private var isSubscribed = false

    override fun postRegister() {
        if (isSubscribed) {
            return
        }

        val api = skinsRestorer ?: return

        isSubscribed = true

        api.eventBus.subscribe(plugin, SkinApplyEvent::class.java) { handle(it) }
    }

    // SkinsRestorer acts on the event as soon as this returns, so off the thread of the player the dispatch
    // is waited for: sr_cancel_skin_apply and sr_set_applied_skin would be too late otherwise.
    private fun handle(event: SkinApplyEvent) {
        val player = runCatching { event.getPlayer(Player::class.java) }.getOrNull() ?: return

        invalidateSkinCache(player.uniqueId)

        if (player.isOwned()) {
            dispatchApply(player, event)
            return
        }

        val dispatched = CountDownLatch(1)

        plugin.scheduler.onEntity(player).onRetired { dispatched.countDown() }.run {
            try {
                dispatchApply(player, event)
            } finally {
                dispatched.countDown()
            }
        }

        dispatched.await(DISPATCH_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)
    }

    private fun dispatchApply(player: Player, event: SkinApplyEvent) {
        currentSkinApplyEvent.set(event)

        try {
            this.dispatch(
                player.toDispatcher(),
                TriggerData(
                    player = player,
                    text = event.property.textureHash()
                )
            )
        } finally {
            currentSkinApplyEvent.remove()
        }
    }
}
