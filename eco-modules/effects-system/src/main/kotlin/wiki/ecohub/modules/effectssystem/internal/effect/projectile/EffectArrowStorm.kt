package wiki.ecohub.modules.effectssystem.internal.effect.projectile

import org.bukkit.entity.AbstractArrow
import org.bukkit.util.Vector
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.config.section.getOrNull
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.enchant.enchantmentOf
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.game.world.spawnEntityByKey
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

private const val FALL_SPEED = -2.0

/**
 * Rains arrows down from above the trigger location.
 *
 * Reads `amount`, `height`, `spread`, `damage` and `respect_flame`.
 */
object EffectArrowStorm : Effect<NoCompileData>("arrow_storm") {
    override val description = "Rains arrows down from above the trigger location."
    override val categories = setOf("combat")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the number of arrows!",
            description = "The number of arrows to rain down. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "10 + %level%"
        )
        require(
            name = "height",
            message = "You must specify the spawn height above target!",
            description = "The height above the target to spawn the arrows. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        require(
            name = "spread",
            message = "You must specify the spread radius!",
            description = "The horizontal spread radius for arrow spawning. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "3 + %level% * 0.3"
        )
        optional(
            "damage",
            description = "The damage each arrow deals. If omitted, uses the arrow's default damage.",
            type = ArgType.EXPRESSION,
            example = "%level% * 2"
        )
        optional(
            "respect_flame",
            description = "Whether arrows inherit the Flame enchantment from the held bow.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val location = data.location ?: return false
        val world = location.world ?: return false
        val amount = config.getIntFromExpression("amount", data)
        val height = config.getDoubleFromExpression("height", data)
        val spread = config.getDoubleFromExpression("spread", data)
        val damage = config.getOrNull("damage") { getDoubleFromExpression(it, data) }
        val respectFlame = config.getBoolOrNull("respect_flame") != false
        val flame = respectFlame && data.item?.containsEnchantment(enchantmentOf("minecraft:flame")) == true

        if (!location.isReachable(spread)) {
            return false
        }

        repeat(amount) {
            val spawnLoc = location.clone().add(
                NumberUtils.randFloat(min = -spread, max = spread),
                height,
                NumberUtils.randFloat(min = -spread, max = spread)
            )
            val arrow = world.spawnEntityByKey("minecraft:arrow", spawnLoc) as AbstractArrow
            arrow.velocity = Vector(0.0, FALL_SPEED, 0.0)
            arrow.pickupStatus = AbstractArrow.PickupStatus.DISALLOWED
            if (damage != null) arrow.damage = damage
            if (flame) arrow.fireTicks = Int.MAX_VALUE
        }

        return true
    }
}
