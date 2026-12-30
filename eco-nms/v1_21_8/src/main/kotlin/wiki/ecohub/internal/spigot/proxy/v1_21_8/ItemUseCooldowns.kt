package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack

/**
 * If [stack] is on cooldown for this player.
 */
fun ServerPlayer.isOnCooldown(stack: ItemStack): Boolean = cooldowns.isOnCooldown(stack)
