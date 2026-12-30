package wiki.ecohub.modules.effectssystem.internal.effect.movement

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Teleports the player on top of the block they are looking at.
 *
 * Reads `distance`.
 */
object EffectTeleportToLookingAt : Effect<NoCompileData>("teleport_to_looking_at") {
    override val description = "Teleports the player on top of the block they are looking at."
    override val categories = setOf("movement")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        optional(
            "distance",
            description = "The maximum distance to search for a block. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "128",
            example = "%level% * 10"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val location = player.location

        val distance = if (config.has("distance")) config.getDoubleFromExpression("distance", data) else 128.0

        val block = player.rayTraceBlocks(distance)?.hitBlock ?: return false

        val target = block.location.add(0.5, 1.0, 0.5)
        target.yaw = location.yaw
        target.pitch = location.pitch

        player.teleportRegionAware(target)

        return true
    }
}
