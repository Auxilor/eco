package wiki.ecohub.data.storage

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.core.registry.Registry
import wiki.ecohub.data.profile.migration.DataYml
import wiki.ecohub.data.storage.sql.MariaDBPersistentDataHandler
import wiki.ecohub.data.storage.sql.MySQLPersistentDataHandler
import wiki.ecohub.data.storage.sql.PostgreSQLPersistentDataHandler
import wiki.ecohub.data.storage.sql.SQLitePersistentDataHandler
import java.io.File

/**
 * Creates a [PersistentDataHandler] for a configured `data-handler` id.
 *
 * @property id The handler id, as written in config.yml.
 */
abstract class PersistentDataHandlerFactory(
    override val id: String
): KRegistrable {
    /**
     * Create the handler.
     *
     * @param plugin The plugin the handler stores data for.
     * @param dataYml The plugin's data.yml, loaded only if needed.
     * @return The handler.
     */
    abstract fun create(plugin: EcoPlugin, dataYml: Lazy<DataYml>): PersistentDataHandler
}

/**
 * The registry of data handler factories: `sqlite`, `mysql`, `mariadb`, `postgresql`, `postgres` and `redis`.
 */
object PersistentDataHandlers: Registry<PersistentDataHandlerFactory>() {
    init {
        register(object : PersistentDataHandlerFactory("sqlite") {
            override fun create(plugin: EcoPlugin, dataYml: Lazy<DataYml>) =
                sqliteHandlerFor(plugin)
        })

        register(object : PersistentDataHandlerFactory("mysql") {
            override fun create(plugin: EcoPlugin, dataYml: Lazy<DataYml>) =
                MySQLPersistentDataHandler(plugin.configYml.getSubsection("mysql"))
        })

        register(object : PersistentDataHandlerFactory("mariadb") {
            override fun create(plugin: EcoPlugin, dataYml: Lazy<DataYml>) =
                MariaDBPersistentDataHandler(plugin.configYml.getSubsection("mysql"))
        })

        register(object : PersistentDataHandlerFactory("postgresql") {
            override fun create(plugin: EcoPlugin, dataYml: Lazy<DataYml>) =
                PostgreSQLPersistentDataHandler(plugin.configYml.getSubsection("postgresql"))
        })

        register(object : PersistentDataHandlerFactory("redis") {
            /**
             * Implementation notes:
             * - `register(object : PersistentDataHandlerFactory("postgres")`: Configs should also accept "postgres"
             */
            override fun create(plugin: EcoPlugin, dataYml: Lazy<DataYml>) =
                RedisPersistentDataHandler.fromConfig(plugin.configYml.getSubsection("redis"))
        })

        register(object : PersistentDataHandlerFactory("postgres") {
            override fun create(plugin: EcoPlugin, dataYml: Lazy<DataYml>) =
                PostgreSQLPersistentDataHandler(plugin.configYml.getSubsection("postgresql"))
        })
    }
}

/**
 * Resolve a configured `data-handler` value to the id of the handler that serves it.
 *
 * yaml is no longer a data handler, but it is the value every long-lived server has in its config,
 * so it resolves to sqlite rather than failing the boot.
 */
fun resolveHandlerId(configured: String): String {
    val id = configured.lowercase()
    return if (id == "yaml") "sqlite" else id
}

/** The SQLite handler for a plugin's own data folder, as both the default and the local handler. */
fun sqliteHandlerFor(plugin: EcoPlugin) = SQLitePersistentDataHandler(
    File(plugin.dataFolder, plugin.configYml.getStringOrNull("sqlite.file") ?: "data.db"),
    plugin.configYml.getStringOrNull("sqlite.prefix") ?: "eco_"
)

/**
 * The handlers to shut down, with duplicates removed.
 *
 * On a sqlite server the local and default handlers are one object, and shutdown drains that
 * handler's executor -- so shutting it down twice drains an already drained executor.
 */
fun handlersToShutdown(vararg handlers: PersistentDataHandler): List<PersistentDataHandler> =
    handlers.distinct()
