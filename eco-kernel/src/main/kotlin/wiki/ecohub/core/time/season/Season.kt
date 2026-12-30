package wiki.ecohub.core.time.season

import wiki.ecohub.core.time.DateEntry
import wiki.ecohub.core.time.DateRule

/**
 * A season defined in seasons.yml, e.g. meteorological winter or a monsoon season.
 */
class Season(id: String, rule: DateRule) : DateEntry(id, rule)
