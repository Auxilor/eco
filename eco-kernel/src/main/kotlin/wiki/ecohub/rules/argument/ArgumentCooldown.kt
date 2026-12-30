package wiki.ecohub.rules.argument

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.plugin
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.holder.ifType
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.ui.text.StringUtils
import wiki.ecohub.ui.text.formatEco
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.ceil

private const val MILLIS_PER_SECOND = 1000L

/**
 * The `cooldown` argument.
 *
 * Met when the dispatcher has no time left on the cooldown. On success, starts a cooldown of
 * `cooldown` seconds, shared by every element with the same `cooldown_group` (defaults to the
 * element UUID). On failure, runs `cooldown_effects` with a `seconds` placeholder and, unless
 * `send_cooldown_message` is false, sends `cooldown_message` or the default on-cooldown message.
 */
object ArgumentCooldown : EffectArgument<Chain?>("cooldown") {
    // Maps cooldown groups to Player UUIDs mapped to expiry time
    private val cooldownTracker = ConcurrentHashMap<String, ConcurrentHashMap<UUID, Long>>()

    override fun isMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: Chain?): Boolean = getCooldown(element, trigger) <= 0

    private fun getCooldown(element: ConfigurableElement, trigger: DispatchedTrigger): Int {
        val group = element.config.getStringOrNull("cooldown_group") ?: element.uuid.toString()

        val effectEndTimes = cooldownTracker[group] ?: return 0
        val endTime = effectEndTimes[trigger.dispatcher.uuid] ?: return 0

        val msLeft = endTime - System.currentTimeMillis()
        val secondsLeft = ceil(msLeft.toDouble() / 1000).toLong()
        return secondsLeft.toInt()
    }

    override fun ifMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: Chain?) {
        val group = element.config.getStringOrNull("cooldown_group") ?: element.uuid.toString()

        val effectEndTimes = cooldownTracker.computeIfAbsent(group) { ConcurrentHashMap() }
        effectEndTimes[trigger.dispatcher.uuid] = System.currentTimeMillis() +
                (element.config.getDoubleFromExpression("cooldown", trigger.data) * MILLIS_PER_SECOND).toLong()
    }

    override fun ifNotMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: Chain?) {
        val cooldown = getCooldown(element, trigger)

        compileData?.trigger(trigger.copy().apply {
            addPlaceholder(NamedValue("seconds", cooldown))
        })

        if (element.config.getBoolOrNull("send_cooldown_message") == false) {
            return
        }

        if (!plugin.configYml.getBool("cooldown.message-enabled")) {
            return
        }

        trigger.dispatcher.ifType<Player> { player ->
            val message = element.config.getStringOrNull("cooldown_message")
                ?.run { replace(oldValue = "%seconds%", newValue = cooldown.toString()).formatEco(player, true) }
                ?: plugin.langYml.getFormattedString("messages.on-cooldown")
                    .replace(oldValue = "%seconds%", newValue = cooldown.toString())

            if (plugin.configYml.getBool("cooldown.in-actionbar")) {
                PlayerUtils.getAudience(player).sendActionBar(StringUtils.toComponent(message))
            } else {
                player.sendMessage(message)
            }

            PlayableSound.create(plugin.configYml.getSubsection("cooldown.sound"))?.playTo(player)
        }
    }

    override fun makeCompileData(config: Config, context: ViolationContext): Chain? {
        return Effects.compileChain(
            config.getSubsections("cooldown_effects"),
            context.with("cooldown_effects")
        )
    }
}
