package wiki.ecohub.game.item.lookup

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import org.bukkit.Bukkit
import org.bukkit.FireworkEffect
import org.bukkit.Registry
import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.FireworkMeta
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.inventory.meta.PotionMeta
import org.bukkit.potion.PotionEffect
import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.core.registry.keyOf
import wiki.ecohub.game.entity.attributeModifierOrNull
import wiki.ecohub.game.entity.attributeOf
import wiki.ecohub.game.entity.potionEffectOrNull
import wiki.ecohub.game.entity.typeKey
import wiki.ecohub.game.item.addItemFlagNames
import wiki.ecohub.game.item.addStoredEnchantment
import wiki.ecohub.game.item.armorTrim
import wiki.ecohub.game.item.color
import wiki.ecohub.game.item.component.armorTrimOrNull
import wiki.ecohub.game.item.component.colorsRgb
import wiki.ecohub.game.item.component.fadeColorsRgb
import wiki.ecohub.game.item.component.fireworkEffect
import wiki.ecohub.game.item.component.groupKey
import wiki.ecohub.game.item.component.keyString
import wiki.ecohub.game.item.component.materialKey
import wiki.ecohub.game.item.component.patternKey
import wiki.ecohub.game.item.component.useCooldown
import wiki.ecohub.game.item.customPotionEffects
import wiki.ecohub.game.item.damageResistant
import wiki.ecohub.game.item.editItemMeta
import wiki.ecohub.game.item.enchant.enchantmentOrNull
import wiki.ecohub.game.item.enchant.keyString
import wiki.ecohub.game.item.fast
import wiki.ecohub.game.item.fireworkEffects
import wiki.ecohub.game.item.fireworkPower
import wiki.ecohub.game.item.fireworkStarEffect
import wiki.ecohub.game.item.getAttributeModifiersByKey
import wiki.ecohub.game.item.getPersistentData
import wiki.ecohub.game.item.hasLegacyDisplayName
import wiki.ecohub.game.item.hasMaxDamage
import wiki.ecohub.game.item.hasModelData
import wiki.ecohub.game.item.isGlider
import wiki.ecohub.game.item.isNameKeptBy
import wiki.ecohub.game.item.itemFlagNames
import wiki.ecohub.game.item.itemModel
import wiki.ecohub.game.item.itemName
import wiki.ecohub.game.item.keyString
import wiki.ecohub.game.item.legacyDisplayName
import wiki.ecohub.game.item.maxDamage
import wiki.ecohub.game.item.modelData
import wiki.ecohub.game.item.setMaxDamage
import wiki.ecohub.game.item.setNameText
import wiki.ecohub.game.item.setPersistentData
import wiki.ecohub.game.item.skullOwner
import wiki.ecohub.game.item.skullTexture
import wiki.ecohub.game.item.spawnerEntityType
import wiki.ecohub.game.item.storedEnchantments
import wiki.ecohub.game.item.tooltipStyle
import wiki.ecohub.game.item.unbreakable
import wiki.ecohub.game.item.useCooldown
import wiki.ecohub.game.lookup.LookupArg
import wiki.ecohub.ui.text.StringUtils
import wiki.ecohub.ui.text.lastParsed
import java.util.Locale
import java.util.function.Predicate

/**
 * The item argument parsers built into eco, in registration order.
 */
object ItemArgParsers {
    /** The `unenchantable` flag, stored in the item's persistent data. */
    val unenchantable = persistentFlagParser("unenchantable")
    /** The `ungrindable` flag, stored in the item's persistent data. */
    val ungrindable = persistentFlagParser("ungrindable")
    /** The `unconsumable` flag, stored in the item's persistent data. */
    val unconsumable = persistentFlagParser("unconsumable")

