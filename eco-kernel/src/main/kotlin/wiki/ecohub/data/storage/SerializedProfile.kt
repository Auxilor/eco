package wiki.ecohub.data.storage

import wiki.ecohub.data.PersistentDataKey
import java.util.UUID

/**
 * A snapshot of every stored value for a profile, used to move data between
 * [PersistentDataHandler]s.
 *
 * @property uuid The uuid of the profile.
 * @property data The stored values, keyed by the persistent data key they belong to.
 */
data class SerializedProfile(
    val uuid: UUID,
    val data: Map<PersistentDataKey<*>, Any>
)
