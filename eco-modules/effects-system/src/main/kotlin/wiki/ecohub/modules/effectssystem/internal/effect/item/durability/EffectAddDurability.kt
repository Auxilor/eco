package wiki.ecohub.modules.effectssystem.internal.effect.item.durability

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.maxDamage
import wiki.ecohub.game.item.setMaxDamage
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Increases the maximum durability of the triggering item.
 *
 * Reads `durability`.
 */
object EffectAddDurability : Effect<NoCompileData>("add_durability") {
    override val description = "Increases the maximum durability of the triggering item."
    override val categories = setOf("inventory")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "durability",
            message = "You must specify the durability to add!",
            description = "The amount of maximum durability to add. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "50 + %level% * 10"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false
        val durability = config.getIntFromExpression("durability", data)
        val meta = item

        val baseMaxDamage = meta.maxDamage
        if (baseMaxDamage <= 0) return false

        val newMaxDamage = baseMaxDamage + durability
        if (newMaxDamage <= 0) {
            item.amount = 0
            return true
        }

        meta.setMaxDamage(newMaxDamage)

        return true
    }
}
