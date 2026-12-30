package wiki.ecohub.rules.effect

import org.bukkit.NamespacedKey
import wiki.ecohub.core.platform.NamespacedKeyUtils
import java.util.UUID
import kotlin.math.abs

/**
 * Generates IDs around a base UUID.
 */
class IdentifierFactory(
    private val uuid: UUID
) {
    /**
     * Make identifiers from a numeric offset.
     *
     * @param offset The offset.
     * @return The identifiers.
     */
    fun makeIdentifiers(offset: Int) = Identifiers(
        makeUUID(offset),
        makeKey(offset)
    )

    /**
     * Make identifiers from a string discriminator.
     *
     * The same base UUID and discriminator always give the same identifiers.
     *
     * @param discriminator The discriminator.
     * @return The identifiers.
     */
    fun makeIdentifiers(discriminator: String) = Identifiers(
        UUID.nameUUIDFromBytes("$uuid$discriminator".toByteArray()),
        NamespacedKeyUtils.createEcoKey("${abs(uuid.hashCode())}_${discriminator.hashCode().toUInt()}")
    )

    private fun makeUUID(offset: Int) =
        UUID.nameUUIDFromBytes("$uuid$offset".toByteArray())

    private fun makeKey(offset: Int) =
        NamespacedKeyUtils.createEcoKey("${abs(uuid.hashCode())}_$offset")

    override fun toString(): String = "IdentifierFactory(uuid=$uuid)"

    override fun equals(other: Any?): Boolean {
        if (other !is IdentifierFactory) {
            return false
        }

        return other.uuid == this.uuid
    }

    override fun hashCode(): Int = uuid.hashCode()
}

/**
 * A UUID and namespaced key that identify one active instance of an effect.
 *
 * @property uuid The UUID.
 * @property key The key, used for attribute modifiers and other keyed data.
 */
data class Identifiers(
    val uuid: UUID,
    val key: NamespacedKey
) {
    /**
     * Make a spin-off factory.
     */
    fun makeFactory() = IdentifierFactory(uuid)
}
