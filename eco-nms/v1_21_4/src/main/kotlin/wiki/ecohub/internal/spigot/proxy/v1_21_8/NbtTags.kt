package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.nbt.TagParser

/*
 * 1.21.4 CompoundTag reads, which return defaults where 1.21.5+ returns an Optional.
 */

/** Every key in the tag. */
internal fun CompoundTag.keyNames(): MutableSet<String> = allKeys

/** The compound under [key], or null when there is none. */
internal fun CompoundTag.compoundOrNull(key: String): CompoundTag? =
    if (contains(key, Tag.TAG_COMPOUND.toInt())) getCompound(key) else null

/** The number under [key] as an int, or null when there is none. */
internal fun CompoundTag.intOrNull(key: String): Int? =
    if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getInt(key) else null

/** The number under [key] as an int, or [default] when there is none. */
internal fun CompoundTag.intOr(key: String, default: Int): Int = intOrNull(key) ?: default

/** The int array under [key], or null when there is none. */
internal fun CompoundTag.intArrayOrNull(key: String): IntArray? =
    if (contains(key, Tag.TAG_INT_ARRAY.toInt())) getIntArray(key) else null

/** The byte array under [key], or null when there is none. */
internal fun CompoundTag.byteArrayOrNull(key: String): ByteArray? =
    if (contains(key, Tag.TAG_BYTE_ARRAY.toInt())) getByteArray(key) else null

/** The boolean under [key], or [default] when there is none. */
internal fun CompoundTag.booleanOr(key: String, default: Boolean): Boolean =
    if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getBoolean(key) else default

/** Parses [snbt] as a compound tag. */
internal fun parseCompound(snbt: String): CompoundTag = TagParser.parseTag(snbt)