    /**
     * Every built-in item argument parser, in registration order.
     */
    val all: List<LookupArgParser> = listOf(
        EnchantmentArgParser,
        ColorArgParser,
        TextureArgParser,
        PotionArgParser,
        FireworkEffectArgParser,
        FireworkPowerArgParser,
        CustomModelDataArgParser,
        ItemFlagArgParser,
        @LookupArg(
            usage = "unbreakable",
            description = "Makes the item unbreakable.",
            example = "diamond_sword unbreakable"
        )
        FlagArgParser(
            flag = "unbreakable",
            apply = { it.unbreakable = true },
            test = { it.unbreakable }
        ),
        @LookupArg(
            usage = "name:<name>",
            description = "Sets the display name. Put names with spaces in quotes.",
            example = "diamond name:\"&bShiny Diamond\""
        )
        ValueArgParser<String>(
            flag = "name",
            parse = { it },
            apply = { item, name -> item.setNameText(name) },
            test = { if (it.hasLegacyDisplayName()) it.legacyDisplayName else null },
            isKept = { original, resolved -> original.isNameKeptBy(resolved) }
        ),
        HeadArgParser,
        EntityArgParser,
        @LookupArg(
            usage = "fire_resistant",
            description = "Makes the dropped item immune to fire and lava.",
            example = "diamond_sword fire_resistant"
        )
        FlagArgParser(
            flag = "fire_resistant",
            apply = { it.damageResistant = IS_FIRE },
            test = { it.damageResistant == IS_FIRE }
        ),
        @LookupArg(
            usage = "glider",
            description = "Makes the item work like an elytra when worn on the chest.",
            example = "diamond_chestplate glider",
            appliesTo = "Chestplate slot items",
            since = "1.21.2"
        )
        FlagArgParser(
            flag = "glider",
            apply = { it.isGlider = true },
            test = { it.isGlider }
        ),
        @LookupArg(
            usage = "glint",
            description = "Adds the enchantment glint.",
            example = "stick glint"
        )
        FlagArgParser(
            flag = "glint",
            apply = { item -> item.editItemMeta<ItemMeta> { it.setEnchantmentGlintOverride(true) } },
            test = { it.itemMeta?.hasEnchantmentGlintOverride() == true }
        ),
        @LookupArg(
            usage = "item_model:[namespace]:<id>",
            description = "Sets the item model, which is different to custom model data. The namespace defaults to `minecraft`.",
            example = "diamond_helmet item_model:nexo:dragon_helmet",
            since = "1.21.2"
        )
        NamespacedKeyArgParser(
            name = "item-model",
            get = { it.itemModel },
            set = { item, key -> item.itemModel = key }
        ),
        @LookupArg(
            usage = "item_name:<name>",
            description = "Sets the item name, which is the default name under any display name. Put names with spaces in quotes.",
            example = "diamond item_name:\"Shiny Diamond\""
        )
        ValueArgParser<Component>(
            flag = "item_name",
            parse = { StringUtils.formatToComponent(it) },
            apply = { item, name -> item.itemName = LegacyComponentSerializer.legacySection().serialize(name) },
            test = { item ->
                item.itemName?.let {
                    MiniMessage.miniMessage().serialize(LegacyComponentSerializer.legacySection().deserialize(it))
                }
            }
        ),
        @LookupArg(
            usage = "max_damage:<durability>",
            description = "Sets the durability.",
            example = "diamond_pickaxe max_damage:5000"
        )
        ValueArgParser<Int>(
            flag = "max_damage",
            parse = { it.toIntOrNull() },
            apply = { item, maxDamage -> item.setMaxDamage(maxDamage) },
            test = { if (it.hasMaxDamage()) it.maxDamage.toString() else null }
        ),
        @LookupArg(
            usage = "max_stack_size:<size>",
            description = "Sets how many of the item fit in one stack.",
            example = "ender_pearl max_stack_size:64"
        )
        ValueArgParser<Int>(
            flag = "max_stack_size",
            parse = { it.toIntOrNull() },
            apply = { item, size -> item.editItemMeta<ItemMeta> { it.setMaxStackSize(size) } },
            test = { if (it.itemMeta?.hasMaxStackSize() == true) it.maxStackSize.toString() else null }
        ),
        @LookupArg(
            usage = "tooltip_style:[namespace]:<id>",
            description = "Sets the tooltip style. The namespace defaults to `minecraft`.",
            example = "diamond_sword tooltip_style:nexo:epic_tooltip",
            since = "1.21.2"
        )
        NamespacedKeyArgParser(
            name = "tooltip-style",
            get = { it.tooltipStyle },
            set = { item, key -> item.tooltipStyle = key }
        ),
        TrimArgParser,
        AttributeArgParser,
        @LookupArg(
            usage = "unenchantable",
            description = "Stops the item from being enchanted in an enchanting table or anvil. Combine it with `ungrindable` to lock an item's enchantments completely.",
            example = "diamond_sword sharpness:5 unenchantable"
        )
        unenchantable,
        @LookupArg(
            usage = "ungrindable",
            description = "Stops the item from being disenchanted in a grindstone.",
            example = "diamond_sword sharpness:5 ungrindable"
        )
        ungrindable,
        @LookupArg(
            usage = "unconsumable",
            description = "Stops the item from being eaten or drunk. Thrown items, such as ender pearls and splash potions, still work.",
            example = "golden_apple unconsumable"
        )
        unconsumable,
        UseCooldownArgParser,
        AttackAnimationArgParser,
        BrewingFuelArgParser,
        CompostableArgParser,
        CookingFuelArgParser,
        InteractAnimationArgParser,
        MobVisibilityArgParser,
        PotteryPatternArgParser,
        VillagerFoodArgParser,
        WaxedArgParser
    )
}

