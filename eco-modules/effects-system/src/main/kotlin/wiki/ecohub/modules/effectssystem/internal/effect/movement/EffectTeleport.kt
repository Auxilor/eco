package wiki.ecohub.modules.effectssystem.internal.effect.movement

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Teleports the player to the trigger location, preserving their look direction.
 */
object EffectTeleport : Effect<NoCompileData>("teleport") {
    override val description = "Teleports the player to the trigger location, preserving their look direction."
    override val categories = setOf("movement")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val location = data.location ?: return false
        location.pitch = player.location.pitch
        location.yaw = player.location.yaw
        player.teleportRegionAware(location)

        return true
    }
}
