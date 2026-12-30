package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.invalidateSkinCache
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.skinApplier
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Re-applies the player's currently saved skin.
 *
 * Registered as the `sr_refresh_skin` effect.
 */
object EffectSrRefreshSkin : Effect<NoCompileData>("sr_refresh_skin") {
    override val description = "Re-applies the player's currently saved skin."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "Useful to make a skin visible again after another plugin has overwritten the player's profile."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        plugin.scheduler.async().run {
            invalidateSkinCache(player.uniqueId)

            runCatching { skinApplier?.applySkin(player) }
        }

        return true
    }
}
