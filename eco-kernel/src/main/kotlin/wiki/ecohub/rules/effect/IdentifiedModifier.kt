package wiki.ecohub.rules.effect

import java.util.UUID

/**
 * A modifier value tied to the UUID of the effect instance that added it.
 *
 * @property uuid The UUID of the effect instance.
 * @param getModifier Gives the current value.
 */
class IdentifiedModifier(
    val uuid: UUID,
    private val getModifier: () -> Double
) {
    /**
     * The current value, read each time.
     */
    val modifier: Double
        get() = getModifier()
}
