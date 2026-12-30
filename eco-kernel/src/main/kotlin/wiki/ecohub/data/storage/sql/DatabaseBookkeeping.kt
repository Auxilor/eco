package wiki.ecohub.data.storage.sql

import wiki.ecohub.data.Bookkeeping

/**
 * [Bookkeeping] kept in the same database the profiles are.
 *
 * A value is a list of entries ordered by index, and a single value is a list of one, so both
 * shapes share a store. Nothing here is hot -- the whole store is a handful of entries read at boot
 * and written when a migration finishes.
 */
class DatabaseBookkeeping(
    private val connection: AbstractDBConnection
) : Bookkeeping {
    init {
        connection.prepareBookkeeping()
    }

    override fun get(key: String): String? = getList(key).firstOrNull()

    override fun set(key: String, value: String?) {
        setList(key, if (value == null) emptyList() else listOf(value))
    }

    override fun getList(key: String): List<String> = connection.getBookkeepingValues(key)

    override fun setList(key: String, values: List<String>) {
        connection.setBookkeepingValues(key, values)
    }

    override fun keysStartingWith(prefix: String): Set<String> =
        // Matched here rather than by the database: a stored key can contain wildcards, and
        // escaping them portably is spelled differently by each one. The whole store is a handful
        // of keys, so the scan costs nothing and cannot match too much.
        connection.getBookkeepingKeys().filterTo(mutableSetOf()) { it.startsWith(prefix) }
}
