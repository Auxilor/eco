package wiki.ecohub.config.file

import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.YamlMerge
import wiki.ecohub.config.section.EcoConfigSection
import wiki.ecohub.config.toMap
import wiki.ecohub.core.plugin.PluginLike
import java.io.StringReader
import java.nio.file.Files
import java.nio.file.StandardOpenOption
import java.util.Collections

/**
 * A loadable config that can be updated with keys added to its copy in the jar.
 *
 * @param type The config type.
 * @param configName The config name, without the extension.
 * @param plugin The plugin.
 * @param subDirectoryPath The subdirectory, under the data folder.
 * @param source The class whose loader holds the jar copy.
 * @param removeUnused If keys the jar copy does not have are removed.
 * @param requiresChangesToSave If the config is only saved when changed.
 * @param updateBlacklist Keys that are never added.
 */
open class EcoUpdatableConfig(
    type: ConfigType,
    configName: String,
    plugin: PluginLike,
    subDirectoryPath: String,
    source: Class<*>,
    private val removeUnused: Boolean,
    requiresChangesToSave: Boolean,
    vararg updateBlacklist: String
) : EcoLoadableConfig(type, configName, plugin, subDirectoryPath, source, requiresChangesToSave) {
    private val updateBlacklist = Collections.synchronizedList(ArrayList(listOf(*updateBlacklist)))

    /**
     * Add the keys this config is missing from its copy in the jar, and remove the ones the
     * jar does not have if unused keys are removed.
     *
     * A YAML file is edited in place, so its comments, key order and formatting stay, and only
     * the lines of the added or removed keys change. If the edited text does not hold the same
     * values as a full rewrite would, it is rewritten instead.
     *
     * GUI items in an older shape are first moved to the shape of the jar's copy, keeping the
     * owner's items and names (see [GuiItemMigration]). A file changed that way is rewritten.
     */
    fun update() {
        val existing = getConfigFile().readText(Charsets.UTF_8)
        StringReader(existing).use(this::init)
        val jarText = this.source.getResourceAsStream(getResourcePath())?.use { it.readBytes().toString(Charsets.UTF_8) } ?: return
        val newConfig = EcoConfigSection(getType(), emptyMap())
        newConfig.init(values = getType().toMap(jarText), injections = emptyMap())
        val migrated = GuiItemMigration.migrate(this, newConfig)
        if (!migrated && newConfig.getKeys(true) == this.getKeys(true)) {
            return
        }
        applyKeysOf(newConfig)

        val merged = if (migrated) null else mergedText(existing, jarText)
        if (merged == null) {
            this.save()
            return
        }

        if (merged == existing) {
            return
        }

        Files.write(getConfigFile().toPath(), merged.toByteArray(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)
        StringReader(merged).use(this::init)
    }

    private fun applyKeysOf(newConfig: Config) {
        val newKeys = newConfig.getKeys(true).toSet()

        for (key in newKeys.filter(::isUpdatable)) {
            if (!this.has(key)) {
                this[key] = newConfig[key]
            }
        }

        if (removeUnused) {
            for (key in this.getKeys(true).filter { it !in newKeys && isUpdatable(it) }) {
                this[key] = null
            }
        }
    }

    private fun isUpdatable(key: String): Boolean = updateBlacklist.none { key.contains(it) }

    private fun mergedText(existing: String, jarText: String): String? {
        if (getType() != ConfigType.YAML) {
            return null
        }

        return runCatching {
            YamlMerge.merge(
                existing = existing,
                defaults = jarText,
                add = ::isUpdatable,
                remove = { key -> removeUnused && isUpdatable(key) }
            )
        }.getOrNull()?.takeIf { YamlMerge.sameValues(first = it, second = this.toPlaintext()) }
    }

    init {
        this.updateBlacklist.removeIf { obj: String -> obj.isEmpty() }
        postInit(plugin)
    }

    private fun postInit(plugin: PluginLike) {
        plugin.getConfigHandler().addConfig(this)
        update()
    }
}
