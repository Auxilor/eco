package wiki.ecohub.modules.effectssystem.external.rosestacker

import org.bukkit.event.Listener
import wiki.ecohub.modules.effectssystem.external.rosestacker.impl.RoseStackerBreedListener
import wiki.ecohub.modules.effectssystem.external.rosestacker.impl.RoseStackerPlaceholderListener
import wiki.ecohub.modules.effectssystem.external.rosestacker.impl.RoseStackerStackedDeathListener
import wiki.ecohub.provider.ExternalProvider

/**
 * Provides the RoseStacker integration's listeners.
 */
class RoseStackerProvider : ExternalProvider {
    override fun getListeners(): Collection<Listener> = listOf(RoseStackerBreedListener, RoseStackerStackedDeathListener, RoseStackerPlaceholderListener)
}
