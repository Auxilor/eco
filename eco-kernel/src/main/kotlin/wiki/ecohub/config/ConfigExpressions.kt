package wiki.ecohub.config

import org.bukkit.entity.Player
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.ui.placeholder.AdditionalPlayer
import wiki.ecohub.ui.placeholder.PlaceholderContext
import java.math.BigDecimal

/**
 * Reads exact decimals, and numbers written as expressions, from a config.
 */
interface ConfigExpressions : ConfigStructure, ConfigNumbers, ConfigStrings {
    /**
     * Get an integer value via a mathematical expression.
     *
     * The expression is evaluated as a decimal and then truncated towards zero.
     *
     * @param path The key to fetch the value from.
     * @return The computed value, or 0 if not found or invalid.
     */
    fun getIntFromExpression(path: String): Int = getIntFromExpression(path, PlaceholderContext.from(this))

    /**
     * Get an integer value via a mathematical expression.
     *
     * The expression is evaluated as a decimal and then truncated towards zero.
     *
     * @param path   The key to fetch the value from.
     * @param player The player to evaluate placeholders with respect to, or null for no player.
     * @return The computed value, or 0 if not found or invalid.
     */
    fun getIntFromExpression(
        path: String,
        player: Player?
    ): Int = getDoubleFromExpression(path, player).toInt()

    /**
     * Get an integer value via a mathematical expression.
     *
     * The expression is evaluated as a decimal and then truncated towards zero.
     *
     * @param path              The key to fetch the value from.
     * @param player            The player to evaluate placeholders with respect to, or null for no player.
     * @param additionalPlayers The additional players to evaluate placeholders with respect to.
     * @return The computed value, or 0 if not found or invalid.
     */
    fun getIntFromExpression(
        path: String,
        player: Player?,
        additionalPlayers: Collection<@JvmSuppressWildcards AdditionalPlayer>
    ): Int = getDoubleFromExpression(path, player, additionalPlayers).toInt()

    /**
     * Get an integer value via a mathematical expression.
     *
     * The expression is evaluated as a decimal and then truncated towards zero.
     *
     * @param path    The key to fetch the value from.
     * @param context The placeholder context.
     * @return The computed value, or 0 if not found or invalid.
     */
    fun getIntFromExpression(
        path: String,
        context: PlaceholderContext
    ): Int = getDoubleFromExpression(path, context).toInt()

    /**
     * Get a decimal value via a mathematical expression.
     *
     * @param path The key to fetch the value from.
     * @return The computed value, or 0 if not found or invalid.
     */
    fun getDoubleFromExpression(path: String): Double = getDoubleFromExpression(path, PlaceholderContext.from(this))

    /**
     * Get a decimal value via a mathematical expression.
     *
     * @param path   The key to fetch the value from.
     * @param player The player to evaluate placeholders with respect to, or null for no player.
     * @return The computed value, or 0 if not found or invalid.
     */
    fun getDoubleFromExpression(
        path: String,
        player: Player?
    ): Double = getDoubleFromExpression(path, player, emptyList())

    /**
     * Get a decimal value via a mathematical expression.
     *
     * @param path              The key to fetch the value from.
     * @param player            The player to evaluate placeholders with respect to, or null for no player.
     * @param additionalPlayers The additional players to evaluate placeholders with respect to.
     * @return The computed value, or 0 if not found or invalid.
     */
    fun getDoubleFromExpression(
        path: String,
        player: Player?,
        additionalPlayers: Collection<@JvmSuppressWildcards AdditionalPlayer>
    ): Double {
        return getDoubleFromExpression(
            path, PlaceholderContext(
                player,
                null,
                this,
                additionalPlayers
            )
        )
    }

    /**
     * Get a decimal value via a mathematical expression.
     *
     * If the path holds a plain number, that number is returned directly; otherwise the
     * string at the path is evaluated as an expression, with this config injected into
     * the placeholder context.
     *
     * @param path    The key to fetch the value from.
     * @param context The placeholder context.
     * @return The computed value, or 0 if not found or invalid.
     */
    fun getDoubleFromExpression(
        path: String,
        context: PlaceholderContext
    ): Double {
        return this.getDoubleOrNull(path)
            ?: NumberUtils.evaluateExpression(this.getString(path), context.withInjectableContext(this))
    }

    /**
     * Get a big decimal from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or [BigDecimal.ZERO] if not found.
     * @throws NumberFormatException If the value at the path is not a valid decimal.
     */
    fun getBigDecimal(path: String): BigDecimal = getBigDecimalOrNull(path) ?: BigDecimal.ZERO

    /**
     * Get a big decimal from config.
     *
     * The value is read as a string and parsed, so any value that is readable as a
     * decimal string is supported.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or null if not found.
     * @throws NumberFormatException If the value at the path is not a valid decimal.
     */
    fun getBigDecimalOrNull(path: String): BigDecimal? {
        return if (this.has(path)) {
            this.getString(path).toBigDecimal()
        } else {
            null
        }
    }
}
