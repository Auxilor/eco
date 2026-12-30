package wiki.ecohub.data.storage.sql

import wiki.ecohub.config.Config

/**
 * The `postgresql` data handler.
 *
 * @param config The `postgresql` section of config.yml.
 */
class PostgreSQLPersistentDataHandler(config: Config) :
    DatabasePersistentDataHandler("postgresql", PostgreSQLDBConnection(config), config.getInt("connections") - 1)
