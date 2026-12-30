package wiki.ecohub.config.file

import org.bukkit.configuration.file.YamlConfiguration
import wiki.ecohub.config.section.ConfigWrapper
import java.io.File
import java.io.IOException

/**
 * Wrapper to handle the backend [LoadableConfig] implementations.
 *
 * Create a loadable config wrapper.
 *
 * @param handle The config that is being wrapped.
 */
open class LoadableConfigWrapper protected constructor(
    handle: LoadableConfig
) : ConfigWrapper<LoadableConfig>(handle), LoadableConfig {
    override fun createFile() {
        this.getHandle().createFile()
    }

    override fun getResourcePath(): String = this.getHandle().getResourcePath()

    @Throws(IOException::class)
    override fun save() {
        this.getHandle().save()
    }

    override fun getConfigFile(): File = this.getHandle().getConfigFile()

    override fun getName(): String = this.getHandle().getName()

    override fun toBukkit(): YamlConfiguration = this.getHandle().toBukkit()
}
