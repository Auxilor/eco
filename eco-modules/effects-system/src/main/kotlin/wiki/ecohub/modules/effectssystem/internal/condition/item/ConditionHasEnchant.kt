package wiki.ecohub.modules.effectssystem.internal.condition.item

import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.LivingEntity
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.core.getEnchantment
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.slot.SlotType
import wiki.ecohub.rules.holder.slot.SlotTypes
import java.util.concurrent.ConcurrentHashMap
import java.util.regex.PatternSyntaxException

/**
 * Passes when the entity has an item with the specified enchantment in the specified slot.
 *
 * Registered as the `has_enchant` condition. Reads `slot` (or `slots`) and `enchant` (or `enchants`).
 */
object ConditionHasEnchant : Condition<NoCompileData>("has_enchant") {
    override val description = "Passes when the entity has an item with the specified enchantment in the specified slot."
    override val categories = setOf("inventory")
    override val additionalInfo = listOf(
        "Enchantment levels can be specified as a single integer or a range (e.g. sharpness:3-5).",
        "Entries starting with regex: match any enchantment whose ID (sharpness or minecraft:sharpness) fully matches the pattern, with an optional level or range at the end (e.g. regex:.*_curse or regex:(sharpness|smite):3-5)."
    )

    private val levelSuffix = Regex("\\d+(-\\d+)?")

    private val patterns = ConcurrentHashMap<String, Regex>()

    private val matchesNothing = Regex("(?!)")

    override val arguments = arguments {
        require(
            listOf("slot", "slots"),
            "You must specify the slot(s)!",
            description = "The equipment slot(s) to check for the enchantment.",
            type = ArgType.STRING_LIST,
            example = listOf("mainhand", "9")
        )
        require(
            listOf("enchant", "enchants"),
            "You must specify the enchant(s)!",
            description = "The enchantment(s) to require, optionally with a level or range (e.g. sharpness:3-5), or regex: patterns.",
            type = ArgType.ENCHANTMENT_LIST,
            example = listOf("sharpness:3-5", "unbreaking:2", "regex:.*_curse")
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val livingEntity = dispatcher.get<LivingEntity>() ?: return false
        val enchants = parseEnchants(config)
        val items = getItemsForSlotTypes(parseSlotTypes(config), livingEntity)

        return items.any { item ->
            enchants.all { it.matches(item) }
        }
    }

    private fun getItemsForSlotTypes(slotTypes: List<SlotType>, entity: LivingEntity) : List<ItemStack> = slotTypes.flatMap { it.getItems(entity) }

    private fun parseSlotTypes(config: Config) : List<SlotType> {
        val slots = config.getStrings(pluralPath = "slots", singularPath = "slot")

        return slots.mapNotNull { SlotTypes[it] }
    }

    private fun parseEnchants(config: Config) : List<EnchantmentMatcher> {
        val enchants = config.getStrings(pluralPath = "enchants", singularPath = "enchant")

        return enchants.mapNotNull { parseEnchant(it) }
    }

    private fun parseEnchant(key: String): EnchantmentMatcher? {
        if (key.startsWith("regex:")) {
            return parseRegex(key.removePrefix("regex:"))
        }

        val split = key.split(":")
        val enchant = getEnchantment(split[0]) ?: return null

        return RangedEnchantmentLevel(enchant, split.getOrNull(1)?.let { parseLevelRange(it) })
    }

    private fun parseRegex(entry: String): RegexEnchantmentLevel {
        val levels = entry.substringAfterLast(delimiter = ":", missingDelimiterValue = "").takeIf { levelSuffix.matches(it) }
        val pattern = if (levels == null) entry else entry.substringBeforeLast(":")

        val regex = try {
            patterns.getOrPut(pattern) { Regex(pattern) }
        } catch (_: PatternSyntaxException) {
            matchesNothing
        }

        return RegexEnchantmentLevel(regex, levels?.let { parseLevelRange(it) })
    }

    private fun parseLevelRange(enchantmentLevel: String): IntRange {
        if (enchantmentLevel.toIntOrNull() != null) {
            return enchantmentLevel.toInt()..enchantmentLevel.toInt()
        } else {
            if (enchantmentLevel.contains("-")) {
                val bounds = enchantmentLevel.split("-").mapNotNull { it.toIntOrNull() }
                if (bounds.size == 2 && bounds[0] <= bounds[1]) {
                    return bounds[0] .. bounds[1]
                }
            }

            return IntRange.EMPTY
        }
    }

    /**
     * A parsed `enchant` entry that an item is tested against.
     */
    sealed interface EnchantmentMatcher {
        /**
         * Check if an item matches this entry.
         *
         * @param item The item.
         * @return If the item has a matching enchantment at an allowed level.
         */
        fun matches(item: ItemStack): Boolean
    }

    /**
     * Matches one specific enchantment, optionally within a level range.
     *
     * @property enchantment The enchantment.
     * @property levels The allowed levels, or null for any level.
     */
    data class RangedEnchantmentLevel(
        val enchantment: Enchantment,
        val levels: IntRange?
    ) : EnchantmentMatcher {
        override fun matches(item: ItemStack): Boolean =
            item.containsEnchantment(enchantment) && (levels == null || item.getEnchantmentLevel(enchantment) in levels)
    }

    /**
     * Matches any enchantment whose key, with or without namespace, matches a regex, optionally within a level range.
     *
     * @property regex The pattern tested against the enchantment key.
     * @property levels The allowed levels, or null for any level.
     */
    data class RegexEnchantmentLevel(
        val regex: Regex,
        val levels: IntRange?
    ) : EnchantmentMatcher {
        override fun matches(item: ItemStack): Boolean =
            item.enchantments.any { (enchantment, level) ->
                (regex.matches(enchantment.key.key) || regex.matches(enchantment.key.toString())) &&
                    (levels == null || level in levels)
            }
    }
}
