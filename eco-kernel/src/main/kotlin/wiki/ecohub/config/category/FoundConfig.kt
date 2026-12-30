package wiki.ecohub.config.category

import wiki.ecohub.core.plugin.EcoPlugin
import java.io.FileOutputStream

/**
 * A default config in the plugin jar under a category directory.
 *
 * @param name The config name, without the extension.
 * @param directory The category directory.
 * @param plugin The plugin owning the jar.
 */
class FoundConfig(
    name: String,
    directory: String,
    private val plugin: EcoPlugin
) {
    private val source = plugin::class.java.classLoader
    private val resourcePath = "$directory/$name.yml"

    /**
     * Copy the config from the jar into the data folder, unless it already exists there.
     */
    fun copy() {
        val inputStream = source.getResourceAsStream(resourcePath) ?: return
        val outFile = plugin.dataFolder.resolve(resourcePath)

        inputStream.use { stream ->
            if (!outFile.exists()) {
                outFile.parentFile.mkdirs()
                FileOutputStream(outFile).use { outStream ->
                    stream.copyTo(outStream)
                }
            }
        }
    }
}
