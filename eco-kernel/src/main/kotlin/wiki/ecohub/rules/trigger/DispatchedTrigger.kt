package wiki.ecohub.rules.trigger

import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.trigger.placeholder.TriggerPlaceholders
import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import java.util.Collections

/**
 * A trigger dispatched for a dispatcher, with its data and the placeholders built up as it runs.
 *
 * Not thread-safe: used within one operation on one thread.
 *
 * @property dispatcher The dispatcher.
 * @property trigger The trigger.
 * @property data The trigger data.
 */
class DispatchedTrigger(
    val dispatcher: Dispatcher<*>,
    val trigger: Trigger,
    val data: TriggerData
) {
    private val _generatedPlaceholders: MutableList<NamedValue> = Collections.synchronizedList(ArrayList())
    private val _externalPlaceholders: MutableList<NamedValue> = Collections.synchronizedList(ArrayList())
    private var _cachedRawPlaceholders: List<NamedValue>? = null
    private var _cachedPlaceholders: List<InjectablePlaceholder>? = null

    /**
     * The generated and added placeholders, cached until either changes.
     */
    val rawPlaceholders: List<NamedValue>
        get() = _cachedRawPlaceholders ?: (_generatedPlaceholders + _externalPlaceholders).also {
            _cachedRawPlaceholders = it
        }

    /**
     * The injectable placeholders made from [rawPlaceholders], cached until either changes.
     */
    val placeholders: List<InjectablePlaceholder>
        get() = _cachedPlaceholders ?: rawPlaceholders.flatMap { it.placeholders }.also {
            _cachedPlaceholders = it
        }


    /**
     * Add a placeholder.
     *
     * @param placeholder The placeholder.
     */
    fun addPlaceholder(placeholder: NamedValue) {
        _externalPlaceholders += placeholder
        _cachedRawPlaceholders = null
        _cachedPlaceholders = null
    }

    /**
     * Add placeholders.
     *
     * @param placeholder The placeholders.
     */
    fun addPlaceholders(placeholder: Iterable<NamedValue>) {
        _externalPlaceholders += placeholder
        _cachedRawPlaceholders = null
        _cachedPlaceholders = null
    }

    /**
     * Copy every placeholder from another dispatched trigger into this one.
     *
     * @param other The trigger to copy from.
     * @return This trigger.
     */
    fun inheritPlaceholders(other: DispatchedTrigger): DispatchedTrigger {
        _generatedPlaceholders += other._generatedPlaceholders
        _externalPlaceholders += other._externalPlaceholders
        _cachedRawPlaceholders = null
        _cachedPlaceholders = null
        return this
    }

    /**
     * Generate placeholders for some [data].
     *
     * This is called automatically when the trigger is dispatched,
     * and again after mutation with the updated [data].
     */
    internal fun generatePlaceholders(data: TriggerData = this.data) {
        _generatedPlaceholders.clear()
        _cachedRawPlaceholders = null
        _cachedPlaceholders = null
        for (placeholder in TriggerPlaceholders) {
            _generatedPlaceholders += placeholder.createPlaceholders(data)
        }
    }

    /**
     * Copy this [DispatchedTrigger], optionally overriding some values.
     */
    fun copy(
        dispatcher: Dispatcher<*> = this.dispatcher,
        trigger: Trigger = this.trigger,
        data: TriggerData = this.data
    ): DispatchedTrigger = DispatchedTrigger(dispatcher, trigger, data).inheritPlaceholders(this)
}
