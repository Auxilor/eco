package wiki.ecohub.data.profile

import java.util.UUID

private const val PART_COUNT = 3

/**
 * The announcement a server publishes after writing [field] of profile [uuid], so that every other
 * server on the network drops its cached copy and reads the new value.
 *
 * On the wire it is `sender|uuid|field`. The field is last and unsplit, so a key may hold a `|`.
 */
data class ProfileSyncMessage(
    /** The id of the server that wrote the value. */
    val sender: String,
    /** The profile uuid. */
    val uuid: UUID,
    /** The key that was written, as a string. */
    val field: String
) {
    /**
     * Encode this message for publishing.
     *
     * @return The wire form, `sender|uuid|field`.
     */
    fun encode() = "$sender|$uuid|$field"

    /**
     * Parsing from the wire form.
     */
    companion object {
        /** The message [message] encodes, or null if it is not one. */
        fun parse(message: String): ProfileSyncMessage? {
            val parts = message.split('|', limit = 3)

            if (parts.size != PART_COUNT) {
                return null
            }

            val uuid = runCatching { UUID.fromString(parts[1]) }.getOrNull() ?: return null
            return ProfileSyncMessage(parts[0], uuid, parts[2])
        }
    }
}
