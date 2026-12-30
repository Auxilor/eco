package wiki.ecohub.modules.effectssystem.internal.effect.item

import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerBucketEmptyEvent
import org.bukkit.event.player.PlayerItemConsumeEvent
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Prevents the specified bucket types from being emptied, refilling them automatically.
 */
object EffectInfiniteBucket : Effect<Set<String>>("infinite_bucket") {
    override val description = "Prevents the specified bucket types from being emptied, refilling them automatically."
    override val categories = setOf("player", "world")

    override val arguments = arguments {
        require(
            listOf("type", "types"),
            "You must specify the bucket type(s) (e.g. type: any, or types: [lava, water, axolotl, etc.])!",
            description = "The bucket type(s) to make infinite. Use 'any' to apply to all bucket types.",
            type = ArgType.STRING_LIST
        )
    }

    private const val OFF_HAND_SLOT = 40

    private val activePlayers = ConcurrentHashMap<UUID, MutableList<Pair<UUID, Set<String>>>>()

    private fun Player.isInfinite(type: String): Boolean {
        val active = activePlayers[this.uniqueId].orEmpty()
        return active.any { (_, types) -> types.isEmpty() || type in types }
    }

    /**
     * Keeps the bucket full after the player empties it. Spigot ignores the item set on the event.
     *
     * @param event The bucket empty event.
     */
    @EventHandler
    fun onBucketEmpty(event: PlayerBucketEmptyEvent) {
        val player = event.player
        if (!player.isInfinite(event.bucket.name)) return

        if (Platform.current.isPaper) {
            event.itemStack = ItemStack(event.bucket)
        } else {
            refillLater(player, event.hand, event.bucket)
        }
    }

    /**
     * Keeps the milk bucket full after the player drinks it.
     *
     * @param event The consume event.
     */
    @EventHandler
    fun onMilkConsume(event: PlayerItemConsumeEvent) {
        val player = event.player
        if (event.item.type != materialOf("minecraft:milk_bucket")) return
        if (!player.isInfinite("MILK_BUCKET")) return

        if (Platform.current.isPaper) {
            event.replacement = ItemStack(materialOf("minecraft:milk_bucket"))
        } else {
            refillLater(player, event.hand, materialOf("minecraft:milk_bucket"))
        }
    }

    private fun refillLater(player: Player, hand: EquipmentSlot, bucket: Material) {
        val inventory = player.inventory
        val slot = if (hand == EquipmentSlot.OFF_HAND) OFF_HAND_SLOT else inventory.heldItemSlot
        plugin.scheduler.onEntity(player).runLater(1) {
            if (player.isOnline && inventory.getItem(slot)?.type == materialOf("minecraft:bucket")) {
                inventory.setItem(slot, ItemStack(bucket))
            }
        }
    }

    override fun makeCompileData(config: Config, context: ViolationContext): Set<String> {
        val types = config.getStrings(pluralPath = "types", singularPath = "type")
        return if (types.size == 1 && types[0].equals("any", ignoreCase = true)) {
            emptySet()
        } else {
            types.map { it.uppercase() + "_BUCKET" }.toSet()
        }
    }

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: Set<String>
    ) {
        val player = dispatcher.get<Player>() ?: return
        activePlayers.getOrPut(player.uniqueId) { CopyOnWriteArrayList() }.add(identifiers.uuid to compileData)
    }

    override fun onDisable(
        dispatcher: Dispatcher<*>,
        identifiers: Identifiers,
        holder: ProvidedHolder
    ) {
        val player = dispatcher.get<Player>() ?: return
        activePlayers[player.uniqueId]?.removeIf { it.first == identifiers.uuid }
    }
}
