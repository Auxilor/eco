package wiki.ecohub.config
/**
 * Config types, classified by file extension.
 *
 * Create a new config type.
 *
 * @property extension The file extension, without the leading dot.
 */
enum class ConfigType(
    /**
     * The file extension, without the leading dot.
     */
    val extension: String
) {
    /**
     * .json config.
     */
    JSON("json"),

    /**
     * .yml config.
     */
    YAML("yml"),

    /**
     * .toml config.
     */
    TOML("toml")
}
