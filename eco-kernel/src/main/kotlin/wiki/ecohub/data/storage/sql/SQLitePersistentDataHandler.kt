package wiki.ecohub.data.storage.sql

import java.io.File

/**
 * The `sqlite` data handler.
 *
 * @param databaseFile The database file.
 * @param prefix The table name prefix.
 */
class SQLitePersistentDataHandler(databaseFile: File, prefix: String = "eco_") :
    DatabasePersistentDataHandler("sqlite", SQLiteDBConnection(databaseFile, prefix))
