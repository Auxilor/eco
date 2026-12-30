@file:Suppress("UnstableApiUsage")

package wiki.ecohub.game.entity.player

import net.kyori.adventure.audience.Audience
import org.bukkit.Location
import org.bukkit.NamespacedKey
import org.bukkit.Particle
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import org.bukkit.util.Vector
import wiki.ecohub.core.price.PointsMap
import wiki.ecohub.core.nms.packet.Packet
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.item.component.useCooldown
import wiki.ecohub.game.item.hasUseCooldown
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.game.item.useCooldown
import wiki.ecohub.game.world.soundCategoryOf
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.slot.SlotItemProvidedHolder
import wiki.ecohub.rules.holder.slot.SlotTypeOffhand

/**
 * Play [sound], such as `minecraft:entity.player.levelup`, to this player only, in [category],
 * such as `blocks` or `MASTER`.
 */
fun Player.playSoundInCategory(location: Location, sound: String, category: String, volume: Float, pitch: Float) {
    playSound(location, sound, soundCategoryOf(category), volume, pitch)
}

/**
 * Show [particle] to this player only, spread by [offset] on each axis. [data] is the particle's
 * extra options, such as a dust colour, or null if it takes none.
 */
fun Player.spawnParticleWithOffset(
    particle: Particle,
    location: Location,
    count: Int,
    offset: Vector,
    speed: Double,
    data: Any? = null
) {
    spawnParticle(particle, location, count, offset.x, offset.y, offset.z, speed, data)
}

/**
 * The item whose cooldown group the player's use cooldown is read from and written to:
 * a stand-in item for [group] when given, otherwise the held item for [holder]. Cooldown groups
 * were added in 1.21.2, so with a [group] this is null on older servers.
 */
fun Player.useCooldownItem(group: String?, holder: ProvidedHolder): ItemStack? =
    if (group == null) {
        heldCooldownItem(holder).takeUnless { it.type.isAir }
    } else if (Prerequisite.hasVersion(major = 1, minor = 21, patch = 2).isMet) {
        NamespacedKey.fromString(group.lowercase())?.let { groupItem(it.toString()) }
    } else {
        null
    }

/**
 * Ticks left on this player's use cooldown for [item]. Before 1.21.2 cooldowns are kept per
 * material, so the item's material is used there.
 */
fun Player.getItemCooldown(item: ItemStack): Int =
    if (Prerequisite.hasVersion(major = 1, minor = 21, patch = 2).isMet) getCooldown(item) else getCooldown(item.type)

/**
 * Set this player's use cooldown for [item] to [ticks]. Before 1.21.2 cooldowns are kept per
 * material, so the item's material is used there.
 */
fun Player.setItemCooldown(item: ItemStack, ticks: Int) {
    if (Prerequisite.hasVersion(major = 1, minor = 21, patch = 2).isMet) setCooldown(item, ticks) else setCooldown(item.type, ticks)
}

/**
 * The offhand item when [holder] is provided by it and it has a use cooldown, otherwise the item
 * in the main hand.
 */
fun Player.heldCooldownItem(holder: ProvidedHolder): ItemStack {
    val offhand = inventory.itemInOffHand
    val isOffhandProvider = if (holder is SlotItemProvidedHolder<*>) {
        holder.slotType == SlotTypeOffhand
    } else {
        holder.provider == offhand
    }

    return if (isOffhandProvider && offhand.hasUseCooldown()) offhand else inventory.itemInMainHand
}

private fun groupItem(group: String): ItemStack {
    val item = ItemStack(materialOf("minecraft:stone"))
    item.useCooldown = useCooldown(1f, group)

    return item
}

/** @see Packet.send */
fun Player.sendPacket(packet: Packet) {
    packet.send(this)
}

/**
 * This player's points, stored in their profile.
 */
val Player.points: PointsMap
    get() = PointsMap(this.profile)

/**
 * Store this player's current health in their eco profile, so it can be read back with
 * [savedHealth] while they are offline.
 *
 * @see PlayerUtils.saveHealth
 */
fun Player.saveHealth() {
    PlayerUtils.saveHealth(this)
}

/**
 * Get this player as an Adventure audience.
 *
 * @return The audience, or an empty audience if no audience is available for the player.
 * @see PlayerUtils.getAudience
 */
fun Player.asAudience(): Audience =
    PlayerUtils.getAudience(this)

/**
 * Run an action with this player exempted from anticheat checks.
 *
 * The player is always unexempted afterwards, even if the action throws.
 *
 * @param action The action to run.
 * @see PlayerUtils.runExempted
 */
fun Player.runExempted(action: () -> Unit) {
    PlayerUtils.runExempted(this, Runnable(action))
}

/**
 * Give this player an amount of experience, optionally repairing their mending items first.
 *
 * @param amount       The amount of experience to give.
 * @param applyMending If items enchanted with Mending should be repaired, with the same
 *                     behaviour as the player picking up experience orbs.
 * @see PlayerUtils.giveExpAndApplyMending
 */
fun Player.giveExpAndApplyMending(amount: Int, applyMending: Boolean) {
    PlayerUtils.giveExpAndApplyMending(this, amount, applyMending)
}

/**
 * Run the vanilla use of the item in [hand] against a block face, skipping the clicked block's own use.
 *
 * @param hand            The hand holding the item.
 * @param block           The clicked block.
 * @param face            The clicked face.
 * @param clickedPosition The clicked position relative to the block, or null for the face centre.
 * @return If the item use did something.
 * @see PlayerUtils.useItemOn
 */
fun Player.useItemOn(hand: EquipmentSlot, block: Block, face: BlockFace, clickedPosition: Vector? = null) =
    PlayerUtils.useItemOn(this, hand, block, face, clickedPosition)
