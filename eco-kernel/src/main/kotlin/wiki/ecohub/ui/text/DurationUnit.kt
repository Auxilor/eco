package wiki.ecohub.ui.text

/**
 * A unit a duration is written in, with its length in seconds and its suffix.
 *
 * @property seconds The length of the unit, in seconds.
 * @property suffix The suffix written after an amount of the unit.
 */
enum class DurationUnit(val seconds: Long, val suffix: String) {
    /**
     * A 30 day month.
     */
    MONTH(seconds = 2_592_000, suffix = "mo"),
    /**
     * A day.
     */
    DAY(seconds = 86_400, suffix = "d"),
    /**
     * An hour.
     */
    HOUR(seconds = 3_600, suffix = "h"),
    /**
     * A minute.
     */
    MINUTE(seconds = 60, suffix = "m"),
    /**
     * A second.
     */
    SECOND(seconds = 1, suffix = "s")
}
