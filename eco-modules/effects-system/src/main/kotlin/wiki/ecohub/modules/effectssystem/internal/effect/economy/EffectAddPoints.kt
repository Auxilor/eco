package wiki.ecohub.modules.effectssystem.internal.effect.economy

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.player.points
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Permanently increases a player's point counter while the holder is active.
 *
 * Reads `type` and `amount`.
 */
object EffectAddPoints : Effect<NoCompileData>("add_points") {
    override val description = "Permanently increases a player's point counter while the holder is active."
    override val categories = setOf("economy", "points")

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the type of points!",
            description = "The player point type to add to.",
            type = ArgType.STRING
        )
        require(
            name = "amount",
            message = "You must specify the amount of points!",
            description = "The amount of points to add. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 5"
        )
    }

    private val tracker = ConcurrentHashMap<UUID, ConcurrentHashMap<UUID, AddedPoint>>()

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        val player = dispatcher.get<Player>() ?: return

        val point = config.getString("type")
        val amount = config.getDoubleFromExpression("amount", player)

        tracker.getOrPut(player.uniqueId) { ConcurrentHashMap() }[identifiers.uuid] = AddedPoint(
            point,
            amount
        )

        player.points.add(point, amount)
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        val player = dispatcher.get<Player>() ?: return

        val addedPoint = tracker[player.uniqueId]?.remove(identifiers.uuid) ?: return

        player.points.add(addedPoint.point, -addedPoint.amount)
    }

    private data class AddedPoint(
        val point: String,
        val amount: Double
    )
}
