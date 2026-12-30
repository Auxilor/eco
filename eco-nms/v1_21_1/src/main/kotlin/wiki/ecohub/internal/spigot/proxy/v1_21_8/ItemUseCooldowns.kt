package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack

/**
 * If [stack] is on cooldown for this player.
 *
 * 1.21.1 copy: cooldowns are kept per item, not per cooldown group, on this version.
 */
fun ServerPlayer.isOnCooldown(stack: ItemStack): Boolean = cooldowns.isOnCooldown(stack.item)
