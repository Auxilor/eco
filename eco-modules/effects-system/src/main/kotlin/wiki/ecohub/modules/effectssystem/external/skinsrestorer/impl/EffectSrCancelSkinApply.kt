package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.currentSkinApplyEvent
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Cancels the skin that SkinsRestorer is about to apply.
 *
 * Registered as the `sr_cancel_skin_apply` effect.
 */
object EffectSrCancelSkinApply : Effect<NoCompileData>("sr_cancel_skin_apply") {
    override val description = "Cancels the skin that SkinsRestorer is about to apply."

    override val categories = setOf("player", "meta")

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "Only works on the sr_apply_skin trigger, and only without a delay. " +
            "SkinApplyEvent is not a bukkit event, so cancel_event cannot be used for it."
    )

    override val supportsDelay = false

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val event = currentSkinApplyEvent.get() ?: return false

        event.isCancelled = true

        return true
    }
}
