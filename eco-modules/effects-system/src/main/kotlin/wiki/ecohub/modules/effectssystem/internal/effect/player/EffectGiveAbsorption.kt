package wiki.ecohub.modules.effectssystem.internal.effect.player

import org.bukkit.attribute.AttributeInstance
import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityDamageEvent
import org.bukkit.inventory.EquipmentSlotGroup
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.attributeOf
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Grants the player additional absorption hearts, expanding the max absorption cap until the
 * absorption runs out.
 *
 * Reads `amount`.
 */
object EffectGiveAbsorption : Effect<NoCompileData>("give_absorption") {
    override val description = "Grants the player additional absorption hearts, expanding the max absorption cap until the absorption runs out."
    override val categories = setOf("player", "attribute")

    private val modifierKey by lazy { plugin.createNamespacedKey("give_absorption") }

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of absorption hearts!",
            description = "The number of absorption hearts to add. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val newAmount = player.absorptionAmount + config.getDoubleFromExpression("amount", data)
        attributeOf("minecraft:max_absorption")?.let(player::getAttribute)?.let { attribute ->
            if (attribute.baseValue > attribute.defaultValue) {
                attribute.baseValue = attribute.defaultValue
            }

            attribute.removeExpansion()

            if (newAmount > attribute.value) {
                attribute.addModifier(
                    AttributeModifier(
                        modifierKey,
                        newAmount - attribute.value,
                        AttributeModifier.Operation.ADD_NUMBER,
                        EquipmentSlotGroup.ANY
                    )
                )
            }
        }
        player.absorptionAmount = newAmount
        return true
    }

    /**
     * Removes the max absorption expansion once the player's absorption runs out.
     *
     * @param event The damage event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: EntityDamageEvent) {
        val player = event.entity as? Player ?: return
        val attribute = attributeOf("minecraft:max_absorption")?.let(player::getAttribute)
            ?.takeIf { it.expansion() != null }
            ?: return

        plugin.scheduler.onEntity(player).run {
            if (player.absorptionAmount <= 0.0) {
                attribute.removeExpansion()
            }
        }
    }

    private fun AttributeInstance.removeExpansion() {
        this.expansion()?.let { this.removeModifier(it) }
    }

    private fun AttributeInstance.expansion(): AttributeModifier? = modifiers.firstOrNull { it.key == modifierKey }
}
