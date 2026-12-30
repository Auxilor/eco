package wiki.ecohub.game.lookup

import org.bukkit.block.Block
import org.bukkit.entity.Entity
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.block.Blocks
import wiki.ecohub.game.block.lookup.EmptyTestableBlock
import wiki.ecohub.game.block.matches
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.lookup.EmptyTestableEntity
import wiki.ecohub.game.entity.matches
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.CustomItemTag
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.matches
import wiki.ecohub.game.block.lookup.CustomBlockTag as EcoCustomBlockTag
import wiki.ecohub.game.entity.lookup.CustomEntityTag as EcoCustomEntityTag

/**
 * An item tag defined in tags.yml, matching any item in its `items` list.
 *
 * Reads `id` and `items`.
 *
 * @param config The tag config.
 * @param plugin The plugin the tag id is namespaced under.
 */
class CustomTag(
    config: Config,
    plugin: EcoPlugin
): CustomItemTag(plugin.createNamespacedKey(config.getString("id"))) {
    private val items = config.getStrings("items")
        .map { Items.lookup(it) }
        .filterNot { it is EmptyTestableItem }

    override fun matches(p0: ItemStack): Boolean = items.matches(p0)

    override fun getExampleItem(): ItemStack? = items.firstOrNull()?.getItem()
}

/**
 * A block tag defined in tags.yml, matching any block in its `blocks` list.
 *
 * Reads `id` and `blocks`.
 *
 * @param config The tag config.
 * @param plugin The plugin the tag id is namespaced under.
 */
class CustomBlockTag(
    config: Config,
    plugin: EcoPlugin
) : EcoCustomBlockTag(plugin.createNamespacedKey(config.getString("id"))) {
    private val blocks = config.getStrings("blocks")
        .map { Blocks.lookup(it) }
        .filterNot { it is EmptyTestableBlock }

    override fun matches(block: Block): Boolean = blocks.matches(block)
}

/**
 * An entity tag defined in tags.yml, matching any entity in its `entities` list.
 *
 * Reads `id` and `entities`.
 *
 * @param config The tag config.
 * @param plugin The plugin the tag id is namespaced under.
 */
class CustomEntityTag(
    config: Config,
    plugin: EcoPlugin
) : EcoCustomEntityTag(plugin.createNamespacedKey(config.getString("id"))) {
    private val entities = config.getStrings("entities")
        .map { Entities.lookup(it) }
        .filterNot { it is EmptyTestableEntity }

    override fun matches(entity: Entity): Boolean = entities.matches(entity)
}
