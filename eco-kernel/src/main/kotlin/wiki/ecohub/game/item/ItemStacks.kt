@file:Suppress("DEPRECATION", "UnstableApiUsage")

package wiki.ecohub.game.item

import org.bukkit.Bukkit
import org.bukkit.Color
import org.bukkit.FireworkEffect
import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.attribute.AttributeModifier
import org.bukkit.block.CreatureSpawner
import org.bukkit.damage.DamageType
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerItemBreakEvent
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ArmorMeta
import org.bukkit.inventory.meta.BlockStateMeta
import org.bukkit.inventory.meta.Damageable
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import org.bukkit.inventory.meta.FireworkEffectMeta
import org.bukkit.inventory.meta.FireworkMeta
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.inventory.meta.LeatherArmorMeta
import org.bukkit.inventory.meta.PotionMeta
import org.bukkit.inventory.meta.SkullMeta
import org.bukkit.inventory.meta.components.UseCooldownComponent
import org.bukkit.inventory.meta.trim.ArmorTrim
import org.bukkit.persistence.PersistentDataType
import org.bukkit.potion.PotionEffect
import org.bukkit.tag.DamageTypeTags
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.Eco
import wiki.ecohub.core.nms.item.SkullTextures
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.data.persistentDataTypeOf
import wiki.ecohub.game.entity.attributeOf
import wiki.ecohub.game.entity.player.playSoundInCategory
import wiki.ecohub.game.item.builder.ItemBuilder
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.item.component.ItemComponentResult
import wiki.ecohub.game.item.component.groupKey
import wiki.ecohub.provider.economy.ExternalShopService
import java.util.UUID
import kotlin.reflect.KClass

/**
 * Always zero. Prices depend on the player, so this cannot be resolved from the item alone.
 *
 * @see getUnitValue
 */
@Deprecated(
    "Prices depend on players, this will always return 0.",
    level = DeprecationLevel.ERROR,
    replaceWith = ReplaceWith("this.getValue(player)")
)
val ItemStack.price: Double
    get() = 0.0

/**
 * The total sell value of the whole stack for a player, as a plain number.
 *
 * @see getUnitValue
 */
@Deprecated(
    "Use the price system instead, prices may not be currencies.",
    ReplaceWith("this.getValue(player)"),
)
fun ItemStack.getPrice(player: Player): Double =
    this.getUnitValue(player).getValue(player, this.amount.toDouble())

/** @see ExternalShopService.getUnitValue */
fun ItemStack.getUnitValue(player: Player): Price =
    ExternalShopService.getUnitValue(this, player)

/** @see ExternalShopService.isSellable */
fun ItemStack?.isSellable(player: Player): Boolean =
    ExternalShopService.isSellable(this, player)

/**
 * Drop nulls and empty stacks.
 *
 * @return The non-empty stacks.
 */
fun Collection<ItemStack?>.filterNotEmpty(): List<ItemStack> =
    filterNotNull().filterNot(Items::isEmpty)

/**
 * Get this item's durability override if it has one, otherwise the material durability of [item].
 *
 * @param item The item whose material durability is the fallback.
 * @return The max damage.
 */
fun ItemStack.maxDamageFor(item: ItemStack): Int =
    if (this.hasMaxDamage()) this.maxDamage else item.type.maxDurability.toInt()

/**
 * Add durability damage to this item, stopping at [limit] because Bukkit rejects damage above a custom maximum.
 *
 * @param damage The damage to add.
 * @param limit The most durability damage the item can end up with.
 */
internal fun ItemStack.addDurabilityDamage(damage: Int, limit: Int) {
    durabilityDamage += minOf(a = damage, b = limit - durabilityDamage)
}

/**
 * Add durability damage to this item, breaking it when the damage reaches its max.
 *
 * On break, fires a `PlayerItemBreakEvent` and plays the break sound for [player], then sets the amount to 0.
 *
 * @param damage The damage to add.
 * @param player The player holding the item, or null.
 */