private const val IS_FIRE = "minecraft:is_fire"
private const val FIREWORK_STAR = "minecraft:firework_star"
private const val SPAWNER = "minecraft:spawner"
private const val HEX_RADIX = 16
private const val POTION_EFFECT_PARTS = 4
private const val FIREWORK_EFFECT_PARTS = 7

/**
 * A flag set by an argument equal to [flag].
 *
 * @param flag The argument that sets the flag.
 * @param apply Sets the flag on an item.
 * @property test If the flag is set on an item.
 */
class FlagArgParser(
    private val flag: String,
    private val apply: (ItemStack) -> Unit,
    val test: (ItemStack) -> Boolean
) : LookupArgParser {
    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        if (args.none { it.equals(flag, true) }) return null

        apply(item)

        return Predicate { test(it) }
    }

    override fun serializeBack(item: ItemStack): String? = if (test(item)) flag else null
}

/**
 * A flag stored as a boolean in the item's persistent data container under an eco key.
 *
 * @param flag The flag, also used as the key.
 */
private fun persistentFlagParser(flag: String): FlagArgParser {
    val key = NamespacedKeyUtils.createEcoKey(flag).toString()

    return FlagArgParser(
        flag = flag,
        apply = { it.setPersistentData(key, Boolean::class, true) },
        test = { it.getPersistentData(key, Boolean::class) != null }
    )
}

/**
 * A value set by `flag:value`, serialized back as `flag:"value"`.
 */
private class ValueArgParser<T : Any>(
    private val flag: String,
    private val parse: (String) -> T?,
    private val apply: (ItemStack, T) -> Unit,
    private val test: (ItemStack) -> String?,
    private val isKept: (ItemStack, ItemStack) -> Boolean = { _, _ -> true }
) : LookupArgParser {
    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        val argument = args.lastOrNull { it.lowercase().startsWith("$flag:") } ?: return null
        val parsed = parse(argument.substring(flag.length + 1)) ?: return null

        apply(item, parsed)

        val expected = test(item) ?: return null

        return Predicate { test(it) == expected }
    }

    override fun serializeBack(item: ItemStack): String? {
        val value = test(item)
        return if (value.isNullOrBlank()) null else "$flag:\"$value\""
    }

    override fun isKeptBy(original: ItemStack, resolved: ItemStack): Boolean = isKept(original, resolved)
}

/**
 * A namespaced key set by `name:key` or `name:namespace:key`, where the namespace defaults to `minecraft`
 * and `name` may use `_` in place of `-`.
 */
