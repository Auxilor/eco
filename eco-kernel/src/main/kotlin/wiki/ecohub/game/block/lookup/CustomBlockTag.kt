package wiki.ecohub.game.block.lookup

import org.bukkit.NamespacedKey

/**
 * A custom block tag.
 *
 * @param key The key.
 */
abstract class CustomBlockTag(
    /**
     * The key.
     */
    private val key: NamespacedKey
) : BlockTag {
    override fun getIdentifier(): String = key.toString()
}
