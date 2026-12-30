package wiki.ecohub.data.storage

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.sqlite.SQLiteErrorCode
import org.sqlite.SQLiteException
import wiki.ecohub.core.stdlib.isTransient
import java.sql.SQLDataException
import java.sql.SQLTransientConnectionException

class TransientFailureTests {
    @Test
    fun `lost connections are retried`() {
        assertTrue(RuntimeException(SQLTransientConnectionException("timed out")).isTransient)
        assertTrue(SQLiteException("busy", SQLiteErrorCode.SQLITE_BUSY).isTransient)
    }

    @Test
    fun `bad data is not retried`() {
        assertFalse(RuntimeException(SQLDataException("Data too long")).isTransient)
        assertFalse(SQLiteException("constraint", SQLiteErrorCode.SQLITE_CONSTRAINT).isTransient)
    }
}
