package wiki.ecohub.data.storage.sql

// The column names every SQL profile table has used since they were introduced; renaming one
// orphans every row already stored under it.
/** The column holding a stored value. */
const val VALUE_COLUMN_NAME = "dataValue"
/** The column holding the profile id. */
const val UUID_COLUMN_NAME = "profileUUID"
/** The column holding the key. */
const val KEY_COLUMN_NAME = "dataKey"
/** The column holding a list entry's position. */
const val INDEX_COLUMN_NAME = "listIndex"

// The longest a column in a primary key can be on InnoDB without large index prefixes: 767 bytes
// of utf8mb4. Bookkeeping keys already use the same length.
/** The longest a key column can be. */
const val KEY_COLUMN_LENGTH = 191