fun ItemStack.applyDamage(damage: Int, player: Player?) {
    val maxDamage = maxDamageFor(this)
    addDurabilityDamage(damage, maxDamage)

    if (durabilityDamage < maxDamage) {
        return
    }

    if (player != null) {
        Bukkit.getPluginManager().callEvent(PlayerItemBreakEvent(player, this))
        player.playSoundInCategory(location = player.location, sound = "minecraft:entity.item.break", category = "BLOCKS", volume = 1f, pitch = 1f)
    }
    amount = 0
}

/**
 * If this stack is air or holds nothing. Use instead of Paper's `isEmpty`, which Spigot lacks.
 */
val ItemStack.isEmptyStack: Boolean
    get() = type.isAir || amount <= 0

/**
 * If this item has a display name set.
 *
 * @return If it has a display name.
 */
fun ItemStack.hasLegacyDisplayName(): Boolean = metaAs<ItemMeta>()?.hasDisplayName() == true

/**
 * The name set on this item, such as by an anvil, as a legacy `§`-formatted string, or null if it has none.
 */
var ItemStack.legacyDisplayName: String?
    get() = metaAs<ItemMeta>()?.takeIf { it.hasDisplayName() }?.displayName
    set(value) {
        editItemMeta<ItemMeta> { it.setDisplayName(value) }
    }

/**
 * This item's default name, shown when it has no display name.
 */
var ItemStack.itemName: String?
    get() = metaAs<ItemMeta>()?.takeIf { it.hasItemName() }?.itemName
    set(value) {
        editItemMeta<ItemMeta> { it.setItemName(value) }
    }

/**
 * If this item has lore set.
 *
 * @return If it has lore.
 */
fun ItemStack.hasLegacyLore(): Boolean = metaAs<ItemMeta>()?.hasLore() == true

/**
 * This item's lore as legacy `§`-formatted strings, or empty if it has none.
 *
 * Item meta forces italics off on every line, so with `use-vanilla-item-name-format` on, the lore is set through
 * [FastItemStack] instead, which leaves plain lines alone.
 */
var ItemStack.legacyLore: List<String>
    get() = metaAs<ItemMeta>()?.lore.orEmpty()
    set(value) {
        if (Eco.get().getEcoPlugin().configYml.getBool("use-vanilla-item-name-format")) {
            fast().setLore(value)
        } else {
            editItemMeta<ItemMeta> { it.lore = value }
        }
    }

/**
 * Whether this item holds stored enchantments rather than having them, such as an enchanted book.
 */
fun ItemStack.canStoreEnchantments(): Boolean = metaAs<EnchantmentStorageMeta>() != null

/**
 * The enchantments an enchanted book holds, rather than has.
 */
val ItemStack.storedEnchantments: Map<Enchantment, Int>
    get() = metaAs<EnchantmentStorageMeta>()?.storedEnchants.orEmpty()

/**
 * Store [enchantment] at [level], even above its maximum.
 */
fun ItemStack.addStoredEnchantment(enchantment: Enchantment, level: Int) {
    editItemMeta<EnchantmentStorageMeta> { it.addStoredEnchant(enchantment, level, true) }
}

/**
 * Remove a stored enchantment, as held by an enchanted book.
 *
 * @param enchantment The enchantment.
 */
fun ItemStack.removeStoredEnchantment(enchantment: Enchantment) {
    editItemMeta<EnchantmentStorageMeta> { it.removeStoredEnchant(enchantment) }
}

/**
 * Hidden tooltip parts by name, such as `HIDE_ENCHANTS`.
 */
val ItemStack.itemFlagNames: Set<String>
    get() = metaAs<ItemMeta>()?.run { itemFlags.map { it.name }.toSet() }.orEmpty()

/**
 * Hide tooltip parts by name, such as `hide_enchants`. Throws on an unknown name.
 */
fun ItemStack.addItemFlagNames(vararg flags: String) {
    editItemMeta<ItemMeta> { meta -> flags.forEach { meta.addItemFlags(ItemFlag.valueOf(it.uppercase())) } }
}

