package wiki.ecohub.rules.trigger

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.holder.Dispatcher
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/*

Prevents multiple identical triggers from being triggered in the same tick.

 */

/**
 * Creates dispatched triggers, dropping identical ones for the same dispatcher in the same tick.
 *
 * @param plugin The plugin whose scheduler clears the seen triggers.
 */
class DispatchedTriggerFactory(
    private val plugin: EcoPlugin
) {
    // Written by triggers on any thread.
    private val dispatcherTriggers = ConcurrentHashMap<UUID, MutableSet<Int>>()

    /**
     * Implementation notes:
     * - `if (!allowDuplicates)`: Some triggers legitimately happen several times in the same tick with identical data,
     *   for example killing an entire stack of entities at once.
     */
    fun create(
        dispatcher: Dispatcher<*>,
        trigger: Trigger,
        data: TriggerData,
        allowDuplicates: Boolean = false
    ): DispatchedTrigger? {
        if (!trigger.isEnabled) {
            return null
        }

        if (!allowDuplicates) {
            val hash = trigger.hashCode() shl 5 xor data.hashCode()
            if (!dispatcherTriggers.computeIfAbsent(dispatcher.uuid) { ConcurrentHashMap.newKeySet() }.add(hash)) {
                return null
            }
        }

        val dispatchData = if (data.dispatcher == dispatcher) data else data.copy(dispatcher = dispatcher)
        return DispatchedTrigger(dispatcher, trigger, dispatchData)
    }

    /**
     * Start the global timer that clears the seen triggers every tick.
     */
    fun startTicking() {
        plugin.scheduler.global().runTimer(1, 1) {
            dispatcherTriggers.clear()
        }
    }
}
