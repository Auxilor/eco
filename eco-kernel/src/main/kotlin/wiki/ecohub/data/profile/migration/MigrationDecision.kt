package wiki.ecohub.data.profile.migration

/**
 * The kind of migration a boot runs.
 */
enum class MigrationKind {
    /** No migration. */
    NONE,
    /** Move every profile from the previous handler to the configured one. */
    DEFAULT_HANDLER,
    /** Move data out of the legacy MySQL layout. */
    LEGACY_MYSQL,
    /** Move local keys out of data.yml into the local handler. */
    LOCAL_HANDLER
}

/**
 * The migration this boot has to run.
 *
 * @property kind The kind of migration.
 * @property fromHandlerId The handler id to migrate from, or null if not applicable.
 */
data class MigrationDecision(
    val kind: MigrationKind,
    val fromHandlerId: String? = null
)

/**
 * Decide which migration, if any, this boot has to run.
 *
 * The default-handler check comes first: on a yaml server that pass carries the local keys too,
 * because local and default are then the same sqlite instance and the whole key registry is
 * migrated in one go. The local check exists for the servers the default check never fires on --
 * a MySQL server whose previous-handler already matches, yet whose local keys are still
 * sitting in data.yml.
 */
fun decideMigration(
    migrationEnabled: Boolean,
    hasPreviousHandler: Boolean,
    previousHandlerId: String?,
    defaultHandlerId: String,
    defaultIsMySQL: Boolean,
    legacyMigrated: Boolean,
    localMigrated: Boolean,
    hasStoredProfiles: Boolean
): MigrationDecision {
    if (!migrationEnabled || !hasPreviousHandler) {
        return MigrationDecision(MigrationKind.NONE)
    }

    if (previousHandlerId != null && previousHandlerId != defaultHandlerId) {
        return MigrationDecision(MigrationKind.DEFAULT_HANDLER, previousHandlerId)
    }

    if (defaultIsMySQL && !legacyMigrated) {
        return MigrationDecision(MigrationKind.LEGACY_MYSQL)
    }

    if (!localMigrated && hasStoredProfiles) {
        return MigrationDecision(MigrationKind.LOCAL_HANDLER, "yaml")
    }

    return MigrationDecision(MigrationKind.NONE)
}
