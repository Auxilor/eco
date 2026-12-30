package wiki.ecohub.core.platform

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class PermissionMultipliersTest {
    private val multipliers = listOf(
        PermissionMultiplier("vip", 1.5, 10),
        PermissionMultiplier("mvp", 2.0, 20),
        PermissionMultiplier("legacy", 3.0, 5)
    )

    @Test
    fun priorityBeatsMultiplier() {
        assertEquals(2.0, PermissionMultipliers.pick(multipliers) { true })
        assertEquals(1.5, PermissionMultipliers.pick(multipliers) { it != "mvp" })
    }

    @Test
    fun noPermissionGivesOne() {
        assertEquals(1.0, PermissionMultipliers.pick(multipliers) { false })
    }

    @Test
    fun laterEntryWinsATie() {
        val tied = listOf(PermissionMultiplier("a", 1.5, 10), PermissionMultiplier("b", 2.5, 10))
        assertEquals(2.5, PermissionMultipliers.pick(tied) { true })
    }

    @Test
    fun negativePriorityNeverApplies() {
        assertEquals(1.0, PermissionMultipliers.pick(listOf(PermissionMultiplier("a", 4.0, -1))) { true })
    }
}
