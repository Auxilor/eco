package wiki.ecohub.rules.argument

/**
 * The result of checking an [EffectArgumentList].
 *
 * @property wasMet If every argument was met.
 * @property met The arguments that were met.
 * @property notMet The arguments that were not met.
 */
data class EffectArgumentResponse(
    val wasMet: Boolean,
    val met: Collection<EffectArgumentBlock<*>>,
    val notMet: Collection<EffectArgumentBlock<*>>
)
