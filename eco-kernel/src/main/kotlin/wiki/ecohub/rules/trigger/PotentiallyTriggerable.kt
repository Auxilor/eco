package wiki.ecohub.rules.trigger

/**
 * Something that may be run by some triggers.
 */
interface PotentiallyTriggerable {
    /**
     * Check if this can be triggered by some [trigger].
     */
    fun canBeTriggeredBy(trigger: Trigger): Boolean
}
