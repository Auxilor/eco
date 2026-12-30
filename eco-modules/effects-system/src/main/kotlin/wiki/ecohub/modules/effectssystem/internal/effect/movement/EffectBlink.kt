package wiki.ecohub.modules.effectssystem.internal.effect.movement

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Teleports the player forward in their look direction, stopping at solid blocks.
 *
 * Reads `distance`.
 */
object EffectBlink : Effect<NoCompileData>("blink") {
    override val description = "Teleports the player forward in their look direction, stopping at solid blocks."
    override val categories = setOf("movement")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "distance",
            message = "You must specify the blink distance!",
            description = "The maximum number of blocks to teleport forward. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "5 + %level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val distance = config.getIntFromExpression("distance", data)

        val direction = player.location.direction.normalize()
        var destination = player.location.clone()

        for (i in 1..distance) {
            val next = player.location.clone().add(direction.clone().multiply(i.toDouble()))
            if (!next.isReachable() || !next.block.isPassable) break
            destination = next
        }

        destination.yaw = player.location.yaw
        destination.pitch = player.location.pitch

        player.teleportRegionAware(destination)

        return true
    }
}
