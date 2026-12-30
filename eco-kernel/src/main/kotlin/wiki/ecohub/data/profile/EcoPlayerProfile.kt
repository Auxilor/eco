package wiki.ecohub.data.profile

import java.util.UUID

/**
 * The eco implementation of [PlayerProfile].
 *
 * @param uuid The player's uuid.
 * @param handler The profile handler that loads and saves it.
 */
class EcoPlayerProfile(
    uuid: UUID,
    handler: ProfileHandler
) : EcoProfile(uuid, handler), PlayerProfile {
    override fun toString(): String = "EcoPlayerProfile{uuid=$uuid}"
}
