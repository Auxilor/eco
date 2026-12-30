package wiki.ecohub.rules.chain

import wiki.ecohub.rules.trigger.DispatchedTrigger

/**
 * The `normal` executor, which runs every element.
 */
object NormalExecutorFactory : ChainExecutorFactory("normal") {
    override fun create() = NormalChainExecutor

    /**
     * Runs every element in the chain in order.
     */
    object NormalChainExecutor : ChainExecutor {
        override fun execute(chain: Chain, trigger: DispatchedTrigger): Boolean {
            var success = false
            chain.forEach {
                if (it.trigger(trigger)) success = true
            }
            return success
        }
    }
}
