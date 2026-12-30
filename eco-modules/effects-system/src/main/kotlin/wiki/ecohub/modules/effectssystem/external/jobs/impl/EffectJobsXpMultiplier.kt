package wiki.ecohub.modules.effectssystem.external.jobs.impl

import com.gamingmesh.jobs.Jobs
import com.gamingmesh.jobs.api.JobsExpGainEvent
import com.gamingmesh.jobs.container.Job
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.arguments
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiMultiplierEffect

/**
 * Effect `jobs_xp_multiplier`.
 *
 * Multiplies XP earned from Jobs for one or all jobs while the holder is active.
 * Reads `multiplier` and `jobs`.
 */
object EffectJobsXpMultiplier : MultiMultiplierEffect<Job>("jobs_xp_multiplier") {
    override val description = "Multiplies XP earned from Jobs for one or all jobs while the holder is active."
    override val categories = setOf("economy")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The XP multiplier. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        optional(
            "jobs",
            description = "List of job names to apply the multiplier to. If omitted, applies to all jobs.",
            type = ArgType.STRING_LIST
        )
    }

    override val key = "jobs"

    override fun getElement(key: String): Job? = Jobs.getJob(key)

    override fun getAllElements(): Collection<Job> = Jobs.getJobs()

    /**
     * Applies the active multiplier to [JobsExpGainEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: JobsExpGainEvent) {
        val player = event.player as? Player ?: return

        event.exp *= getMultiplier(player.toDispatcher(), event.job)
    }
}
