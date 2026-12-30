package wiki.ecohub.game.sound

import org.bukkit.Location
import org.bukkit.Sound
import org.bukkit.SoundCategory
import org.bukkit.World
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.keyOf
import wiki.ecohub.game.entity.player.playSoundInCategory
import wiki.ecohub.game.world.playSoundInCategory
import wiki.ecohub.ui.placeholder.PlaceholderContext

/**
 * A playable Bukkit [Sound].
 */
class PlayableSound : AbstractPlayableSound<Sound> {
    /**
     * Create a sound with default volume, enabled true, and category MASTER.
     *
     * @param sound The sound.
     * @param pitch The pitch.
     */
    constructor(
        sound: Sound,
        pitch: Double
    ) : this(sound, pitch, 1.0, true, SoundCategory.MASTER)

    /**
     * Create a sound with a fixed pitch.
     *
     * @param sound    The sound.
     * @param pitch    The pitch.
     * @param volume   The volume.
     * @param enabled  If the sound is enabled.
     * @param category The sound category.
     */
    constructor(
        sound: Sound,
        pitch: Double,
        volume: Double,
        enabled: Boolean,
        category: SoundCategory
    ) : this(sound, pitch, pitch, volume, enabled, category)

    /**
     * Create a sound with a variable pitch.
     *
     * @param sound    The sound.
     * @param minPitch The minimum pitch.
     * @param maxPitch The maximum pitch.
     * @param volume   The volume.
     * @param enabled  If the sound is enabled.
     * @param category The sound category.
     */
    constructor(
        sound: Sound,
        minPitch: Double,
        maxPitch: Double,
        volume: Double,
        enabled: Boolean,
        category: SoundCategory
    ) : super(sound, minPitch, maxPitch, volume, enabled, category)

    override fun doPlayTo(
        player: Player,
        category: SoundCategory,
        volume: Float,
        pitch: Float
    ) {
        player.playSoundInCategory(location = player.location, sound = keyOf(source()).toString(), category = category.name, volume, pitch)
    }

    override fun doPlayAt(
        world: World,
        location: Location,
        category: SoundCategory,
        volume: Float,
        pitch: Float
    ) {
        world.playSoundInCategory(location, sound = keyOf(source()).toString(), category = category.name, volume, pitch)
    }

    /**
     * Config parsing for playable sounds.
     */
    companion object {
        /**
         * Parse a playable sound from config.
         *
         * @param config The config.
         * @return The sound, or null if invalid.
         */
        @JvmStatic
        fun create(config: Config): AbstractPlayableSound<*>? = AbstractPlayableSound.create(config)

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
        ): AbstractPlayableSound<*>? = AbstractPlayableSound.create(config, context)
    }
}