private class NamespacedKeyArgParser(
    private val name: String,
    private val get: (ItemStack) -> String?,
    private val set: (ItemStack, String) -> Unit
) : LookupArgParser {
    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        val arg = args.firstOrNull {
            it.startsWith("$name:", ignoreCase = true) || it.startsWith("${name.replace(oldChar = '-', newChar = '_')}:", ignoreCase = true)
        } ?: return null

        val parts = arg.substringAfter(":").split(":")
        val key = when (parts.size) {
            1 -> "minecraft:${parts[0]}"
            2 -> "${parts[0]}:${parts[1]}"
            else -> return null
        }

        set(item, key)

        return Predicate { get(it) == key }
    }

    override fun serializeBack(item: ItemStack): String? = get(item)?.let { "$name:$it" }
}

@LookupArg(
    usage = "<enchantment>:[level]",
    description = "Adds an enchantment. The level defaults to the highest one the enchantment has.",
    example = "diamond_sword sharpness:5 unbreaking:3"
)
private object EnchantmentArgParser : LookupArgParser {
    /** Enchanted books store their enchantments rather than applying them. */
    private val ItemStack.storesEnchantments: Boolean
        get() = type.keyString == "minecraft:enchanted_book"

    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        val enchants = mutableMapOf<Enchantment, Int>()

        for (arg in args) {
            val argSplit = arg.split(":")
            val enchant = enchantmentOrNull("minecraft:${argSplit[0].lowercase()}") ?: continue
            enchants[enchant] = argSplit.getOrNull(1)?.toIntOrNull() ?: enchant.maxLevel
        }

        if (enchants.isEmpty()) return null

        for ((enchant, level) in enchants) {
            if (item.storesEnchantments) {
                item.addStoredEnchantment(enchant, level)
            } else {
                item.addUnsafeEnchantment(enchant, level)
            }
        }

        return Predicate { test ->
            val onItem = test.fast().getEnchants(true)
            enchants.all { (enchant, level) -> onItem.getOrDefault(enchant, 0) >= level }
        }
    }

    override fun serializeBack(item: ItemStack): String? {
        val enchants = if (item.storesEnchantments) item.storedEnchantments else item.enchantments

        return enchants.entries
            .joinToString(" ") { (enchant, level) -> "${enchant.keyString.substringAfter(':')}:$level" }
            .ifEmpty { null }
    }
}

@LookupArg(
    usage = "color:#<hex>",
    description = "Sets the color.",
    example = "leather_helmet color:#303030",
    appliesTo = "Leather armor, potions, tipped arrows and firework stars"
)
private object ColorArgParser : LookupArgParser {
    /**
     * Only leather armor and potions hold a colour.
     */
    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        val colorHex = args.map { it.split(":") }
            .firstOrNull { it[0].equals("color", true) && it.size >= 2 }
            ?.let { it[1].replace(oldValue = "#", newValue = "") }
            ?: return null

        val rgb = colorHex.toIntOrNull(HEX_RADIX) ?: return null

        if (item.type.keyString == FIREWORK_STAR) {
            item.fireworkStarEffect = fireworkEffect(FireworkEffect.Type.BALL, listOf(rgb))
        } else {
            item.color = rgb

            if (item.color == null) return null
        }

        return Predicate { colorOf(it) == rgb }
    }

    override fun serializeBack(item: ItemStack): String? =
        colorOf(item)?.let { "color:#${Integer.toHexString(it).uppercase()}" }

    private fun colorOf(item: ItemStack): Int? =
        if (item.type.keyString == FIREWORK_STAR) {
            item.fireworkStarEffect?.run { colorsRgb.firstOrNull() }
        } else {
            item.color
        }
}

@LookupArg(
    usage = "texture:<base64>",
    description = "Sets the head texture. Heads and their textures are listed on [minecraft-heads.com](https://minecraft-heads.com/).",
    example = "player_head texture:eyJ0ZXh0dXJlcyI6...",
    appliesTo = "Player heads"
)
private object TextureArgParser : LookupArgParser {
    /**
     * Only heads hold a texture.
     */
    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        val texture = args.lastParsed("texture") { it } ?: return null

