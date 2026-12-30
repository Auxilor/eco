package wiki.ecohub.modules.effectssystem.internal.effect.drop

import org.bukkit.entity.ExperienceOrb
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.world.spawnEntityByKey
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import kotlin.random.Random

/**
 * Drops experience orbs at the trigger location.
 *
 * Reads `xp`.
 */
object EffectDropXp : Effect<NoCompileData>("drop_xp") {
    override val description = "Drops experience orbs at the trigger location."
    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "xp",
            message = "You must specify the amount of xp to drop!",
            description = "The amount of experience to drop. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "10 + %level% * 5"
        )
    }

    private val XP_TIERS = intArrayOf(2477, 1237, 617, 307, 149, 73, 37, 17, 7, 3, 1)

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val location = data.location ?: return false
        var remaining = config.getIntFromExpression("xp", data)

        if (remaining <= 0) return false

        val world = location.world ?: return false

        while (remaining > 0) {
            val value = XP_TIERS.first { it <= remaining }
            remaining -= value

            val spawnLoc = location.clone().add(
                Random.nextDouble(from = -0.5, until = 0.5),
                Random.nextDouble(from = 0.0, until = 0.5),
                Random.nextDouble(from = -0.5, until = 0.5)
            )

            world.spawnEntityByKey("minecraft:experience_orb", spawnLoc) { orb ->
                (orb as ExperienceOrb).experience = value
            }
        }

        return true
    }
}
