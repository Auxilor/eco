package wiki.ecohub.data.storage.sql

import wiki.ecohub.config.Config

/**
 * The `mysql` data handler.
 *
 * @param config The `mysql` section of config.yml.
 */
class MySQLPersistentDataHandler(config: Config) :
    DatabasePersistentDataHandler("mysql", MySQLDBConnection(config), config.getInt("connections") - 1)

// Not a MySQLPersistentDataHandler, because the legacy migration asks whether the default handler
// is MySQL specifically.
/**
 * The `mariadb` data handler.
 *
 * @param config The `mysql` section of config.yml.
 */
class MariaDBPersistentDataHandler(config: Config) :
    DatabasePersistentDataHandler("mariadb", MariaDBConnection(config), config.getInt("connections") - 1)
