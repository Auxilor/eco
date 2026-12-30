package wiki.ecohub.modules.effectssystem.internal.effect.projectile

import org.bukkit.entity.EntityType
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.entityTypeOrNull
import wiki.ecohub.game.entity.player.runExempted
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Launches a projectile of the specified entity type from the player.
 *
 * Reads `projectile`, `inherit_velocity`, `launch-at-location`, `allow_pickup`, `no_source`, `damage`
 * and `pierce_level`.
 */
object EffectShoot : Effect<NoCompileData>("shoot") {
    override val description = "Launches a projectile of the specified entity type from the player."
    override val categories = setOf("combat")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "projectile",
            message = "You must specify the projectile!",
            description = "The entity type to launch as a projectile, e.g. ARROW or SNOWBALL.",
            type = ArgType.ENTITY,
            enumClass = EntityType::class
        )
        optional(
            "inherit_velocity",
            description = "Whether the projectile should inherit the player's current velocity.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "launch-at-location",
            description = "Whether the projectile should be teleported to the trigger location after launch.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "allow_pickup",
            description = "Whether the projectile can be picked up by players (applies to arrows).",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "no_source",
            description = "Whether the projectile should have no shooter, preventing attribution to the player.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "damage",
            description = "The base damage of the projectile (applies to arrows). " +
                    "If omitted, uses the arrow's default damage.",
            type = ArgType.EXPRESSION,
            default = "2",
            example = "2 + %level%"
        )
        optional(
            "pierce_level",
            description = "The number of entities the projectile can pierce through (applies to arrows).",
            type = ArgType.EXPRESSION,
            default = "0",
            example = "1 + %level% / 20"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val settings = ProjectileSettings(config, data)

        val projectileType = entityTypeOrNull(config.getFormattedString("projectile", data))
            ?: return false

        player.runExempted {
            settings.applyTo(settings.launch(player, projectileType))
        }

        return true
    }
}
