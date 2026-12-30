package wiki.ecohub.modules.effectssystem.internal.trigger.placeholder

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import wiki.ecohub.core.platform.getPluginMetadata
import wiki.ecohub.core.platform.removePluginMetadata
import wiki.ecohub.core.platform.setPluginMetadata
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.game.entity.getAttributeValue
import wiki.ecohub.modules.effectssystem.internal.trigger.combat.TriggerBowAttack
import wiki.ecohub.modules.effectssystem.internal.trigger.combat.TriggerMeleeAttack
import wiki.ecohub.modules.effectssystem.internal.trigger.combat.TriggerTridentAttack
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerDispatchEvent
import wiki.ecohub.rules.trigger.placeholder.TriggerPlaceholder
import java.util.UUID

/**
 * Placeholder `%hits%`: how many times in a row the player has hit the victim.
 *
 * The count restarts at 1 when a hit lands on a victim at full health.
 */
object TriggerPlaceholderHits : TriggerPlaceholder("hits") {
    private const val HITS_META_KEY = "libreforge_tracked_hits"

    override fun createPlaceholders(data: TriggerData): Collection<NamedValue> {
        val victim = data.victim ?: return emptyList()
        val player = data.player ?: return emptyList()

        return listOf(
            NamedValue(
                "hits",
                victim.getHits(player)
            )
        )
    }

    /**
     * Counts a hit by the player on the victim whenever `melee_attack`, `bow_attack` or
     * `trident_attack` is dispatched.
     *
     * @param event The event.
     */
    @EventHandler
    fun trackHits(event: TriggerDispatchEvent) {
        if (event.trigger.trigger !in listOf(
                TriggerMeleeAttack,
                TriggerBowAttack,
                TriggerTridentAttack
            )
        ) {
            return
        }

        val player = event.trigger.data.player ?: return
        val entity = event.trigger.data.victim ?: return

        @Suppress("UNCHECKED_CAST")
        val map = entity.getPluginMetadata(HITS_META_KEY) as? MutableMap<UUID, Int> ?: mutableMapOf()
        val hits = entity.getHits(player)
        if (entity.health >= entity.getAttributeValue("minecraft:max_health") ?: 0.0) {
            map[player.uniqueId] = 1
        } else {
            map[player.uniqueId] = hits + 1
        }

        entity.removePluginMetadata(HITS_META_KEY)
        entity.setPluginMetadata(HITS_META_KEY, map)
    }

    private fun LivingEntity.getHits(player: Player): Int {
        @Suppress("UNCHECKED_CAST")
        val map = this.getPluginMetadata(HITS_META_KEY) as? MutableMap<UUID, Int> ?: mutableMapOf()
        return map[player.uniqueId] ?: 0
    }
}
