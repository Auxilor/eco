package wiki.ecohub.modules.progression.menu

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.item.editItemMeta
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.helper.addPageChanger
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.LevelComponent
import wiki.ecohub.modules.menus.component.LevelState
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.menu.MenuLayer
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.helper.setMask

private const val SLOTS = "level-gui.progression-slots"

private const val MAX_STACK = 99

/**
 * A paged menu of a levelled thing's levels, laid out by the `level-gui` section of [config]:
 * its rows and mask, the level [component], previous and next page buttons, a back button
 * in the previous page slot of the first page, a close button and custom slots.
 *
 * @param config The plugin's config.yml.
 * @param title The title, already formatted.
 * @param component Shows the levels.
 * @param pageChangeSoundPath Where in [config] the page change sound is.
 * @param defaultPage The page the menu opens on, or null for the first.
 * @param back Run when the back button is clicked.
 * @return The menu.
 */
fun levelMenu(
    config: Config,
    title: String,
    component: LevelComponent,
    pageChangeSoundPath: String = "$SLOTS.page-change-sound",
    defaultPage: ((Player) -> Int)? = null,
    back: (Player) -> Unit
): Menu {
    val pageChangeSound = PlayableSound.create(config.getSubsection(pageChangeSoundPath))

    return menu(config.getGUIRows("level-gui")) {
        setTitle(title)
        maxPages(component.pages)

        if (defaultPage != null) {
            defaultPage { defaultPage(it) }
        }

        setMask(config, "level-gui")

        addComponent(1, 1, component)

        addComponent(
            ConfigButton(
                config.getSubsection("$SLOTS.prev-page"),
                defaultItem = "arrow",
                layer = MenuLayer.LOWER
            ) { player, _, _, _ -> back(player) }
        )

        addPageChanger(config, "$SLOTS.prev-page", PageChanger.Direction.BACKWARDS, pageChangeSound)
        addPageChanger(config, "$SLOTS.next-page", PageChanger.Direction.FORWARDS, pageChangeSound)

        addComponent(closeButton(config.getSubsection("$SLOTS.close")))

        addCustomSlots(config, "level-gui")
    }
}

/**
 * Shows each level as the item set for its state under `level-gui.progression-slots` in
 * [config], such as `unlocked` or `in-progress`: its `item`, its `name` with `%level%`,
 * `%level_numeral%` and [placeholder], and its `lore`, or its `max-level-lore` once the player
 * is at [maxLevel] if that is set. With `level-as-amount`, a level's item stacks to its level,
 * up to 99.
 *
 * @param config The plugin's config.yml.
 * @property maxLevel The highest level.
 * @param placeholder A placeholder, without percent signs, naming what is levelled, to its name.
 * @param levelOf The player's level.
 * @param lore Fills in the lore lines for the player and level.
 */
class ConfiguredLevelComponent(
    private val config: Config,
    override val maxLevel: Int,
    private val placeholder: Pair<String, String>,
    private val levelOf: (Player) -> Int,
    private val lore: (lines: List<String>, player: Player, level: Int) -> List<String>
) : LevelComponent() {
    override val pattern: List<String> = config.getStrings("$SLOTS.pattern")

    override fun getLevelItem(player: Player, menu: Menu, level: Int, levelState: LevelState): ItemStack {
        val path = "$SLOTS.${levelState.name.lowercase().replace(oldValue = "_", newValue = "-")}"
        val loreKey = if (levelOf(player) >= maxLevel && config.has("$path.max-level-lore")) "max-level-lore" else "lore"

        val item = ItemStackBuilder(Items.lookup(config.getString("$path.item")))
            .setDisplayName(
                config.getFormattedString("$path.name")
                    .replace(oldValue = "%${placeholder.first}%", newValue = placeholder.second)
                    .replace(oldValue = "%level%", newValue = level.toString())
                    .replace(oldValue = "%level_numeral%", newValue = NumberUtils.toNumeral(level))
            )
            .addLoreLines(lore(config.getFormattedStrings("$path.$loreKey"), player, level))
            .build()

        if (config.getBool("$SLOTS.level-as-amount")) {
            item.editItemMeta<ItemMeta> { it.setMaxStackSize(MAX_STACK) }
            item.amount = level.coerceIn(minimumValue = 1, maximumValue = MAX_STACK)
        }

        return item
    }

    override fun getLevelState(player: Player, level: Int): LevelState = LevelState.from(level, levelOf(player))
}
