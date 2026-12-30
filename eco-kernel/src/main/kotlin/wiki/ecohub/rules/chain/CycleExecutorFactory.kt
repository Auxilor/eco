package wiki.ecohub.rules.chain

import wiki.ecohub.rules.trigger.DispatchedTrigger
import java.util.concurrent.atomic.AtomicInteger

/**
 * The `cycle` executor, which runs one element per trigger in turn.
 */
object CycleExecutorFactory: ChainExecutorFactory("cycle") {
    override fun create() = CycleChainExecutor()

    /**
     * Runs the next element in the chain each time, wrapping around at the end.
     */
    class CycleChainExecutor : ChainExecutor {
        private val offset = AtomicInteger(0)

        override fun execute(chain: Chain, trigger: DispatchedTrigger): Boolean {
            if (chain.isEmpty()) {
                return false
            }

            return chain[Math.floorMod(offset.getAndIncrement(), chain.size)].trigger(trigger)
        }
    }
}
