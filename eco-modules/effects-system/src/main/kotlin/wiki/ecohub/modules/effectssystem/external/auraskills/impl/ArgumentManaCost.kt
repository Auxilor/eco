package wiki.ecohub.modules.effectssystem.external.auraskills.impl

import dev.aurelium.auraskills.api.AuraSkillsApi
import org.bukkit.entity.Player
import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.argument.EffectArgument
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.ui.text.StringUtils
import wiki.ecohub.ui.text.toFriendlyPointName

/**
 * Effect argument `mana_cost`.
 *
 * Requires the player to have at least `mana_cost` AuraSkills mana, and takes it when the effect runs.
 * If the player cannot afford it, sends the configured `cannot-afford-type` message and sound.
 */
object ArgumentManaCost : EffectArgument<NoCompileData>("mana_cost") {
    override fun isMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData): Boolean {
        val player = trigger.dispatcher.get<Player>() ?: return false

        val cost = element.config.getDoubleFromExpression("mana_cost", trigger.data)

        return AuraSkillsApi.get().getUser(player.uniqueId).mana >= cost
    }

    override fun ifMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData) {
        val player = trigger.dispatcher.get<Player>() ?: return

        val cost = element.config.getDoubleFromExpression("mana_cost", trigger.data)

        val user = AuraSkillsApi.get().getUser(player.uniqueId)
        user.mana -= cost
    }

    override fun ifNotMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData) {
        val player = trigger.dispatcher.get<Player>() ?: return

        val cost = element.config.getDoubleFromExpression("mana_cost", trigger.data)

        if (!plugin.configYml.getBool("cannot-afford-type.message-enabled")) {
            return
        }

        val message = plugin.langYml.getFormattedString("messages.cannot-afford-type")
            .replace(oldValue = "%cost%", newValue = NumberUtils.format(cost))
            .replace(oldValue = "%type%", newValue = "mana".toFriendlyPointName())

        if (plugin.configYml.getBool("cannot-afford-type.in-actionbar")) {
            PlayerUtils.getAudience(player).sendActionBar(StringUtils.toComponent(message))
        } else {
            player.sendMessage(message)
        }

        PlayableSound.create(plugin.configYml.getSubsection("cannot-afford-type.sound"))?.playTo(player)
    }
}
