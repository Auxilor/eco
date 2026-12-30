package wiki.ecohub.core.time.holiday

import wiki.ecohub.core.time.DateCalendar
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.Trigger

/**
 * The holidays loaded from holidays.yml.
 */
object Holidays : DateCalendar<Holiday>("holiday", "holidays", ::Holiday) {
    override fun createCondition(id: String): Condition<*> = ConditionIsHoliday(id)

    override fun createFilter(id: String): Filter<*, *> = FilterIsHoliday(id)

    override fun createStartTrigger(id: String): Trigger = TriggerHolidayStart(id)

    override fun createEndTrigger(id: String): Trigger = TriggerHolidayEnd(id)
}
