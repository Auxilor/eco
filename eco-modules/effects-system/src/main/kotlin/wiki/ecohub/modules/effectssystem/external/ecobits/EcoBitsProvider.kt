package wiki.ecohub.modules.effectssystem.external.ecobits

import org.bukkit.event.Listener
import wiki.ecohub.modules.effectssystem.external.ecobits.impl.EcoBitsCurrencyGainListener
import wiki.ecohub.provider.ExternalProvider

/**
 * Provides the EcoBits integration's listeners.
 */
class EcoBitsProvider : ExternalProvider {
    override fun getListeners(): Collection<Listener> = listOf(EcoBitsCurrencyGainListener)
}
