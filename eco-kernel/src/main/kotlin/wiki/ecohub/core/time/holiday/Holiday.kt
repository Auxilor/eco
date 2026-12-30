package wiki.ecohub.core.time.holiday

import wiki.ecohub.core.time.DateEntry
import wiki.ecohub.core.time.DateRule

/**
 * A holiday or holiday period defined in holidays.yml.
 */
class Holiday(id: String, rule: DateRule) : DateEntry(id, rule)
