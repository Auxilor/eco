@file:JvmName("SkullUtilsExtensions")

package wiki.ecohub.game.item.builder

import org.bukkit.inventory.meta.SkullMeta
import wiki.ecohub.core.Eco

/**
 * Utilities / API methods for player heads.
 */
object SkullUtils {
    /**
     * Set the texture of a skull from base64.
     *
     * The meta is modified in place; it must still be applied back to the item afterwards.
     *
     * @param meta   The meta to modify.
     * @param base64 The base64 encoded texture value.
     */
    @JvmStatic
    fun setSkullTexture(
        meta: SkullMeta,
        base64: String
    ) {
        Eco.get().setSkullTexture(meta, base64)
    }

    /**
     * Get the texture of a skull - in base64.
     *
     * @param meta The meta to read from.
     * @return The base64 encoded texture value, or null if the skull has no texture.
     */
    @JvmStatic
    fun getSkullTexture(meta: SkullMeta): String? = Eco.get().getSkullTexture(meta)
}
