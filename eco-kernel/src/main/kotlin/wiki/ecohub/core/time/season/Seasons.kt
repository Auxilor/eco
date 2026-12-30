package wiki.ecohub.core.time.season

import wiki.ecohub.core.time.DateCalendar
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.Trigger

/**
 * The seasons loaded from seasons.yml.
 */
object Seasons : DateCalendar<Season>("season", "seasons", ::Season) {
    override fun createCondition(id: String): Condition<*> = ConditionIsSeason(id)

    override fun createFilter(id: String): Filter<*, *> = FilterIsSeason(id)

    override fun createStartTrigger(id: String): Trigger = TriggerSeasonStart(id)

    override fun createEndTrigger(id: String): Trigger = TriggerSeasonEnd(id)
}
