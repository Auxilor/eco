package wiki.ecohub.modules.effectssystem.external.phantomdungeons

import me.fergs.phantomdungeons.modules.boosters.api.BoostersAPI
import me.fergs.phantomdungeons.modules.economy.api.EconomyAPI
import me.fergs.phantomdungeons.modules.enchants.api.EnchantAPI
import me.fergs.phantomdungeons.modules.level.api.LevelingAPI
import me.fergs.phantomdungeons.modules.sword.api.SwordAPI
import org.bukkit.entity.Player
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.Compilable
import wiki.ecohub.game.entity.isOwned
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import java.util.concurrent.CompletableFuture

/** The boosters API, or null when the boosters module is off. */
internal val boostersApi: BoostersAPI?
    get() = apiOrNull(BoostersAPI::get)

/** The economy API, or null when it is not loaded. */
internal val economyApi: EconomyAPI?
    get() = apiOrNull(EconomyAPI::get)

/** The enchant API, or null when it is not loaded. */
internal val enchantApi: EnchantAPI?
    get() = apiOrNull(EnchantAPI::get)

/** The leveling API, or null when it is not loaded. */
internal val levelingApi: LevelingAPI?
    get() = apiOrNull(LevelingAPI::get)

/** The sword API, or null when it is not loaded. */
internal val swordApi: SwordAPI?
    get() = apiOrNull(SwordAPI::get)

/** PhantomDungeons throws while a module is off, still loading, or has no license. */
private fun <T> apiOrNull(get: () -> T): T? =
    try {
        get()
    } catch (_: IllegalStateException) {
        null
    }

/**
 * Logs a violation when [id] is not one of [validIds]. Does nothing while [validIds] is null, as
 * PhantomDungeons can finish loading after the configs that name its IDs.
 */
internal fun ViolationContext.checkId(
    element: Compilable<*>,
    param: String,
    id: String,
    validIds: Collection<String>?
) {
    if (validIds == null || id in validIds) {
        return
    }

    log(element, ConfigViolation(param, "Unknown ID '$id'! Valid IDs are: ${validIds.sorted().joinToString(", ")}"))
}

/** Logs a warning when the change that the effect [id] made in PhantomDungeons fails. */
internal fun <T> CompletableFuture<T>.logFailure(id: String) {
    whenComplete { _, exception ->
        if (exception != null) {
            plugin.logger.warning("Effect $id failed in PhantomDungeons: $exception")
        }
    }
}

/** Dispatches this trigger on the thread of [player], as PhantomDungeons fires currency gains async. */
internal fun Trigger.dispatchFor(player: Player, value: Double, altValue: Double = value, text: String) {
    if (player.isOwned()) {
        dispatchOwned(player, value, altValue, text)
    } else {
        plugin.scheduler.onEntity(player).run { dispatchOwned(player, value, altValue, text) }
    }
}

private fun Trigger.dispatchOwned(player: Player, value: Double, altValue: Double, text: String) {
    dispatch(
        player.toDispatcher(),
        TriggerData(
            player = player,
            location = player.location,
            value = value,
            altValue = altValue,
            text = text
        )
    )
}