/**
 * If this item has custom model data set.
 *
 * @return If it has custom model data.
 */
fun ItemStack.hasModelData(): Boolean = metaAs<ItemMeta>()?.hasCustomModelData() == true

/**
 * This item's custom model data, or null if it has none. Setting null clears it.
 */
var ItemStack.modelData: Int?
    get() = metaAs<ItemMeta>()?.takeIf { it.hasCustomModelData() }?.customModelData
    set(value) {
        editItemMeta<ItemMeta> { it.setCustomModelData(value) }
    }

/**
 * The namespaced key of the model this item renders with, or null for its material's.
 */
var ItemStack.itemModel: String?
    get() = metaAs<ItemMeta>()?.takeIf { hasItemComponents && it.hasItemModel() }?.run { itemModel?.toString() }
    set(value) {
        if (hasItemComponents) {
            editItemMeta<ItemMeta> { it.itemModel = value?.let(NamespacedKey::fromString) }
        }
    }

/**
 * The namespaced key of this item's tooltip style, or null if it has none. Only applies on 1.21.2 and later.
 */
var ItemStack.tooltipStyle: String?
    get() = metaAs<ItemMeta>()?.takeIf { hasItemComponents && it.hasTooltipStyle() }?.run { tooltipStyle?.toString() }
    set(value) {
        if (hasItemComponents) {
            editItemMeta<ItemMeta> { it.tooltipStyle = value?.let(NamespacedKey::fromString) }
        }
    }

/**
 * If wearing this item lets the wearer glide like an elytra.
 */
var ItemStack.isGlider: Boolean
    get() = hasItemComponents && metaAs<ItemMeta>()?.isGlider == true
    set(value) {
        if (hasItemComponents) {
            editItemMeta<ItemMeta> { it.isGlider = value }
        }
    }

/**
 * The damage type tag, such as `minecraft:is_fire`, this item is immune to, or null if none.
 *
 * Before 1.21.2 items can only resist fire, so only `minecraft:is_fire` is kept there.
 */
var ItemStack.damageResistant: String?
    get() {
        val meta = metaAs<ItemMeta>() ?: return null

        return if (hasItemComponents) {
            val damageTag: NamespacedKey? = meta.damageResistant?.key
            damageTag?.toString()
        } else {
            FIRE_DAMAGE_TAG.takeIf { meta.isFireResistant }
        }
    }
    set(value) {
        if (!hasItemComponents) {
            editItemMeta<ItemMeta> { it.isFireResistant = value?.let(NamespacedKey::fromString)?.toString() == FIRE_DAMAGE_TAG }
            return
        }

        val damageTag = value?.let(NamespacedKey::fromString)
            ?.let { Bukkit.getTag(DamageTypeTags.REGISTRY_DAMAGE_TYPES, it, DamageType::class.java) }
        editItemMeta<ItemMeta> { it.damageResistant = damageTag }
    }

private const val FIRE_DAMAGE_TAG = "minecraft:is_fire"

/**
 * If the server has the item components added in 1.21.2: item models, tooltip styles, gliders,
 * damage resistance and use cooldowns.
 */
private val hasItemComponents: Boolean
    get() = Prerequisite.hasVersion(major = 1, minor = 21, patch = 2).isMet

/**
 * If this item never loses durability.
 */
var ItemStack.unbreakable: Boolean
    get() = metaAs<ItemMeta>()?.isUnbreakable == true
    set(value) {
        editItemMeta<ItemMeta> { it.isUnbreakable = value }
    }

/**
 * Durability lost, from 0 when new.
 */
var ItemStack.durabilityDamage: Int
    get() = metaAs<Damageable>()?.damage ?: 0
    set(value) {
        editItemMeta<Damageable> { it.damage = value }
    }

/**
 * If this item has a durability override.
 *
 * @return If it has a max damage override.
 */
fun ItemStack.hasMaxDamage(): Boolean = metaAs<Damageable>()?.hasMaxDamage() == true

