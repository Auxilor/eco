package wiki.ecohub.modules.effectssystem.internal.effect.projectile

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityShootBowEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.internal.trigger.combat.charge
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.IdentifiedModifier
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.math.min

private const val MAX_SPEED = 3

/**
 * Allows the player to fire bows faster by a given percentage, as a permanent passive effect.
 *
 * Reads `percent_faster`.
 */
object EffectRapidBows : Effect<NoCompileData>("rapid_bows") {
    override val description = "Allows the player to fire bows faster by a given percentage, as a permanent passive effect."
    override val categories = setOf("combat")

    override val arguments = arguments {
        require(
            name = "percent_faster",
            message = "You must specify how many percent faster to make bow pulls!",
            description = "How many percent faster the bow charges. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "10 + %level%"
        )
    }

    private val modifiers = ConcurrentHashMap<UUID, MutableList<IdentifiedModifier>>()

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        modifiers.getOrPut(dispatcher.uuid) { CopyOnWriteArrayList() }.add(IdentifiedModifier(identifiers.uuid) {
            config.getDoubleFromExpression("percent_faster", dispatcher.get())
        })
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        modifiers[dispatcher.uuid]?.removeIf { it.uuid == identifiers.uuid }
    }

    @EventHandler(
        priority = EventPriority.LOW,
        ignoreCancelled = true
    )
    /**
     * Speeds up arrows from a partly drawn bow as if fully drawn, based on the total percent faster.
     *
     * @param event The shoot bow event.
     */
    fun handle(event: EntityShootBowEvent) {
        val entity = event.entity

        val totalPercentFaster = modifiers[entity.uniqueId].orEmpty()
            .sumOf { it.modifier }
            .coerceAtMost(100.0)

        val multiplier = 1 - totalPercentFaster / 100

        val bowForce = event.charge.toDouble()

        if (bowForce < multiplier) {
            return
        }

        val force = min(a = 1.0 / bowForce, b = Double.MAX_VALUE)
        var velocity = event.projectile.velocity.multiply(force)

        if (velocity.length() > MAX_SPEED) {
            velocity = velocity.normalize().multiply(MAX_SPEED)
        }

        event.projectile.velocity = velocity
    }
}
