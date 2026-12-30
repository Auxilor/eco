package wiki.ecohub.modules.effectssystem.internal.effect.drop

import org.bukkit.Location
import org.bukkit.entity.Entity
import org.bukkit.entity.Item
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getOrNull
import wiki.ecohub.core.plugin
import wiki.ecohub.core.scheduler.EcoTask
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import java.util.concurrent.ConcurrentHashMap

private const val MIN_PULL_DISTANCE_SQUARED = 1e-6

/**
 * Pulls nearby dropped items toward the holder while active, optionally restricted to specific item
 * types.
 *
 * Reads `radius`, `items`, `exclude_items` and `pull_strength`.
 */
object EffectItemMagnet : Effect<EffectItemMagnet.ItemMagnetFilter>("item_magnet") {
    override val description = "Pulls nearby dropped items toward the holder while active, optionally restricted to specific item types."
    override val categories = setOf("inventory", "movement")

    override val arguments = arguments {
        require(
            name = "radius",
            message = "You must specify the radius!",
            description = "The radius within which dropped items will be pulled, in blocks. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "5 + %level% * 0.5"
        )
        optional(
            "items",
            description = "A whitelist of item types to attract. If empty, all items are attracted.",
            type = ArgType.ITEM_LIST,
            default = "[]"
        )
        optional(
            "exclude_items",
            description = "A blacklist of item types to never attract, checked after the whitelist.",
            type = ArgType.ITEM_LIST,
            default = "[]"
        )
        optional(
            "pull_strength",
            description = "How strongly items are pulled per tick. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "0.3",
            example = "0.1 + %level% * 0.02"
        )
    }

    private val tasks = ConcurrentHashMap<Identifiers, EcoTask>()

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: ItemMagnetFilter
    ) {
        val radius = config.getDoubleFromExpression("radius", dispatcher.get())
        val pullStrength = config.getOrNull("pull_strength") { getDoubleFromExpression(it, dispatcher.get()) } ?: 0.3

        val context = dispatcher.get<Entity>()?.let { plugin.scheduler.onEntity(it) }
            ?: dispatcher.location?.let { plugin.scheduler.atLocation(it) }
            ?: plugin.scheduler.global()

        tasks[identifiers] = context.runTimer(runnable = { _ ->
            dispatcher.location?.let { pullItems(it, radius, pullStrength, compileData) }
        }, delay = 0L, repeat = 1L)
    }

    private fun pullItems(location: Location, radius: Double, pullStrength: Double, filter: ItemMagnetFilter) {
        val world = location.world ?: return

        if (!location.isReachable(radius)) {
            return
        }

        for (item in world.getNearbyEntities(location, radius, radius, radius).filterIsInstance<Item>()) {
            val pull = location.toVector().subtract(item.location.toVector())

            if (filter.allows(item.itemStack) && pull.lengthSquared() >= MIN_PULL_DISTANCE_SQUARED) {
                item.velocity = item.velocity.add(pull.normalize().multiply(pullStrength))
            }
        }
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        tasks.remove(identifiers)?.cancel()
    }

    override fun makeCompileData(config: Config, context: ViolationContext): ItemMagnetFilter {
        return ItemMagnetFilter(
            whitelist = config.getStrings("items").map { Items.lookup(it) },
            blacklist = config.getStrings("exclude_items").map { Items.lookup(it) }
        )
    }

    /**
     * Compile data for item magnet.
     *
     * @property whitelist The items to pull. Empty means all items.
     * @property blacklist The items never to pull.
     */
    data class ItemMagnetFilter(
        val whitelist: List<TestableItem>,
        val blacklist: List<TestableItem>
    ) {
        /**
         * Check if an item may be pulled.
         *
         * @param stack The item.
         * @return If the item may be pulled.
         */
        fun allows(stack: ItemStack): Boolean =
            (whitelist.isEmpty() || whitelist.any { it.matches(stack) }) && blacklist.none { it.matches(stack) }
    }
}
