package wiki.ecohub.modules.progression

import wiki.ecohub.core.command.EcoSubcommands
import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext
import wiki.ecohub.core.extension.ExtensionManager
import wiki.ecohub.modules.progression.command.itemLevelCommand
import wiki.ecohub.modules.progression.item.ItemDataPlaceholder
import wiki.ecohub.modules.progression.item.ItemLevelPlaceholder
import wiki.ecohub.modules.progression.item.ItemPointsPlaceholder
import wiki.ecohub.modules.progression.item.ItemProgressPlaceholder
import wiki.ecohub.modules.progression.item.ItemXPPlaceholder
import wiki.ecohub.modules.progression.item.ItemXPRequiredPlaceholder
import wiki.ecohub.modules.progression.level.LevelTypeCategory

/**
 * Level types, item levels, and the placeholders built on them, bundled as a module.
 *
 * The item level trigger, conditions and effects live in the effects-system module, marked as
 * needing this one, so they register only when it runs.
 *
 * @param context The context, given by the [ExtensionManager].
 */
class ProgressionModule(context: ExtensionContext) : Extension(context) {
    /**
     * Implementation notes:
     * - `EcoSubcommands.add { itemLevelCommand() }`: `/ecocore` is built when eco enables, after this.
     */
    override fun handleLoad() {
        EcoSubcommands.add { itemLevelCommand() }

        LevelTypeCategory.copyConfigs(plugin)
        LevelTypeCategory.reload(plugin)
    }

    /**
     * Implementation notes:
     * - `ItemXPRequiredPlaceholder(plugin).register()`: Before the xp placeholder, as it also
     *   matches the pattern of "xp".
     */
    override fun handleEnable() {
        ItemPointsPlaceholder(plugin).register()
        ItemLevelPlaceholder(plugin).register()
        ItemXPRequiredPlaceholder(plugin).register()
        ItemXPPlaceholder(plugin).register()
        ItemProgressPlaceholder(plugin).register()
        ItemDataPlaceholder(plugin).register()
    }

    override fun handleReload() {
        LevelTypeCategory.reload(plugin)
    }
}