        item.skullTexture = texture

        if (item.skullTexture == null) return null

        return Predicate { it.skullTexture == texture }
    }

    override fun serializeBack(item: ItemStack): String? = item.skullTexture?.let { "texture:$it" }
}

@LookupArg(
    usage = "potion_effect:<effect>:<level>:<ticks>",
    description = "Adds a potion effect. Use it more than once for more effects.",
    example = "splash_potion potion_effect:swiftness:5:3600",
    appliesTo = "Potions, splash potions, lingering potions and tipped arrows"
)
private object PotionArgParser : LookupArgParser {
    /** The items that hold custom potion effects. */
    private val POTIONS = setOf(
        "minecraft:potion",
        "minecraft:splash_potion",
        "minecraft:lingering_potion",
        "minecraft:tipped_arrow"
    )

    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        if (item.type.keyString !in POTIONS) return null

        val effects = args.mapNotNull(::parseEffect)

        if (effects.isEmpty()) return null

        for (effect in effects) {
            item.editItemMeta<PotionMeta> { it.addCustomEffect(effect, true) }
        }

        return Predicate { test ->
            val onItem = test.customPotionEffects

            effects.all { effect ->
                onItem.firstOrNull { it.type == effect.type }
                    ?.let { it.amplifier == effect.amplifier && it.duration == effect.duration } == true
            }
        }
    }

    override fun serializeBack(item: ItemStack): String? {
        if (item.type.keyString !in POTIONS) return null

        return item.customPotionEffects
            .joinToString(" ") { effect ->
                "potion_effect:${effect.typeKey.substringAfter(':').lowercase()}:${effect.amplifier + 1}:${effect.duration}"
            }
            .ifEmpty { null }
    }

    private fun parseEffect(arg: String): PotionEffect? {
        val split = arg.split(":", limit = 4)
        if (!split[0].equals("potion_effect", ignoreCase = true) || split.size != POTION_EFFECT_PARTS) return null

        val level = split[2].toIntOrNull() ?: return null
        val duration = split[3].toIntOrNull() ?: return null

        return potionEffectOrNull("minecraft:${split[1].lowercase()}", duration, level - 1)
    }
}

/** Firework rockets are the only items with a flight power. */
private val ItemStack.isFireworkRocket: Boolean
    get() = fireworkPower != null

@LookupArg(
    usage = "firework_effect:<index>:<type>:<colors>:<fade colors>:<trail>:<flicker>",
    description = "Adds an explosion. See [Fireworks](#fireworks).",
    example = "firework_rocket firework_effect:0:creeper:#FF0000:#0000FF:true:true",
    appliesTo = "Firework rockets and firework stars"
)
private object FireworkEffectArgParser : LookupArgParser {
    private val ItemStack.isFireworkStar: Boolean
        get() = type.keyString == FIREWORK_STAR

    /**
     * Firework stars can only store one effect, so pick the lowest indexed one.
     */
    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        val rocket = item.isFireworkRocket
        if (!rocket && !item.isFireworkStar) return null

        val effects = args.asSequence()
            .mapNotNull(::parseEffect)
            .sortedBy { it.first }
            .map { it.second }
            .toList()

        if (effects.isEmpty()) return null

        if (rocket) {
            item.editItemMeta<FireworkMeta> { meta ->
                meta.clearEffects()
                meta.addEffects(effects)
            }
        } else {
            item.fireworkStarEffect = effects.first()
        }

