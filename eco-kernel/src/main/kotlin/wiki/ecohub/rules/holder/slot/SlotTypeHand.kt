package wiki.ecohub.rules.holder.slot



/**
 * The `hand` slot type: the main hand only.
 */
object SlotTypeHand : CombinedSlotType("hand") {
    override val types = listOf(
        SlotTypeMainhand
    )
}
