package wiki.ecohub.data.storage.sql

import wiki.ecohub.config.Config
import javax.sql.DataSource

/** MariaDB speaks MySQL's SQL here, except that an insert cannot name its new row. */
class MariaDBConnection(dataSource: DataSource, prefix: String) : MySQLDBConnection(dataSource, prefix) {
    /**
     * Connect using the `host`, `port`, `database`, `user`, `password`, `connections` and `prefix` keys of a config section.
     *
     * @param config The config section.
     */
    constructor(config: Config) : this(
        hikariDataSource(config, driver = "org.mariadb.jdbc.Driver", scheme = "mariadb"),
        config.getString("prefix")
    )

    override val supportsRowAlias: Boolean = false
}
