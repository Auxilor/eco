package wiki.ecohub.modules.effectssystem.internal.condition.item

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.slot.SlotItemProvidedHolder
import wiki.ecohub.rules.holder.slot.SlotType
import wiki.ecohub.rules.holder.slot.SlotTypes

/**
 * Passes when the active item holder is in one of the specified equipment slots.
 *
 * Registered as the `in_slot` condition. Reads `slot` (or `slots`).
 */
object ConditionInSlot : Condition<List<SlotType>>("in_slot") {
    override val description = "Passes when the active item holder is in one of the specified equipment slots."

    override val categories = setOf("inventory")

    override val arguments = arguments {
        require(
            listOf("slot", "slots"),
            "You must specify the slot(s)!",
            description = "The slot(s) to check — e.g. mainhand, offhand, armor, or a numeric hotbar index.",
            type = ArgType.STRING_LIST,
            example = listOf("mainhand", "9")
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: List<SlotType>
    ): Boolean {
        if (holder !is SlotItemProvidedHolder<*>) {
            return false
        }

        return compileData.any { holder.slotType.isOrContains(it) }
    }

    override fun makeCompileData(config: Config, context: ViolationContext): List<SlotType> {
        return config.getStrings(pluralPath = "slots", singularPath = "slot")
            .mapNotNull { SlotTypes[it] }
    }
}
