package wiki.ecohub.config.category

import wiki.ecohub.config.Config

/** A config loaded by a [NativeConfigCategory], with its ID. */
internal data class IdentifiedConfig(
    /** The config. */
    val config: Config,
    /** The ID, taken from the file name. */
    val id: String
)
