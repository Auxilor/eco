package wiki.ecohub.modules.effectssystem.internal.effect.item.durability

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.durabilityDamage
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.game.item.unbreakable
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import kotlin.math.min

/**
 * Repairs the triggering item by a specified amount of durability.
 *
 * Reads `damage`.
 */
object EffectRepairItem : Effect<NoCompileData>("repair_item") {
    override val description = "Repairs the triggering item by a specified amount of durability."
    override val categories = setOf("inventory")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "damage",
            message = "You must specify the amount of damage to repair!",
            description = "The amount of durability to restore. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "50 + %level% * 10"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false

        val damage = config.getIntFromExpression("damage", data)

        if (item.unbreakable) {
            return false
        }

        if (item.type == materialOf("minecraft:carved_pumpkin") || item.type == materialOf("minecraft:player_head")) {
            return false
        }

        item.durabilityDamage -= min(a = damage, b = item.durabilityDamage)


        return true
    }
}
