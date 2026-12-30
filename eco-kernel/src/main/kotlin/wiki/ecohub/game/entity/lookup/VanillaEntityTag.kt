package wiki.ecohub.game.entity.lookup

import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.Tag
import org.bukkit.entity.Entity
import org.bukkit.entity.EntityType
import wiki.ecohub.game.entity.typeKey

/**
 * A vanilla entity tag.
 *
 * @param identifier The identifier.
 * @param tag        The tag.
 */
class VanillaEntityTag(
    private val identifier: String,
    private val tag: Tag<EntityType>
) : EntityTag {
    /**
     * Get the tag.
     *
     * @return The tag.
     */
    fun getTag(): Tag<EntityType> = tag

    override fun getIdentifier(): String = identifier

    override fun matches(entity: Entity): Boolean {
        val type = NamespacedKey.fromString(entity.typeKey)?.let(Registry.ENTITY_TYPE::get) ?: return false
        return tag.isTagged(type)
    }
}
