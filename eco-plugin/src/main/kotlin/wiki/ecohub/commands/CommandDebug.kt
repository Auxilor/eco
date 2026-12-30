package wiki.ecohub.commands

import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.plugin.Plugins
import wiki.ecohub.game.entity.player.points
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.holder.EffectAddHolder
import wiki.ecohub.rules.holder.EffectAddHolderToVictim
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.EffectBlock
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.HolderReads
import wiki.ecohub.rules.holder.holders
import wiki.ecohub.rules.holder.slot.SlotTypes
import wiki.ecohub.rules.mutator.Mutators
import wiki.ecohub.rules.trigger.Triggers

/** `/ecocore debug`: logs the version and every loaded effect, condition, trigger, filter, mutator, slot type and plugin. */
internal fun CommandBuilder<CommandSender>.debugCommand() = subcommand(name = "debug", permission = "eco.command.debug") {
    executes {
        logDebugInfo()
    }
}

@Suppress("DEPRECATION")
private fun CommandContext<CommandSender>.logDebugInfo() {
    plugin.logger.info("Running version ${plugin.description.version} on ${plugin.server.version}.")

    plugin.logger.info("Loaded ${Effects.values().size} effects:")
    plugin.logger.info(Effects.values().joinToString(", ") { it.id })

    plugin.logger.info("Loaded ${Conditions.values().size} conditions:")
    plugin.logger.info(Conditions.values().joinToString(", ") { it.id })

    plugin.logger.info("Loaded ${Triggers.values().size} triggers:")
    plugin.logger.info(Triggers.values().joinToString(", ") { it.id })

    plugin.logger.info("Loaded ${Filters.values().size} filters:")
    plugin.logger.info(Filters.values().joinToString(", ") { it.id })

    plugin.logger.info("Loaded ${Mutators.values().size} mutators:")
    plugin.logger.info(Mutators.values().joinToString(", ") { it.id })

    plugin.logger.info("Loaded ${SlotTypes.values().size} slot types:")
    plugin.logger.info(SlotTypes.values().joinToString(", ") { it.id })

    val plugins = Plugins.values()
    plugin.logger.info("There are ${plugins.size} eco plugins loaded:")
    for (loadedPlugin in plugins) {
        plugin.logger.info(
            "- ${loadedPlugin.plugin.name} v${loadedPlugin.plugin.description.version} " +
                    "[${loadedPlugin.getID()}] (${loadedPlugin.categories.joinToString(", ") { it.id }})"
        )
    }

    plugin.logger.info("Add Holder Map Info (Size: ${EffectAddHolder.getHolders().size})")
    for ((uuid, holders) in EffectAddHolder.getHolders()) {
        plugin.logger.info("UUID: $uuid, Holders: ${holders.size}")
        if (holders.isEmpty()) {
            continue
        }
        for (holder in holders) {
            plugin.logger.info(holder.toString() + " " + holder.id)
        }
    }
    plugin.logger.info(EffectAddHolder.getHolders().toString())


    plugin.logger.info("Add Holder to Victim Map Info (Size: ${EffectAddHolderToVictim.getHolders().size})")
    for ((uuid, holders) in EffectAddHolderToVictim.getHolders()) {
        plugin.logger.info("UUID: $uuid, Holders: ${holders.size}")
        if (holders.isEmpty()) {
            continue
        }
        for (holder in holders) {
            plugin.logger.info(holder.toString() + " " + holder.id)
        }
    }
    plugin.logger.info(EffectAddHolderToVictim.getHolders().toString())

    val player = sender as? Player
    if (player != null) {
        plugin.logger.info("Player holders:")
        plugin.logger.info(player.toDispatcher().holders.joinToString(", ") { it.holder.id.toString() })

        plugin.logger.info("Player active effects:")
        plugin.logger.info(activeEffects(player.toDispatcher()).flatMap { effect ->
            effect.effects.map { it.effect.id } }.joinToString(", "))

        plugin.logger.info("Player points:")
        plugin.logger.info(player.points.toString())
    }

    reply("debug")
}

private fun activeEffects(dispatcher: Dispatcher<*>): List<EffectBlock> =
    HolderReads.providedActiveEffects(dispatcher).map { it.effect }
