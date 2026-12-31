package wiki.ecohub.game.item.lookup

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.getComponent
import wiki.ecohub.game.item.withComponents
import wiki.ecohub.game.lookup.LookupArg
import java.util.function.Predicate

private const val MAX_MOB_VISIBILITY = 10f

/**
 * An argument parser that sets one data component from a `flag` or `flag:value` argument.
 *
 * @constructor Create a new component argument parser.
 * @param flag The argument name.
 * @param component The component id, for example `minecraft:cooking_fuel`.
 */
internal abstract class ComponentArgParser(
    private val flag: String,
    private val component: String
) : LookupArgParser {
    /**
     * Parse the argument value into the component value.
     *
     * @param value The text after the colon, or null for a bare flag.
     * @return The component value, or null if the value is invalid.
     */
    abstract fun parse(value: String?): Any?

    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        val argument = args.firstOrNull {
            it.equals(flag, ignoreCase = true) || it.startsWith("$flag:", ignoreCase = true)
        }

        val result = argument
            ?.let { parse(if (":" in it) it.substringAfter(":") else null) }
            ?.let { item.withComponents(mapOf(component to it)) }

        if (result == null || !result.isSuccessful) {
            return null
        }

        item.itemMeta = result.item.itemMeta
        val expected = item.getComponent(component)

        return Predicate { it.getComponent(component) == expected }
    }

    override fun isKeptBy(original: ItemStack, resolved: ItemStack): Boolean =
        original.getComponent(component) == resolved.getComponent(component)
}

/**
 * The `cooking_fuel:<burn time>[:<speed>]` argument.
 */
@LookupArg(
    usage = "cooking_fuel:<ticks>:[speed]",
    description = "Makes the item fuel for furnaces, smokers and blast furnaces. The speed multiplier defaults to `1`.",
    example = "stick cooking_fuel:800:2",
    since = "26.3"
)
internal object CookingFuelArgParser : ComponentArgParser("cooking_fuel", "minecraft:cooking_fuel") {
    override fun parse(value: String?): Any? = value?.parseFuel("burn_time")
}

/**
 * The `brewing_fuel:<uses>[:<speed>]` argument.
 */
@LookupArg(
    usage = "brewing_fuel:<uses>:[speed]",
    description = "Makes the item fuel for brewing stands. Blaze powder has 20 uses. The speed multiplier defaults to `1`.",
    example = "magma_cream brewing_fuel:8:1.5",
    since = "26.3"
)
internal object BrewingFuelArgParser : ComponentArgParser("brewing_fuel", "minecraft:brewing_fuel") {
    override fun parse(value: String?): Any? = value?.parseFuel("uses")
}

/**
 * The `compostable:<layers>` argument.
 */
@LookupArg(
    usage = "compostable:<layers>",
    description = "Makes the item compostable.",
    example = "rotten_flesh compostable:1",
    since = "26.3"
)
internal object CompostableArgParser : ComponentArgParser("compostable", "minecraft:compostable") {
    override fun parse(value: String?): Any? = value?.toFloatOrNull()?.takeIf { it >= 0 }?.let { mapOf("layers" to it) }
}

/**
 * The `villager_food:<nutrition>` argument.
 */
@LookupArg(
    usage = "villager_food:<nutrition>",
    description = "Lets villagers pick up and eat the item.",
    example = "golden_carrot villager_food:12",
    since = "26.3"
)
internal object VillagerFoodArgParser : ComponentArgParser("villager_food", "minecraft:villager_food") {
    override fun parse(value: String?): Any? = value?.toIntOrNull()?.takeIf { it > 0 }?.let { mapOf("nutrition" to it) }
}

/**
 * The `mob_visibility:<entity types>:<visibility>` argument.
 */
@LookupArg(
    usage = "mob_visibility:<entity or #tag>:<visibility>",
    description = "Changes how far away mobs notice the wearer, from `0` to `10`.",
    example = "leather_helmet mob_visibility:#skeletons:0.5",
    appliesTo = "Equippable items",
    since = "26.3"
)
internal object MobVisibilityArgParser : ComponentArgParser("mob_visibility", "minecraft:mob_visibility") {
    override fun parse(value: String?): Any? {
        val visibility = value?.run { substringAfterLast(":").toFloatOrNull() }?.takeIf { it in 0f..MAX_MOB_VISIBILITY }
        val target = value?.run { substringBeforeLast(":", missingDelimiterValue = "").lowercase() }

        return if (visibility == null || target.isNullOrEmpty()) {
            null
        } else {
            mapOf("targeting_entity_types" to target, "visibility" to visibility)
        }
    }
}

/**
 * The `attack_animation:<type>[:<duration>]` argument.
 */
@LookupArg(
    usage = "attack_animation:<type>:[ticks]",
    description = "Sets the swing animation: `whack`, `stab` or `none`.",
    example = "diamond_sword attack_animation:stab:8",
    since = "26.3"
)
internal object AttackAnimationArgParser : ComponentArgParser("attack_animation", "minecraft:attack_animation") {
    override fun parse(value: String?): Any? = value?.parseAnimation()
}

/**
 * The `interact_animation:<type>[:<duration>]` argument.
 */
@LookupArg(
    usage = "interact_animation:<type>:[ticks]",
    description = "Sets the animation for interacting: `whack`, `stab` or `none`.",
    example = "stick interact_animation:stab:8",
    since = "26.3"
)
internal object InteractAnimationArgParser : ComponentArgParser("interact_animation", "minecraft:interact_animation") {
    override fun parse(value: String?): Any? = value?.parseAnimation()
}

/**
 * The `waxed` flag.
 */
@LookupArg(
    usage = "waxed",
    description = "Waxes the block that the item places.",
    example = "oak_sign waxed",
    appliesTo = "Signs and other waxable blocks",
    since = "26.3"
)
internal object WaxedArgParser : ComponentArgParser("waxed", "minecraft:waxed") {
    override fun parse(value: String?): Any? = emptyMap<String, Any>().takeIf { value == null }
}

/**
 * The `pottery_pattern:<pattern>` argument.
 */
@LookupArg(
    usage = "pottery_pattern:[namespace]:<id>",
    description = "Makes the item give a decorated pot pattern. Datapacks can add patterns.",
    example = "brick pottery_pattern:minecraft:flow",
    since = "26.3"
)
internal object PotteryPatternArgParser : ComponentArgParser("pottery_pattern", "minecraft:provides_pottery_pattern") {
    override fun parse(value: String?): Any? = value?.run { lowercase().takeIf { it.isNotBlank() } }
}

private fun String.parseFuel(amountKey: String): Map<String, Float>? {
    val parts = this.split(":")
    val amount = parts[0].toFloatOrNull()?.takeIf { it > 0 }
    val speed = parts.getOrNull(1)?.toFloatOrNull() ?: 1f

    return amount?.takeIf { speed > 0 }?.let { mapOf(amountKey to it, "speed_multiplier" to speed) }
}

private fun String.parseAnimation(): Map<String, Any>? {
    val parts = this.lowercase().split(":")
    val duration = parts.getOrNull(1)?.let { it.toIntOrNull()?.takeIf { ticks -> ticks >= 0 } ?: return null }

    return mapOf("type" to parts[0]) + duration?.let { mapOf("duration" to it) }.orEmpty()
}
