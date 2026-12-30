package wiki.ecohub.game.world

import io.mockk.mockk
import org.bukkit.Location
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.game.drop.EcoFastCollatedDropQueue.CollatedDrops
import wiki.ecohub.game.drop.drainCollatedDrops
import java.util.concurrent.ConcurrentHashMap

internal class CollatedDrainTests {
    private fun drops(): CollatedDrops =
        CollatedDrops(mutableListOf(), mockk<Location>(relaxed = true), 0, false)

    @Test
    @DisplayName("every pending entry is dispatched")
    fun `pending entry dispatched`() {
        val map = ConcurrentHashMap<Player, CollatedDrops>()
        val first = mockk<Player>(relaxed = true)
        val second = mockk<Player>(relaxed = true)
        map[first] = drops()
        map[second] = drops()

        val dispatched = mutableListOf<Player>()
        drainCollatedDrops(map) { player, _ -> dispatched.add(player) }

        Assertions.assertEquals(2, dispatched.size)
        Assertions.assertTrue(dispatched.containsAll(listOf(first, second)))
    }

    @Test
    fun `dispatched entries are removed`() {
        val map = ConcurrentHashMap<Player, CollatedDrops>()
        map[mockk<Player>(relaxed = true)] = drops()

        drainCollatedDrops(map) { _, _ -> }

        Assertions.assertTrue(map.isEmpty())
    }

    @Test
    @DisplayName("an entry added during the drain survives it")
    fun `entry added during drain`() {
        val map = ConcurrentHashMap<Player, CollatedDrops>()
        map[mockk<Player>(relaxed = true)] = drops()
        val late = mockk<Player>(relaxed = true)

        drainCollatedDrops(map) { _, _ -> map[late] = drops() }

        Assertions.assertTrue(map.containsKey(late))
        Assertions.assertEquals(1, map.size)
    }

    @Test
    @DisplayName("an entry is never dispatched twice")
    fun `entry never dispatched twice`() {
        val map = ConcurrentHashMap<Player, CollatedDrops>()
        val player = mockk<Player>(relaxed = true)
        map[player] = drops()

        var count = 0
        drainCollatedDrops(map) { _, _ -> count++ }
        drainCollatedDrops(map) { _, _ -> count++ }

        Assertions.assertEquals(1, count)
    }
}
