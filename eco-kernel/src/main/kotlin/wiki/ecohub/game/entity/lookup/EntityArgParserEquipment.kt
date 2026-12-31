package wiki.ecohub.game.entity.lookup

import org.bukkit.entity.LivingEntity
import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.game.entity.setEquippedItem
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.component.configName
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.lookup.LookupArg

/**
 * Parses `<slot>:<item>` arguments, such as `head:diamond_helmet`, into equipment the entity must wear and is given on
 * spawn. The main hand is `hand` or `main_hand`.
 */
@LookupArg(
    usage = "<slot>:<item>",
    description = "Sets the item in an equipment slot: `head`, `chest`, `legs`, `feet`, `hand` or `off_hand`. The item is a lookup too; put it in quotes if it has arguments.",
    example = "zombie head:diamond_helmet hand:iron_sword"
)
object EntityArgParserEquipment : EntityArgParser {
    override fun parseArguments(args: Array<out String>): EntityArgParseResult? {
        val equipment = mutableMapOf<EquipmentSlot, TestableItem>()

        for (arg in args) {
            val slotName = arg.substringBefore(delimiter = ":", missingDelimiterValue = "")
            val slot = EquipmentSlot.entries.firstOrNull { it.isNamed(slotName) } ?: continue

            equipment[slot] = Items.lookup(arg.substringAfter(":"))
        }

        if (equipment.isEmpty()) {
            return null
        }

        return EntityArgParseResult(
            { element ->
                element is LivingEntity && equipment.all { (slot, item) -> item.matches(element.getEquippedItem(slot)) }
            },
            { element ->
                if (element is LivingEntity) {
                    equipment.forEach { (slot, item) -> element.setEquippedItem(slot, item.getItem(), false) }
                }
            }
        )
    }

    private fun EquipmentSlot.isNamed(name: String): Boolean =
        configName.equals(name, ignoreCase = true) || this.name.equals(name, ignoreCase = true)
}
