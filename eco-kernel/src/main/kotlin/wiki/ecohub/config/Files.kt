package wiki.ecohub.config

import java.io.File

/** @see Configs.fromFile */
fun File?.readConfig() = Configs.fromFile(this)

/** @see Configs.fromFile */
fun File?.readConfig(type: ConfigType) = Configs.fromFile(this, type)
