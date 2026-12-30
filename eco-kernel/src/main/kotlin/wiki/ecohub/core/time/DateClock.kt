package wiki.ecohub.core.time

import wiki.ecohub.core.plugin
import wiki.ecohub.core.scheduler.EcoTask
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.CopyOnWriteArrayList

private const val TICK_INTERVAL = 20L

/**
 * Reads the clock (in [Dates.zone]) every second and notifies listeners as hours, days and
 * months start and end. See [DateBoundaryTracker] for exactly when each fires.
 */
object DateClock {
    private class Listener(
        val period: DatePeriod,
        val edge: DateEdge,
        val action: (LocalDateTime) -> Unit
    )

    private val listeners = CopyOnWriteArrayList<Listener>()

    private var tracker = DateBoundaryTracker()

    private var trackedZone: ZoneId? = null

    private var task: EcoTask? = null

    /**
     * Run [listener] with the current date and time each time a [period] reaches [edge].
     */
    @JvmStatic
    fun onEdge(period: DatePeriod, edge: DateEdge, listener: (LocalDateTime) -> Unit) {
        listeners += Listener(period, edge, listener)
    }

    /**
     * Start the clock, or restart it after the scheduler has cancelled its tasks.
     *
     * A change of [Dates.zone] sets a new baseline, because local times in two zones can't be compared.
     */
    @JvmStatic
    fun start() {
        task?.cancel()
        task = plugin.scheduler.global().runTimer(TICK_INTERVAL, TICK_INTERVAL) {
            val zone = Dates.zone

            if (zone != trackedZone) {
                trackedZone = zone
                tracker = DateBoundaryTracker()
            }

            for (boundary in tracker.advance(LocalDateTime.now(zone))) {
                for (listener in listeners) {
                    if (listener.period == boundary.period && listener.edge == boundary.edge) {
                        listener.action(boundary.dateTime)
                    }
                }
            }
        }
    }
}
