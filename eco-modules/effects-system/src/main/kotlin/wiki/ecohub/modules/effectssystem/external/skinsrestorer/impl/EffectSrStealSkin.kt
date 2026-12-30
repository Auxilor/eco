package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import net.skinsrestorer.api.property.SkinIdentifier
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.invalidateSkinCache
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.lookupSkin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.skinApplier
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.skinsRestorer
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Copies the player's skin onto the victim. The inverse of sr_copy_skin.
 *
 * Registered as the `sr_steal_skin` effect. Reads `persist`.
 */
object EffectSrStealSkin : Effect<NoCompileData>("sr_steal_skin") {
    override val description = "Copies the player's skin onto the victim. The inverse of sr_copy_skin."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "Does nothing if the victim isn't a player."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM
    )

    override val arguments = arguments {
        optional(
            "persist",
            description = "Whether the skin should be saved, so it stays applied when the victim rejoins.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val victim = data.victim as? Player ?: return false
        val api = skinsRestorer ?: return false

        if (player.uniqueId == victim.uniqueId) {
            return false
        }

        val persist = config.getBoolOrNull("persist") != false

        plugin.scheduler.async().run {
            val skin = player.lookupSkin()
            val property = skin.property
                ?: runCatching { api.playerStorage.getSkinOfPlayer(player.uniqueId).orElse(null) }.getOrNull()

            if (property != null) {
                if (persist) {
                    runCatching {
                        api.playerStorage.setSkinIdOfPlayer(
                            victim.uniqueId,
                            skin.identifier ?: SkinIdentifier.ofPlayer(player.uniqueId)
                        )
                    }
                }

                runCatching { skinApplier?.applySkin(victim, property) }

                invalidateSkinCache(victim.uniqueId)
            }
        }

        return true
    }
}
