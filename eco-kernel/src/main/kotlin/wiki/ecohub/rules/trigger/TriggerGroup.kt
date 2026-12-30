package wiki.ecohub.rules.trigger

import wiki.ecohub.core.registry.Registrable
import wiki.ecohub.core.runWhenEnabled

/**
 * A family of triggers created on demand from IDs with a shared prefix, such as `custom_<id>`.
 *
 * @property prefix The ID prefix, without the trailing underscore.
 */
abstract class TriggerGroup(
    val prefix: String
) : Registrable {
    /**
     * Create the trigger for a value.
     *
     * @param value The part of the ID after the prefix.
     * @return The trigger, or null if the value is invalid.
     */
    abstract fun create(value: String): Trigger?

    final override fun onRegister() {
        runWhenEnabled {
            postRegister()
        }
    }

    /**
     * Called after the group is registered.
     */
    open fun postRegister() {
    }

    override fun getID(): String = prefix
}
