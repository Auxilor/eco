package wiki.ecohub.math

import org.bukkit.entity.Player
import wiki.ecohub.ui.placeholder.AdditionalPlayer
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderInjectable
import java.util.Objects

/**
 * Represents a context to parse math in.
 *
 * @param injectableContext The [PlaceholderInjectable] parse context.
 * @param player            The player, or null if there is no player.
 * @param additionalPlayers The additional players.
 */
@Suppress("DeprecatedIsStillUsed")
@Deprecated("Use PlaceholderContext instead.")
open class MathContext(
    /**
     * The PlaceholderInjectable parse context.
     */
    private val injectableContext: PlaceholderInjectable,
    /**
     * The player.
     */
    private val player: Player?,
    /**
     * The additional players.
     */
    private val additionalPlayers: Collection<AdditionalPlayer>
) {
    /**
     * Returns the PlaceholderInjectable parse context.
     *
     * Duplicate method because MathContext used to be a record.
     *
     * @return The injectable context.
     */
    @Deprecated("Use getInjectableContext() instead.")
    fun injectableContext(): PlaceholderInjectable = injectableContext

    /**
     * Returns the PlaceholderInjectable parse context.
     *
     * @return The injectable context.
     */
    fun getInjectableContext(): PlaceholderInjectable = injectableContext

    /**
     * Returns the player.
     *
     * Duplicate method because MathContext used to be a record.
     *
     * @return The player, or null if there is no player.
     */
    @Deprecated("Use getPlayer() instead.")
    fun player(): Player? = player

    /**
     * Returns the player.
     *
     * @return The player, or null if there is no player.
     */
    fun getPlayer(): Player? = player

    /**
     * Returns the additional players.
     *
     * Duplicate method because MathContext used to be a record.
     *
     * @return The additional players.
     */
    @Deprecated("Use getAdditionalPlayers() instead.")
    fun additionalPlayers(): Collection<AdditionalPlayer> = additionalPlayers

    /**
     * Returns the additional players.
     *
     * @return The additional players.
     */
    fun getAdditionalPlayers(): Collection<AdditionalPlayer> = additionalPlayers

    /**
     * Convert to a [PlaceholderContext], carrying over the player, injectable context,
     * and additional players.
     *
     * @return The PlaceholderContext.
     */
    fun toPlaceholderContext(): PlaceholderContext {
        return PlaceholderContext(
            player = this.player,
            itemStack = null,
            injectableContext = this.injectableContext,
            additionalPlayers = this.additionalPlayers
        )
    }

    override fun toString(): String {
        return "MathContext{" +
            "injectableContext=" + injectableContext +
            ", player=" + player +
            ", additionalPlayers=" + additionalPlayers +
            '}'
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        if (other !is MathContext) {
            return false
        }

        return injectableContext == other.injectableContext &&
            player == other.player &&
            additionalPlayers == other.additionalPlayers
    }

    override fun hashCode(): Int = Objects.hash(injectableContext, player, additionalPlayers)

    /**
     * Holds the factory functions.
     */
    companion object {
        /**
         * Create a MathContext from a [PlaceholderInjectable] parse context, with no player
         * and no additional players.
         *
         * @param injectableContext The [PlaceholderInjectable] parse context.
         * @return The MathContext.
         */
        @JvmStatic
        fun from(injectableContext: PlaceholderInjectable): MathContext {
            return MathContext(
                injectableContext,
                null,
                emptyList()
            )
        }

        /**
         * Copy a MathContext with a different player, keeping its injectable context and
         * additional players.
         *
         * @param context The context to copy.
         * @param player  The player, or null for no player.
         * @return The new MathContext.
         */
        @JvmStatic
        fun copyWithPlayer(
            context: MathContext,
            player: Player?
        ): MathContext {
            return MathContext(
                context.injectableContext,
                player,
                context.additionalPlayers
            )
        }
    }
}
