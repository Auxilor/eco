package wiki.ecohub.data

import org.bukkit.persistence.PersistentDataType
import kotlin.reflect.KClass

/**
 * The persistent data type that stores values of [type]; only primitives and strings are supported.
 */
fun persistentDataTypeOf(type: KClass<*>): PersistentDataType<*, *> = when (type) {
    String::class -> PersistentDataType.STRING
    Int::class -> PersistentDataType.INTEGER
    Long::class -> PersistentDataType.LONG
    Double::class -> PersistentDataType.DOUBLE
    Float::class -> PersistentDataType.FLOAT
    Short::class -> PersistentDataType.SHORT
    Byte::class -> PersistentDataType.BYTE
    Boolean::class -> PersistentDataType.BOOLEAN
    else -> throw IllegalArgumentException("Unsupported persistent data type: $type")
}
