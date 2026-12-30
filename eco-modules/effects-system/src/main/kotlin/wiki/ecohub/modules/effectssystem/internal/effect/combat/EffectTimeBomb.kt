package wiki.ecohub.modules.effectssystem.internal.effect.combat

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
 * Marks the victim to explode after a fuse delay, with an optional glow effect while the timer counts
 * down.
 *
 * Reads `fuse`, `power`, `break_blocks` and `glow`.
 */
object EffectTimeBomb : Effect<NoCompileData>("time_bomb") {
    override val description = "Marks the victim to explode after a fuse delay, with an optional glow effect while the timer counts down."
    override val categories = setOf("combat", "world")

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override val arguments = arguments {
        require(
            name = "fuse",
            message = "You must specify the fuse duration in ticks!",
            description = "How many ticks before the explosion occurs. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
        require(
            name = "power",
            message = "You must specify the explosion power!",
            description = "The power of the explosion. Vanilla TNT is 4. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        optional(
            "break_blocks",
            description = "Whether the explosion breaks blocks.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "glow",
            description = "Whether the victim glows while waiting for the explosion.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val victim = data.victim ?: return false
        val fuse = config.getIntFromExpression("fuse", data)
        val power = config.getDoubleFromExpression("power", data)
        val breakBlocks = config.getBoolOrNull("break_blocks") == true
        val glow = config.getBoolOrNull("glow") != false

        if (glow) victim.isGlowing = true

        plugin.scheduler.onEntity(victim).runLater(fuse.toLong()) {
            if (glow) victim.isGlowing = false
            if (!victim.isDead) {
                val loc = victim.location
                loc.world?.createExplosion(loc, power.toFloat(), false, breakBlocks, victim)
            }
        }

        return true
    }
}
