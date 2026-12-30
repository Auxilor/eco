package wiki.ecohub.rules.holder.slot



/**
 * The `hands` slot type: the main hand and offhand.
 */
object SlotTypeHands : CombinedSlotType("hands") {
    override val types = listOf(
        SlotTypeMainhand,
        SlotTypeOffhand
    )
}
