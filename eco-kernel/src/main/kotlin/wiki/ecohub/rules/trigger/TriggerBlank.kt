package wiki.ecohub.rules.trigger


/**
 * Used to create triggers that don't represent anything,
 * for example turning TriggerData into a DispatchedTrigger.
 */
object TriggerBlank : Trigger("blank") {
    @Volatile
    override var isEnabled = true

    override val parameters = TriggerParameter.entries.toSet()
}
