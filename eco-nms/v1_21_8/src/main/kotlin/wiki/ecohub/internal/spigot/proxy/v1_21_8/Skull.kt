package wiki.ecohub.internal.spigot.proxy.v1_21_8

import org.bukkit.inventory.meta.SkullMeta
import wiki.ecohub.core.nms.item.SkullProxy
import wiki.ecohub.internal.spigot.proxy.common.texture

/**
 * This version's [SkullProxy], reading and writing the skull's base64 texture.
 */
class Skull : SkullProxy {
    override fun setSkullTexture(
        meta: SkullMeta,
        base64: String
    ) {
        meta.texture = base64
    }

    override fun getSkullTexture(
        meta: SkullMeta
    ): String? = meta.texture
}
