package wiki.ecohub.core.plugin.startup

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SpigotClassLookupTest {
    private fun moved(vararg names: String): List<Any> =
        mutableListOf<Any>(*names).also { SpigotClassLookup.moveToFront(it, "eco") }

    @Test
    fun `moves eco to the front`() {
        assertEquals(listOf("eco", "lands", "vault"), moved("lands", "eco", "vault"))
        assertEquals(listOf("eco", "lands"), moved("lands", "eco"))
    }

    @Test
    fun `leaves other lists alone`() {
        assertEquals(listOf("eco", "lands"), moved("eco", "lands"))
        assertEquals(listOf("lands"), moved("lands"))
    }
}
