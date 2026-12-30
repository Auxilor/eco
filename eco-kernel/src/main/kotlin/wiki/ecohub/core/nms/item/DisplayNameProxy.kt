package wiki.ecohub.core.nms.item

import net.kyori.adventure.text.Component
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player

/**
 * Proxy for client-side entity display names.
 */
interface DisplayNameProxy {
    /**
     * Set the name of an entity as seen by one player only.
     *
     * @param entity The entity.
     * @param player The player who sees the name.
     * @param displayName The name.
     * @param visible If the name is always visible.
     */
    fun setClientsideDisplayName(entity: LivingEntity, player: Player, displayName: Component, visible: Boolean)
}
