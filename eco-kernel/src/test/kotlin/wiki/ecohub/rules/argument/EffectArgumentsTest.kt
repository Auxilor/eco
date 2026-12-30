package wiki.ecohub.rules.argument

import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import wiki.ecohub.config.Config

class EffectArgumentsTest {
    private val price = mockk<Config>()

    @Test
    fun `price section is an argument`() {
        assertEquals(listOf("price"), compiled(price))
    }

    @Test
    fun `plain price is not an argument`() {
        assertEquals(emptyList<String>(), compiled(null))
    }

    private fun compiled(section: Config?): List<String> {
        val config = mockk<Config> {
            every { getKeys(false) } returns listOf("price")
            every { getSubsectionOrNull("price") } returns section
        }

        return EffectArguments.compile(config, mockk(relaxed = true)).map { it.argument.id }
    }
}
