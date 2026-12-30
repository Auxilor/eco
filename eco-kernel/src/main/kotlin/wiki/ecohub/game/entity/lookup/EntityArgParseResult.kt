package wiki.ecohub.game.entity.lookup

import org.bukkit.entity.Entity
import java.util.function.Consumer
import java.util.function.Predicate

/**
 * The result of an arg parse.
 *
 * @property test     The test for the entity.
 * @property modifier The modifier to apply to the entity.
 * @see EntityArgParser
 */
data class EntityArgParseResult(
    val test: Predicate<Entity>,
    val modifier: Consumer<Entity>
)
