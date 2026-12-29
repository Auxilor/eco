package com.willfp.eco.util

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.verify
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerItemBreakEvent
import org.bukkit.event.player.PlayerItemDamageEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.Damageable
import org.bukkit.plugin.PluginManager
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class DurabilityUtilsTests {
    private fun sword(limit: Int?): ItemStack {
        var accumulated = 0
        val meta = mockk<Damageable> {
            every { isUnbreakable } returns false
            every { hasMaxDamage() } returns (limit != null)
            if (limit != null) every { maxDamage } returns limit
            every { damage } answers { accumulated }
            every { damage = any() } answers {
                accumulated = firstArg()
                require(limit == null || accumulated <= limit)
            }
        }
        return mockk<ItemStack>(relaxUnitFun = true) {
            every { type } returns Material.WOODEN_SWORD
            every { itemMeta } returns meta
            every { setItemMeta(meta) } returns true
        }
    }

    @Test
    fun `a lower max damage breaks the sword at its custom limit`() {
        val item = sword(5)
        DurabilityUtils.damageItem(item, 5)
        verify { item.type = Material.AIR }
    }

    @Test
    fun `excess damage is capped before writing the item meta`() {
        val item = sword(5)
        DurabilityUtils.damageItem(item, 10)
        verify { item.type = Material.AIR }
    }

    @Test
    fun `a higher max damage lets the sword outlast its material`() {
        val item = sword(120)
        DurabilityUtils.damageItem(item, 60)
        verify(exactly = 0) { item.type = Material.AIR }
        verify { item.setItemMeta(any()) }
        assertEquals(60, (item.itemMeta as Damageable).damage)
    }

    @Test
    fun `no-break damage leaves one point of custom durability`() {
        val item = sword(5)
        val player = mockk<Player>()
        val events = mockk<PluginManager>(relaxUnitFun = true)
        mockkStatic(Bukkit::class) {
            every { Bukkit.getPluginManager() } returns events
            DurabilityUtils.damageItemNoBreak(item, 10, player)
        }

        assertEquals(4, (item.itemMeta as Damageable).damage)
        verify { events.callEvent(ofType<PlayerItemDamageEvent>()) }
        verify(exactly = 0) { events.callEvent(ofType<PlayerItemBreakEvent>()) }
        verify(exactly = 0) { item.type = Material.AIR }
    }

    @Test
    fun `cancelling a hit at the custom limit prevents breaking the item`() {
        val item = sword(5)
        val player = mockk<Player>()
        val events = mockk<PluginManager>()
        every { events.callEvent(ofType<PlayerItemDamageEvent>()) } answers {
            firstArg<PlayerItemDamageEvent>().isCancelled = true
        }
        mockkStatic(Bukkit::class) {
            every { Bukkit.getPluginManager() } returns events
            DurabilityUtils.damageItem(player, item, 5)
        }

        assertEquals(0, (item.itemMeta as Damageable).damage)
        verify { events.callEvent(ofType<PlayerItemDamageEvent>()) }
        verify(exactly = 0) { item.type = Material.AIR }
    }

    @Test
    fun `a sword without an override breaks at its material limit`() {
        val item = sword(null)
        DurabilityUtils.damageItem(item, Material.WOODEN_SWORD.maxDurability.toInt())
        verify { item.type = Material.AIR }
    }
}
