package wiki.ecohub.game.entity.lookup

import org.bukkit.NamespacedKey

/**
 * A custom entity tag.
 *
 * @param key The key.
 */
abstract class CustomEntityTag(
    private val key: NamespacedKey
) : EntityTag {
    override fun getIdentifier(): String = key.toString()
}
