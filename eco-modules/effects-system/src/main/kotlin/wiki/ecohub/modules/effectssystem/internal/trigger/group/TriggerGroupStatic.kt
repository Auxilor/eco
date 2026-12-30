package wiki.ecohub.modules.effectssystem.internal.trigger.group

import org.bukkit.Bukkit
import org.bukkit.FluidCollisionMode
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.math.evaluateExpressionOrNull
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerGroup
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.ui.placeholder.placeholderContext
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

private const val EXPRESSION_ID_LENGTH = 16

/**
 * A trigger id suffix for an interval expression, unique to that expression.
 */
internal fun expressionId(expression: String): String =
    MessageDigest.getInstance("SHA-256").digest(expression.toByteArray())
        .joinToString("") { "%02x".format(Locale.ROOT, it) }
        .take(EXPRESSION_ID_LENGTH)

/**
 * Trigger group `static_<interval>`: fires for every online player every `<interval>` ticks.
 *
 * `<interval>` is a whole number, or an expression evaluated for each player each tick.
 */
object TriggerGroupStatic : TriggerGroup("static") {
    private val registry = ConcurrentHashMap<Int, TriggerStatic>()
    private val dynamicRegistry = ConcurrentHashMap<String, TriggerDynamicStatic>()
    @Volatile
    private var tick = 0

    /**
     * Creates or reuses the trigger for [value].
     *
     * @param value A tick interval, or an expression giving one.
     * @return The trigger, or null if the interval is below 1.
     */
    override fun create(value: String): Trigger? {
        val interval = value.toIntOrNull()

        if (interval == null) {
            return dynamicRegistry.getOrPut(value) { TriggerDynamicStatic(value) }
        }

        if (interval < 1) {
            return null
        }

        return registry.getOrPut(interval) { TriggerStatic(interval) }
    }

    /**
     * Starts the timer that counts ticks and dispatches every due trigger for each online
     * player, on that player's own thread.
     */
    override fun postRegister() {
        plugin.scheduler.global().runTimer(1, 1) {
            tick++
            val currentTick = tick

            val due = registry.filterKeys { currentTick % it == 0 }.values

            for (player in Bukkit.getServer().onlinePlayers) {
                due.forEach { trigger -> runOnline(player) { trigger.dispatchFor(player) } }
                dynamicRegistry.values.forEach { trigger -> runOnline(player) { trigger.dispatchIfMet(player, currentTick) } }
            }
        }
    }

    private fun runOnline(player: Player, action: () -> Unit) {
        player.runOwned {
            if (player.isOnline) {
                action()
            }
        }
    }

    private class TriggerStatic(interval: Int) : Trigger("static_$interval") {
        override val description = "Fires on a fixed tick interval for every online player."

        override val categories = setOf("meta")

        override val parameterDescriptions = mapOf(
            TriggerParameter.VICTIM to "The player themselves.",
            TriggerParameter.BLOCK to "The block the player is looking at, if any.",
            TriggerParameter.LOCATION to "The player's location.",
            TriggerParameter.VELOCITY to "The player's velocity.",
            TriggerParameter.ITEM to "The item in the player's main hand."
        )

        override val parameters = setOf(
            TriggerParameter.PLAYER,
            TriggerParameter.VICTIM,
            TriggerParameter.BLOCK,
            TriggerParameter.LOCATION,
            TriggerParameter.VELOCITY,
            TriggerParameter.ITEM
        )
    }

    private class TriggerDynamicStatic(
        private val expression: String
    ) : Trigger("static_expr_${expressionId(expression)}") {
        override val description = "Fires on a tick interval defined by an expression, for every online player."

        override val categories = setOf("meta")

        override val parameterDescriptions = mapOf(
            TriggerParameter.VICTIM to "The player themselves.",
            TriggerParameter.BLOCK to "The block the player is looking at, if any.",
            TriggerParameter.LOCATION to "The player's location.",
            TriggerParameter.VELOCITY to "The player's velocity.",
            TriggerParameter.ITEM to "The item in the player's main hand."
        )

        override val parameters = setOf(
            TriggerParameter.PLAYER,
            TriggerParameter.LOCATION,
            TriggerParameter.VICTIM,
            TriggerParameter.BLOCK,
            TriggerParameter.VELOCITY,
            TriggerParameter.ITEM
        )

        fun dispatchIfMet(player: Player, tick: Int) {
            val interval = evaluateExpressionOrNull(
                expression,
                placeholderContext(player = player)
            )?.toInt() ?: return

            if (interval < 1) {
                return
            }

            if (tick % interval != 0) {
                return
            }

            this.dispatchFor(player)
        }
    }

    private fun Trigger.dispatchFor(player: Player) {
        val block = if (Platform.current.isPaper) {
            player.getTargetBlockExact(plugin.configYml.getInt("raytrace-distance"), FluidCollisionMode.NEVER)
        } else {
            null
        }

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                victim = player,
                block = block,
                velocity = player.velocity,
                item = player.inventory.getItem(EquipmentSlot.HAND)
            )
        )
    }
}
