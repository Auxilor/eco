package wiki.ecohub.rules.holder

import wiki.ecohub.config.Config

/**
 * The `refresh` settings from `config.yml`.
 */
internal class HolderSettings(
    /** `refresh.cooldown`: the least time, in milliseconds, between re-asks of a dispatcher's providers. */
    val cooldown: Long,
    /** `refresh.inventory-click.timeout`: the least time, in milliseconds, between applied inventory clicks. */
    val inventoryClickTimeout: Long,
    /** `refresh.repair-interval`: the ticks between repairs of permanent effects. */
    val repairInterval: Int,
    /** `refresh.reload-interval`: the ticks between blind reloads of permanent effects. */
    val reloadInterval: Int,
    /** `refresh.max-new-states-per-tick`: how many new non-player states are admitted each tick. */
    val maxNewStatesPerTick: Int,
    /** `refresh.entities.enabled`: if entities other than players are tracked. */
    val entitiesEnabled: Boolean,
    /** `refresh.players.skip-afk-players`: if AFK players are skipped by periodic passes. */
    val skipAFKPlayers: Boolean
) {
    /**
     * Creates the settings.
     */
    companion object {
        /** The settings used until the config is read, and in place of invalid values. */
        val DEFAULT = HolderSettings(
            cooldown = 0,
            inventoryClickTimeout = 500,
            repairInterval = 20,
            reloadInterval = 600,
            maxNewStatesPerTick = 50,
            entitiesEnabled = true,
            skipAFKPlayers = true
        )

        /** Reads the settings from [config]. */
        fun read(config: Config): HolderSettings = HolderSettings(
            cooldown = config.getInt("refresh.cooldown").toLong().coerceAtLeast(0),
            inventoryClickTimeout = config.getInt("refresh.inventory-click.timeout").toLong().coerceAtLeast(0),
            repairInterval = config.getInt("refresh.repair-interval").takeIf { it > 0 } ?: DEFAULT.repairInterval,
            reloadInterval = config.getInt("refresh.reload-interval").takeIf { it > 0 } ?: DEFAULT.reloadInterval,
            maxNewStatesPerTick = config.getInt("refresh.max-new-states-per-tick").takeIf { it > 0 } ?: DEFAULT.maxNewStatesPerTick,
            entitiesEnabled = config.getBool("refresh.entities.enabled"),
            skipAFKPlayers = config.getBool("refresh.players.skip-afk-players")
        )
    }
}
