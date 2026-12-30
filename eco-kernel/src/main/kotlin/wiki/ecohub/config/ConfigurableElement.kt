package wiki.ecohub.config

import java.util.UUID

/**
 * An element built from config, identified by a UUID.
 */
interface ConfigurableElement {
    /**
     * The uuid of the effect.
     */
    val uuid: UUID

    /**
     * The config of the effect.
     */
    val config: Config
}
