package wiki.ecohub.modules.effectssystem.internal.effect.movement

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Swaps the positions of the player and the victim instantly.
 */
object EffectSwapPositions : Effect<NoCompileData>("swap_positions") {
    override val description = "Swaps the positions of the player and the victim instantly."
    override val categories = setOf("movement")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val victim = data.victim ?: return false

        val playerLoc = player.location.clone()
        val victimLoc = victim.location.clone()

        player.teleportRegionAware(victimLoc)
        victim.teleportRegionAware(playerLoc)

        return true
    }
}