        return Predicate { test ->
            if (rocket) {
                val testEffects = test.fireworkEffects
                testEffects.size == effects.size && testEffects.zip(effects).all { (a, b) -> effectsEqual(first = a, second = b) }
            } else {
                test.fireworkStarEffect?.let { effectsEqual(first = it, second = effects.first()) } == true
            }
        }
    }

    override fun serializeBack(item: ItemStack): String? = when {
        item.isFireworkRocket -> item.fireworkEffects
            .mapIndexed { index, effect -> serializeEffect(index, effect) }
            .joinToString(" ")
            .ifEmpty { null }

        item.isFireworkStar -> item.fireworkStarEffect?.let { serializeEffect(0, it) }

        else -> null
    }

    private fun parseEffect(arg: String): Pair<Int, FireworkEffect>? {
        val split = arg.split(":", limit = FIREWORK_EFFECT_PARTS)
        if (!split[0].equals("firework_effect", ignoreCase = true) || split.size != FIREWORK_EFFECT_PARTS) return null

        val index = split[1].toIntOrNull() ?: return null
        val type = FireworkEffect.Type.entries.firstOrNull { it.name.equals(split[2], true) } ?: return null
        val colors = parseColors(split[3]) ?: return null
        val fadeColors = if (split[4].equals("false", true)) emptyList() else parseColors(split[4]) ?: return null
        val trail = split[5].equals("true", true)
        val flicker = split[6].equals("true", true)

        return index to fireworkEffect(type, colors, fadeColors, flicker, trail)
    }

    private fun parseColors(input: String): List<Int>? {
        if (input.isBlank()) return emptyList()

        return input.split(",")
            .filter { it.startsWith("#") }
            .mapNotNull { it.removePrefix("#").toIntOrNull(HEX_RADIX) }
            .takeIf { it.isNotEmpty() }
    }

    private fun serializeEffect(index: Int, effect: FireworkEffect): String {
        val type = effect.type.name.lowercase()
        val colors = serializeColors(effect.colorsRgb)
        val fade = if (effect.fadeColorsRgb.isEmpty()) "false" else serializeColors(effect.fadeColorsRgb)

        return "firework_effect:$index:$type:$colors:$fade:${effect.hasTrail()}:${effect.hasFlicker()}"
    }

    private fun serializeColors(colors: Iterable<Int>): String =
        colors.joinToString(",") { String.format(Locale.ROOT, "#%06X", it) }

    private fun effectsEqual(first: FireworkEffect, second: FireworkEffect): Boolean =
        first.type == second.type &&
            first.colorsRgb == second.colorsRgb &&
            first.fadeColorsRgb == second.fadeColorsRgb &&
            first.hasTrail() == second.hasTrail() &&
            first.hasFlicker() == second.hasFlicker()
}

@LookupArg(
    usage = "firework_power:<power>",
    description = "Sets the flight time, from `1` (short) to `3` (long).",
    example = "firework_rocket firework_power:2",
    appliesTo = "Firework rockets"
)
private object FireworkPowerArgParser : LookupArgParser {
    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        if (!item.isFireworkRocket) return null

        val power = args.lastParsed("firework_power") { it.toIntOrNull()?.coerceIn(minimumValue = 1, maximumValue = 3) } ?: return null

        item.editItemMeta<FireworkMeta> { it.power = power }

        return Predicate { it.fireworkPower == power }
    }

    override fun serializeBack(item: ItemStack): String? =
        item.fireworkPower?.takeIf { it > 0 }?.let { "firework_power:$it" }
}

@LookupArg(
    usage = "custom_model_data:<id>",
    description = "Sets the custom model data.",
    example = "diamond_sword custom_model_data:2"
)
private object CustomModelDataArgParser : LookupArgParser {
    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        val arg = args.firstOrNull {
            it.startsWith("custom-model-data:", ignoreCase = true) || it.startsWith("custom_model_data:", ignoreCase = true)
        } ?: return null

        val modelData = arg.split(":")[1].toIntOrNull() ?: return null

        item.modelData = modelData

        return Predicate { it.hasModelData() && it.modelData == modelData }
    }

    override fun serializeBack(item: ItemStack): String? =
        item.modelData?.takeIf { item.hasModelData() }?.let { "custom_model_data:$it" }
}

