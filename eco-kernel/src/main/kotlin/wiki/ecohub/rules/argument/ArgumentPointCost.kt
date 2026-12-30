package wiki.ecohub.rules.argument

import org.bukkit.entity.Player
import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.player.points
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.ui.text.StringUtils
import wiki.ecohub.ui.text.toFriendlyPointName

/**
 * The `point_cost` argument.
 *
 * Met when the player has at least `point_cost.cost` of the `point_cost.type` points, which are
 * then taken. Sends the cannot-afford-type message when not met.
 */
object ArgumentPointCost : EffectArgument<NoCompileData>("point_cost") {
    override fun isMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData): Boolean {
        val player = trigger.dispatcher.get<Player>() ?: return false

        val cost = element.config.getDoubleFromExpression("point_cost.cost", trigger.data)
        val type = element.config.getString("point_cost.type")

        return player.points[type] >= cost
    }

    override fun ifNotMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData) {
        val player = trigger.dispatcher.get<Player>() ?: return

        if (!plugin.configYml.getBool("cannot-afford-type.message-enabled")) {
            return
        }

        val cost = element.config.getDoubleFromExpression("point_cost.cost", trigger.data)
        val type = element.config.getString("point_cost.type")

        val message = plugin.langYml.getFormattedString("messages.cannot-afford-type")
            .replace(oldValue = "%cost%", newValue = NumberUtils.format(cost))
            .replace(oldValue = "%type%", newValue = type.toFriendlyPointName())

        if (plugin.configYml.getBool("cannot-afford-type.in-actionbar")) {
            PlayerUtils.getAudience(player).sendActionBar(StringUtils.toComponent(message))
        } else {
            player.sendMessage(message)
        }

        PlayableSound.create(plugin.configYml.getSubsection("cannot-afford-type.sound"))?.playTo(player)
    }

    override fun ifMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData) {
        val player = trigger.dispatcher.get<Player>() ?: return

        val cost = element.config.getDoubleFromExpression("point_cost.cost", trigger.data)
        val type = element.config.getString("point_cost.type")

        player.points.add(type, -cost)
    }
}
