package wiki.ecohub.modules.effectssystem.external.auraskills.impl

import dev.aurelium.auraskills.api.AuraSkillsApi
import dev.aurelium.auraskills.api.registry.NamespacedId
import dev.aurelium.auraskills.api.stat.StatModifier
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Effect `add_stat`.
 *
 * Permanently adds a flat bonus to an AuraSkills stat while the holder is active.
 * Reads `stat` and `amount`.
 */
object EffectAddStat : Effect<NoCompileData>("add_stat") {
    override val description = "Permanently adds a flat bonus to an AuraSkills stat while the holder is active."
    override val categories = setOf("player")

    override val arguments = arguments {
        require(
            name = "stat",
            message = "You must specify the stat!",
            description = "The AuraSkills stat ID to add to, e.g. strength.",
            type = ArgType.STRING
        )
        require(
            name = "amount",
            message = "You must specify the amount!",
            description = "The amount to add to the stat. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    override val shouldReload = false

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        val player = dispatcher.get<Player>() ?: return

        val auraSkills = AuraSkillsApi.get()
        val user = auraSkills.getUser(player.uniqueId)
        val stat = auraSkills.globalRegistry.getStat(NamespacedId.fromDefault(config.getString("stat")))

        user.addStatModifier(StatModifier(
            identifiers.key.key,
            stat,
            config.getDoubleFromExpression("amount", player)
        ))
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        val player = dispatcher.get<Player>() ?: return

        val user = AuraSkillsApi.get().getUser(player.uniqueId)
        user.removeStatModifier(identifiers.key.key)
    }
}
