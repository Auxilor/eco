package wiki.ecohub.modules.effectssystem.internal.effect.world

import org.bukkit.event.Listener
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Creates one or more explosions at the trigger location.
 *
 * Reads `amount`, `power`, `player_as_damager`, `create_fire` and `break_blocks`.
 */
object EffectCreateExplosion : Effect<NoCompileData>("create_explosion"), Listener {
    override val description = "Creates one or more explosions at the trigger location."
    override val categories = setOf("world", "combat")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of explosions!",
            description = "The number of explosions to create (one per tick). Supports expressions.",
            type = ArgType.EXPRESSION
        )
        require(
            name = "power",
            message = "You must specify the explosion power!",
            description = "The explosion power. Vanilla TNT is 4. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        optional(
            "player_as_damager",
            description = "If true, the player is attributed as the source of explosion damage.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "create_fire",
            description = "Whether the explosion creates fire.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
        optional(
            "break_blocks",
            description = "Whether the explosion breaks blocks.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val location = data.location ?: return false
        val world = location.world ?: return false

        val damager = config.getBoolOrNull("player_as_damager") == true
        val source = if (damager) data.player else null

        val amount = config.getIntFromExpression("amount", data)
        val power = config.getDoubleFromExpression("power", data)
        val fire = config.getBoolOrNull("create_fire") != false
        val breakBlocks = config.getBoolOrNull("break_blocks") != false

        for (i in 1..amount) {
            plugin.scheduler.atLocation(location).runLater(i.toLong()) {
                world.createExplosion(location, power.toFloat(), fire, breakBlocks, source)
                }
            }
        return true
    }
}
