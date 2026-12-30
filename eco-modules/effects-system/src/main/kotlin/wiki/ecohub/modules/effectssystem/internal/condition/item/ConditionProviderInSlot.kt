package wiki.ecohub.modules.effectssystem.internal.condition.item

import org.bukkit.entity.LivingEntity
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.getProvider
import wiki.ecohub.rules.holder.slot.SlotType
import wiki.ecohub.rules.holder.slot.SlotTypes

/**
 * Passes when the item providing the effect is currently in one of the specified slots.
 *
 * Registered as the `provider_in_slot` condition. Reads `slot` (or `slots`).
 */
object ConditionProviderInSlot : Condition<List<SlotType>>("provider_in_slot") {
    override val description = "Passes when the item providing the effect is currently in one of the specified slots."

    override val categories = setOf("inventory")

    override val arguments = arguments {
        require(
            listOf("slot", "slots"),
            "You must specify the slot(s)!",
            description = "The slot(s) to check, e.g. hands, armor, mainhand, or a numeric slot index.",
            type = ArgType.STRING_LIST,
            example = listOf("hands", "armor")
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: List<SlotType>
    ): Boolean {
        val entity = dispatcher.get<LivingEntity>()
        val item = holder.getProvider<ItemStack>()

        if (entity == null || item == null) {
            return false
        }

        return compileData.any { item in it.getItems(entity) }
    }

    override fun makeCompileData(config: Config, context: ViolationContext): List<SlotType> {
        return config.getStrings(pluralPath = "slots", singularPath = "slot")
            .mapNotNull { SlotTypes[it] }
    }
}
