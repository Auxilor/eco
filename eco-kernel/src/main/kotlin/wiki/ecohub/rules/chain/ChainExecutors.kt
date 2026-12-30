package wiki.ecohub.rules.chain

import java.util.concurrent.ConcurrentHashMap

/**
 * The registry of chain executor factories.
 */
object ChainExecutors {
    private val registry = ConcurrentHashMap<String, ChainExecutorFactory>()

    /**
     * Get executor by ID, or null if invalid ID is provided.
     *
     * Returns normal if the ID is null.
     */
    fun getByID(id: String?): ChainExecutor {
        val factory = id?.let { registry[it] } ?: NormalExecutorFactory

        return factory.create()
    }

    /**
     * Register new factory.
     */
    fun register(factory: ChainExecutorFactory) {
        registry[factory.id] = factory
    }

    init {
        register(NormalExecutorFactory)
        register(CycleExecutorFactory)
        register(RandomExecutorFactory)
    }
}
