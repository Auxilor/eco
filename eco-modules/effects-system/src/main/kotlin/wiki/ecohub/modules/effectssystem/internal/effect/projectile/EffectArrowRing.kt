package wiki.ecohub.modules.effectssystem.internal.effect.projectile

import org.bukkit.entity.AbstractArrow
import org.bukkit.entity.Player
import org.bukkit.util.Vector
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.game.world.spawnEntityByKey
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val HITBOX_MARGIN = 0.5

/**
 * Spawns a ring of arrows falling downward at the trigger location.
 *
 * Reads `amount`, `height`, `radius`, `arrow_damage` and `fire_ticks`.
 */
object EffectArrowRing : Effect<NoCompileData>("arrow_ring") {
    override val description = "Spawns a ring of arrows falling downward at the trigger location."
    override val categories = setOf("combat")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of arrows!",
            description = "The number of arrows in the ring. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "8 + %level%"
        )
        require(
            name = "height",
            message = "You must specify the height to spawn the arrows at!",
            description = "The height above the location to spawn the arrows. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        require(
            name = "radius",
            message = "You must specify the radius of the circle!",
            description = "The radius of the arrow ring. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "3 + %level% * 0.3"
        )
        require(
            name = "arrow_damage",
            message = "You must specify the arrow damage!",
            description = "The damage each arrow deals. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 1.5"
        )
        require(
            name = "fire_ticks",
            message = "You must specify the arrow fire ticks!",
            description = "How many ticks the arrows are on fire. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val location = data.location ?: return false
        val world = location.world ?: return false

        val amount = config.getIntFromExpression("amount", data)
        val height = config.getDoubleFromExpression("height", data)
        val radius = config.getDoubleFromExpression("radius", data)
        val damage = config.getDoubleFromExpression("arrow_damage", data)
        val flameTicks = config.getIntFromExpression("fire_ticks", data)

        if (!location.isReachable(radius + HITBOX_MARGIN)) {
            return false
        }

        val shooter = data.player
        val victims = world.getNearbyEntities(location, radius + HITBOX_MARGIN, radius + HITBOX_MARGIN, radius + HITBOX_MARGIN)
            .filterIsInstance<Player>()
        if (shooter != null && !victims.all { ExternalAntigriefService.canInjure(player = shooter, victim = it) }) {
            return false
        }

        val apex = location.clone().add(0.0, height, 0.0)

        val angle = PI * 2 / amount

        for (i in 0 until amount) {
            val spawn = apex.clone()
            spawn.add(
                sin(angle * i) * radius,
                0.0,
                cos(angle * i) * radius
            )
            val arrow = world.spawnEntityByKey(
                "minecraft:arrow",
                spawn
            ) as AbstractArrow
            arrow.velocity = Vector(0.0, -1.0, 0.0)
            arrow.damage = damage
            arrow.fireTicks = flameTicks
        }

        return true
    }
}
