package wiki.ecohub.provider

import wiki.ecohub.core.registry.Registry
import wiki.ecohub.util.attemptExternal
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate

/**
 * Registry for providers.
 *
 * All of the `Safely` methods run integration code inside a try/catch. If an integration
 * throws an [Exception] or a [LinkageError] (typically because the plugin it hooks
 * into changed its API), the stack trace is logged and the integration is removed from this
 * registry, so it will not be called again.
 *
 * @param T The type of integration.
 */
open class ProviderRegistry<T : ExternalProvider> : Registry<T>() {

    override fun register(element: T): T = executeSafely(element, element) { super.register(element) }

    /**
     * Iterate over all providers, safely.
     *
     * @param action The action to perform.
     */
    open fun forEachSafely(action: Consumer<T>) {
        for (integration in HashSet(this.values())) {
            executeSafely(integration, Unit) { action.accept(integration) }
        }
    }

    /**
     * Get if any integration matches a predicate, safely.
     *
     * @param predicate The predicate to test.
     * @return If any integration returned true. False if the registry is empty.
     */
    open fun anySafely(predicate: Predicate<T>): Boolean {
        for (integration in HashSet(this.values())) {
            val result = executeSafely(integration, null) { predicate.test(integration) }
            if (result == true) {
                return true
            }
        }
        return false
    }

    /**
     * Apply a function to the first integration in this registry, safely.
     *
     * The registry is unordered, so 'first' only means the first element produced by the
     * underlying iterator, not the first integration that was registered.
     *
     * @param R            The type of value.
     * @param function     The function to apply.
     * @param defaultValue The default value.
     * @return The result of the function, or the default value if the registry is empty
     *         or the integration threw.
     */
    open fun <R> firstSafely(
        function: Function<T, R>,
        defaultValue: R
    ): R {
        if (this.isEmpty()) {
            return defaultValue
        }

        val integration = this.iterator().next()

        return executeSafely(integration, defaultValue) { function.apply(integration) }
    }

    /**
     * Executes a given action safely, catching any exceptions and logging the issue.
     *
     * If the action throws, the integration is removed from this registry.
     *
     * @param R            The return type of the action.
     * @param integration  The integration to apply the action on.
     * @param defaultValue The default value to return if an exception is thrown.
     * @param action       The action to execute.
     * @return The result of the action, or the default value if an exception was thrown.
     */
    private fun <R> executeSafely(
        integration: T,
        defaultValue: R,
        action: () -> R
    ): R {
        return attemptExternal {
            action()
        }.getOrElse { e ->
            e.printStackTrace()
            this.remove(integration)
            defaultValue
        }
    }

    /**
     * Get if all providers match a predicate, safely.
     *
     * @param predicate The predicate to test.
     * @return If all providers returned true. True if the registry is empty.
     */
    open fun allSafely(predicate: Predicate<T>): Boolean = !this.anySafely(predicate.negate())

}
