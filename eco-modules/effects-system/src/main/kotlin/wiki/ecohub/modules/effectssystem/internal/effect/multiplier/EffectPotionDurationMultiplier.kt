package wiki.ecohub.modules.effectssystem.internal.effect.multiplier

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.PotionSplashEvent
import org.bukkit.event.inventory.BrewEvent
import org.bukkit.event.player.PlayerItemConsumeEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.PotionMeta
import org.bukkit.persistence.PersistentDataType
import org.bukkit.potion.PotionEffect
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiplierEffect

/**
 * Multiplies the duration of potion effects brewed or consumed by the player.
 *
 * Reads `multiplier`.
 */
object EffectPotionDurationMultiplier : MultiplierEffect("potion_duration_multiplier") {
    private var PotionMeta.multiplier: Double
        get() = this.persistentDataContainer.getOrDefault(
            namespacedKeyOf(namespace = "libreforge", key = "duration_multiplier"),
            PersistentDataType.DOUBLE,
            1.0
        )
        set(value) {
            this.persistentDataContainer.set(
                namespacedKeyOf(namespace = "libreforge", key = "duration_multiplier"),
                PersistentDataType.DOUBLE,
                value
            )
        }

    override val description = "Multiplies the duration of potion effects brewed or consumed by the player."
    override val categories = setOf("potion", "player")
    /**
     * Implementation notes:
     * - `potionType.potionEffects.isEmpty()`: Skip potions with no effects (e.g., water, awkward, mundane, thick)
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: BrewEvent) {
        val player = event.contents.viewers.filterIsInstance<Player>().firstOrNull() ?: return

        val multiplier = getMultiplier(player.toDispatcher())

        plugin.scheduler.atLocation(event.block.location).run {
            for (slot in 0..2) {
                event.contents.getItem(slot)?.let { storeMultiplier(it, multiplier) }
            }
        }
    }

    private fun storeMultiplier(item: ItemStack, multiplier: Double) {
        val meta = item.itemMeta as? PotionMeta ?: return
        val potionType = meta.basePotionType ?: return

        if (potionType.potionEffects.isEmpty()) {
            return
        }

        if (multiplier != 1.0) {
            meta.multiplier = multiplier
        }

        item.itemMeta = meta
    }

    /**
     * Applies the stored duration multiplier of a drunk potion to the effects it gives.
     *
     * @param event The consume event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handlePotionDelta(event: PlayerItemConsumeEvent) {
        val player = event.player
        val item = event.item
        val meta = item.itemMeta

        if (meta !is PotionMeta) {
            return
        }

        val multiplier = meta.multiplier
        if (multiplier == 1.0) {
            return
        }

        val type = meta.basePotionType ?: return
        val effects = type.potionEffects

        if (effects.isEmpty()) {
            return
        }

        for (effect in effects) {
            val newDuration = (effect.duration * multiplier).toInt()
            player.addPotionEffect(
                PotionEffect(
                    effect.type,
                    newDuration,
                    effect.amplifier
                )
            )
        }
    }

    /**
     * Applies the stored duration multiplier of a splash potion to the effects it gives.
     *
     * @param event The splash event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handlePotionDelta(event: PotionSplashEvent) {
        val item = event.potion.item

        val meta = item.itemMeta as? PotionMeta ?: return

        val multiplier = meta.multiplier
        if (multiplier == 1.0) {
            return
        }

        val type = meta.basePotionType ?: return
        val effects = type.potionEffects

        if (effects.isEmpty()) {
            return
        }

        for (entity in event.affectedEntities) {
            addLengthened(entity, effects, multiplier * event.getIntensity(entity))
        }
    }

    private fun addLengthened(entity: LivingEntity, effects: List<PotionEffect>, multiplier: Double) {
        val lengthened = effects.map { effect ->
            PotionEffect(effect.type, (effect.duration * multiplier).toInt(), effect.amplifier)
        }

        entity.runOwned { entity.addPotionEffects(lengthened) }
    }
}
