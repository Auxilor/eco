package wiki.ecohub.data.storage

import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class PersistentDataHandlersRegistryTests {
    @Test
    fun `sqlite is a registered handler`() {
        assertNotNull(PersistentDataHandlers["sqlite"])
    }

    /**
     * Implementation notes:
     * - `assertNull(PersistentDataHandlers["yaml"])`: yaml survives as a migration source only, reached through its own factory, so a config
     *   asking for it goes through resolveHandlerId instead of finding a writable yaml handler.
     */
    @Test
    @DisplayName("yaml is no longer a registered handler")
    fun `yaml no longer registered`() {
        assertNull(PersistentDataHandlers["yaml"])
    }

    @Test
    @DisplayName("the database handlers are untouched")
    fun `database handlers untouched`() {
        for (id in listOf("mysql", "mariadb")) {
            assertNotNull(PersistentDataHandlers[id], "expected $id to stay registered")
        }
    }

    @Test
    @DisplayName("postgresql is a registered handler under both names")
    fun `postgresql registered handler`() {
        for (id in listOf("postgresql", "postgres")) {
            assertNotNull(PersistentDataHandlers[id], "expected $id to be registered")
        }
    }
}
