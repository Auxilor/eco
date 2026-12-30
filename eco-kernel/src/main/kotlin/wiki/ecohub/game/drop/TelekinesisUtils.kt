package wiki.ecohub.game.drop

import org.bukkit.entity.Player
import wiki.ecohub.game.drop.TelekinesisUtils.testPlayer
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Function

/**
 * Utilities / API methods for telekinesis.
 *
 * Telekinesis means that all drops and xp go straight to a player's inventory
 * rather than dropping on the ground.
 */
object TelekinesisUtils {
    /**
     * Set of tests that return if the player is telekinetic.
     */
    private val TESTS: MutableSet<Function<Player, Boolean>> = ConcurrentHashMap.newKeySet()

    /**
     * Register a new test to check against.
     *
     * Registered tests are never removed, and are all consulted by [testPlayer].
     *
     * @param test The test to register, where the boolean output is if the player is telekinetic.
     */
    @JvmStatic
    fun registerTest(test: Function<Player, Boolean>) {
        TESTS.add(test)
    }

    /**
     * Test the player for telekinesis.
     *
     * If any test returns true, so does this.
     *
     * @param player The player to test.
     * @return If the player is telekinetic.
     */
    @JvmStatic
    fun testPlayer(player: Player): Boolean = TESTS.any { it.apply(player) }
}
