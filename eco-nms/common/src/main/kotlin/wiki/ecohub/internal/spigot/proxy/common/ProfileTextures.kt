package wiki.ecohub.internal.spigot.proxy.common

import com.destroystokyo.paper.profile.PlayerProfile
import com.destroystokyo.paper.profile.ProfileProperty
import io.papermc.paper.datacomponent.item.ResolvableProfile

/**
 * A Paper profile carrying [base64] as its skin texture.
 */
fun texturedProfile(base64: String): PlayerProfile = ResolvableProfile.resolvableProfile()
    .addProperty(ProfileProperty("textures", base64))
    .build()
    .resolve()
    .get()
