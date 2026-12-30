package wiki.ecohub.modules.effectssystem.external.vault

import net.milkbowl.vault.permission.Permission
import org.bukkit.Bukkit
import org.bukkit.event.Listener
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.modules.effectssystem.external.vault.impl.EffectGivePermission
import wiki.ecohub.modules.effectssystem.external.vault.impl.VaultBalancePoller
import wiki.ecohub.provider.RepeatableProviderTask
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.effect.Effect

/**
 * Provides the Vault integration's listeners, effects and repeatable tasks.
 */
class VaultProvider : EffectsSystemProvider {
    override fun getListeners(): Collection<Listener> = listOf(VaultBalancePoller)

    override fun getEffects(): List<Effect<*>> = listOfNotNull(
        Bukkit.getServer().servicesManager.getRegistration(Permission::class.java)?.run { EffectGivePermission(provider) }
    )

    /**
     * Get the balance polling task. It is there even when no economy is, as economies can register with
     * Vault after this loads.
     */
    override fun getRepeatableTasks(): Collection<RepeatableProviderTask> = VaultBalancePoller.getTasks()

    override fun onUnload(plugin: BaseEcoPlugin) {
        VaultBalancePoller.reset()
    }
}
