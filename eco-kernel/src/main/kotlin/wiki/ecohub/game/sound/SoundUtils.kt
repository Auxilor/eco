package wiki.ecohub.game.sound

import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.Sound

/**
 * Utilities / API methods for sounds.
 */
object SoundUtils {
    /**
     * Get a sound in a version-compatible way.
     *
     * The name is first looked up in [Registry.SOUNDS] as a [NamespacedKey], using the
     * `minecraft` namespace if the name does not contain a colon. If that fails, the name is
     * looked up as a legacy [Sound] enum constant by reflection, which lets old constant
     * names such as `ENTITY_ITEM_BREAK` keep working. A name that is empty or is not a valid
     * key, such as the `sound: ""` of a disabled sound, has no sound.
     *
     * Implementation notes:
     * - `Registry.SOUNDS.get(key)?.let { return it }`: First try from registry (preferred)
     * - `return try`: Next try using reflection (for legacy enum names)
     *
     * @param name The name of the sound, case-insensitive, optionally namespaced.
     * @return The sound, or null if not found.
     */
    @JvmStatic
    fun getSound(name: String): Sound? {
        val key = name.takeIf { it.isNotEmpty() }?.let { NamespacedKey.fromString(it.lowercase()) }

        if (key != null) {
            Registry.SOUNDS.get(key)?.let { return it }
        }

        return try {
            Sound::class.java.getDeclaredField(name.uppercase()).get(null) as Sound
        } catch (_: ReflectiveOperationException) {
            null
        }
    }
}
