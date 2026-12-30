package wiki.ecohub.data.profile.migration

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Getting this matrix wrong either skips a migration -- silently losing every local key on a MySQL
 * server -- or fires one on every boot, so each row is pinned.
 */
class MigrationDecisionTests {
    private fun decide(
        migrationEnabled: Boolean = true,
        hasPreviousHandler: Boolean = true,
        previousHandlerId: String? = "sqlite",
        defaultHandlerId: String = "sqlite",
        defaultIsMySQL: Boolean = false,
        legacyMigrated: Boolean = true,
        localMigrated: Boolean = true,
        hasStoredProfiles: Boolean = false
    ) = decideMigration(
        migrationEnabled,
        hasPreviousHandler,
        previousHandlerId,
        defaultHandlerId,
        defaultIsMySQL,
        legacyMigrated,
        localMigrated,
        hasStoredProfiles
    )

    @Test
    @DisplayName("migration disabled means nothing fires")
    fun `migration disabled means`() {
        assertEquals(
            MigrationDecision(MigrationKind.NONE),
            decide(migrationEnabled = false, previousHandlerId = "yaml", hasStoredProfiles = true)
        )
    }

    @Test
    fun `a first install fires nothing`() {
        assertEquals(
            MigrationDecision(MigrationKind.NONE),
            decide(hasPreviousHandler = false, localMigrated = false)
        )
    }

    @Test
    @DisplayName("a yaml server migrates its whole store into sqlite")
    fun `yaml server migrates whole`() {
        assertEquals(
            MigrationDecision(MigrationKind.DEFAULT_HANDLER, "yaml"),
            decide(previousHandlerId = "yaml", localMigrated = false, hasStoredProfiles = true)
        )
    }

    @Test
    @DisplayName("a changed handler migrates from the previous one")
    fun `changed handler migrates from`() {
        assertEquals(
            MigrationDecision(MigrationKind.DEFAULT_HANDLER, "mysql"),
            decide(previousHandlerId = "mysql", defaultHandlerId = "postgresql")
        )
    }

    @Test
    @DisplayName("an unmigrated legacy mysql database is migrated first")
    fun `unmigrated legacy mysql`() {
        assertEquals(
            MigrationDecision(MigrationKind.LEGACY_MYSQL),
            decide(
                previousHandlerId = "mysql",
                defaultHandlerId = "mysql",
                defaultIsMySQL = true,
                legacyMigrated = false
            )
        )
    }

    @Test
    @DisplayName("a mysql server still migrates the local keys out of data yml")
    fun `mysql server migrates local`() {
        assertEquals(
            MigrationDecision(MigrationKind.LOCAL_HANDLER, "yaml"),
            decide(
                previousHandlerId = "mysql",
                defaultHandlerId = "mysql",
                defaultIsMySQL = true,
                localMigrated = false,
                hasStoredProfiles = true
            )
        )
    }

    @Test
    @DisplayName("an empty data yml needs no local migration")
    fun `empty data yml needs no local`() {
        assertEquals(
            MigrationDecision(MigrationKind.NONE),
            decide(
                previousHandlerId = "mysql",
                defaultHandlerId = "mysql",
                defaultIsMySQL = true,
                localMigrated = false,
                hasStoredProfiles = false
            )
        )
    }

    @Test
    @DisplayName("a completed local migration does not fire again")
    fun `completed local migration does`() {
        assertEquals(
            MigrationDecision(MigrationKind.NONE),
            decide(
                previousHandlerId = "mysql",
                defaultHandlerId = "mysql",
                defaultIsMySQL = true,
                localMigrated = true,
                hasStoredProfiles = true
            )
        )
    }

    @Test
    @DisplayName("a steady state sqlite server fires nothing")
    fun `steady state sqlite server`() {
        assertEquals(MigrationDecision(MigrationKind.NONE), decide(hasStoredProfiles = true))
    }
}
