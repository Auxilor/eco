package wiki.ecohub.modules.effectssystem.internal.effect.projectile

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.player.runExempted
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Shoots an arrow from the player, optionally inheriting bow fire and velocity.
 *
 * Reads `inherit_velocity`, `launch-at-location`, `allow_pickup`, `no_source`, `damage` and
 * `pierce_level`.
 */
object EffectShootArrow : Effect<NoCompileData>("shoot_arrow") {
    override val description = "Shoots an arrow from the player, optionally inheriting bow fire and velocity."
    override val categories = setOf("combat")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        optional(
            "inherit_velocity",
            description = "Whether the arrow should inherit the player's current velocity.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "launch-at-location",
            description = "Whether the arrow should be teleported to the trigger location after launch.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "allow_pickup",
            description = "Whether the arrow can be picked up by players.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "no_source",
            description = "Whether the arrow should have no shooter, preventing attribution to the player.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "damage",
            description = "The base damage of the arrow. If omitted, uses the arrow's default damage.",
            type = ArgType.EXPRESSION,
            default = "2",
            example = "2 + %level%"
        )
        optional(
            "pierce_level",
            description = "The number of entities the arrow can pierce through.",
            type = ArgType.EXPRESSION,
            default = "0",
            example = "1 + %level% / 20"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val settings = ProjectileSettings(config, data)

        player.runExempted {
            settings.applyTo(settings.launch(player, "minecraft:arrow"))
        }

        return true
    }
}