@LookupArg(
    usage = "<item flag>",
    description = "Adds an [item flag](https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/inventory/ItemFlag.html), such as `hide_enchants`.",
    example = "diamond_sword hide_attributes"
)
private object ItemFlagArgParser : LookupArgParser {
    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        val known = ItemFlag.entries.map { it.name }.toSet()
        val flags = args.map { it.uppercase() }.filter { it in known }.toSet()

        if (flags.isEmpty()) return null

        flags.forEach { item.addItemFlagNames(it) }

        return Predicate { it.itemFlagNames.containsAll(flags) }
    }

    override fun serializeBack(item: ItemStack): String? =
        item.itemFlagNames.joinToString(" ") { it.lowercase() }.ifEmpty { null }
}

@LookupArg(
    usage = "head:<player>",
    description = "Sets the player whose head it is. Placeholders work too.",
    example = "player_head head:%player%",
    appliesTo = "Player heads"
)
private object HeadArgParser : LookupArgParser {
    /**
     * Only skulls have an owner.
     */
    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        val playerName = args.lastParsed("head") { it.replace(oldValue = "%", newValue = "") } ?: return null
        val owner = Bukkit.getServer().getOfflinePlayer(playerName).uniqueId

        item.skullOwner = owner

        if (item.skullOwner != owner) return null

        return Predicate { it.skullOwner == owner }
    }

    override fun serializeBack(item: ItemStack): String? {
        val owner = item.skullOwner ?: return null
        val name = Bukkit.getServer().getOfflinePlayer(owner).name

        return if (name == null || name.equals("null", true)) null else "head:$name"
    }
}

@LookupArg(
    usage = "entity:<id>",
    description = "Sets the entity that the spawner spawns.",
    example = "spawner entity:zombie",
    appliesTo = "Spawners"
)
private object EntityArgParser : LookupArgParser {
    /**
     * Unknown entity types leave the spawner empty.
     */
    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        if (item.type.keyString != SPAWNER) return null

        val type = args.lastParsed("entity") { it } ?: return null
        val key = "minecraft:${type.lowercase()}"

        item.spawnerEntityType = key

        if (item.spawnerEntityType != key) return null

        return Predicate { it.type.keyString == SPAWNER && it.spawnerEntityType == key }
    }

    override fun serializeBack(item: ItemStack): String? {
        if (item.type.keyString != SPAWNER) return null

        return item.spawnerEntityType?.let { "entity:${it.substringAfter(':').uppercase()}" }
    }
}

@LookupArg(
    usage = "trim:<material>:<pattern>",
    description = "Sets the armor trim.",
    example = "diamond_helmet trim:emerald:snout",
    appliesTo = "Armor"
)
private object TrimArgParser : LookupArgParser {
    /**
     * Only armor can be trimmed.
     */
    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        val argSplit = args.map { it.split(":") }.lastOrNull { it[0].equals("trim", true) } ?: return null

        val trim = armorTrimOrNull(
            material = "minecraft:${argSplit.getOrElse(1) { "" }}",
            pattern = "minecraft:${argSplit.getOrElse(2) { "" }}"
        ) ?: return null

        item.armorTrim = trim

        if (item.armorTrim == null) return null

        return Predicate { test ->
            test.armorTrim?.let { it.materialKey == trim.materialKey && it.patternKey == trim.patternKey } == true
        }
    }

    override fun serializeBack(item: ItemStack): String? {
        val trim = item.armorTrim ?: return null

        return "trim:${trim.materialKey.substringAfter(':').lowercase()}:${trim.patternKey.substringAfter(':').lowercase()}"
    }
}

@LookupArg(
    usage = "attribute:<attribute>:<operation>:<amount>:[slot]",
    description = "Adds an attribute modifier. See [Attributes](#attributes).",
    example = "diamond_sword attribute:attack_damage:add_number:5:mainhand"
)
private object AttributeArgParser : LookupArgParser {
    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        val attributes = mutableMapOf<Attribute, MutableList<AttributeModifier>>()

        for (arg in args.filter { it.startsWith("attribute:") }) {
            val (attribute, modifier) = parseModifier(arg) ?: continue
            attributes.getOrPut(attribute) { mutableListOf() }.add(modifier)
        }

