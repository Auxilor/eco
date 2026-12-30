package wiki.ecohub.modules.effectssystem.internal.effect.combat

import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getOrNull
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.dealDamage
import wiki.ecohub.game.entity.getAttributeValue
import wiki.ecohub.game.entity.withDamageType
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Damages nearby enemies within a radius and heals the player based on the damage dealt.
 *
 * Reads `radius`, `damage`, `heal_multiplier`, `true_damage` and `use_source`.
 */
object EffectSoulRip : Effect<NoCompileData>("soul_rip") {
    override val description = "Damages nearby enemies within a radius and heals the player based on the damage dealt."
    override val categories = setOf("combat", "player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "radius",
            message = "You must specify the radius!",
            description = "The radius around the player to search for targets. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "5 + %level% * 0.5"
        )
        require(
            name = "damage",
            message = "You must specify the damage to deal!",
            description = "The amount of damage dealt to each nearby entity. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 2"
        )
        optional(
            "heal_multiplier",
            description = "A multiplier applied to the total damage dealt before it is converted to healing.",
            type = ArgType.EXPRESSION,
            default = "1.0",
            example = "0.5 + %level% * 0.02"
        )
        optional(
            "true_damage",
            description = "If true, damage bypasses armor and resistance effects.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "use_source",
            description = "If true, the player is attributed as the damage source.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        damageType()
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val location = data.location ?: return false
        val radius = config.getDoubleFromExpression("radius", data)
        val damage = config.getDoubleFromExpression("damage", data)
        val healMultiplier = config.getOrNull("heal_multiplier") { getDoubleFromExpression(it, data) } ?: 1.0
        val trueDamage = config.getBool("true_damage")
        val source = if (config.getBool("use_source")) player else null
        val damageType = config.getDamageType()

        if (!location.isReachable(radius)) {
            return false
        }

        val targets = location.world?.getNearbyEntities(location, radius, radius, radius).orEmpty()
            .asSequence()
            .filterIsInstance<LivingEntity>()
            .filter { it != player }
            .toList()

        if (targets.isEmpty()) {
            return false
        }

        var totalHeal = 0.0
        for (entity in targets) {
            totalHeal += minOf(a = damage, b = entity.health)
            entity.withDamageType(damageType) { dealDamage(damage, source, trueDamage) }
        }

        val maxHealth = player.getAttributeValue("minecraft:max_health") ?: return true
        player.health = (player.health + totalHeal * healMultiplier).coerceAtMost(maxHealth)

        return true
    }
}
