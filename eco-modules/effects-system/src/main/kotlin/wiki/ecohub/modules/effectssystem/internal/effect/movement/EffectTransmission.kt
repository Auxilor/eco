package wiki.ecohub.modules.effectssystem.internal.effect.movement

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

private const val BLOCK_CENTRE = 0.5
private const val MIN_DISTANCE = 0.5

/**
 * Teleports the player forward by a given distance, stopping at the first solid block in the path.
 *
 * Reads `distance`.
 */
object EffectTransmission : Effect<NoCompileData>("transmission") {
    override val description = "Teleports the player forward by a given distance, stopping at the first solid block in the path."
    override val categories = setOf("movement")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "distance",
            message = "You must specify the distance to transmit!",
            description = "The maximum distance to teleport the player forward. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "10 + %level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val distance = config.getDoubleFromExpression("distance", data)

        val movement = player.eyeLocation.direction.clone()
            .normalize()
            .multiply(distance)

        var location = player.eyeLocation.clone()
            .add(movement)

        val ray = player.rayTraceBlocks(distance)

        if (ray != null) {
            val hitBlock = ray.hitBlock ?: return false
            val hitBlockFace = ray.hitBlockFace ?: return false

            location = hitBlock.getRelative(hitBlockFace).location
                .add(BLOCK_CENTRE, BLOCK_CENTRE - player.eyeHeight, BLOCK_CENTRE)
        }

        if (location.block.type.isSolid || location.toVector().distance(player.location.toVector()) < MIN_DISTANCE) {
            @Suppress("UsagesOfObsoleteApi")
            player.sendMessage(plugin.langYml.getFormattedString("messages.cannot-transmit"))
            return false
        }

        location.pitch = player.location.pitch
        location.yaw = player.location.yaw

        return player.teleportRegionAware(location)
    }
}
