package wiki.ecohub.rules.argument

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.game.entity.player.profile
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.ui.text.formatEco
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.ceil

private const val MILLIS_PER_SECOND = 1000.0

private val invalidGroupCharacters = Regex("[^a-z0-9_.-]")

/**
 * The `use_limit` argument.
 *
 * Caps how many times an effect can activate within a period, per dispatcher. Player counts are
 * saved to the player's profile, so they survive restarts. The period starts at the first use and
 * the count resets once it ends.
 */
object ArgumentUseLimit : EffectArgument<Chain?>("use_limit") {
    override val description = "Limits how many times the effect can activate within a period."
    override val additionalInfo = listOf(
        "The period starts at the first use. Once it ends, the count resets.",
        "Player counts are saved, so they survive restarts. Counts for other entities are kept until restart.",
        "Effects that share a use_limit_group share one count."
    )

    override val arguments = arguments {
        require(
            name = "use_limit_period",
            message = "You must specify the period in seconds!",
            description = "The length of the period in seconds. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = 3600
        )
        require(
            name = "use_limit_group",
            message = "You must specify the use limit group!",
            description = "The ID the count is saved under. Keep it the same to keep counts after editing the effect.",
            type = ArgType.STRING,
            example = "hourly_dash"
        )
        optional(
            "use_limit_message",
            description = "A message sent to the player when the limit is reached. %seconds% is the time until it resets.",
            type = ArgType.STRING
        )
        optional(
            "use_limit_effects",
            description = "Effects to run when the limit is reached. %seconds% is the time until it resets.",
            type = ArgType.ANY
        )
    }

    private val keys = ConcurrentHashMap<String, PersistentDataKey<String>>()

    private val nonPlayerUses = ConcurrentHashMap<String, ConcurrentHashMap<UUID, LimitUses>>()

    private val ConfigurableElement.useLimitGroup: String
        get() = this.config.getString("use_limit_group").lowercase().replace(invalidGroupCharacters, "_")

    override fun isMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: Chain?): Boolean =
        getUses(element, trigger).count < element.config.getIntFromExpression("use_limit", trigger.data)

    override fun ifMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: Chain?) {
        val uses = getUses(element, trigger)

        setUses(
            element,
            trigger,
            if (uses.count == 0) {
                LimitUses(
                    1,
                    System.currentTimeMillis() +
                        (element.config.getDoubleFromExpression("use_limit_period", trigger.data) * MILLIS_PER_SECOND).toLong()
                )
            } else {
                uses.copy(count = uses.count + 1)
            }
        )
    }

    override fun ifNotMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: Chain?) {
        val secondsLeft = ceil((getUses(element, trigger).resetsAt - System.currentTimeMillis()) / MILLIS_PER_SECOND)
            .toInt()
            .coerceAtLeast(0)

        compileData?.trigger(trigger.copy().apply {
            addPlaceholder(NamedValue("seconds", secondsLeft))
        })

        val player = trigger.dispatcher.get<Player>() ?: return
        val message = element.config.getStringOrNull("use_limit_message") ?: return

        player.sendMessage(message.replace(oldValue = "%seconds%", newValue = secondsLeft.toString()).formatEco(player, true))
    }

    override fun makeCompileData(config: Config, context: ViolationContext): Chain? =
        Effects.compileChain(
            config.getSubsections("use_limit_effects"),
            context.with("use_limit_effects")
        )

    private fun getUses(element: ConfigurableElement, trigger: DispatchedTrigger): LimitUses {
        val player = trigger.dispatcher.get<Player>()

        val uses = if (player != null) {
            LimitUses.parse(player.profile.read(getKey(element.useLimitGroup)))
        } else {
            nonPlayerUses[element.useLimitGroup]?.get(trigger.dispatcher.uuid) ?: LimitUses.NONE
        }

        return if (uses.resetsAt <= System.currentTimeMillis()) LimitUses.NONE else uses
    }

    private fun setUses(element: ConfigurableElement, trigger: DispatchedTrigger, uses: LimitUses) {
        val player = trigger.dispatcher.get<Player>()

        if (player != null) {
            player.profile.write(getKey(element.useLimitGroup), uses.toString())
        } else {
            nonPlayerUses.computeIfAbsent(element.useLimitGroup) { ConcurrentHashMap() }[trigger.dispatcher.uuid] = uses
        }
    }

    private fun getKey(group: String): PersistentDataKey<String> =
        keys.computeIfAbsent(group) { groupId ->
            PersistentDataKey(
                NamespacedKeyUtils.createEcoKey("use_limit_$groupId"),
                PersistentDataKeyType.STRING,
                ""
            )
        }

    private data class LimitUses(
        val count: Int,
        val resetsAt: Long
    ) {
        override fun toString(): String = "$count:$resetsAt"

        companion object {
            val NONE = LimitUses(0, 0)

            fun parse(value: String): LimitUses {
                val parts = value.split(":")
                val count = parts.getOrNull(0)?.toIntOrNull()
                val resetsAt = parts.getOrNull(1)?.toLongOrNull()

                return if (count == null || resetsAt == null) NONE else LimitUses(count, resetsAt)
            }
        }
    }
}
