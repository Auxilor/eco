package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.TagParser

/*
 * CompoundTag reads whose shape changed in 1.21.5, kept in one file so an older version's module
 * can supply its own copy.
 */

/** Every key in the tag. */
internal fun CompoundTag.keyNames(): MutableSet<String> = keySet()

/** The compound under [key], or null when there is none. */
internal fun CompoundTag.compoundOrNull(key: String): CompoundTag? = getCompound(key).orElse(null)

/** The number under [key] as an int, or null when there is none. */
internal fun CompoundTag.intOrNull(key: String): Int? = getInt(key).orElse(null)

/** The number under [key] as an int, or [default] when there is none. */
internal fun CompoundTag.intOr(key: String, default: Int): Int = getIntOr(key, default)

/** The int array under [key], or null when there is none. */
internal fun CompoundTag.intArrayOrNull(key: String): IntArray? = getIntArray(key).orElse(null)

/** The byte array under [key], or null when there is none. */
internal fun CompoundTag.byteArrayOrNull(key: String): ByteArray? = getByteArray(key).orElse(null)

/** The boolean under [key], or [default] when there is none. */
internal fun CompoundTag.booleanOr(key: String, default: Boolean): Boolean = getBooleanOr(key, default)

/** Parses [snbt] as a compound tag. */
internal fun parseCompound(snbt: String): CompoundTag = TagParser.parseCompoundFully(snbt)
