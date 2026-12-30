package wiki.ecohub.game.item.lookup

import org.bukkit.NamespacedKey

/**
 * A custom item tag.
 *
 * @constructor Create a new custom item tag.
 * @param key The key.
 */
abstract class CustomItemTag(
    /**
     * The key.
     */
    private val key: NamespacedKey
) : ItemTag {
    override fun getIdentifier(): String = key.toString()
}
