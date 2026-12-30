package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.invalidateSkinCache
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.skinApplier
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.skinsRestorer
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Removes the player's saved skin, restoring their default skin.
 *
 * Registered as the `sr_clear_skin` effect.
 */
object EffectSrClearSkin : Effect<NoCompileData>("sr_clear_skin") {
    override val description = "Removes the player's saved skin, restoring their default skin."

    override val categories = setOf("player")

    override val additionalInfo = listOf("Requires SkinsRestorer to be installed.")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val api = skinsRestorer ?: return false

        plugin.scheduler.async().run {
            runCatching { api.playerStorage.removeSkinIdOfPlayer(player.uniqueId) }

            invalidateSkinCache(player.uniqueId)

            runCatching { skinApplier?.applySkin(player) }
        }

        return true
    }
}
