package wiki.ecohub.config.section

import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.Configs

/**
 * Generic config to simplify creating custom configs without having
 * to meddle with delegation.
 */
open class GenericConfig : ConfigWrapper<Config> {
    /**
     * Create a new generic config.
     */
    protected constructor() : super(Configs.empty())

    /**
     * Create a new generic config.
     *
     * @param type The config type.
     */
    protected constructor(type: ConfigType) : super(Configs.empty(type))
}
