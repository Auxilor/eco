package wiki.ecohub.rules.effect

import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.rules.chain.RichChain
import wiki.ecohub.rules.trigger.TriggerData

/*

Replacement for run_chain_inline, however it is never registered and exists purely
as an internal component. It's used to make nested chains work.

 */

/**
 * The internal `trigger_nested_chain` effect, which runs a nested chain inline.
 *
 * Never registered; used by the chain system to make nested chains work.
 */
object EffectTriggerNestedChain : Effect<RichChain?>("trigger_nested_chain") {
    override val description = "Runs a nested effect chain inline as part of the current trigger dispatch. Used internally by the chain system."
    override val categories = setOf("meta")

    override val isPermanent = false

    override fun onTrigger(config: Config, data: TriggerData, compileData: RichChain?): Boolean {
        val dispatch = data.dispatch(data.dispatcher)
        return compileData?.trigger(dispatch) == true
    }

    /**
     * Implementation notes:
     * - `return Effects.compileRichChain`: trigger_nested_chain is compiled differently to other effects: rather
     *   than args being passed in as the config, the config is the element itself.
     */
    override fun makeCompileData(config: Config, context: ViolationContext): RichChain? {
        return Effects.compileRichChain(
            config,
            context.with("nested chain"),
        )
    }
}
