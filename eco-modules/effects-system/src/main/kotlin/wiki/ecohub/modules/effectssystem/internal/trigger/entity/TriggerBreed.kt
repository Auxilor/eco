package wiki.ecohub.modules.effectssystem.internal.trigger.entity

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityBreedEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.holder.GlobalDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `breed`, which fires when two entities are bred.
 */
object TriggerBreed : Trigger("breed") {
    override val description = "Fires when two entities are bred."

    override val categories = setOf("entity")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The offspring entity that was spawned.",
        TriggerParameter.LOCATION to "The location of the offspring.",
        TriggerParameter.ITEM to "The item used to breed.",
        TriggerParameter.VALUE to "The experience dropped from breeding."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger from [EntityBreedEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityBreedEvent) {
        val breeder = event.breeder

        this.dispatch(
            breeder?.toDispatcher() ?: GlobalDispatcher,
            TriggerData(
                player = breeder as? Player,
                victim = event.entity,
                location = event.entity.location,
                item = event.bredWith,
                value = event.experience.toDouble()
            )
        )
    }

    /**
     * Dispatches this trigger for [breeder] breeding [offspring], without a breed event.
     *
     * @param breeder The player who bred the entities.
     * @param offspring The entity that was born.
     * @param bredWith The item used to breed.
     * @param experience The experience dropped.
     */
    fun force(breeder: Player, offspring: LivingEntity, bredWith: ItemStack, experience: Double) {
        this.dispatch(
            breeder.toDispatcher(),
            TriggerData(
                player = breeder,
                victim = offspring,
                location = offspring.location,
                item = bredWith,
                value = experience
            )
        )
    }
}
