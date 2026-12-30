package wiki.ecohub.modules.effectssystem.internal.effect.economy

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.price.globalPoints
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Permanently increases a global point counter while the holder is active.
 *
 * Reads `type` and `amount`.
 */
object EffectAddGlobalPoints : Effect<NoCompileData>("add_global_points") {
    override val description = "Permanently increases a global point counter while the holder is active."
    override val categories = setOf("economy", "points")

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the type of points!",
            description = "The global point type to add to.",
            type = ArgType.STRING
        )
        require(
            name = "amount",
            message = "You must specify the amount of points!",
            description = "The amount of global points to add. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 10"
        )
    }

    private val tracker = ConcurrentHashMap<UUID, AddedPoint>()

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        val point = config.getString("type")
        val amount = config.getDoubleFromExpression("amount", dispatcher.get())

        tracker[identifiers.uuid] = AddedPoint(
            point, amount
        )

        globalPoints.add(point, amount)
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        val addedPoint = tracker.remove(identifiers.uuid) ?: return

        globalPoints.add(addedPoint.point, -addedPoint.amount)
    }

    private data class AddedPoint(
        val point: String, val amount: Double
    )
}
