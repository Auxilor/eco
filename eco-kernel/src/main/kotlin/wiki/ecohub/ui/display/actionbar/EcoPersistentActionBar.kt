package wiki.ecohub.ui.display.actionbar

import org.bukkit.NamespacedKey
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * A persistent action bar registered with a [PersistentActionBarService].
 *
 * @param key The key of the bar.
 * @param plugin The plugin that owns the bar.
 * @param priority The priority.
 * @property provider The provider of the bar.
 * @property registrationOrder The order the bar was registered in, used to break priority ties.
 * @param service The service the bar is registered with.
 */
class EcoPersistentActionBar(
    private val key: NamespacedKey,
    private val plugin: EcoPlugin,
    private val priority: Int,
    val provider: ActionBarProvider,
    val registrationOrder: Long,
    private val service: PersistentActionBarService
) : PersistentActionBar {
    override fun getKey() = key

    override fun getPlugin() = plugin

    override fun getPriority() = priority

    override fun unregister() {
        service.unregister(this)
    }
}