        if (attributes.isEmpty()) return null

        for ((attribute, modifiers) in attributes) {
            for (modifier in modifiers) {
                item.editItemMeta<ItemMeta> { it.addAttributeModifier(attribute, modifier) }
            }
        }

        return Predicate { test ->
            attributes.all { (attribute, modifiers) ->
                val present = test.getAttributeModifiersByKey(keyOf(attribute).toString())
                    .filter { it.keyString.startsWith("eco:") }
                modifiers.all { modifier -> present.any { isSameModifier(first = it, second = modifier) } }
            }
        }
    }

    private fun isSameModifier(first: AttributeModifier, second: AttributeModifier): Boolean =
        first.amount == second.amount
                && first.operation == second.operation
                && first.slotGroup == second.slotGroup

    private fun parseModifier(arg: String): Pair<Attribute, AttributeModifier>? {
        val argSplit = arg.split(":")
        val attributeString = argSplit.getOrNull(1) ?: return null
        val operationString = argSplit.getOrNull(2) ?: return null
        val amountString = argSplit.getOrNull(3) ?: return null
        val slotGroupString = argSplit.getOrNull(4)

        val attribute = attributeOf("minecraft:$attributeString") ?: return null
        val operation = AttributeModifier.Operation.entries.firstOrNull { it.name.lowercase() == operationString }
            ?: return null
        val amount = amountString.toDoubleOrNull() ?: return null

        return attributeModifierOrNull(
            "eco:${attributeString}__${operationString}__${amountString}__${slotGroupString ?: "null"}",
            amount,
            operation,
            slotGroupString ?: "any"
        )?.let { attribute to it }
    }

    override fun serializeBack(item: ItemStack): String? =
        Registry.ATTRIBUTE.flatMap { attribute ->
            item.getAttributeModifiersByKey(keyOf(attribute).toString())
                .filter { it.keyString.startsWith("eco:") }
                .map { modifier ->
                    val operation = modifier.operation.name.lowercase()
                    val slotGroup = modifier.slotGroup.toString().lowercase()
                    "attribute:${keyOf(attribute).key}:$operation:${modifier.amount}:$slotGroup"
                }
        }.joinToString(" ").ifEmpty { null }
}

@LookupArg(
    usage = "use_cooldown:<seconds>:[group]",
    description = "Adds a cooldown after each use. Items with the same group, such as `myserver:dash`, share it. Without a group, it applies to that item type.",
    example = "ender_pearl use_cooldown:2.5:myserver:dash",
    since = "1.21.2"
)
private object UseCooldownArgParser : LookupArgParser {
    private val KEY = Regex("^(?:([a-z0-9_.-]+):)?([a-z0-9_./-]+)$")

    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        if (!Prerequisite.hasVersion(major = 1, minor = 21, patch = 2).isMet) {
            return null
        }

        val parts = args.firstOrNull {
            it.startsWith("use-cooldown:", ignoreCase = true) || it.startsWith("use_cooldown:", ignoreCase = true)
        }?.run { substringAfter(":").split(":", limit = 2) } ?: return null

        val seconds = parts.first().toFloatOrNull()?.takeIf { it > 0 } ?: return null
        val groupArg = parts.getOrNull(1)
        val group = groupArg?.let { KEY.matchEntire(it.lowercase()) }
            ?.let { "${it.groupValues[1].ifEmpty { "minecraft" }}:${it.groupValues[2]}" }

        if (groupArg != null && group == null) return null

        item.useCooldown = useCooldown(seconds, group)

        return Predicate { stack ->
            stack.useCooldown?.let { it.cooldownSeconds == seconds && (group == null || it.groupKey == group) } == true
        }
    }

    override fun serializeBack(item: ItemStack): String? {
        val cooldown = item.useCooldown ?: return null
        val group = cooldown.groupKey?.let { ":$it" }.orEmpty()

        return "use-cooldown:${cooldown.cooldownSeconds}$group"
    }
}
