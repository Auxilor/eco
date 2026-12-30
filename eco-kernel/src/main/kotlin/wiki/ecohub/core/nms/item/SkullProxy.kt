package wiki.ecohub.core.nms.item

import org.bukkit.inventory.meta.SkullMeta

/**
 * Proxy for skull textures.
 */
interface SkullProxy {
    /**
     * Set the texture of a skull.
     *
     * @param meta The skull meta.
     * @param base64 The base64 texture.
     */
    fun setSkullTexture(
        meta: SkullMeta,
        base64: String
    )

    /**
     * Get the texture of a skull.
     *
     * @param meta The skull meta.
     * @return The base64 texture, or null if it has none.
     */
    fun getSkullTexture(
        meta: SkullMeta
    ): String?
}
