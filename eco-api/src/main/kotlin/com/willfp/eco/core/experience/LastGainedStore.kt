package com.willfp.eco.core.experience

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.data.keys.PersistentDataKey
import com.willfp.eco.core.data.keys.PersistentDataKeyType
import com.willfp.eco.core.data.profile
import org.bukkit.entity.Player

internal interface LastGainedStore {
    fun read(player: Player): String?

    fun write(player: Player, id: String)
}

internal object NoLastGainedStore : LastGainedStore {
    override fun read(player: Player): String? = null

    override fun write(player: Player, id: String) = Unit
}

internal class ProfileLastGainedStore(plugin: EcoPlugin) : LastGainedStore {
    private val key = PersistentDataKey(
        plugin.createNamespacedKey("exp_bar_last"),
        PersistentDataKeyType.STRING,
        ""
    )

    override fun read(player: Player): String? = player.profile.read(key).ifEmpty { null }

    override fun write(player: Player, id: String) = player.profile.write(key, id)
}
