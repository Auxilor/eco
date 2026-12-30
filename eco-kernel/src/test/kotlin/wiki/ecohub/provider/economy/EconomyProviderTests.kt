package wiki.ecohub.provider.economy

import io.mockk.mockk
import org.bukkit.OfflinePlayer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.math.BigDecimal

@Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
class EconomyProviderTests {
    private val player = mockk<OfflinePlayer>()

    private class ExactProvider : EconomyProvider {
        var balance: BigDecimal = BigDecimal.TEN

        override fun hasAmount(player: OfflinePlayer, amount: BigDecimal): Boolean = balance >= amount

        override fun giveMoney(player: OfflinePlayer, amount: BigDecimal): Boolean {
            balance += amount
            return true
        }

        override fun removeMoney(player: OfflinePlayer, amount: BigDecimal): Boolean {
            balance -= amount
            return true
        }

        override fun getExactBalance(player: OfflinePlayer): BigDecimal = balance
    }

    private class DoubleProvider : EconomyProvider {
        var balance = 10.0

        override fun hasAmount(player: OfflinePlayer, amount: Double): Boolean = balance >= amount

        override fun giveMoney(player: OfflinePlayer, amount: Double): Boolean {
            balance += amount
            return true
        }

        override fun removeMoney(player: OfflinePlayer, amount: Double): Boolean {
            balance -= amount
            return true
        }

        override fun getBalance(player: OfflinePlayer): Double = balance
    }

    @Test
    fun `doubles reach exact providers`() {
        val provider = ExactProvider()

        assertTrue(provider.hasAmount(player, 10.0))
        assertFalse(provider.hasAmount(player, 10.5))
        assertTrue(provider.giveMoney(player, 5.0))
        assertTrue(provider.removeMoney(player, 3.0))
        assertEquals(12.0, provider.getBalance(player))
    }

    @Test
    fun `decimals reach old providers`() {
        val provider = DoubleProvider()

        assertTrue(provider.hasAmount(player, BigDecimal.TEN))
        assertFalse(provider.hasAmount(player, BigDecimal.valueOf(11)))
        assertTrue(provider.giveMoney(player, BigDecimal.ONE))
        assertTrue(provider.removeMoney(player, BigDecimal.TEN))
        assertEquals(BigDecimal.valueOf(1.0), provider.getExactBalance(player))
    }
}
