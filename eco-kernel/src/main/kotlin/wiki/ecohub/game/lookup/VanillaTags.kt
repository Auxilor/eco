package wiki.ecohub.game.lookup

import org.bukkit.Keyed
import org.bukkit.Tag
import kotlin.reflect.KClass

/**
 * Every vanilla tag declared on [Tag] whose values are of [type], keyed by its lowercase field name.
 *
 * Empty tags are left out, as their value type can't be known.
 */
@Suppress("UNCHECKED_CAST")
internal fun <T : Keyed> vanillaTags(type: KClass<T>): Map<String, Tag<T>> =
    Tag::class.java.declaredFields.asSequence()
        .filter { it.type == Tag::class.java }
        .mapNotNull { field -> (field.get(null) as? Tag<*>)?.let { field.name.lowercase() to it } }
        .filter { (_, tag) -> type.isInstance(tag.values.firstOrNull()) }
        .associate { (name, tag) -> name to tag as Tag<T> }
