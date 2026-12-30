package wiki.ecohub.rules.holder.slot



/**
 * The `armor` slot type: helmet, chestplate, leggings and boots.
 */
object SlotTypeArmor : CombinedSlotType("armor") {
    override val types = listOf(
        SlotTypeHelmet,
        SlotTypeChestplate,
        SlotTypeLeggings,
        SlotTypeBoots
    )
}
