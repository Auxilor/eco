package wiki.ecohub.rules.argument

import org.bukkit.entity.Player
import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.price.Prices
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.ui.text.StringUtils

/**
 * The `price` argument.
 *
 * Met when the player can afford the price built from `price.value` and `price.type`, which is
 * then paid. Sends the cannot-afford-price message, using `price.display`, when not met.
 */
object ArgumentPrice : EffectArgument<NoCompileData>("price") {

    /*

    I'll need to update prices to support copying with new base contexts.

    In the meantime, it will have to compile each time. Very annoying.

     */

    override fun isMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData): Boolean {
        val player = trigger.dispatcher.get<Player>() ?: return false

        val price = Prices.create(
            expression = element.config.getString("price.value"),
            priceName = element.config.getString("price.type"),
            context = element.config.toPlaceholderContext(trigger.data)
        )

        return price.canAfford(player)
    }

    override fun ifMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData) {
        val player = trigger.dispatcher.get<Player>() ?: return

        val price = Prices.create(
            expression = element.config.getString("price.value"),
            priceName = element.config.getString("price.type"),
            context = element.config.toPlaceholderContext(trigger.data)
        )

        price.pay(player)
    }

    override fun ifNotMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData) {
        val player = trigger.dispatcher.get<Player>() ?: return

        if (!plugin.configYml.getBool("cannot-afford-price.message-enabled")) {
            return
        }

        val price = Prices.create(
            expression = element.config.getString("price.value"),
            priceName = element.config.getString("price.type"),
            context = element.config.toPlaceholderContext(trigger.data)
        )

        val display = element.config.getString("price.display")
            .replace(oldValue = "%value%", newValue = NumberUtils.format(price.getValue(player)))

        val message = plugin.langYml.getFormattedString("messages.cannot-afford-price")
            .replace(oldValue = "%price%", newValue = display)

        if (plugin.configYml.getBool("cannot-afford-price.in-actionbar")) {
            PlayerUtils.getAudience(player).sendActionBar(StringUtils.toComponent(message))
        } else {
            player.sendMessage(message)
        }

        PlayableSound.create(plugin.configYml.getSubsection("cannot-afford-price.sound"))?.playTo(player)
    }
}
