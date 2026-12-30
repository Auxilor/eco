package wiki.ecohub.data.storage.sql

import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.readConfig
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.profile.migration.DataYml
import wiki.ecohub.data.storage.PersistentDataHandler
import wiki.ecohub.data.storage.PersistentDataHandlerFactory
import wiki.ecohub.data.storage.registerReadOnlySerializers
import java.util.UUID

/**
 * A read-only handler over the single-table JSON layout old eco versions kept in MySQL, used only as a migration source.
 *
 * Reads the `mysql` section of config.yml.
 *
 * @param config The `mysql` config section.
 */
class LegacyMySQLPersistentDataHandler(
    config: Config
) : PersistentDataHandler("legacy_mysql", config.getInt("connections") - 1) {
    private val connection = MySQLDBConnection(
        hikariDataSource(config, driver = "com.mysql.cj.jdbc.Driver", scheme = "mysql"),
        ""
    )

    init {
        connection.prepareLegacyStorage()

        registerReadOnlySerializers("Legacy MySQL does not support writing") { uuid, key ->
            connection.getLegacyDocument(uuid)?.let { readConfig(it, ConfigType.JSON) to key.key.toString() }
        }
    }

    override fun getSavedUUIDs(): Set<UUID> = connection.getLegacyProfileIds()

    /**
     * Creates the legacy handler from the `mysql` section of config.yml.
     */
    object Factory : PersistentDataHandlerFactory("legacy_mysql") {
        override fun create(plugin: EcoPlugin, dataYml: Lazy<DataYml>): PersistentDataHandler = LegacyMySQLPersistentDataHandler(plugin.configYml.getSubsection("mysql"))
    }
}
