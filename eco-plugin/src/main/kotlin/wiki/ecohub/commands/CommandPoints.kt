package wiki.ecohub.commands

import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import wiki.ecohub.core.price.PointsMap
import wiki.ecohub.core.price.globalPoints
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.game.entity.player.points
import wiki.ecohub.ui.text.toFriendlyPointName

private const val AMOUNT_ARGUMENT = 3

private val AMOUNT_SUGGESTIONS = listOf("1", "5", "10", "100", "1000")

/** `/ecocore points`: gets, gives, sets, takes and resets the points of a player or the server. */
internal fun CommandBuilder<CommandSender>.pointsCommand() = subcommand(name = "points", permission = "eco.command.points") {
    subcommand(name = "get", permission = "eco.command.points.get") {
        executes {
            val target = argument(0, "must-specify-player")
            val player = Bukkit.getServer().getPlayer(target)

            if (player == null && !target.equals("global", ignoreCase = true)) {
                fail("invalid-player")
            }

            val point = argument(1, "must-specify-point")

            reply(
                "points-amount",
                "playername" to (player?.name ?: "server"),
                "point" to point.toFriendlyPointName(),
                "amount" to (player?.run { points[point] } ?: globalPoints[point]).toNiceString()
            )
        }

        completes {
            when (args.size) {
                1 -> playerNames() + "global"
                2 -> listOf("point")
                else -> emptyList()
            }
        }
    }

    pointsChange(name = "give", message = "points-given") { point, amount -> add(point, amount) }
    pointsChange(name = "set", message = "points-set") { point, amount -> set(point, amount) }
    pointsChange(name = "take", message = "points-taken") { point, amount -> add(point, -amount) }
    pointsChange(name = "reset", message = "points-reset", hasAmount = false) { point, amount -> set(point, amount) }
}

private fun CommandBuilder<CommandSender>.pointsChange(
    name: String,
    message: String,
    hasAmount: Boolean = true,
    change: PointsMap.(String, Double) -> Unit
) = subcommand(name, "eco.command.points.$name") {
    executes {
        val target = argument(0, "must-specify-player")
        val point = argument(1, "must-specify-point")
        val amount = if (hasAmount) double(2) else 0.0
        val pointPlaceholder = "point" to point.toFriendlyPointName()
        val amountPlaceholder = "amount" to amount.toNiceString()

        when {
            target.equals("global", ignoreCase = true) -> {
                globalPoints.change(point, amount)
                reply(message, "playername" to "server", pointPlaceholder, amountPlaceholder)
            }

            target == "*" -> {
                Bukkit.getServer().onlinePlayers.forEach { it.points.change(point, amount) }
                reply("$message-all", pointPlaceholder, amountPlaceholder)
            }

            else -> {
                val player = player(0)
                player.points.change(point, amount)
                reply(message, "playername" to player.name, pointPlaceholder, amountPlaceholder)
            }
        }
    }

    completes {
        when (args.size) {
            1 -> playerNames() + "global" + "*"
            2 -> listOf("point")
            AMOUNT_ARGUMENT -> if (hasAmount) AMOUNT_SUGGESTIONS else emptyList()
            else -> emptyList()
        }
    }
}
