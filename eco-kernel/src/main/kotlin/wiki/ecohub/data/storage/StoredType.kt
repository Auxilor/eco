package wiki.ecohub.data.storage

import java.math.BigDecimal

/**
 * A kind of profile data a database keeps, each in a store of its own.
 *
 * [id] names that store, so renaming one orphans every value already saved under it.
 */
sealed class StoredType(
    /** The name of the store. */
    internal val id: String
)

/** A kind of data holding one value of [T] per profile and key. */
sealed class SingleStoredType<T : Any>(id: String) : StoredType(id)

/** One string per profile and key. */
data object StoredString : SingleStoredType<String>("string")

/** One boolean per profile and key. */
data object StoredBoolean : SingleStoredType<Boolean>("boolean")

/** One integer per profile and key. */
data object StoredInt : SingleStoredType<Int>("int")

/** One double per profile and key. */
data object StoredDouble : SingleStoredType<Double>("double")

/** One big decimal per profile and key. */
data object StoredBigDecimal : SingleStoredType<BigDecimal>("big_decimal")

/** A serialized document, which may be far larger than a [StoredString]. */
data object StoredDocument : SingleStoredType<String>("config")

/** An ordered list of strings per profile and key. */
data object StoredStringList : StoredType("string_list")

/** Every stored type. */
internal val ALL_STORED_TYPES: List<StoredType> = listOf(
    StoredString,
    StoredBoolean,
    StoredInt,
    StoredDouble,
    StoredBigDecimal,
    StoredDocument,
    StoredStringList
)
