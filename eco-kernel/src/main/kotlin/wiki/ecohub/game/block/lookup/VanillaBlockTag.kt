package wiki.ecohub.game.block.lookup

import org.bukkit.Material
import org.bukkit.Tag
import org.bukkit.block.Block

/**
 * A vanilla block tag.
 *
 * @param identifier The identifier.
 * @property tag        The tag.
 */
class VanillaBlockTag(
    /**
     * The identifier.
     */
    private val identifier: String,

    /**
     * The tag.
     */
    val tag: Tag<Material>
) : BlockTag {
    override fun getIdentifier(): String = identifier

    override fun matches(block: Block): Boolean = tag.isTagged(block.type)
}
