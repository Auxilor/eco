package wiki.ecohub.ui.display.experiencebar

import org.bukkit.NamespacedKey
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * The [ExperienceBar] implementation, held by an [ExperienceBarService].
 *
 * @property key The key of the bar.
 * @property plugin The plugin that owns the bar.
 * @property priority The priority.
 * @property provider The provider of the bar.
 * @property registrationOrder The order the bar was registered in, which breaks ties in priority.
 * @param service The service the bar is registered with.
 */
class EcoExperienceBar(
    override val key: NamespacedKey,
    override val plugin: EcoPlugin,
    override val priority: Int,
    val provider: ExperienceBarProvider,
    val registrationOrder: Long,
    private val service: ExperienceBarService
) : ExperienceBar {
    override fun unregister() {
        service.unregister(this)
    }
}
