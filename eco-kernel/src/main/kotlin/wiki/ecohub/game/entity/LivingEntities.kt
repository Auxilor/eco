package wiki.ecohub.game.entity

import net.kyori.adventure.text.Component
import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.attribute.AttributeInstance
import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.Firework
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import org.bukkit.potion.PotionEffectType
import org.bukkit.util.Vector
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.core.registry.keyOf
import wiki.ecohub.game.item.component.keyString
import wiki.ecohub.game.world.entityClassOf
import wiki.ecohub.provider.protection.ExternalAntigriefService

private const val FIREWORK_DROP = 0.15
private const val FIREWORK_SPEED = 1.6

/**
 * Set the display name of this entity as seen by a single player.
 *
 * The change is client-side only: it is sent to the given player and does not modify the
 * entity's actual display name on the server or for anyone else.
 *
 * @param player      The player to send the display name to.
 * @param displayName The display name to show.
 * @param visible     If the display name should be forcibly visible.
 */
fun LivingEntity.setClientsideDisplayName(player: Player, displayName: Component, visible: Boolean) {
    Eco.get().setClientsideDisplayName(this, player, displayName, visible)
}

/**
 * Damage this entity.
 *
 * True damage lowers health directly, bypassing armour and damage events. Otherwise the damage is
 * dealt normally, attributed to [source] if there is one.
 *
 * @param amount The damage, in half-hearts.
 * @param source The player dealing the damage, or null.
 * @param trueDamage If the damage should bypass armour and events.
 * @param checkAntigrief If antigrief plugins should be asked whether [source] may injure this entity.
 * @param allowSelf If [source] may damage themself.
 * @return If the damage was dealt.
 */
fun LivingEntity.dealDamage(
    amount: Double,
    source: Player? = null,
    trueDamage: Boolean = false,
    checkAntigrief: Boolean = true,
    allowSelf: Boolean = false
): Boolean {
    if (checkAntigrief && source != null && !ExternalAntigriefService.canInjure(player = source, victim = this)) {
        return false
    }

    if (trueDamage) {
        if (amount >= this.health) {
            this.health = 0.0
            if (Platform.current.isPaper) {
                this.killer = source
            }
        } else {
            this.health -= amount
        }

        return true
    }

    if (source == null) {
        this.damage(amount)
        return true
    }

    if (!allowSelf && source == this) {
        return false
    }

    this.damage(amount, source)

    return true
}

/**
 * The current value of [attribute], such as `minecraft:max_health`, after modifiers;
 * null if this entity does not have it.
 */
fun LivingEntity.getAttributeValue(attribute: String): Double? = getAttribute(attribute)?.value

/**
 * Set the base value of [attribute]; has no effect if this entity does not have it.
 */
fun LivingEntity.setAttributeBaseValue(attribute: String, value: Double) {
    getAttribute(attribute)?.baseValue = value
}

/**
 * Get the modifiers on [attribute], such as `minecraft:max_health`.
 *
 * @param attribute The attribute key.
 * @return The modifiers, or empty if this entity does not have the attribute.
 */
fun LivingEntity.getAttributeModifiers(attribute: String): List<AttributeModifier> =
    getAttribute(attribute)?.run { modifiers.toList() }.orEmpty()

/**
 * Add a modifier to [attribute]; has no effect if this entity does not have it.
 *
 * @param attribute The attribute key.
 * @param modifier The modifier.
 */
fun LivingEntity.addAttributeModifier(attribute: String, modifier: AttributeModifier) {
    getAttribute(attribute)?.addModifier(modifier)
}

/**
 * Remove every modifier on [attribute] with the given key; has no effect if either is invalid.
 *
 * @param attribute The attribute key.
 * @param key The modifier's namespaced key, as a string.
 */
fun LivingEntity.removeAttributeModifier(attribute: String, key: String) {
    val namespacedKey = NamespacedKey.fromString(key) ?: return
    val instance = getAttribute(attribute) ?: return
    instance.modifiers.filter { it.key == namespacedKey }.forEach(instance::removeModifier)
}

/**
 * Remove the potion effect with the given key; has no effect if the key is unknown.
 *
 * @param type The potion effect key.
 */
fun LivingEntity.removePotionEffectByKey(type: String) {
    val effectType = potionEffectType(type) ?: return
    removePotionEffect(effectType)
}

/**
 * The item in [slot], or null if this entity has no equipment.
 */
fun LivingEntity.getEquippedItem(slot: EquipmentSlot): ItemStack? = equipment?.getItem(slot)

/**
 * Put [item] in [slot], without the equip sound if [silent]; has no effect if this entity has no equipment.
 */
fun LivingEntity.setEquippedItem(slot: EquipmentSlot, item: ItemStack?, silent: Boolean = false) {
    equipment?.setItem(slot, item, silent)
}

/**
 * The helmet, chestplate, leggings and boots, in that order.
 */
var LivingEntity.armorContents: List<ItemStack?>
    get() = equipment?.run { armorContents.toList() }.orEmpty()
    set(items) {
        equipment?.armorContents = items.toTypedArray()
    }

/**
 * Launch a projectile of [type], such as `minecraft:arrow`, from this entity. Fireworks fly where the entity is
 * looking.
 */
fun LivingEntity.launchProjectileByKey(type: String, velocity: Vector? = null): Projectile {
    val projectileClass = entityClassOf(type).asSubclass(Projectile::class.java)
    return when {
        projectileClass == Firework::class.java && attachesLaunchedFireworks -> launchFirework(velocity)
        velocity == null -> launchProjectile(projectileClass)
        else -> launchProjectile(projectileClass, velocity)
    }
}

// Spigot and Paper 1.21 attach a launched firework to the shooter, so it explodes at their feet.
private val attachesLaunchedFireworks: Boolean
    get() = !Platform.current.isPaper || !Prerequisite.hasVersion(major = 1, minor = 21, patch = 1).isMet

private fun LivingEntity.launchFirework(velocity: Vector?): Firework {
    val eyes = eyeLocation

    return world.spawn(eyes.clone().subtract(0.0, FIREWORK_DROP, 0.0), Firework::class.java) { firework ->
        firework.shooter = this
        firework.isShotAtAngle = true
        firework.velocity = velocity ?: eyes.direction.multiply(FIREWORK_SPEED)
    }
}

/**
 * The instance of [attribute], such as `minecraft:max_health`, or null if this entity does not
 * have it. Works on every supported version, see [attributeOf].
 */
fun LivingEntity.getAttribute(attribute: String): AttributeInstance? {
    val type = attributeOf(attribute) ?: return null
    return getAttribute(type)
}

private fun potionEffectType(type: String): PotionEffectType? {
    val key = NamespacedKey.fromString(type) ?: return null
    return Registry.EFFECT.get(key)
}

/**
 * Remove eco attribute modifiers left over from effects, matched on the modifier key.
 */
internal fun LivingEntity.removeEcoAttributeModifiers() {
    for (attribute in Registry.ATTRIBUTE.map { keyOf(it).toString() }) {
        for (modifier in this.getAttributeModifiers(attribute)) {
            val namespace = modifier.keyString.substringBefore(':')
            val key = modifier.keyString.substringAfter(':')
            if (namespace == "eco" && key.matches(ECO_MODIFIER_PATTERN)) {
                this.removeAttributeModifier(attribute, modifier.keyString)
            }
        }
    }
}

private val ECO_MODIFIER_PATTERN = Regex("\\d+_\\d+")
