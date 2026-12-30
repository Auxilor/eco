package wiki.ecohub.modules.effectssystem.external.edprisoncore.impl

import com.edwardbelt.edprison.modules.robots.RobotUtils
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Condition `has_edprison_robot`.
 *
 * Passes when the player owns the specified EDPrisonCore robot type.
 * Reads `robot`.
 */
object ConditionHasEdPrisonRobot : Condition<String?>("has_edprison_robot") {
    override val description = "Passes when the player owns the specified EDPrisonCore robot type."
    override val categories = setOf("player", "economy")
    override val additionalInfo = listOf("Requires the EDPrisonCore plugin.")

    override val arguments = arguments {
        require(
            name = "robot",
            message = "You must specify the robot type!",
            description = "The EDPrisonCore robot type the player must own.",
            type = ArgType.STRING
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: String?
    ): Boolean {
        val player = dispatcher.get<Player>()?.uniqueId ?: return false
        val robot = config.getString("robot")

        val playerRobots = RobotUtils.getPlayerRobots(player)

        return playerRobots.contains(robot)
    }

    override fun makeCompileData(config: Config, context: ViolationContext): String? {
        val robot = config.getString("robot")
        val validRobots = RobotUtils.getAllRobots()

        if (robot !in validRobots) {
            context.log(
                this,
                ConfigViolation(
                    param = "robot",
                    message = "You must specify the robot type! Valid robot types are: ${validRobots.joinToString(", ")}"
                )
            )
            return null
        }
        return robot
    }
}
