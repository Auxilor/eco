package wiki.ecohub.data.storage

import io.mockk.mockk
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import wiki.ecohub.data.storage.sql.SQLiteDBConnection
import javax.sql.DataSource

class DBConnectionPrefixTests {
    @ParameterizedTest
    @ValueSource(strings = ["", "eco_", "Eco2_", "my\$prefix"])
    @DisplayName("accepts prefixes that are valid in an unquoted identifier")
    fun `accepts prefixes valid`(prefix: String) {
        assertDoesNotThrow { SQLiteDBConnection(mockk<DataSource>(), prefix) }
    }

    @ParameterizedTest
    @ValueSource(strings = ["eco_; DROP TABLE eco_int; --", "eco-", "db.eco_", "eco_ ", "eco'"])
    @DisplayName("rejects prefixes that would change the statement")
    fun `rejects prefixes would change`(prefix: String) {
        assertThrows<IllegalArgumentException> { SQLiteDBConnection(mockk<DataSource>(), prefix) }
    }
}
