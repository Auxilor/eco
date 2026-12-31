@file:JvmName("PlaceholderContextExtensions")

package wiki.ecohub.ui.placeholder

import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.math.MathContext
import java.util.Objects

/**
 * Represents a context to translate placeholders in.
 *
 * Create a new PlaceholderContext with the given parameters.
 *
 * @property player            The player, or null for no player.
 * @property itemStack         The ItemStack, or null for no item.
 * @param injectableContext The injectable context, or null for an empty injectable context.
 * @property additionalPlayers The additional players.
 * @param offlinePlayer The player when they may be offline, or null to use [player].
 */
open class PlaceholderContext(
    /**
     * The player, or null if the context has no player.
     */
    val player: Player?,
    /**
     * The ItemStack, or null if the context has no item.
     */
    val itemStack: ItemStack?,
    injectableContext: PlaceholderInjectable?,
    /**
     * The additional players.
     */
    val additionalPlayers: Collection<AdditionalPlayer>,
    offlinePlayer: OfflinePlayer?
) {
    /**
     * The player, online or not, or null if the context has no player.
     *
     * Set without [player] when the context is for a player who is offline.
     */
    val offlinePlayer: OfflinePlayer? = player ?: offlinePlayer

    /**
     * The [PlaceholderInjectable] context.
     */
    val injectableContext: PlaceholderInjectable = injectableContext ?: EMPTY_INJECTABLE

    /**
     * Create a PlaceholderContext for an online player, or for no player.
     *
     * @param player            The player, or null for no player.
     * @param itemStack         The ItemStack, or null for no item.
     * @param injectableContext The injectable context, or null for an empty injectable context.
     * @param additionalPlayers The additional players.
     */
    constructor(
        player: Player?,
        itemStack: ItemStack?,
        injectableContext: PlaceholderInjectable?,
        additionalPlayers: Collection<AdditionalPlayer>
    ) : this(player, itemStack, injectableContext, additionalPlayers, null)

    /**
     * Create an empty PlaceholderContext.
     */
    constructor() : this(null, null, null, emptyList())

    /**
     * Create a PlaceholderContext for a player.
     *
     * @param player The player, or null for no player.
     */
    constructor(player: Player?) : this(player, null, null, emptyList())

    /**
     * Convert to a [MathContext].
     *
     * @return The math context.
     */
    @Deprecated("MathContext is deprecated, use PlaceholderContext instead.")
    @Suppress("DEPRECATION")
    fun toMathContext(): MathContext = MathContext(this.injectableContext, this.player, this.additionalPlayers)

    /**
     * Copy this context with a different player.
     *
     * @param player The player, or null for no player.
     * @return The new context.
     */
    open fun copyWithPlayer(player: Player?): PlaceholderContext {
        return PlaceholderContext(
            player,
            this.itemStack,
            this.injectableContext,
            this.additionalPlayers
        )
    }

    /**
     * Copy this context with a different item.
     *
     * @param itemStack The ItemStack, or null for no item.
     * @return The new context.
     */
    open fun copyWithItem(itemStack: ItemStack?): PlaceholderContext {
        return PlaceholderContext(
            this.player,
            itemStack,
            this.injectableContext,
            this.additionalPlayers,
            this.offlinePlayer
        )
    }

    /**
     * Copy this context with an extra injectable context, merged with the existing one.
     *
     * @param injectableContext The injectable context to add.
     * @return The new context.
     */
    open fun withInjectableContext(injectableContext: PlaceholderInjectable): PlaceholderContext {
        return PlaceholderContext(
            this.player,
            this.itemStack,
            MergedInjectableContext(baseContext = this.injectableContext, additionalContext = injectableContext),
            this.additionalPlayers,
            this.offlinePlayer
        )
    }

    override fun toString(): String {
        return "PlaceholderContext{" +
                "player=" + player +
                ", itemStack=" + itemStack +
                ", injectableContext=" + injectableContext +
                ", additionalPlayers=" + additionalPlayers +
                ", offlinePlayer=" + offlinePlayer +
                '}'
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        if (other !is PlaceholderContext) {
            return false
        }

        return this.player == other.player
                && this.itemStack == other.itemStack
                && this.injectableContext == other.injectableContext
                && this.additionalPlayers == other.additionalPlayers
                && this.offlinePlayer == other.offlinePlayer
    }

    override fun hashCode(): Int = Objects.hash(
        this.player,
        this.itemStack,
        this.injectableContext,
        this.additionalPlayers,
        this.offlinePlayer
    )

    /**
     * Static members of [PlaceholderContext].
     */
    companion object {
        /**
         * An empty injectable, used when no injectable context is provided.
         */
        private val EMPTY_INJECTABLE: PlaceholderInjectable = object : PlaceholderInjectable {
            override fun addInjectablePlaceholder(placeholders: Iterable<InjectablePlaceholder>) = Unit

            override fun clearInjectedPlaceholders() = Unit

            override fun getPlaceholderInjections(): List<InjectablePlaceholder> = emptyList()
        }

        /**
         * An empty context.
         */
        @JvmField
        val EMPTY = PlaceholderContext(
            null,
            null,
            null,
            emptyList()
        )

        /**
         * Create a PlaceholderContext for a player who is offline.
         *
         * @param player The player.
         * @return The context, with only [PlaceholderContext.offlinePlayer] set.
         */
        @JvmStatic
        fun ofOffline(player: OfflinePlayer): PlaceholderContext {
            return PlaceholderContext(
                null,
                null,
                null,
                emptyList(),
                player
            )
        }

        /**
         * Create a PlaceholderContext from a [PlaceholderInjectable] context.
         *
         * @param injectableContext The injectable context.
         * @return The context.
         */
        @JvmStatic
        fun from(injectableContext: PlaceholderInjectable): PlaceholderContext {
            return PlaceholderContext(
                null,
                null,
                injectableContext,
                emptyList()
            )
        }
    }
}

/**
 * Create a new [PlaceholderContext], with every argument optional.
 *
 * @param player The player, or null for no player.
 * @param item The item, or null for no item.
 * @param injectable The injectable context, or null for an empty one.
 * @param additionalPlayers The additional players, defaulting to none.
 * @return The context.
 * @see PlaceholderContext
 */
@JvmOverloads
fun placeholderContext(
    player: Player? = null,
    item: ItemStack? = null,
    injectable: PlaceholderInjectable? = null,
    additionalPlayers: Collection<AdditionalPlayer> = emptyList()
): PlaceholderContext = PlaceholderContext(player, item, injectable, additionalPlayers)

/**
 * Create a copy of the receiver context, overriding any of its components.
 *
 * @param player The player, defaulting to the receiver's player.
 * @param item The item, defaulting to the receiver's item.
 * @param injectable The injectable context, defaulting to the receiver's injectable context.
 * @param additionalPlayers The additional players, defaulting to the receiver's additional players.
 * @return The copied context.
 * @see PlaceholderContext
 */
fun PlaceholderContext.copy(
    player: Player? = this.player,
    item: ItemStack? = this.itemStack,
    injectable: PlaceholderInjectable? = this.injectableContext,
    additionalPlayers: Collection<AdditionalPlayer> = this.additionalPlayers
): PlaceholderContext = PlaceholderContext(
    player,
    item,
    injectable,
    additionalPlayers,
    this.offlinePlayer.takeIf { player == this.player }
)
