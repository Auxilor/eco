package com.willfp.eco.util

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.Damageable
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
    fun `a sword without an override breaks at its material limit`() {
        val item = sword(null)
        DurabilityUtils.damageItem(item, Material.WOODEN_SWORD.maxDurability.toInt())
        verify { item.type = Material.AIR }
    }
}
