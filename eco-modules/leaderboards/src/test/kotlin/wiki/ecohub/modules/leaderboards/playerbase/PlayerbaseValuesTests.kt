package wiki.ecohub.modules.leaderboards.playerbase

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.util.UUID

/**
 * The reconcile overlay is the fix for a write landing between a sweep's database read and its
 * install. Getting it wrong surfaces as one player's value being silently reverted roughly once a
 * week, which is miserable to reproduce, so every branch of it is pinned here.
 */
class PlayerbaseValuesTests {
    private val alice: UUID = UUID.randomUUID()
    private val bob: UUID = UUID.randomUUID()

    @Test
    @DisplayName("a put is visible in the snapshot")
    fun `put visible snapshot`() {
        val values = PlayerbaseValues()

        values.put(alice, 5.0)

        assertEquals(mapOf(alice to 5.0), values.snapshot())
    }

    @Test
    fun `a put marks the values dirty`() {
        val values = PlayerbaseValues()

        assertFalse(values.isDirty)

        values.put(alice, 5.0)

        assertTrue(values.isDirty)
    }

    @Test
    @DisplayName("clearing the dirty flag holds until the next write")
    fun `clearing dirty flag holds`() {
        val values = PlayerbaseValues()
        values.put(alice, 5.0)

        values.clearDirty()

        assertFalse(values.isDirty)
    }

    @Test
    @DisplayName("a removal is a change and marks the values dirty")
    fun `removal change marks values`() {
        val values = PlayerbaseValues()
        values.put(alice, 5.0)
        values.clearDirty()

        values.remove(alice)

        assertTrue(values.isDirty)
        assertNull(values.snapshot()[alice])
    }

    @Test
    @DisplayName("the snapshot is a copy, so a sort cannot observe a later write")
    fun `snapshot copy, so sort cannot`() {
        val values = PlayerbaseValues()
        values.put(alice, 5.0)

        val snapshot = values.snapshot()
        values.put(bob, 9.0)

        assertEquals(mapOf(alice to 5.0), snapshot)
    }

    @Test
    @DisplayName("a reconcile with no concurrent writes replaces everything")
    fun `reconcile no concurrent writes`() {
        val values = PlayerbaseValues()
        values.put(alice, 5.0)

        values.beginReconcile()

        assertTrue(values.installReconciled(mapOf(bob to 9.0), 1000))
        assertEquals(mapOf(bob to 9.0), values.snapshot())
    }

    /**
     * Implementation notes:
     * - `values.put(alice, 42.0)`: Lands after the sweep read the database, but before it installs.
     */
    @Test
    @DisplayName("a write during a reconcile survives the install")
    fun `write during reconcile`() {
        val values = PlayerbaseValues()

        values.beginReconcile()

        values.put(alice, 42.0)

        assertTrue(values.installReconciled(mapOf(alice to 5.0, bob to 9.0), 1000))

        assertEquals(42.0, values.snapshot()[alice], "the newer in-memory write must win")
        assertEquals(9.0, values.snapshot()[bob], "untouched uuids come from the read")
    }

    /**
     * Implementation notes:
     * - `values.remove(alice)`: The player dropped back to the key's default while the sweep was reading.
     */
    @Test
    @DisplayName("a removal during a reconcile is not undone by the install")
    fun `removal during reconcile not`() {
        val values = PlayerbaseValues()
        values.put(alice, 42.0)

        values.beginReconcile()

        values.remove(alice)

        assertTrue(values.installReconciled(mapOf(alice to 42.0), 1000))
        assertNull(values.snapshot()[alice], "the read must not resurrect a removed player")
    }

    @Test
    @DisplayName("an oversized overlay discards the reconcile entirely")
    fun `oversized overlay discards`() {
        val values = PlayerbaseValues()

        values.beginReconcile()

        for (i in 1..5) {
            values.put(UUID.randomUUID(), i.toDouble())
        }

        assertFalse(values.installReconciled(mapOf(bob to 9.0), 4))
        assertFalse(bob in values.snapshot(), "nothing from a discarded sweep may land")
    }

    @Test
    @DisplayName("installing without beginning a reconcile changes nothing")
    fun `installing without beginning`() {
        val values = PlayerbaseValues()
        values.put(alice, 5.0)

        assertFalse(values.installReconciled(mapOf(bob to 9.0), 1000))
        assertEquals(mapOf(alice to 5.0), values.snapshot())
    }

    @Test
    @DisplayName("installing marks the values dirty so the next sort tick publishes")
    fun `installing marks values dirty`() {
        val values = PlayerbaseValues()
        values.clearDirty()

        values.beginReconcile()
        values.installReconciled(mapOf(bob to 9.0), 1000)

        assertTrue(values.isDirty)
    }

    @Test
    @DisplayName("clear empties the values and abandons any reconcile in flight")
    fun `clear empties values abandons`() {
        val values = PlayerbaseValues()
        values.put(alice, 5.0)
        values.beginReconcile()

        values.clear()

        assertTrue(values.snapshot().isEmpty())
        assertFalse(values.installReconciled(mapOf(bob to 9.0), 1000))
    }
}
