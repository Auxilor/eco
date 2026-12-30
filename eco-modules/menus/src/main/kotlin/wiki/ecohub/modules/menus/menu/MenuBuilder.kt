package wiki.ecohub.modules.menus.menu

import java.util.function.Consumer

/**
 * Builder to create menus.
 */
interface MenuBuilder : MenuPagesBuilder {
    /**
     * Set the menu title.
     *
     * @param title The title.
     * @return The builder.
     */
    fun setTitle(title: String): MenuBuilder

    /**
     * Get the menu title.
     *
     * @return The title, or an empty string if none has been set.
     */
    fun getTitle(): String = ""

    /**
     * Run function to modify the builder.
     *
     * @param modifier The modifier.
     * @return The builder.
     */
    fun modifyWith(modifier: Consumer<MenuBuilder>): MenuBuilder

    /**
     * Add an action to run on an event.
     *
     * @param action The action.
     * @return The builder.
     */
    fun onEvent(action: MenuEventHandler<*>): MenuBuilder = this

    /**
     * Allow the player to change their held item.
     *
     * @return The builder.
     */
    fun allowChangingHeldItem(): MenuBuilder = this

    /**
     * Add an action to run on build.
     *
     * @param action The action.
     * @return The builder.
     */
    fun onBuild(action: Consumer<Menu>): MenuBuilder = this

    /**
     * Build the menu.
     *
     * @return The menu.
     */
    fun build(): Menu
}
