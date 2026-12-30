package wiki.ecohub.modules.effectssystem.external.levelledmobs

import org.bukkit.event.Listener
import wiki.ecohub.modules.effectssystem.external.levelledmobs.impl.LevelledMobsPlaceholderListener
import wiki.ecohub.provider.ExternalProvider

/**
 * Provides the LevelledMobs integration's listeners.
 */
class LevelledMobsProvider : ExternalProvider {
    override fun getListeners(): Collection<Listener> = listOf(LevelledMobsPlaceholderListener)
}
