package wiki.ecohub.rules.chain

import wiki.ecohub.rules.trigger.DispatchedTrigger

/**
 * Executes a chain in a certain way.
 */
interface ChainExecutor {
    /**
     * Execute a chain.
     *
     * @param chain The chain.
     * @param trigger The trigger.
     * @return If anything triggered.
     */
    fun execute(
        chain: Chain,
        trigger: DispatchedTrigger
    ): Boolean
}

/**
 * Creates chain executors.
 */
abstract class ChainExecutorFactory(
    /**
     * The executor ID, as used in the `run-type` config.
     */
    val id: String
) {
    /**
     * Create an executor.
     *
     * @return The executor.
     */
    abstract fun create(): ChainExecutor
}
