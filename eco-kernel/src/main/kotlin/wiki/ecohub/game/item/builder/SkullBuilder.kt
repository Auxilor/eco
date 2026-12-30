package wiki.ecohub.game.item.builder

import wiki.ecohub.game.item.materialOf
import wiki.ecohub.game.item.skullTexture
import java.util.function.Supplier

/**
 * Builder for player heads.
 *
 * @constructor Create a new SkullBuilder.
 */
open class SkullBuilder : AbstractItemStackBuilder<SkullBuilder>(materialOf("minecraft:player_head")) {
    /**
     * Set skull texture.
     *
     * @param texture The texture.
     * @return The builder.
     */
    open fun setSkullTexture(texture: String): SkullBuilder {
        this.getBase().skullTexture = texture

        return this
    }

    /**
     * Set skull texture.
     *
     * @param texture The texture.
     * @return The builder.
     */
    open fun setSkullTexture(texture: Supplier<String>): SkullBuilder = this.setSkullTexture(texture.get())
}
