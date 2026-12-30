package wiki.ecohub.modules.effectssystem.internal.mutator.location

import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.Entity
import org.bukkit.util.RayTraceResult
import org.bukkit.util.Vector
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.world.fluidCollisionModeOf
import wiki.ecohub.game.world.reachableDistance
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import java.util.function.Predicate

/**
 * Sets the location to the position of the entity or block at the player's or victim's cursor.
 *
 * Registered as the `location_to_cursor` mutator. Reads `target` and `start`.
 */
object MutatorLocationToCursor : Mutator<NoCompileData>("location_to_cursor") {
    override val description = "Sets the location to the position of the entity or block at the player's or victim's cursor."

    override val categories = setOf("location")

    override val additionalInfo = listOf("Sets location to null if the raytrace hits nothing.")

    override val arguments = arguments {
        require(name = "target", message = "You must specify a target (block or entity)!", getter = Config::getString) {
            it in listOf("block", "entity")
        }
        describe(
            "target",
            description = "The entity or block to target with the raytrace.",
            type = ArgType.STRING,
            choices = listOf("block", "entity")
        )
        require(name = "start", message = "You must specify a start point! (player or victim)", getter = Config::getString) {
            it in listOf("player", "victim")
        }
        describe(
            "start",
            description = "The entity to raytrace from.",
            type = ArgType.STRING,
            choices = listOf("player", "victim")
        )
    }

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.PLAYER becomes TriggerParameter.LOCATION
        TriggerParameter.VICTIM becomes TriggerParameter.LOCATION
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val target = config.getString("target")
        val startingEntity = config.getString("start")

        val start = if (startingEntity.equals("player", true)) {
            data.player
        } else {
            data.victim
        }

        val isBlock = target.equals("block", true)
        val result = start?.let {
            traceRay(
                start.world,
                start = start.eyeLocation,
                direction = start.eyeLocation.direction,
                maxDistance = start.location.reachableDistance(plugin.configYml.getDouble("raytrace-distance")),
                includeFluids = false,
                ignorePassableBlocks = true,
                raySize = 0.0,
                filter = { entity -> !isBlock && entity != start }
            )
        } ?: return data.copy(location = null)

        val location = if (isBlock) result.hitBlock?.location else result.hitEntity?.location

        return data.copy(location = location)
    }

    private fun traceRay(
        world: World,
        start: Location,
        direction: Vector,
        maxDistance: Double,
        includeFluids: Boolean,
        ignorePassableBlocks: Boolean,
        raySize: Double,
        filter: (Entity) -> Boolean
    ): RayTraceResult? = world.rayTrace(
        start,
        direction,
        maxDistance,
        fluidCollisionModeOf(includeFluids),
        ignorePassableBlocks,
        raySize,
        Predicate<Entity> { filter(it) }
    )
}
