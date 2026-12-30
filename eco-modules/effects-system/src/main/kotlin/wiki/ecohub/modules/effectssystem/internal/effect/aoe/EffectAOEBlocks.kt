package wiki.ecohub.modules.effectssystem.internal.effect.aoe

import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.game.world.toFloat3
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.trigger.TriggerData

private const val BLOCK_CENTRE = 0.5

/**
 * Runs a set of effects on all non-air blocks within an AOE shape.
 *
 * Reads `effects` and `shape`.
 */
object EffectAOEBlocks : Effect<AOECompileData>("aoe_blocks") {
    override val description = "Runs a set of effects on all non-air blocks within an AOE shape."
    override val categories = setOf("meta")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "effects",
            message = "You must specify the effects!",
            description = "The effects to run on each block within the AOE.",
            type = ArgType.EFFECT_LIST
        )
        require(name = "shape", message = "You must specify a valid shape!", getter = Config::getString) {
            AOEShapes[it] != null
        }
        describe(
            "shape",
            description = "The AOE shape to use.",
            type = ArgType.STRING,
            choices = listOf("circle", "cone", "offset_circle", "scan_in_front", "beam")
        )
        inherit { AOEShapes[it.getString("shape")] }
        describeInherit("Configuration for the selected AOE shape.")
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: AOECompileData): Boolean {
        val location = data.location?.clone()
            ?: data.dispatcher.location?.clone()
            ?: return false

        val dispatcherLocation = data.dispatcher.location

        if (dispatcherLocation != null && location.world == dispatcherLocation.world
                && location.distanceSquared(dispatcherLocation) <= 1.0
            ) {
            location.add(0.0, data.dispatcher.get<LivingEntity>()?.eyeHeight ?: 0.0, 0.0)
            location.direction = dispatcherLocation.direction
        }

        val shape = compileData.shape ?: return false

        for (block in shape.getBlocks(
            location = location.toFloat3(),
            direction = location.direction.toFloat3(),
            world = location.world,
            data
        ).filter { it.location.isReachable() }.filterNot { it.isEmpty }) {
            compileData.chain
                ?.trigger(
                    data.copy(
                        block = block,
                        location = block.location.add(BLOCK_CENTRE, BLOCK_CENTRE, BLOCK_CENTRE)
                    ).dispatch(data.dispatcher)
                )
        }

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): AOECompileData {
        return AOECompileData(
            AOEShapes.compile(config, context),
            Effects.compileRichChain(
                config,
                context.with("aoe effects")
            )
        )
    }
}
