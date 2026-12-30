package wiki.ecohub.data

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.data.storage.PersistentDataHandler
import wiki.ecohub.data.storage.handlersToShutdown
import wiki.ecohub.data.storage.resolveHandlerId
import java.util.UUID

class ProfileHandlerConstructionTests {
    private class FakeHandler(id: String) : PersistentDataHandler(id) {
        override fun getSavedUUIDs(): Set<UUID> = emptySet()
    }

    /**
     * Implementation notes:
     * - `assertEquals("sqlite", resolveHandlerId("yaml"))`: Every existing single-node server has yaml in its config, and eco must not fail to boot
     *   on the value it shipped as the default for years.
     */
    @Test
    fun `yaml resolves to sqlite`() {
        assertEquals("sqlite", resolveHandlerId("yaml"))
        assertEquals("sqlite", resolveHandlerId("YAML"))
    }

    @Test
    @DisplayName("other handler ids are lowercased and left alone")
    fun `other handler ids lowercased`() {
        assertEquals("mysql", resolveHandlerId("MySQL"))
        assertEquals("postgresql", resolveHandlerId("PostgreSQL"))
        assertEquals("sqlite", resolveHandlerId("sqlite"))
    }

    /**
     * Implementation notes:
     * - `val shared = FakeHandler("sqlite")`: shutdown drains the handler's executor; calling it twice on one object drains an already
     *   drained executor.
     */
    @Test
    @DisplayName("a shared handler is shut down once")
    fun `shared handler shut down once`() {
        val shared = FakeHandler("sqlite")

        assertEquals(listOf(shared), handlersToShutdown(shared, shared))
    }

    @Test
    @DisplayName("distinct handlers are both shut down")
    fun `distinct handlers both shut`() {
        val local = FakeHandler("sqlite")
        val default = FakeHandler("mysql")

        assertEquals(listOf(local, default), handlersToShutdown(local, default))
    }
}
