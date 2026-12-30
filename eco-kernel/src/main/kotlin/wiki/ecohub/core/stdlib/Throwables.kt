package wiki.ecohub.core.stdlib

import org.sqlite.SQLiteException
import java.sql.SQLRecoverableException
import java.sql.SQLTransientException

/**
 * Whether this failure can pass on its own: a dropped connection, a deadlock or a timeout, or a
 * locked SQLite database.
 */
internal val Throwable.isTransient: Boolean
    get() = generateSequence(this) { it.cause }.any { cause ->
        cause is SQLTransientException ||
            cause is SQLRecoverableException ||
            cause is SQLiteException && cause.resultCode.code and SQLITE_PRIMARY_CODE_MASK in SQLITE_CONTENTION_CODES
    }

private const val SQLITE_BUSY = 5
private const val SQLITE_LOCKED = 6
private const val SQLITE_PRIMARY_CODE_MASK = 0xFF

private val SQLITE_CONTENTION_CODES = setOf(SQLITE_BUSY, SQLITE_LOCKED)
