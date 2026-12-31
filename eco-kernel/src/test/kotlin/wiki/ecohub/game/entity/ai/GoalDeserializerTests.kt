package wiki.ecohub.game.entity.ai

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.data.storage.configOf

class GoalDeserializerTests {
    private data class Goal(val speed: Double, val range: Int?) : EntityGoal<Mob>

    private class Deserializer : EntityGoalDeserializer<Goal>(NamespacedKey.minecraft("goal")) {
        override val arguments = arguments {
            require(name = "speed", message = "You must specify the speed!", type = ArgType.DOUBLE)
            optional(name = "range", type = ArgType.INT)
        }

        override fun create(config: Config): Goal = Goal(config.getDouble("speed"), config.getIntOrNull("range"))
    }

    private val deserializer = Deserializer()

    @Test
    fun `goals need required arguments`() {
        assertEquals(Goal(speed = 1.5, range = null), deserializer.deserialize(configOf("speed" to 1.5)))
        assertNull(deserializer.deserialize(configOf("range" to 5)))
    }

    @Test
    fun `goals are found by key`() {
        assertEquals("minecraft:goal", deserializer.key.toString())
    }
}
