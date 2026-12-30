package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Adds to a zombie's chance to spawn reinforcements when damaged.
 *
 * Reads `chance`.
 */
object EffectSpawnReinforcementsChance : AttributeEffect(
    "spawn_reinforcements_chance",
    "minecraft:spawn_reinforcements",
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Adds to a zombie's chance to spawn reinforcements when damaged."
    override val categories = setOf("entity", "attribute")

    override val arguments = arguments {
        require(
            name = "chance",
            message = "You must specify the amount of chance to add!",
            description = "The chance to add, as a fraction between 0 and 1. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 0.05"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("chance", entity as? Player)
}
