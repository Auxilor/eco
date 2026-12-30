package wiki.ecohub.config

import org.bukkit.configuration.ConfigurationSection

/** @see Configs.fromBukkit */
fun ConfigurationSection?.toConfig() = Configs.fromBukkit(this)