/**
 * This item's durability: its override if it has one, otherwise its material's.
 */
val ItemStack.maxDamage: Int
    get() = metaAs<Damageable>()?.takeIf { it.hasMaxDamage() }?.maxDamage ?: type.maxDurability.toInt()

/**
 * Override this item's durability, or restore its material's if null.
 */
fun ItemStack.setMaxDamage(maxDamage: Int?) {
    editItemMeta<Damageable> { it.setMaxDamage(maxDamage) }
}

/**
 * If this item has a use cooldown set. Always false before 1.21.2.
 *
 * @return If it has a use cooldown.
 */
fun ItemStack.hasUseCooldown(): Boolean = hasItemComponents && metaAs<ItemMeta>()?.hasUseCooldown() == true

/**
 * This item's use cooldown, or null if it has none. Setting has no effect before 1.21.2.
 */
var ItemStack.useCooldown: UseCooldownComponent?
    get() = metaAs<ItemMeta>()?.takeIf { hasItemComponents && it.hasUseCooldown() }?.useCooldown
    set(value) {
        if (!hasItemComponents) {
            return
        }

        editItemMeta<ItemMeta> { meta ->
            val component = value?.let { cooldown ->
                meta.useCooldown.apply {
                    cooldownSeconds = cooldown.cooldownSeconds
                    cooldownGroup = cooldown.groupKey?.let(NamespacedKey::fromString)
                }
            }
            meta.setUseCooldown(component)
        }
    }

/**
 * Modifiers this item applies to [attribute], such as `minecraft:attack_damage`, when equipped.
 */
fun ItemStack.getAttributeModifiersByKey(attribute: String): List<AttributeModifier> {
    val type = attributeOf(attribute) ?: return emptyList()
    return metaAs<ItemMeta>()?.takeIf { it.hasAttributeModifiers() }?.getAttributeModifiers(type)?.toList().orEmpty()
}

/**
 * The RGB colour of dyed leather armour or a potion.
 */
var ItemStack.color: Int?
    get() = when (val meta = metaAs<ItemMeta>()) {
        is LeatherArmorMeta -> meta.color.asRGB()
        is PotionMeta -> meta.color?.asRGB()
        else -> null
    }
    set(value) {
        val bukkitColor = value?.let(Color::fromRGB)
        editItemMeta<ItemMeta> { meta ->
            when (meta) {
                is LeatherArmorMeta -> meta.setColor(bukkitColor)
                is PotionMeta -> meta.color = bukkitColor
            }
        }
    }

/**
 * The namespaced key of a potion's base type, such as `minecraft:swiftness`.
 */
var ItemStack.basePotionType: String?
    get() = metaAs<PotionMeta>()?.run { basePotionType?.run { key.toString() } }
    set(value) {
        val potionType = value?.let(NamespacedKey::fromString)?.let(Registry.POTION::get)
        editItemMeta<PotionMeta> { it.basePotionType = potionType }
    }

/**
 * A potion's effects beyond those of its base type.
 */
val ItemStack.customPotionEffects: List<PotionEffect>
    get() = metaAs<PotionMeta>()?.customEffects.orEmpty()

/**
 * A firework rocket's flight duration, from 0 to 127.
 */
val ItemStack.fireworkPower: Int?
    get() = metaAs<FireworkMeta>()?.power

/**
 * The explosions of a firework rocket.
 */
val ItemStack.fireworkEffects: List<FireworkEffect>
    get() = metaAs<FireworkMeta>()?.effects.orEmpty()

/**
 * The explosion of a firework star.
 */
var ItemStack.fireworkStarEffect: FireworkEffect?
    get() = metaAs<FireworkEffectMeta>()?.effect
    set(value) {
        editItemMeta<FireworkEffectMeta> { it.effect = value }
    }

/**
 * The player a head shows the skin of.
 *
 * Some Paper builds, such as those for 1.21.10, report no owning player for a head that only has the UUID of its
 * owner, so the UUID is read from the profile there.
 */
