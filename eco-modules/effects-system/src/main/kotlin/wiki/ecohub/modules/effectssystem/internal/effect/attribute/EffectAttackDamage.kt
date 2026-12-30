package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Adds to the entity's base attack damage attribute.
 *
 * Reads `damage`.
 */
object EffectAttackDamage : AttributeEffect(
    "attack_damage",
    "minecraft:attack_damage",
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Adds to the entity's base attack damage attribute."
    override val categories = setOf("combat", "attribute")

    override val additionalInfo = listOf(
        "Modifies the attack damage attribute itself, so it applies to every attack and shows in the item tooltip.",
        "To scale the damage of a specific attack instead, use damage_multiplier or add_damage.",
    )

    override val arguments = arguments {
        require(
            name = "damage",
            message = "You must specify the amount of damage to add!",
            description = "The amount of attack damage to add. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 0.5"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("damage", entity as? Player)
}
