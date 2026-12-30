package wiki.ecohub.game.sound

import org.bukkit.Location
import org.bukkit.Sound
import org.bukkit.SoundCategory
import org.bukkit.World
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.ConfigDeserializer
import wiki.ecohub.game.sound.AbstractPlayableSound.Companion.create
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.math.evaluateExpressionOrNull
import wiki.ecohub.ui.placeholder.PlaceholderContext

/**
 * A sound that can be played at a location or to a player.
 *
 * @param T The type of sound source (e.g. [Sound] or [String] for custom sounds).
 * @constructor Create a new playable sound.
 *
 * The pitch is randomised between `minPitch` and `maxPitch` on each play;
 * pass the same value for both for a fixed pitch.
 *
 * @param source   The sound source.
 * @param minPitch The minimum pitch.
 * @param maxPitch The maximum pitch.
 * @param volume   The volume.
 * @param enabled  Whether the sound is enabled.
 * @param category The sound category.
 */
abstract class AbstractPlayableSound<T : Any> protected constructor(
    /**
     * The sound source.
     */
    private val source: T,
    /**
     * The minimum pitch.
     */
    private val minPitch: Double,
    /**
     * The maximum pitch.
     */
    private val maxPitch: Double,
    /**
     * The volume.
     */
    private val volume: Double,
    /**
     * If the sound is enabled.
     */
    private val enabled: Boolean,
    /**
     * The sound category.
     */
    private val category: SoundCategory
) {
    /**
     * Get the sound source.
     *
     * @return The source.
     */
    fun source(): T = source

    /**
     * Get the minimum pitch.
     *
     * @return The minimum pitch.
     */
    fun minPitch(): Double = minPitch

    /**
     * Get the maximum pitch.
     *
     * @return The maximum pitch.
     */
    fun maxPitch(): Double = maxPitch

    /**
     * Get the volume.
     *
     * @return The volume.
     */
    fun volume(): Double = volume

    /**
     * Whether the sound is enabled.
     *
     * @return If enabled.
     */
    fun enabled(): Boolean = enabled

    /**
     * Get the sound category.
     *
     * @return The category.
     */
    fun category(): SoundCategory = category

    /**
     * Perform the actual play to a player. Called only when [enabled] is true.
     *
     * @param player   The player.
     * @param category The sound category.
     * @param volume   The volume.
     * @param pitch    The pitch (already randomised).
     */
    protected abstract fun doPlayTo(
        player: Player,
        category: SoundCategory,
        volume: Float,
        pitch: Float
    )

    /**
     * Perform the actual play at a world location. Called only when [enabled] is true.
     *
     * @param world    The world.
     * @param location The location.
     * @param category The sound category.
     * @param volume   The volume.
     * @param pitch    The pitch (already randomised).
     */
    protected abstract fun doPlayAt(
        world: World,
        location: Location,
        category: SoundCategory,
        volume: Float,
        pitch: Float
    )

    /**
     * Play the sound to a player if enabled.
     *
     * Does nothing if [enabled] is false.
     *
     * @param player The player.
     */
    fun playTo(player: Player) {
        if (!enabled) return
        val pitch = NumberUtils.randFloat(min = minPitch, max = maxPitch).toFloat()
        doPlayTo(player, category, volume.toFloat(), pitch)
    }

    /**
     * Play the sound at a location if enabled.
     *
     * Does nothing if [enabled] is false, or if the location has no world.
     *
     * @param location The location.
     */
    fun playAt(location: Location) {
        if (!enabled) return
        val world = location.world ?: return
        val pitch = NumberUtils.randFloat(min = minPitch, max = maxPitch).toFloat()
        doPlayAt(world, location, category, volume.toFloat(), pitch)
    }

    /**
     * Config parsing for playable sounds.
     */
    companion object {
        /**
         * The deserializer used to read sounds from configs, evaluating pitch/volume
         * expressions against an empty placeholder context.
         */
        private val DESERIALIZER = ConfigDeserializer<AbstractPlayableSound<*>?> { config ->
            create(config, PlaceholderContext.EMPTY)
        }

        /**
         * Parse a playable sound from config.
         *
         * Reads `sound`, `pitch` (a number, an expression, or a `min..max`
         * range), `volume`, `enabled`, and `category`. If the sound key
         * matches a Bukkit [Sound] a [PlayableSound] is returned, otherwise a
         * [CustomPlayableSound] is returned for the raw key.
         *
         * Pitch/volume expressions are evaluated against an empty placeholder context, so
         * placeholders (e.g. `%eco_points_example%`) won't resolve; use
         * [create] with a [PlaceholderContext] when a context is available.
         *
         * @param config The config.
         * @return The sound, or null if the config has no `sound` key.
         */
        @JvmStatic
        fun create(config: Config): AbstractPlayableSound<*>? = DESERIALIZER.deserialize(config)

        /**
         * Parse a playable sound from config, evaluating pitch/volume expressions against
         * the given placeholder context.
         *
         * @param config  The config.
         * @param context The placeholder context to evaluate pitch/volume expressions against.
         * @return The sound, or null if invalid.
         */
        @JvmStatic
        fun create(
            config: Config,
            context: PlaceholderContext
        ): AbstractPlayableSound<*>? = deserialize(config, context)

        /**
         * Read a number from a config, falling back if it is absent or unparseable.
         *
         * Accepts a plain number, or a string containing a number or a placeholder-free
         * expression.
         *
         * @param config   The config.
         * @param path     The path to read.
         * @param fallback The value to use if the path is absent or invalid.
         * @param context  The context used to evaluate expressions.
         * @return The number.
         */
        internal fun readNumber(
            config: Config,
            path: String,
            fallback: Double,
            context: PlaceholderContext
        ): Double {
            val direct = config.getDoubleOrNull(path)
            if (direct != null) {
                return direct
            }

            val raw = config.getStringOrNull(path)
            if (raw == null || raw.isBlank()) {
                return fallback
            }

            return readRangePart(raw, fallback, context)
        }

        /**
         * Read one part of a range as a number.
         *
         * Tries to parse the string directly, then falls back to evaluating it as an
         * expression, then to the fallback value.
         *
         * @param raw      The raw string.
         * @param fallback The value to use if the string is not a number or a valid expression.
         * @param context  The context used to evaluate expressions.
         * @return The number.
         */
        internal fun readRangePart(
            raw: String,
            fallback: Double,
            context: PlaceholderContext
        ): Double {
            val trimmed = raw.trim()

            return try {
                trimmed.toDouble()
            } catch (ignored: NumberFormatException) {
                evaluateExpressionOrNull(trimmed, context) ?: fallback
            }
        }

        private fun deserialize(
            config: Config,
            context: PlaceholderContext
        ): AbstractPlayableSound<*>? {
            if (!config.has("sound")) return null

            val soundKey = config.getString("sound")
            val sound = SoundUtils.getSound(soundKey)

            val minPitch: Double
            val maxPitch: Double

            val pitchString = config.getStringOrNull("pitch")
            if (pitchString != null && pitchString.contains("..")) {
                val parts = pitchString.split("..", limit = 2)
                if (parts.size == 2) {
                    minPitch = readRangePart(parts[0], 1.0, context)
                    maxPitch = readRangePart(parts[1], 1.0, context)
                } else {
                    minPitch = 1.0
                    maxPitch = 1.0
                }
            } else {
                val pitch = readNumber(config, "pitch", 1.0, context)
                minPitch = pitch
                maxPitch = pitch
            }

            val volume = readNumber(config, "volume", 1.0, context)
            val enabled = config.getBoolOrNull("enabled") != false

            val categoryString = config.getStringOrNull("category")
            val category = if (categoryString == null) {
                SoundCategory.MASTER
            } else {
                try {
                    SoundCategory.valueOf(categoryString.uppercase())
                } catch (_: IllegalArgumentException) {
                    SoundCategory.MASTER
                }
            }

            return if (sound != null) {
                PlayableSound(sound, minPitch, maxPitch, volume, enabled, category)
            } else {
                CustomPlayableSound(soundKey, minPitch, maxPitch, volume, enabled, category)
            }
        }
    }
}
