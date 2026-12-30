package wiki.ecohub.modules.effectssystem.internal.effect.projectile

import org.bukkit.FireworkEffect
import org.bukkit.entity.Firework
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.game.entity.player.runExempted
import wiki.ecohub.game.item.component.fireworkEffect
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Launches a firework projectile from the player with configurable visual effects.
 *
 * Reads `effects`, `power`, `inherit_velocity`, `launch-at-location` and `no_source`.
 */
object EffectShootFirework : Effect<List<FireworkEffect>>("shoot_firework") {
    override val description = "Launches a firework projectile from the player with configurable visual effects."
    override val categories = setOf("visual", "combat")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        optional(
            "effects",
            description = "List of firework effect subsections defining the firework's appearance.",
            type = ArgType.DYNAMIC,
            schema = FireworkEffectSpec::class
        )
        optional(
            "power",
            description = "The flight duration power of the firework (0-255). Supports expressions.",
            type = ArgType.INT,
            default = "0"
        )
        optional(
            "inherit_velocity",
            description = "Whether the firework should inherit the player's current velocity.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "launch-at-location",
            description = "Whether the firework should be teleported to the trigger location after launch.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "no_source",
            description = "Whether the firework should have no shooter, preventing attribution to the player.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    @Suppress("DEPRECATION")
    override fun onTrigger(config: Config, data: TriggerData, compileData: List<FireworkEffect>): Boolean {
        val player = data.player ?: return false
        val settings = ProjectileSettings(config, data)

        player.runExempted {
            val firework = settings.launch(player, "minecraft:firework_rocket") as Firework
            settings.applyTo(firework)

            val power = config.getIntFromExpression("power", data).let { if (it in 0..255) it else 0 }

            val meta = firework.fireworkMeta
            meta.addEffects(compileData)
            meta.power = power
            firework.fireworkMeta = meta
        }

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): List<FireworkEffect> {
        val effects = mutableListOf<FireworkEffect>()

        for (section in config.getSubsections("effects")) {
            val type = try {
                FireworkEffect.Type.valueOf(section.getFormattedString("type").uppercase())
            } catch (_: IllegalArgumentException) {
                continue
            }

            val colors = section.getStrings("colors").map { it.removePrefix("#").toInt(16) }
            val fadeColors = section.getStrings("fade-colors").map { it.removePrefix("#").toInt(16) }

            val effect = fireworkEffect(
                type,
                colors,
                fadeColors,
                flicker = section.getBool("flicker"),
                trail = section.getBool("trail")
            )

            effects += effect
        }

        return effects
    }
}
