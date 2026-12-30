package wiki.ecohub.modules.progression.item

import wiki.ecohub.modules.progression.level.LevelTypes
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.itemData
import wiki.ecohub.game.item.points
import wiki.ecohub.ui.placeholder.PlaceholderContext

private const val PERCENT = 100

/**
 * `%item_points_<point>%`: the held item's points of a type.
 *
 * @param plugin The plugin that owns the placeholder.
 */
class ItemPointsPlaceholder(plugin: EcoPlugin) : ItemPointPlaceholder(plugin, "points") {
    override fun getValue(context: PlaceholderContext, type: String): Double? {
        val item = context.itemStack ?: return null
        return item.points[type]
    }
}

/**
 * `%item_level_<type>%`: the held item's level of a level type.
 *
 * @param plugin The plugin that owns the placeholder.
 */
class ItemLevelPlaceholder(plugin: EcoPlugin) : ItemPointPlaceholder(plugin, "level") {
    override fun getValue(context: PlaceholderContext, type: String): Double? {
        val item = context.itemStack ?: return null
        return item.levels[LevelTypes[type]].level.toDouble()
    }
}

/**
 * `%item_xp_required_<type>%`: the XP the held item needs to reach its next level of a level type.
 *
 * @param plugin The plugin that owns the placeholder.
 */
class ItemXPRequiredPlaceholder(plugin: EcoPlugin) : ItemPointPlaceholder(plugin, "xp_required") {
    override fun getValue(context: PlaceholderContext, type: String): Double? {
        val item = context.itemStack ?: return null
        val level = LevelTypes[type] ?: return null

        return level.getXPRequired(item.levels[level].level)
    }
}

/**
 * `%item_xp_<type>%`: the held item's XP towards its next level of a level type.
 *
 * @param plugin The plugin that owns the placeholder.
 */
class ItemXPPlaceholder(plugin: EcoPlugin) : ItemPointPlaceholder(plugin, "xp") {
    override fun getValue(context: PlaceholderContext, type: String): Double? {
        val item = context.itemStack ?: return null
        return item.levels[LevelTypes[type]].xp
    }
}

/**
 * `%item_progress_<type>%`: the held item's progress to its next level of a level type, as a percentage.
 *
 * @param plugin The plugin that owns the placeholder.
 */
class ItemProgressPlaceholder(plugin: EcoPlugin) : ItemPointPlaceholder(plugin, "progress") {
    override fun getValue(context: PlaceholderContext, type: String): Double? {
        val item = context.itemStack ?: return null
        val level = LevelTypes[type] ?: return null

        return item.levels[level].xp / level.getXPRequired(item.levels[level].level) * PERCENT
    }
}

/**
 * `%item_data_<key>%`: a value from the held item's item data.
 *
 * @param plugin The plugin that owns the placeholder.
 */
class ItemDataPlaceholder(plugin: EcoPlugin) : ItemPointPlaceholder(plugin, "data") {
    override fun getValue(context: PlaceholderContext, type: String): String? {
        val item = context.itemStack ?: return null
        return item.itemData[type]
    }
}
