package wiki.ecohub.internal.spigot.proxy.common

import com.google.gson.JsonParser
import org.bukkit.Bukkit
import org.bukkit.inventory.meta.SkullMeta
import org.bukkit.profile.PlayerProfile
import wiki.ecohub.core.platform.Platform
import java.net.URI
import java.util.Base64
import java.util.UUID

/**
 * The base64 skin texture of this skull, or null if it has none.
 *
 * Uses the player profile's `textures` property on Paper and the owner profile's skin URL on Spigot.
 * Setting null clears the profile.
 */
var SkullMeta.texture: String?
    get() {
        if (!Platform.current.isPaper) {
            val url = this.ownerProfile?.run { textures.skin } ?: return null
            return Base64.getEncoder().encodeToString("""{"textures":{"SKIN":{"url":"$url"}}}""".toByteArray())
        }

        val profile = this.playerProfile ?: return null
        val property = profile.properties.firstOrNull { it.name == "textures" } ?: return null

        return property.value
    }
    set(base64) {
        if (!Platform.current.isPaper) {
            this.ownerProfile = base64?.let { createSpigotProfile(it) }
            return
        }

        if (base64 == null) {
            this.playerProfile = null
            return
        } else {
            this.playerProfile = texturedProfile(base64)
        }
    }

private fun createSpigotProfile(base64: String): PlayerProfile? {
    val url = runCatching {
        JsonParser.parseString(String(Base64.getDecoder().decode(base64))).asJsonObject
            .getAsJsonObject("textures")
            .getAsJsonObject("SKIN")
            .get("url")
            .asString
    }.getOrNull() ?: return null

    return Bukkit.createPlayerProfile(UUID.randomUUID()).apply {
        textures.skin = URI(url).toURL()
    }
}
