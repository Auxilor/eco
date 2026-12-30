package wiki.ecohub.modules.effectssystem.internal.effect.combat

import org.bukkit.Bukkit
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerItemDamageEvent
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedStrings
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.enumValueOfOrNull
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.game.entity.setEquippedItem
import wiki.ecohub.game.item.applyDamage
import wiki.ecohub.game.item.isEmptyStack
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.game.item.unbreakable
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Applies durability damage to the victim's equipped armor.
 *
 * Reads `damage` and `slots`.
 */
object EffectDamageArmor : Effect<NoCompileData>("damage_armor") {
    override val description = "Applies durability damage to the victim's equipped armor."
    override val categories = setOf("combat", "inventory")

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override val arguments = arguments {
        require(
            name = "damage",
            message = "You must specify the amount of damage!",
            description = "The durability damage to apply to each armor piece. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "10 + %level%"
        )
        optional(
            "slots",
            description = "Which armor slots to damage. If omitted, all armor slots are damaged.",
            type = ArgType.STRING_LIST,
            choices = listOf("HEAD", "CHEST", "LEGS", "FEET")
        )
    }

    private val armorSlots = listOf(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)

    private val wearableBlocks by lazy {
        setOf(materialOf("minecraft:carved_pumpkin"), materialOf("minecraft:player_head"))
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val victim = data.victim ?: return false

        val damage = config.getIntFromExpression("damage", data)

        val slots = config.getFormattedStrings("slots", data)
            .mapNotNull { enumValueOfOrNull<EquipmentSlot>(it.uppercase()) }
            .ifEmpty { armorSlots.filter { isWornArmor(victim.getEquippedItem(it)) } }

        slots.forEach { damageSlot(victim, it, damage) }

        return true
    }

    private fun isWornArmor(item: ItemStack?): Boolean =
        item != null && !item.isEmptyStack && !item.unbreakable && item.type !in wearableBlocks

    // Mobs give out copies of their equipment, so the damaged item has to be put back.
    private fun damageSlot(victim: LivingEntity, slot: EquipmentSlot, damage: Int) {
        val item = victim.getEquippedItem(slot)

        if (item == null || item.isEmptyStack) {
            return
        }

        damageItem(victim, item, damage)

        if (victim !is Player) {
            victim.setEquippedItem(slot, item, silent = true)
        }
    }

    private fun damageItem(victim: LivingEntity, item: ItemStack, damage: Int) {
        if (victim !is Player) {
            item.applyDamage(damage, null)
            return
        }

        @Suppress("DEPRECATION")
        val event = PlayerItemDamageEvent(victim, item, damage)
        Bukkit.getPluginManager().callEvent(event)
        if (!event.isCancelled) {
            item.applyDamage(event.damage, victim)
        }
    }
}
