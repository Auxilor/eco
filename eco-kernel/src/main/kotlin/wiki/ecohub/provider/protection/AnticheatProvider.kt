package wiki.ecohub.provider.protection

import org.bukkit.entity.Player
import org.bukkit.event.Listener
import wiki.ecohub.provider.ServicedProvider

/**
 * Wrapper interface for anticheat providers.
 *
 * Implemented for anticheat plugins such as Spartan and Vulcan, so that eco can
 * temporarily exempt players from anticheat checks while performing movement or combat that
 * would otherwise look like cheating.
 *
 * @see ExternalAnticheatService
 */
interface AnticheatProvider : ServicedProvider<AnticheatProvider> {
    /**
     * Exempt a player from checks.
     *
     * @param player The player to exempt.
     */
    fun exempt(player: Player)

    /**
     * Unexempt a player from checks.
     *
     * @param player The player to unexempt.
     */
    fun unexempt(player: Player)

    override fun getListeners(): Collection<Listener> = listOfNotNull(this as? Listener)

    override val service get() = ExternalAnticheatService
}
