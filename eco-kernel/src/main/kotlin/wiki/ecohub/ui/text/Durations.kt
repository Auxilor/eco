package wiki.ecohub.ui.text

import java.util.Locale

private const val SECONDS_PER_MINUTE = 60

private const val SECONDS_PER_HOUR = 3_600

/**
 * Write a number of seconds as a clock: `hh:mm:ss`, or `m:ss` without [hours]. Hours are not
 * wrapped into days. Negative values are written as zero.
 *
 * @param totalSeconds The seconds.
 * @param hours If hours are shown, each part padded to two digits.
 * @return The clock.
 */
@JvmOverloads
fun formatClock(totalSeconds: Long, hours: Boolean = true): String {
    val seconds = totalSeconds.coerceAtLeast(0)

    return if (hours) {
        "%02d:%02d:%02d".format(
            Locale.ROOT,
            seconds / SECONDS_PER_HOUR,
            seconds % SECONDS_PER_HOUR / SECONDS_PER_MINUTE,
            seconds % SECONDS_PER_MINUTE
        )
    } else {
        "%d:%02d".format(Locale.ROOT, seconds / SECONDS_PER_MINUTE, seconds % SECONDS_PER_MINUTE)
    }
}

/**
 * Write a number of seconds compactly, such as `1h 5m 3s`, in [units] from largest to smallest.
 * The largest unit takes all of its time, so `units` of hours, minutes and seconds writes 30 hours
 * as `30h 0m 0s`. Leading zero units are left out, and the smallest unit is always written.
 *
 * @param totalSeconds The seconds. Negative values are written as zero.
 * @param units The units, largest first.
 * @param skipZeroUnits If zero units after the first are left out too, except the smallest.
 * @param maxParts The most units to write.
 * @return The duration.
 */
@JvmOverloads
fun formatCompactDuration(
    totalSeconds: Long,
    units: List<DurationUnit> = listOf(DurationUnit.HOUR, DurationUnit.MINUTE, DurationUnit.SECOND),
    skipZeroUnits: Boolean = false,
    maxParts: Int = units.size
): String {
    var remaining = totalSeconds.coerceAtLeast(0)
    val values = units.map { unit -> (remaining / unit.seconds).also { remaining %= unit.seconds } }
    val first = values.indexOfFirst { it > 0 }.takeIf { it >= 0 } ?: units.lastIndex

    return (first..units.lastIndex)
        .filter { index -> !skipZeroUnits || values[index] > 0 || index == units.lastIndex }
        .take(maxParts)
        .joinToString(" ") { index -> "${values[index]}${units[index].suffix}" }
}
