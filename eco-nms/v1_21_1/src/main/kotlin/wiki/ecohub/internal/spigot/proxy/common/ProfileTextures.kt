package wiki.ecohub.internal.spigot.proxy.common

import com.destroystokyo.paper.profile.PlayerProfile
import com.destroystokyo.paper.profile.ProfileProperty
import org.bukkit.Bukkit
import java.util.UUID

/**
 * A Paper profile carrying [base64] as its skin texture.
 *
 * 1.21.1 copy: there is no ResolvableProfile on this version.
 */
fun texturedProfile(base64: String): PlayerProfile = Bukkit.createProfile(UUID.randomUUID()).apply {
    setProperty(ProfileProperty("textures", base64))
}
