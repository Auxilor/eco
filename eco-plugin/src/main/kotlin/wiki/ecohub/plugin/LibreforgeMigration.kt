package wiki.ecohub.plugin

import org.bukkit.configuration.file.YamlConfiguration
import wiki.ecohub.util.attempt
import java.io.File
import java.util.logging.Level
import java.util.logging.Logger

/**
 * Moves a standalone libreforge install, from before libreforge was part of eco, into eco's
 * data folder: config.yml and lang.yml values are merged into eco's own files, every other
 * file is copied where eco has none, and the old folder is renamed so this only runs once.
 *
 * Custom tags moved from the libreforge namespace to eco's, so every config under plugins/
 * that uses `#libreforge:<tag>` is rewritten to `#eco:<tag>` at the same time.
 */
internal object LibreforgeMigration {
    private val SKIPPED = setOf("config.yml", "lang.yml", "versions")
    private val LEGACY_TAG = Regex("#libreforge:", RegexOption.IGNORE_CASE)
    private const val MIGRATED_PREFIX = "libreforge.migrated"

    /**
     * Run the migration if a plugins/libreforge folder exists.
     *
     * @param plugin The eco plugin.
     * @param logger The logger.
     */
    fun migrateIfPresent(plugin: EcoSpigotPlugin, logger: Logger) {
        val ecoFolder = plugin.dataFolder
        val libreforgeFolder = ecoFolder.parentFile.resolve("libreforge")

        if (!libreforgeFolder.isDirectory) {
            return
        }

        logger.info("Found plugins/libreforge, moving it into plugins/${ecoFolder.name}...")

        attempt {
            ecoFolder.mkdirs()

            mergeYaml(
                source = libreforgeFolder.resolve("config.yml"),
                target = ecoFolder.resolve("config.yml").also { plugin.saveDefault(it, "config.yml") }
            )

            mergeYaml(
                source = libreforgeFolder.resolve("lang.yml"),
                target = langTarget(plugin, ecoFolder)
            )

            libreforgeFolder.listFiles().orEmpty()
                .filterNot { it.name in SKIPPED }
                .forEach { copyMissing(source = it, target = ecoFolder.resolve(it.name)) }

            val migratedFolder = uniqueSibling(libreforgeFolder.parentFile, MIGRATED_PREFIX)
            if (libreforgeFolder.renameTo(migratedFolder)) {
                logger.info("Moved libreforge into plugins/${ecoFolder.name}, the old folder is now plugins/${migratedFolder.name}")
            } else {
                logger.warning("Moved libreforge into plugins/${ecoFolder.name}, but plugins/libreforge could not be renamed. Delete it by hand.")
            }

            renameLegacyTags(ecoFolder.parentFile, logger)
        }.onFailure { e ->
            logger.log(Level.SEVERE, "Failed to move plugins/libreforge into plugins/${ecoFolder.name}!", e)
        }
    }

    private fun renameLegacyTags(pluginsFolder: File, logger: Logger) {
        val rewritten = pluginsFolder.walkTopDown()
            .onEnter { it == pluginsFolder || !it.name.startsWith(MIGRATED_PREFIX) && it.name != "libreforge" }
            .filter { it.isFile && (it.extension == "yml" || it.extension == "yaml") }
            .filter { file ->
                attempt { renameLegacyTags(file) }.getOrElse { e ->
                    logger.warning("Could not rename #libreforge: tags in ${file.relativeTo(pluginsFolder)}: ${e.message.orEmpty()}")
                    false
                }
            }
            .map { it.relativeTo(pluginsFolder).path }
            .toList()

        if (rewritten.isNotEmpty()) {
            logger.info("Renamed #libreforge: tags to #eco: in ${rewritten.size} file(s): ${rewritten.joinToString(", ")}")
        }
    }

    private fun renameLegacyTags(file: File): Boolean {
        val contents = file.readText()
        val hasLegacyTag = LEGACY_TAG.containsMatchIn(contents)

        if (hasLegacyTag) {
            file.writeText(contents.replace(LEGACY_TAG, "#eco:"))
        }

        return hasLegacyTag
    }

    private fun langTarget(plugin: EcoSpigotPlugin, ecoFolder: File): File {
        val language = YamlConfiguration.loadConfiguration(ecoFolder.resolve("config.yml"))
            .getString("language")
            ?: "english"

        val selected = ecoFolder.resolve("lang/$language.yml")
        if (selected.exists()) {
            return selected
        }

        val legacy = ecoFolder.resolve("lang.yml")
        if (legacy.exists()) {
            return legacy
        }

        return ecoFolder.resolve("lang/english.yml").also { plugin.saveDefault(it, "lang/english.yml") }
    }

    private fun EcoSpigotPlugin.saveDefault(file: File, resource: String) {
        if (!file.exists()) {
            saveResource(resource, false)
        }
    }

    private fun mergeYaml(source: File, target: File) {
        if (!source.exists()) {
            return
        }

        val old = YamlConfiguration.loadConfiguration(source)
        val merged = YamlConfiguration.loadConfiguration(target)

        for (key in old.getKeys(true)) {
            if (!old.isConfigurationSection(key)) {
                merged[key] = old[key]
            }
        }

        merged.save(target)
    }

    private fun copyMissing(source: File, target: File) {
        if (source.isDirectory) {
            target.mkdirs()
            source.listFiles()?.forEach { copyMissing(source = it, target = target.resolve(it.name)) }
        } else if (!target.exists()) {
            source.copyTo(target)
        }
    }

    private fun uniqueSibling(parent: File, name: String): File {
        var candidate = parent.resolve(name)
        var index = 1
        while (candidate.exists()) {
            candidate = parent.resolve("$name-${index++}")
        }
        return candidate
    }
}
