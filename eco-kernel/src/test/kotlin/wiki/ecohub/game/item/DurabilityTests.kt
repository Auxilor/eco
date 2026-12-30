package wiki.ecohub.game.item

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerItemBreakEvent
import org.bukkit.event.player.PlayerItemDamageEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.Damageable
import org.bukkit.plugin.PluginManager
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class DurabilityTests {
    private val player = mockk<Player>(relaxed = true)
    private val events = mockk<PluginManager>(relaxUnitFun = true)

    @BeforeEach
    fun setUp() {
        mockkStatic(Bukkit::class)
        every { Bukkit.getPluginManager() } returns events
        mockkObject(Material.WOODEN_SWORD)
        every { Material.WOODEN_SWORD.maxDurability } returns 59
        mockkStatic(::materialOf)
        every { materialOf("minecraft:carved_pumpkin") } returns Material.CARVED_PUMPKIN
        every { materialOf("minecraft:player_head") } returns Material.PLAYER_HEAD
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic(Bukkit::class)
        unmockkObject(Material.WOODEN_SWORD)
        unmockkStatic(::materialOf)
    }

    private fun sword(limit: Int?): ItemStack {
        var accumulated = 0
        val meta = mockk<Damageable> {
            every { isUnbreakable } returns false
            every { hasMaxDamage() } returns (limit != null)
            if (limit != null) every { maxDamage } returns limit
            every { damage } answers { accumulated }
            every { damage = any() } answers {
                val value = firstArg<Int>()
                require(limit == null || value <= limit) { "Damage cannot exceed max damage" }
                accumulated = value
            }
        }
        return mockk<ItemStack>(relaxUnitFun = true) {
            every { type } returns Material.WOODEN_SWORD
            every { itemMeta } returns meta
            every { setItemMeta(meta) } returns true
        }
    }

    @Test
    fun `breaks at lower custom limit`() {
        val item = sword(5)
        DurabilityUtils.damageItem(item, 5)
        verify { item.type = Material.AIR }
    }

    @Test
    fun `excess damage is capped`() {
        val item = sword(5)
        DurabilityUtils.damageItem(item, Int.MAX_VALUE)
        assertEquals(5, item.durabilityDamage)
        verify { item.type = Material.AIR }
    }

    @Test
    fun `outlasts the material limit`() {
        val item = sword(120)
        DurabilityUtils.damageItem(item, 60)
        assertEquals(60, item.durabilityDamage)
        verify(exactly = 0) { item.type = Material.AIR }
    }

    @Test
    fun `breaks at the material limit`() {
        val item = sword(null)
        DurabilityUtils.damageItem(item, Material.WOODEN_SWORD.maxDurability.toInt())
        verify { item.type = Material.AIR }
    }

    @Test
    fun `no-break leaves one point`() {
        val item = sword(5)
        DurabilityUtils.damageItemNoBreak(item, 10, player)
        assertEquals(4, item.durabilityDamage)
        verify(exactly = 0) { events.callEvent(ofType<PlayerItemBreakEvent>()) }
        verify(exactly = 0) { item.type = Material.AIR }
    }

    @Test
    fun `cancelled damage is ignored`() {
        val item = sword(5)
        every { events.callEvent(ofType<PlayerItemDamageEvent>()) } answers {
            firstArg<PlayerItemDamageEvent>().isCancelled = true
        }
        DurabilityUtils.damageItem(player, item, 5)
        assertEquals(0, item.durabilityDamage)
        verify(exactly = 0) { item.type = Material.AIR }
    }

    @Test
    fun `excess player damage breaks`() {
        val item = sword(5)
        DurabilityUtils.damageItem(player, item, 10)
        verify { events.callEvent(ofType<PlayerItemBreakEvent>()) }
        verify { item.type = Material.AIR }
    }

    @Test
    fun `excess applied damage removes`() {
        val item = sword(5)
        item.applyDamage(10, null)
        assertEquals(5, item.durabilityDamage)
        verify { item.amount = 0 }
    }
}
