package wiki.ecohub.core.scheduler.bukkit

import org.bukkit.Bukkit
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.core.scheduler.AsyncTaskContext
import wiki.ecohub.core.scheduler.EcoTask
import java.util.concurrent.TimeUnit
import java.util.function.Consumer

private const val MILLIS_PER_TICK = 50L

/**
 * Off-thread tasks on Paper and Spigot. Time units are converted to ticks, because the
 * Bukkit scheduler only counts ticks.
 */
class BukkitAsyncTaskContext(
    private val plugin: BaseEcoPlugin
) : AsyncTaskContext {
    override fun run(runnable: Runnable): EcoTask {
        val task = BukkitEcoTask(false)
        task.bind(Bukkit.getScheduler().runTaskAsynchronously(plugin, runnable))
        return task
    }

    override fun runLater(runnable: Runnable, ticksLater: Long): EcoTask {
        val task = BukkitEcoTask(false)
        task.bind(Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, runnable, ticksLater))
        return task
    }

    override fun runLater(runnable: Runnable, delay: Long, unit: TimeUnit): EcoTask =
        runLater(runnable, unit.toMillis(delay) / MILLIS_PER_TICK)

    override fun runTimer(runnable: Runnable, delay: Long, repeat: Long): EcoTask {
        val task = BukkitEcoTask(true)
        task.bind(
            Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, runnable, delay, repeat)
        )
        return task
    }

    override fun runTimer(runnable: Runnable, delay: Long, period: Long, unit: TimeUnit): EcoTask =
        runTimer(
            runnable,
            delay = unit.toMillis(delay) / MILLIS_PER_TICK,
            repeat = unit.toMillis(period) / MILLIS_PER_TICK
        )

    override fun runTimer(runnable: Consumer<EcoTask>, delay: Long, repeat: Long): EcoTask {
        val task = BukkitEcoTask(true)
        task.bind(
            Bukkit.getScheduler()
                .runTaskTimerAsynchronously(plugin, Runnable { runnable.accept(task) }, delay, repeat)
        )
        return task
    }
}
