package wiki.ecohub.ui.display.experiencebar

import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.game.entity.player.profile

/** Remembers the ID each player last gained experience in. */
internal interface LastGainedStore {
    /** The ID [player] last gained experience in, or null if there is none. */
    fun read(player: Player): String?

    /** Save that [player] last gained experience in [id]. */
    fun write(player: Player, id: String)
}

/** Remembers nothing. */
internal object NoLastGainedStore : LastGainedStore {
    override fun read(player: Player): String? = null

    override fun write(player: Player, id: String) = Unit
}

/** Remembers in the player's profile. */
internal class ProfileLastGainedStore(plugin: EcoPlugin) : LastGainedStore {
    private val key = PersistentDataKey(
        plugin.createNamespacedKey("exp_bar_last"),
        PersistentDataKeyType.STRING,
        ""
    )

    override fun read(player: Player): String? = player.profile.read(key).ifEmpty { null }

    override fun write(player: Player, id: String) = player.profile.write(key, id)
}
