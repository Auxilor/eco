package wiki.ecohub.rules.argument

import org.bukkit.entity.Player
import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.player.balance
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.ui.text.StringUtils

/**
 * The `cost` argument.
 *
 * Met when the player's balance is at least `cost`, which is then taken from their balance.
 * Sends the cannot-afford message when not met.
 */
object ArgumentCost : EffectArgument<NoCompileData>("cost") {
    override fun isMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData): Boolean {
        val player = trigger.dispatcher.get<Player>() ?: return false

        return player.balance >= element.config.getDoubleFromExpression("cost", trigger.data)
    }

    override fun ifNotMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData) {
        val player = trigger.dispatcher.get<Player>() ?: return

        if (!plugin.configYml.getBool("cannot-afford.message-enabled")) {
            return
        }

        val cost = element.config.getDoubleFromExpression("cost", trigger.data)

        val message = plugin.langYml.getFormattedString("messages.cannot-afford")
            .replace(oldValue = "%cost%", newValue = NumberUtils.format(cost))

        if (plugin.configYml.getBool("cannot-afford.in-actionbar")) {
            PlayerUtils.getAudience(player).sendActionBar(StringUtils.toComponent(message))
        } else {
            player.sendMessage(message)
        }

        PlayableSound.create(plugin.configYml.getSubsection("cannot-afford.sound"))?.playTo(player)
    }

    override fun ifMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData) {
        val player = trigger.dispatcher.get<Player>() ?: return

        player.balance -= element.config.getDoubleFromExpression("cost", trigger.data)
    }
}
