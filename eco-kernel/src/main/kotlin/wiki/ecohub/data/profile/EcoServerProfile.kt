package wiki.ecohub.data.profile

import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import java.util.UUID

/** The key holding the server id, which servers sharing a database also share. */
val serverIDKey = PersistentDataKey(
    namespacedKeyOf(namespace = "eco", key = "server_id"),
    PersistentDataKeyType.STRING,
    ""
)

/** The key holding the local server id, which is always kept in local storage. */
val localServerIDKey = PersistentDataKey(
    namespacedKeyOf(namespace = "eco", key = "local_server_id"),
    PersistentDataKeyType.STRING,
    "",
    true
)

/** The uuid the server profile is stored under. */
val serverProfileUUID = UUID(0, 0)

/**
 * The eco implementation of [ServerProfile]. Server ids are generated on first read.
 *
 * @param handler The profile handler that loads and saves it.
 */
class EcoServerProfile(
    handler: ProfileHandler
) : EcoProfile(serverProfileUUID, handler), ServerProfile {
    override fun getServerID(): String {
        if (this.read(serverIDKey).isBlank()) {
            this.write(serverIDKey, UUID.randomUUID().toString())
        }

        return this.read(serverIDKey)
    }

    override fun getLocalServerID(): String {
        if (this.read(localServerIDKey).isBlank()) {
            this.write(localServerIDKey, UUID.randomUUID().toString())
        }

        return this.read(localServerIDKey)
    }

    override fun toString(): String = "EcoServerProfile"
}