var ItemStack.skullOwner: UUID?
    get() = metaAs<SkullMeta>()?.run { owningPlayer?.uniqueId ?: ownerProfile?.uniqueId }
    set(value) {
        editItemMeta<SkullMeta> { it.owningPlayer = value?.let(Bukkit::getOfflinePlayer) }
    }

/**
 * The base64-encoded texture of a head, or null if it has none or this isn't a head.
 *
 * Assigning null does nothing: it does not clear an existing texture.
 */
var ItemStack.skullTexture: String?
    get() = metaAs<SkullMeta>()?.let { SkullTextures.proxy?.getSkullTexture(it) }
    set(value) {
        if (value == null) return
        val proxy = SkullTextures.proxy ?: return
        editItemMeta<SkullMeta> { proxy.setSkullTexture(it, value) }
    }

/**
 * This armour item's trim, or null if it has none or is not armour.
 */
var ItemStack.armorTrim: ArmorTrim?
    get() = metaAs<ArmorMeta>()?.trim
    set(value) {
        editItemMeta<ArmorMeta> { it.trim = value }
    }

/**
 * The namespaced key of the entity a spawner item spawns, such as `minecraft:zombie`.
 */
var ItemStack.spawnerEntityType: String?
    get() = (metaAs<BlockStateMeta>()?.blockState as? CreatureSpawner)?.run { spawnedType?.run { key.toString() } }
    set(value) {
        val entityType = value?.let(NamespacedKey::fromString)?.let(Registry.ENTITY_TYPE::get)
        editItemMeta<BlockStateMeta> { meta ->
            (meta.blockState as? CreatureSpawner)?.let { spawner ->
                spawner.spawnedType = entityType
                meta.blockState = spawner
            }
        }
    }

/**
 * Edit this item's meta as an [M] and write it back, returning if it was edited.
 * Does nothing on air or when the meta is not an [M]. Use instead of Paper's `editMeta`, which Spigot lacks.
 */
inline fun <reified M : ItemMeta> ItemStack.editItemMeta(edit: (M) -> Unit): Boolean {
    val meta = itemMeta as? M ?: return false
    edit(meta)
    itemMeta = meta
    return true
}

// A copy of this item's meta if it is an M.
private inline fun <reified M : ItemMeta> ItemStack.metaAs(): M? = itemMeta as? M

/** @see FastItemStack.wrap */
fun ItemStack.fast(): FastItemStack =
    FastItemStack.wrap(this)

/**
 * This item's string data, stored under `libreforge:item_data`.
 */
val ItemStack.itemData: ItemDataMap
    get() = this.fast().itemData

/**
 * This item's points, stored under `libreforge:item_points`.
 */
val ItemStack.points: ItemPointsMap
    get() = this.fast().points

/** @see Items.toLookupString */
fun ItemStack?.toLookupString(): String =
    Items.toLookupString(this)

/**
 * Merge the other ItemStack onto the receiver, returning the receiver.
 *
 * @see Items.mergeFrom
 */
fun ItemStack.mergeFrom(other: ItemStack): ItemStack =
    Items.mergeFrom(from = other, to = this)

/**
 * Convert this item to SNBT.
 *
 * @return The NBT string.
 */
fun ItemStack.toSNBT(): String =
    Eco.get().toSNBT(this)

/** @see Items.isEmpty */
@Deprecated("Use ItemStack.isEcoEmpty", ReplaceWith("isEcoEmpty"))
val ItemStack?.isEmpty: Boolean
    get() = Items.isEmpty(this)

/** @see Items.isEmpty */
val ItemStack?.isEcoEmpty: Boolean
    get() = Items.isEmpty(this)

