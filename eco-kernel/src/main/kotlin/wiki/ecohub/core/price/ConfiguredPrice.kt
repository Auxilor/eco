package wiki.ecohub.core.price

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.ConfigDeserializer
import wiki.ecohub.core.Eco
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.text.StringUtils

/**
 * A price that can be shown to a player.
 */
class ConfiguredPrice private constructor(
    /**
     * The price that this delegates to.
     */
    val price: Price,

    /**
     * The format string.
     */
    private val formatString: String,

    /**
     * The prices this combines, empty if it is a single price.
     */
    private val parts: List<ConfiguredPrice>
) : Price {
    /**
     * Create a new Configured Price.
     *
     * @param price        The price.
     * @param formatString The format string, where `%value%` and
     *                     `%value_commas%` are replaced with the formatted value.
     */
    constructor(
        price: Price,
        formatString: String
    ) : this(price, formatString, emptyList())

    /**
     * Create a configured price that charges several prices together.
     *
     * @param parts The prices, at least one.
     */
    private constructor(parts: List<ConfiguredPrice>) : this(PriceCombined(parts), "", parts.toList())

    override fun canAfford(
        player: Player,
        multiplier: Double
    ): Boolean = this.price.canAfford(player, multiplier)

    override fun pay(
        player: Player,
        multiplier: Double
    ) {
        this.price.pay(player, multiplier)
    }

    override fun giveTo(
        player: Player,
        multiplier: Double
    ) {
        this.price.giveTo(player, multiplier)
    }

    override fun getValue(
        player: Player,
        multiplier: Double
    ): Double = this.price.getValue(player, multiplier)

    override fun getMultiplier(player: Player): Double = this.price.getMultiplier(player)

    override fun setMultiplier(
        player: Player,
        multiplier: Double
    ) {
        this.price.setMultiplier(player, multiplier)
    }

    override fun getIdentifier(): String = this.price.getIdentifier()

    /**
     * Get the display string for a player.
     *
     * @param player The player.
     * @return The display string.
     */
    fun getDisplay(player: Player): String = this.getDisplay(player, 1.0)

    /**
     * Get the display string for a player.
     *
     * @param player     The player.
     * @param multiplier The multiplier.
     * @return The display string.
     */
    fun getDisplay(
        player: Player,
        multiplier: Double
    ): String {
        if (parts.isNotEmpty()) {
            return parts.joinToString(", ") { it.getDisplay(player, multiplier) }
        }

        val value = this.price.getValue(player, multiplier)

        return StringUtils.format(
            formatString
                .replace(oldValue = "%value%", newValue = NumberUtils.format(value))
                .replace(oldValue = "%value_commas%", newValue = NumberUtils.formatWithCommas(value)),
            player,
            StringUtils.FormatOption.WITH_PLACEHOLDERS
        )
    }

    /**
     * The deserializer for [ConfiguredPrice].
     */
    private class Deserializer : ConfigDeserializer<ConfiguredPrice> {
        override fun deserialize(config: Config): ConfiguredPrice? {
            if (config.has("prices")) {
                val prices = config.getSubsections("prices")
                    .mapNotNull { this.deserialize(it) }

                return if (prices.isEmpty()) null else combine(prices)
            }

            if (!(config.has("value") && config.has("type"))) {
                return null
            }

            val langConfig = Eco.get().getEcoPlugin().langYml
                .getSubsections("price-display")
                .firstOrNull { it.getString("type").equals(config.getString("type"), ignoreCase = true) }
                ?.getString("display")

            val formatString = if (langConfig != null) {
                langConfig
            } else if (config.has("display")) {
                config.getString("display")
            } else {
                return null
            }

            val price = Prices.create(
                expression = config.getString("value"),
                priceName = config.getString("type"),
                context = PlaceholderContext.from(config)
            )

            return ConfiguredPrice(price, formatString)
        }
    }

    /**
     * Static members of [ConfiguredPrice].
     */
    companion object {
        /**
         * The deserializer.
         */
        private val DESERIALIZER: ConfigDeserializer<ConfiguredPrice> = Deserializer()

        /**
         * Free.
         */
        @JvmField
        val FREE = ConfiguredPrice(
            PriceFree(),
            "Free"
        )

        /**
         * Combine several prices into one that charges all of them together.
         *
         * The display joins the display of each price with a comma.
         *
         * @param prices The prices, at least one.
         * @return The combined price.
         */
        @JvmStatic
        fun combine(prices: List<ConfiguredPrice>): ConfiguredPrice {
            if (prices.size == 1) {
                return prices.first()
            }

            return ConfiguredPrice(prices)
        }

        /**
         * Parse a configured price from config.
         *
         * @param config The config.
         * @return The price, or null if it's invalid.
         */
        @JvmStatic
        fun create(config: Config): ConfiguredPrice? = DESERIALIZER.deserialize(config)

        /**
         * Parse a configured price from config.
         *
         * @param config The config.
         * @return The price, or free if invalid.
         */
        @JvmStatic
        fun createOrFree(config: Config): ConfiguredPrice = create(config) ?: FREE
    }
}
