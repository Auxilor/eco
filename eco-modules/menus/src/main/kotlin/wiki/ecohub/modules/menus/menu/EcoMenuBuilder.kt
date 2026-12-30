package wiki.ecohub.modules.menus.menu

import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.component.GUIComponent
import wiki.ecohub.ui.text.StringUtils
import java.util.Collections
import java.util.function.BiConsumer
import java.util.function.Consumer

/**
 * The default [MenuBuilder], building an [EcoMenu].
 *
 * @param rows The number of rows.
 * @param columns The number of columns.
 */
class EcoMenuBuilder(
    private val rows: Int,
    private val columns: Int
) : MenuBuilder {
    private var title = "Menu"
    private val components: MutableMap<Int, MutableMap<GUIPosition, MutableList<GUIComponent>>> = Collections.synchronizedMap(mutableMapOf())
    private val onClose: MutableList<CloseHandler> = Collections.synchronizedList(ArrayList())
    private val onOpen: MutableList<OpenHandler> = Collections.synchronizedList(ArrayList())
    private val onRender: MutableList<(Player, Menu) -> Unit> = Collections.synchronizedList(ArrayList())
    private val menuEventHandlers: MutableList<MenuEventHandler<*>> = Collections.synchronizedList(ArrayList())
    private val onBuild: MutableList<(Menu) -> Unit> = Collections.synchronizedList(ArrayList())
    private var allowsChangingHeldItem = false

    override fun getRows() = rows
    override fun getColumns() = columns

    override fun setTitle(title: String): MenuBuilder {
        this.title = StringUtils.format(title)
        return this
    }

    override fun getTitle(): String = title

    override fun addComponent(layer: Int, row: Int, column: Int, component: GUIComponent): MenuBuilder {
        require(row in 1..rows) { "Invalid row number!" }
        require(column in 1..columns) { "Invalid column number!" }

        val maxRows = 1 + rows - row
        val maxColumns = 10 - column

        component.init(maxRows, maxColumns)

        require(column + component.getColumns() - 1 <= columns) { "Component is too large to be placed here!" }
        require(row + component.getRows() - 1 <= rows) { "Component is too large to be placed here!" }

        val guiPosition = GUIPosition(row, column)
        components.computeIfAbsent(layer) { mutableMapOf() }
            .computeIfAbsent(guiPosition) { mutableListOf() } += component

        return this
    }

    override fun modifyWith(modifier: Consumer<MenuBuilder>): MenuBuilder {
        modifier.accept(this)
        return this
    }

    override fun onClose(action: CloseHandler): MenuBuilder {
        onClose += action
        return this
    }

    override fun onOpen(action: OpenHandler): MenuBuilder {
        onOpen += action
        return this
    }

    override fun onRender(action: BiConsumer<Player, Menu>): MenuBuilder {
        onRender += { a, b -> action.accept(a, b) }
        return this
    }

    override fun onEvent(action: MenuEventHandler<*>): MenuBuilder {
        menuEventHandlers += action
        return this
    }

    override fun onBuild(action: Consumer<Menu>): MenuBuilder {
        onBuild += { action.accept(it) }
        return this
    }

    override fun allowChangingHeldItem(): MenuBuilder {
        allowsChangingHeldItem = true
        return this
    }

    override fun build(): Menu {
        val layeredComponents = LayeredComponents()

        for ((layer, layerComponents) in components.entries.sortedBy { it.key }) {
            for (row in 1..rows) {
                for (column in 1..columns) {
                    for (component in componentsAt(layerComponents, row, column)) {
                        layeredComponents.addOffsetComponent(layer, GUIPosition(row, column), component)
                    }
                }
            }
        }

        val menu = EcoMenu(
            rows,
            columns,
            layeredComponents,
            title,
            onClose,
            onRender,
            onOpen,
            menuEventHandlers,
            allowsChangingHeldItem
        )

        onBuild.forEach { it(menu) }

        return menu
    }

    private fun componentsAt(
        layerComponents: Map<GUIPosition, List<GUIComponent>>,
        row: Int,
        column: Int
    ): List<OffsetComponent> = layerComponents.flatMap { (anchor, availableComponents) ->
        val rowOffset = 1 + row - anchor.row
        val columnOffset = 1 + column - anchor.column

        availableComponents
            .filter { rowOffset in 1..it.getRows() && columnOffset in 1..it.getColumns() }
            .map { OffsetComponent(it, rowOffset, columnOffset) }
    }
}
