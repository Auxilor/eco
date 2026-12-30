package wiki.ecohub.commands

import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.LivingEntity
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.world.runOwned
import wiki.ecohub.rules.trigger.TriggerGroupCustom
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.GlobalDispatcher
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.formatEco
import java.util.UUID

/** `/ecocore trigger <dispatcher> ...`: fires a trigger for a player, entity, everyone or the server. */
internal fun CommandBuilder<CommandSender>.triggerCommand() = subcommand(name = "trigger", permission = "eco.command.trigger") {
    executes {
        val dispatcherName = argument(0, "must-specify-dispatcher")
        val dispatchers = findDispatchers(dispatcherName)

        if (dispatchers.isEmpty()) {
            fail("invalid-dispatcher")
        }

        val trigger = argument(1, "must-specify-trigger")
        val value = args.getOrNull(2)?.run { formatEco(Bukkit.getServer().getPlayer(dispatcherName), true).toDoubleOrNull() }
        val customTrigger = TriggerGroupCustom.create(trigger)

        for (dispatcher in dispatchers) {
            dispatcher.runOwned {
                customTrigger.dispatch(
                    dispatcher,
                    TriggerData(
                        player = dispatcher.get(),
                        victim = dispatcher.get(),
                        location = dispatcher.get<LivingEntity>()?.location,
                        value = value ?: 1.0
                    )
                )
            }
        }

        reply("triggered", "id" to trigger)
    }

    completes {
        when (args.size) {
            1 -> listOf("global", "server", "all", "everyone") + playerNames()
            2 -> TriggerGroupCustom.knownTriggers + "mycustomtrigger"
            else -> listOf("0.5", "1", "2", "5")
        }
    }
}

private fun findDispatchers(name: String): List<Dispatcher<*>> {
    val dispatchers = mutableListOf<Dispatcher<*>>()

    if (name.lowercase() in setOf("global", "server")) {
        dispatchers += GlobalDispatcher
    }

    if (name.lowercase() in setOf("all", "everyone")) {
        dispatchers += Bukkit.getServer().onlinePlayers.map { it.toDispatcher() }
    }

    Bukkit.getServer().getPlayer(name)?.let { dispatchers += it.toDispatcher() }

    runCatching { UUID.fromString(name) }.getOrNull()
        ?.let { Bukkit.getServer().getEntity(it) }
        ?.let { dispatchers += it.toDispatcher() }

    return dispatchers
}
