package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents
import net.minecraft.world.item.enchantment.EnchantmentHelper
import org.bukkit.Bukkit
import org.bukkit.craftbukkit.CraftEquipmentSlot
import org.bukkit.craftbukkit.CraftWorld
import org.bukkit.craftbukkit.event.CraftEventFactory
import org.bukkit.entity.ExperienceOrb
import org.bukkit.entity.Player
import org.bukkit.event.entity.EntityRemoveEvent
import org.bukkit.event.player.PlayerItemMendEvent
import wiki.ecohub.core.nms.entity.PlayerHandlerProxy
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.internal.spigot.proxy.common.SpigotInternals
import wiki.ecohub.internal.spigot.proxy.common.toNMS

/**
 * This version's [PlayerHandlerProxy], giving experience and applying mending like vanilla orbs do.
 */
class PlayerHandler : PlayerHandlerProxy {
    override fun giveExpAndApplyMending(player: Player, amount: Int, applyMending: Boolean) {
        var finalExp = amount
        if (applyMending) {
            finalExp = if (Platform.current.isPaper) player.applyMending(amount) else player.repairWithExp(amount)
        }
        player.toNMS().giveExperiencePoints(finalExp)
    }

    /**
     * The level comes from the Bukkit world, not handle.level(): ServerPlayer only narrows that to ServerLevel
     * from 1.21.6, so 1.21.5 lacks the method.
     */
    override fun Player.repairWithExp(amount: Int): Int {
        var finalAmount = amount
        val handle = this.toNMS()
        val level = (world as CraftWorld).handle
        val stackEntry = EnchantmentHelper.getRandomItemWith(
            EnchantmentEffectComponents.REPAIR_WITH_XP,
            handle,
            ItemStack::isDamaged
        )
        val itemStack = stackEntry.map { it.itemStack }.orElse(ItemStack.EMPTY)
        if (!itemStack.isEmpty && itemStack.item.components()
                .has(DataComponents.MAX_DAMAGE)
        ) {
            val orb = newExperienceOrb(level)
                ?: return finalAmount
            orb.value = finalAmount
            if (Platform.current.isPaper) {
                orb.spawnReason = ExperienceOrb.SpawnReason.CUSTOM
            }
            orb.setPosRaw(handle.x, handle.y, handle.z)
            val possibleDurabilityFromXp = EnchantmentHelper.modifyDurabilityToRepairFromXp(
                level, itemStack, amount
            )
            var i = possibleDurabilityFromXp.coerceAtMost(itemStack.damageValue)
            val consumedExperience = if (i > 0) i * amount / possibleDurabilityFromXp else possibleDurabilityFromXp
            val event = if (Platform.current.isPaper) {
                CraftEventFactory.callPlayerItemMendEvent(
                    handle,
                    orb,
                    itemStack,
                    stackEntry.get().inSlot(),
                    i,
                    consumedExperience
                )
            } else {
                PlayerItemMendEvent(
                    this,
                    SpigotInternals.mirror(itemStack),
                    CraftEquipmentSlot.getSlot(stackEntry.get().inSlot()),
                    orb.bukkitEntity as ExperienceOrb,
                    i
                ).also { Bukkit.getPluginManager().callEvent(it) }
            }
            i = event.repairAmount
            orb.discard(EntityRemoveEvent.Cause.DESPAWN)
            if (!event.isCancelled) {
                finalAmount -= consumedExperience
                itemStack.damageValue -= i
            }
        }
        return finalAmount
    }
}
