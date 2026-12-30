package wiki.ecohub.modules.effectssystem.external.smartpets

import com.smartpets.api.SmartPetsAPI
import com.smartpets.events.SmartPetEvent
import com.smartpets.model.Pet
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.isOwned
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.holder.updateEffects
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData

/** The SmartPets API, or null when it is not available. */
internal val smartPets: SmartPetsAPI?
    get() = SmartPetsAPI.getInstance()

/** This player's active pet, or null when there is none. */
internal val Player.activePet: Pet?
    get() = smartPets?.getActivePet(this)

/** The online player who owns the pet, or null when they are offline. */
internal val SmartPetEvent.owner: Player?
    get() = player ?: ownerId?.let { Bukkit.getServer().getPlayer(it) }

/**
 * SmartPets fires its events off the main thread when the change happens async.
 */
internal fun Player.onMainThread(action: () -> Unit) {
    if (isOwned()) {
        action()
    } else {
        plugin.scheduler.onEntity(this).run { action() }
    }
}

/** Dispatches this trigger for the pet's owner on their own thread, with [value] and [text]. */
internal fun Trigger.dispatchPetEvent(event: SmartPetEvent, value: Double, text: String?) {
    val player = event.owner ?: return

    player.onMainThread {
        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                location = player.location,
                value = value,
                text = text
            )
        )
    }
}

/** Updates the effects of the pet's owner on their own thread. */
internal fun SmartPetEvent.updateOwnerEffects() {
    val player = owner ?: return

    player.onMainThread {
        player.toDispatcher().updateEffects()
    }
}
