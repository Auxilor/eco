package wiki.ecohub.game.particle

import org.bukkit.Location
import org.bukkit.entity.Player

/**
 * A particle that can be spawned.
 */
interface SpawnableParticle {
    /**
     * Spawn the particle at a location.
     *
     * @param location The location.
     * @param amount   The amount to spawn.
     */
    fun spawn(
        location: Location,
        amount: Int
    )

    /**
     * Spawn the particle at a location.
     *
     * @param location The location.
     */
    fun spawn(location: Location) {
        spawn(location, 1)
    }

    /**
     * Spawn the particle at a location, visible only to a single player.
     *
     * Implementations that do not override this spawn the particle for everyone, so
     * a particle written against an older version of eco still spawns rather than
     * silently doing nothing.
     *
     * @param player   The player to spawn the particle for.
     * @param location The location.
     * @param amount   The amount to spawn.
     */
    fun spawnTo(
        player: Player,
        location: Location,
        amount: Int
    ) {
        spawn(location, amount)
    }

    /**
     * Spawn the particle at a location, visible only to a single player.
     *
     * @param player   The player to spawn the particle for.
     * @param location The location.
     */
    fun spawnTo(
        player: Player,
        location: Location
    ) {
        spawnTo(player, location, 1)
    }

    /**
     * Spawn the particle at a location, visible only to the given players.
     *
     * @param players  The players to spawn the particle for.
     * @param location The location.
     * @param amount   The amount to spawn.
     */
    fun spawnTo(
        players: Collection<Player>,
        location: Location,
        amount: Int
    ) {
        for (player in players) {
            spawnTo(player, location, amount)
        }
    }

    /**
     * Spawn the particle at a location, visible only to the given players.
     *
     * @param players  The players to spawn the particle for.
     * @param location The location.
     */
    fun spawnTo(
        players: Collection<Player>,
        location: Location
    ) {
        spawnTo(players, location, 1)
    }
}
