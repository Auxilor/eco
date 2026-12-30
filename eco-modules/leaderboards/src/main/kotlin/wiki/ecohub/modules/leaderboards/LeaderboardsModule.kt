package wiki.ecohub.modules.leaderboards

import wiki.ecohub.core.Eco
import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboards

/**
 * Leaderboards and playerbase tallies, ranked from every player's saved profile data.
 *
 * Values written on this server reach the caches on the tick they are committed, so the
 * periodic sweep of the data handler only picks up writes made elsewhere. Nothing is ranked
 * while profiles are still being carried out of data.yml; the caches load as soon as that ends
 * rather than waiting for the next sweep, as a server with sweeps turned off would otherwise rank
 * nobody until it restarted.
 *
 * @param context The context, given by the [wiki.ecohub.core.extension.ExtensionManager].
 */
class LeaderboardsModule(context: ExtensionContext) : Extension(context) {
    override fun handleEnable() {
        val service = Leaderboards.service

        Eco.get().addProfileWriteListener(service::onValueWritten)
        service.isPaused = { Eco.get().isMigratingProfiles() }
        Eco.get().onProfileMigrationComplete { service.start() }

        service.start()
    }

    /**
     * Restarted rather than left alone, so a changed refresh-interval, or a leaderboards section
     * just turned on or off, takes effect without a restart.
     */
    override fun handleReload() {
        Leaderboards.service.start()
    }

    override fun handleDisable() {
        Leaderboards.service.shutdown()
    }
}
