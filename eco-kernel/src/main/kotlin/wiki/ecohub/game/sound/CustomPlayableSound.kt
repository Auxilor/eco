package wiki.ecohub.game.sound

import org.bukkit.Location
import org.bukkit.SoundCategory
import org.bukkit.World
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.player.playSoundInCategory
import wiki.ecohub.game.world.playSoundInCategory

/**
 * A playable sound identified by a namespaced key string (custom / resource-pack sound).
 *
 * @param soundKey The namespaced sound key.
 * @param minPitch The minimum pitch.
 * @param maxPitch The maximum pitch.
 * @param volume   The volume.
 * @param enabled  If the sound is enabled.
 * @param category The sound category.
 */
class CustomPlayableSound(
    soundKey: String,
    minPitch: Double,
    maxPitch: Double,
    volume: Double,
    enabled: Boolean,
    category: SoundCategory
) : AbstractPlayableSound<String>(soundKey, minPitch, maxPitch, volume, enabled, category) {
    override fun doPlayTo(
        player: Player,
        category: SoundCategory,
        volume: Float,
        pitch: Float
    ) {
        player.playSoundInCategory(location = player.location, sound = source(), category = category.name, volume, pitch)
    }

    override fun doPlayAt(
        world: World,
        location: Location,
        category: SoundCategory,
        volume: Float,
        pitch: Float
    ) {
        world.playSoundInCategory(location, sound = source(), category = category.name, volume, pitch)
    }
}
