package wiki.ecohub

import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceCombined
import java.lang.reflect.Proxy

class PriceCombinedTest {
    private class FakePrice(
        private val id: String,
        private val value: Double,
        private val affordable: Boolean
    ) : Price {
        var paid = 0.0

        override fun canAfford(player: Player, multiplier: Double): Boolean = affordable

        override fun pay(player: Player, multiplier: Double) {
            paid += value * multiplier
        }

        override fun getValue(player: Player, multiplier: Double): Double = value * multiplier

        override fun getIdentifier(): String = id
    }

    @Test
    fun paysEveryPrice() {
        val money = FakePrice("money", 100.0, true)
        val levels = FakePrice("levels", 5.0, true)
        val combined = PriceCombined(listOf(money, levels))

        combined.pay(PLAYER, 2.0)

        assertEquals(200.0, money.paid)
        assertEquals(10.0, levels.paid)
    }

    @Test
    fun affordableOnlyWhenEveryPriceIs() {
        val money = FakePrice("money", 100.0, true)
        val levels = FakePrice("levels", 5.0, false)

        assertFalse(PriceCombined(listOf(money, levels)).canAfford(PLAYER, 1.0))
        assertTrue(PriceCombined(listOf(money)).canAfford(PLAYER, 1.0))
    }

    @Test
    fun valueIsFirstPrice() {
        val combined = PriceCombined(
            listOf(
                FakePrice("money", 100.0, true),
                FakePrice("levels", 5.0, true)
            )
        )

        assertEquals(300.0, combined.getValue(PLAYER, 3.0))
        assertEquals("eco:combined:money,levels", combined.getIdentifier())
    }

    @Test
    fun rejectsEmpty() {
        assertThrows(IllegalArgumentException::class.java) { PriceCombined(emptyList()) }
    }

    private companion object {
        val PLAYER = Proxy.newProxyInstance(
            Player::class.java.classLoader,
            arrayOf(Player::class.java)
        ) { _, _, _ -> null } as Player
    }
}
