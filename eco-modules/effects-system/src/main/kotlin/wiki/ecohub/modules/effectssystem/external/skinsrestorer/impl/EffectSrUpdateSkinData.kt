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
 * Fetches the player's skin from Mojang again, then re-applies it.
 *
 * Registered as the `sr_update_skin_data` effect.
 */
object EffectSrUpdateSkinData : Effect<NoCompileData>("sr_update_skin_data") {
    override val description = "Fetches the player's skin from Mojang again, then re-applies it."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "Makes a request to Mojang, so it should not be run on a frequently firing trigger."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val api = skinsRestorer ?: return false

        plugin.scheduler.async().run {
            val property = runCatching { api.skinStorage.updatePlayerSkinData(player.uniqueId) }
                .getOrNull()
                ?.orElse(null)

            invalidateSkinCache(player.uniqueId)

            runCatching {
                if (property == null) {
                    skinApplier?.applySkin(player)
                } else {
                    skinApplier?.applySkin(player, property)
                }
            }
        }

        return true
    }
}
