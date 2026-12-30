package wiki.ecohub.modules.effectssystem.internal.filter.item

import org.bukkit.event.enchantment.EnchantItemEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when one of the enchantments being applied matches one of the given enchantment IDs.
 *
 * Registered as the `enchant` filter; its value is read from the `enchant` key.
 */
object FilterEnchant : Filter<NoCompileData, Collection<String>>("enchant") {
    override val description = "Matches when one of the enchantments being applied matches one of the given enchantment IDs."
    override val categories = setOf("inventory")
    override val valueType = ArgType.ENCHANTMENT_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not an enchanting event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key).map(String::uppercase)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? EnchantItemEvent ?: return true
        val enchants = event.enchantsToAdd.keys.map { it.key.key.uppercase() }
        return value.any { it in enchants }
    }
}
