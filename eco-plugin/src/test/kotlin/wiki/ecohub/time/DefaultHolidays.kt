package wiki.ecohub.time

import wiki.ecohub.core.time.holiday.Holiday

/**
 * The holidays from the bundled holidays.yml.
 */
object DefaultHolidays : DefaultCalendar<Holiday>("holidays", "holiday", ::Holiday)
