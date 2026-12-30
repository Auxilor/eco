@file:Suppress("DEPRECATION", "removal")

package wiki.ecohub.game.item

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.Tag
import org.bukkit.block.data.BlockData
import java.util.concurrent.ConcurrentHashMap

/**
 * The namespaced key of this material, such as `minecraft:stone`.
 */
val Material.keyString: String
    get() = key.toString()

/**
 * The key without its namespace, such as `stone`.
 */
val Material.keyPath: String
    get() = keyString.substringAfter(':')

/**
 * If this is water or lava.
 */
val Material.isLiquid: Boolean
    get() = this == Material.WATER || this == Material.LAVA

/**
 * New block data for this material, or null if it is not a block.
 */
fun Material.createBlockDataOrNull(): BlockData? = if (isBlock) createBlockData() else null

/**
 * If this material is in the vanilla block or item tag [tag], such as `minecraft:logs`.
 */
fun Material.isTagged(tag: String): Boolean {
    val key = NamespacedKey.fromString(tag.lowercase()) ?: return false
    return Bukkit.getTag(Tag.REGISTRY_BLOCKS, key, Material::class.java)?.isTagged(this) == true
        || Bukkit.getTag(Tag.REGISTRY_ITEMS, key, Material::class.java)?.isTagged(this) == true
}

/**
 * The material with [key], such as `minecraft:stone`, or null if there is none.
 */
fun materialOrNull(key: String): Material? = Material.matchMaterial(key)

/**
 * The material with [key], such as `minecraft:stone`.
 *
 * @throws IllegalArgumentException If there is no material with [key].
 */
fun materialOf(key: String): Material =
    requireNotNull(materialOrNull(key)) { "Unknown material: $key" }

/**
 * Every non-legacy material.
 */
fun nonLegacyMaterials(): List<Material> = Material.entries.filterNot { it.isLegacy }

/**
 * Non-legacy materials matching a filter, looked up by friendly name: the key path such as `oak_log`,
 * plus `oaklog`, `oak_logs` and `oaklogs` where no other material claims them.
 *
 * The names are built on first use, so creating one does not touch the material registry.
 *
 * @param filter The materials to include, or every material if omitted.
 */
class FriendlyMaterials(filter: (Material) -> Boolean = { true }) {
    private val names: Map<String, Material> by lazy {
        val names: MutableMap<String, Material> = ConcurrentHashMap()

        for (material in nonLegacyMaterials().filter(filter)) {
            val name = material.keyPath.lowercase()
            val oneWord = name.replace(oldValue = "_", newValue = "")
            names[name] = material
            names.putIfAbsent(oneWord, material)
            names.putIfAbsent(name + "s", material)
            names.putIfAbsent(oneWord + "s", material)
        }

        names
    }

    /**
     * The material [token] names in any case, ignoring a leading `*`, or null if there is none or it is air.
     */
    operator fun get(token: String): Material? =
        names[token.removePrefix("*").lowercase()]?.takeUnless { it.isAir }
}

/**
 * The materials in the vanilla block tag [key], such as `minecraft:buttons`, or empty if there is no such tag.
 */
fun blockTagMaterials(key: String): Set<Material> {
    val namespacedKey = NamespacedKey.fromString(key.lowercase()) ?: return emptySet()
    val tag = Bukkit.getTag(Tag.REGISTRY_BLOCKS, namespacedKey, Material::class.java) ?: return emptySet()
    return tag.values.toSet()
}
