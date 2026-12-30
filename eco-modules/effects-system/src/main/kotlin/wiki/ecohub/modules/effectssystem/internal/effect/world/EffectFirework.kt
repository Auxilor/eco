package wiki.ecohub.modules.effectssystem.internal.effect.world

import org.bukkit.FireworkEffect
import org.bukkit.entity.Firework
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.game.item.component.fireworkEffect
import wiki.ecohub.game.world.spawnEntityByKey
import wiki.ecohub.modules.effectssystem.internal.effect.projectile.FireworkEffectSpec
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Launches a firework at the trigger location with configurable colors, shape, and effects.
 *
 * Reads `power` and `effects`.
 */
object EffectFirework : Effect<List<FireworkEffect>>("firework") {
    override val description = "Launches a firework at the trigger location with configurable colors, shape, and effects."
    override val categories = setOf("visual")

    override val arguments = arguments {
        optional(
            "power",
            description = "The flight duration of the firework (0–255). Defaults to 0. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "0"
        )
        optional(
            "effects",
            description = "A list of firework effect subsections, each with type, colors, fade-colors, trail, and flicker.",
            type = ArgType.DYNAMIC,
            schema = FireworkEffectSpec::class
        )
    }

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    @Suppress("DEPRECATION")
    override fun onTrigger(config: Config, data: TriggerData, compileData: List<FireworkEffect>): Boolean {
        val location = data.location ?: return false
        val world = location.world ?: return false

        val power = config.getIntFromExpression("power", data).let { if (it in 0..255) it else 0 }

        world.spawnEntityByKey("minecraft:firework_rocket", location) { entity ->
            val firework = entity as Firework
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

            val colors = section.getStrings("colors").mapNotNull { it.removePrefix("#").toInt(16) }
            val fadeColors = section.getStrings("fade-colors").mapNotNull { it.removePrefix("#").toInt(16) }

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
