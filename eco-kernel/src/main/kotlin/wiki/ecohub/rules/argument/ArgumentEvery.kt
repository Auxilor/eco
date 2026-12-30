package wiki.ecohub.rules.argument

import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.trigger.DispatchedTrigger
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * The `every` argument.
 *
 * Met only once every `every` triggers, counted per element and dispatcher.
 */
object ArgumentEvery: EffectArgument<NoCompileData>("every") {
    private val everyHandler = ConcurrentHashMap<UUID, ConcurrentHashMap<UUID, Int>>()

    override fun isMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData): Boolean {
        val current = everyHandler[element.uuid]?.get(trigger.dispatcher.uuid) ?: 1

        return current == 0
    }

    override fun ifMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData) {
        increment(element, trigger)
    }

    override fun ifNotMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData) {
        increment(element, trigger)
    }

    private fun increment(element: ConfigurableElement, trigger: DispatchedTrigger) {
        val every = element.config.getIntFromExpression("every", trigger.data)

        var current = everyHandler[element.uuid]?.get(trigger.dispatcher.uuid) ?: 1

        current++

        if (current >= every) {
            current = 0
        }

        everyHandler.getOrPut(element.uuid) { ConcurrentHashMap() }[trigger.dispatcher.uuid] = current
    }
}
