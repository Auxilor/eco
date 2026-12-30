package wiki.ecohub.config.file

import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.readToString
import wiki.ecohub.config.section.EcoConfig
import wiki.ecohub.config.toMap
import wiki.ecohub.core.plugin.PluginLike
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.Reader
import java.nio.ByteBuffer
import java.nio.channels.AsynchronousFileChannel
import java.nio.channels.CompletionHandler
import java.nio.file.Files
import java.nio.file.StandardOpenOption
import java.util.Collections
import java.util.logging.Logger

/**
 * A config read from a file in the data folder, created from its jar copy if missing.
 *
 * @param type The config type.
 * @param configName The config name, without the extension.
 * @param plugin The plugin.
 * @param subDirectoryPath The subdirectory, under the data folder.
 * @property source The class whose loader holds the jar copy.
 * @param requiresChangesToSave If the config is only saved when changed.
 */
open class EcoLoadableConfig(
    type: ConfigType,
    configName: String,
    private val plugin: PluginLike,
    private val subDirectoryPath: String,
    val source: Class<*>,
    private val requiresChangesToSave: Boolean
) : EcoConfig(type), LoadableConfig {
    private val configFile: File
    private val name: String = "$configName.${type.extension}"
    private var hasChanged = false
    private val header: MutableList<String> = Collections.synchronizedList(ArrayList())

    /**
     * Read the config from its file again, printing any error.
     */
    fun reloadFromFile() {
        runCatching { init(configFile) }.onFailure { it.printStackTrace() }
    }

    /**
     * Implementation notes:
     * - `val resource = source.getResourceAsStream(getResourcePath())`: Not every config ships a copy in the jar. data.yml is the one eco owns outright --
     *   nothing reads it until a server has one to migrate out of, so there is nothing to
     *   seed it from. A config that is supposed to have a resource and does not is a broken
     *   build rather than a broken server, so it is logged and left empty instead of
     *   throwing on the way up.
     */
    final override fun createFile() {
        val outFile = File(this.plugin.getDataFolder(), getResourcePath())
        val lastIndex = getResourcePath().lastIndexOf('/')
        val outDir = File(this.plugin.getDataFolder(), getResourcePath().substring(startIndex = 0, endIndex = lastIndex.coerceAtLeast(0)))
        if (!outDir.exists()) {
            outDir.mkdirs()
        }
        if (!outFile.exists()) {
            val resource = source.getResourceAsStream(getResourcePath())

            if (resource == null) {
                Logger.getLogger("eco").fine("No ${getResourcePath()} in the jar, creating $name empty")
                outFile.createNewFile()
                return
            }

            resource.use { inputStream ->
                FileOutputStream(outFile).use { out ->
                    inputStream.copyTo(out)
                }
            }
        }
    }

    override fun getResourcePath(): String {
        val resourcePath: String = if (subDirectoryPath.isEmpty()) {
            name
        } else {
            subDirectoryPath + name
        }
        return "/$resourcePath"
    }

    @Throws(IOException::class)
    override fun save() {
        if (requiresChangesToSave && !hasChanged) {
            return
        }

        if (configFile.delete()) {
            Files.write(
                configFile.toPath(),
                this.toPlaintext().toByteArray(),
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE
            )
        }
    }

    override fun saveAsync() {
        val channel = AsynchronousFileChannel.open(
            configFile.toPath(),
            StandardOpenOption.WRITE,
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING
        )
        channel.write(
            ByteBuffer.wrap(this.toPlaintext().toByteArray()),
            0,
            channel,
            object : CompletionHandler<Int, AsynchronousFileChannel> {
                override fun completed(result: Int, attachment: AsynchronousFileChannel) {
                    attachment.close()
                }

                override fun failed(exc: Throwable, attachment: AsynchronousFileChannel) {
                    attachment.close()
                }
            }
        )
    }

    private fun makeHeader(contents: String) {
        header.clear()

        if (this.getType() == ConfigType.YAML) {
            for (line in contents.lines()) {
                if (!line.startsWith("#")) {
                    break
                }

                header.add(line)
            }
        }
    }

    /**
     * Read the config from a reader, keeping its leading comment lines as the header.
     *
     * @param reader The reader.
     */
    protected fun init(reader: Reader) {
        val string = reader.readToString()
        makeHeader(string)
        super.init(values = getType().toMap(string), injections = emptyMap())
    }

    /**
     * Read the config from a file, as UTF-8.
     *
     * @param file The file.
     */
    fun init(file: File) {
        file.reader().use { init(it) }
    }

    override fun toPlaintext(): String {
        val contents = StringBuilder()

        if (this.getType() == ConfigType.YAML) {
            for (s in header) {
                contents.append(s + "\n")
            }

            if (header.isNotEmpty()) {
                contents.append("\n")
            }
        }

        for (line in super.toPlaintext().lines()) {
            if (line.startsWith("#")) {
                continue
            }

            contents.append(line + "\n")
        }

        return contents.toString()
    }

    override fun getName(): String = name

    override fun getConfigFile(): File = configFile

    override fun set(path: String, obj: Any?) {
        hasChanged = true
        super[path] = obj
    }

    init {
        val directory = File(this.plugin.getDataFolder(), subDirectoryPath)
        if (!directory.exists()) {
            directory.mkdirs()
        }
        if (!File(directory, name).exists()) {
            createFile()
        }
        configFile = File(directory, name)
        init(configFile)
        addToHandler(plugin)
    }

    private fun addToHandler(plugin: PluginLike) {
        plugin.getConfigHandler().addConfig(this)
    }
}