/**
 * Apply data components to this item.
 *
 * Components use the same format as item components in commands, keyed by
 * component id (for example `minecraft:attribute_modifiers`) and
 * valued with plain objects: maps, lists, strings, numbers, and booleans.
 *
 * Setting `minecraft:attribute_modifiers` merges with the base
 * item's own modifiers rather than replacing them outright: a configured
 * modifier replaces the default for the same attribute and slot, and any
 * default it says nothing about is kept. Every other component replaces the
 * item's value for that component.
 *
 * @param components The components to apply.
 * @return The result, holding the new item and any components that failed.
 */
@Suppress("UNCHECKED_CAST")
fun ItemStack.withComponents(components: Map<String, Any?>): ItemComponentResult =
    Eco.get().withComponents(this, components as Map<String, Any>)

/**
 * The data components on this item, keyed by component id.
 */
val ItemStack.components: Map<String, Any?>
    get() = Eco.get().getComponents(this)

/**
 * Get a data component on this item.
 *
 * @param key The component id, for example `minecraft:food`.
 * @return The component value, or null if the item does not have it.
 */
fun ItemStack.getComponent(key: String): Any? =
    Eco.get().getComponent(this, key)

/**
 * Remove data components from this item.
 *
 * @param keys The component ids to remove.
 * @return A copy of the item without those components.
 */
fun ItemStack.removeComponents(vararg keys: String): ItemStack =
    removeComponents(keys.toList())

/**
 * Remove data components from this item.
 *
 * @param keys The component ids to remove.
 * @return A copy of the item without those components.
 */
fun ItemStack.removeComponents(keys: Collection<String>): ItemStack =
    Eco.get().removeComponents(this, keys)

/**
 * Modify the receiver item with a builder.
 *
 * @param builder The builder.
 * @return The modified item.
 * @see ItemStackBuilder
 */
fun ItemStack.modify(builder: ItemBuilder.() -> Unit): ItemStack =
    ItemStackBuilder(this).apply(builder).build()

/**
 * Read a value from the persistent data of this item.
 *
 * Works on Spigot, where it reads through the item meta, and on Paper, where it reads the item's
 * own data view without copying the meta.
 *
 * @param P The type stored.
 * @param C The type read.
 * @param key  The key.
 * @param type The data type.
 * @return The value, or null if there is none.
 */
fun <P : Any, C : Any> ItemStack.getPersistentData(key: NamespacedKey, type: PersistentDataType<P, C>): C? =
    ItemPersistentData.current.get(this, key, type)

/**
 * The value saved with this item under the namespaced key [key], or null if there is none.
 */
fun <T : Any> ItemStack.getPersistentData(key: String, type: KClass<T>): T? {
    val namespacedKey = NamespacedKey.fromString(key) ?: return null
    @Suppress("UNCHECKED_CAST")
    return itemMeta?.run { persistentDataContainer.get(namespacedKey, persistentDataTypeOf(type) as PersistentDataType<*, T>) }
}

/**
 * Save [value] with this item under the namespaced key [key]. Does nothing on air.
 */
fun <T : Any> ItemStack.setPersistentData(key: String, type: KClass<T>, value: T) {
    val namespacedKey = NamespacedKey.fromString(key) ?: return
    @Suppress("UNCHECKED_CAST")
    editItemMeta<ItemMeta> { it.persistentDataContainer.set(namespacedKey, persistentDataTypeOf(type) as PersistentDataType<*, T>, value) }
}

/**
 * Check whether anything is saved with this item under the namespaced key [key].
 *
 * @param key The namespaced key, as a string.
 * @return If data is present; false if [key] is not a valid namespaced key.
 */
fun ItemStack.hasPersistentData(key: String): Boolean {
    val namespacedKey = NamespacedKey.fromString(key) ?: return false
    return itemMeta?.run { persistentDataContainer.has(namespacedKey) } == true
}

/**
 * Remove anything saved with this item under the namespaced key [key]. Does nothing if [key] is not valid.
 *
 * @param key The namespaced key, as a string.
 */
fun ItemStack.removePersistentData(key: String) {
    val namespacedKey = NamespacedKey.fromString(key) ?: return
    editItemMeta<ItemMeta> { it.persistentDataContainer.remove(namespacedKey) }
}
