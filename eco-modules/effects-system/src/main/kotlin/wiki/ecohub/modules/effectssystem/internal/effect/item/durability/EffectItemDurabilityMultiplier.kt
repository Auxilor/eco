package wiki.ecohub.modules.effectssystem.internal.effect.item.durability

import org.bukkit.event.player.PlayerItemDamageEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.holder.getProvider
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import kotlin.math.floor

/**
 * Multiplies the durability loss of the held item, effectively making it more or less durable.
 *
 * Reads `multiplier`.
 */
object EffectItemDurabilityMultiplier : Effect<NoCompileData>("item_durability_multiplier") {
    override val description = "Multiplies the durability loss of the held item, effectively making it more or less durable."
    override val categories = setOf("inventory")

    override val supportsDelay = false

    override val parameters = setOf(
        TriggerParameter.EVENT
    )

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the durability multiplier!",
            description = "The durability multiplier to apply (e.g. 2 means the item lasts twice as long). Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.05"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val event = data.event as? PlayerItemDamageEvent ?: return false
        val item = data.holder.getProvider<ItemStack>() ?: return false

        if (event.item != item) {
            return false
        }

        val multiplier = config.getDoubleFromExpression("multiplier", data)

        if (multiplier <= 0.0) {
            return false
        }

        val scaledDamage = (event.damage / multiplier).coerceAtMost(Int.MAX_VALUE - 1.0)
        val wholeDamage = floor(scaledDamage).toInt()

        event.damage = if (NumberUtils.randFloat(min = 0.0, max = 1.0) < scaledDamage - wholeDamage) wholeDamage + 1 else wholeDamage

        return true
    }
}
