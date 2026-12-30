package wiki.ecohub.rules

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import wiki.ecohub.config.CapturingLogger
import wiki.ecohub.config.Config
import wiki.ecohub.core.Eco
import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

@RequiresModule("absent-module")
object GatedTestMutator : Mutator<NoCompileData>("gated_test_mutator") {
    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData = data
}

@RequiresModule("present-module")
object PresentTestMutator : Mutator<NoCompileData>("present_test_mutator") {
    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData = data
}

object PlainTestMutator : Mutator<NoCompileData>("plain_test_mutator") {
    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData = data
}

class RequiresModuleTests {
    private val logger = CapturingLogger()

    @BeforeEach
    fun setUp() {
        val eco = mockk<Eco>(relaxed = true)
        every { eco.getEcoPlugin().modules["absent-module"] } returns null
        every { eco.getEcoPlugin().modules["present-module"] } returns mockk<Extension>()
        every { eco.getEcoPlugin().modules.failureReason("absent-module") } returns "SHA-256 not verified"
        mockkObject(Eco)
        every { Eco.get() } returns eco
    }

    @AfterEach
    fun tearDown() {
        unmockkObject(Eco)
    }

    @Test
    fun `absent module disables it`() {
        val plugin = mockk<BaseEcoPlugin>(relaxed = true)
        every { plugin.logger } returns logger.logger

        val disabled = LinkedHashMap<String, MutableList<String>>()
        val enabled = DisabledComponents.filterEnabled(
            listOf(GatedTestMutator, PresentTestMutator, PlainTestMutator),
            disabled
        )
        DisabledComponents.logDisabled(plugin, disabled)

        assertEquals(listOf(PresentTestMutator, PlainTestMutator), enabled)
        assertEquals(
            "Mutator gated_test_mutator is disabled: module absent-module did not load",
            DisabledComponents.message(kind = "Mutator", id = "gated_test_mutator")
        )
        assertNull(DisabledComponents.message(kind = "Mutator", id = "plain_test_mutator"))
        assertTrue(
            logger.warnings.any {
                it == "Module absent-module did not load (SHA-256 not verified): disabled gated_test_mutator"
            }
        )
    }

    @Test
    fun `stopped module unregisters it`() {
        val registered = mutableListOf<Any>()
        val disabled = LinkedHashMap<String, MutableList<String>>()

        DisabledComponents.registerEnabled(
            listOf(PresentTestMutator, PlainTestMutator),
            disabled,
            register = { registered.add(it) },
            unregister = { registered.remove(it) }
        )
        assertEquals(listOf(PresentTestMutator, PlainTestMutator), registered)

        DisabledComponents.moduleStopped("present-module")

        assertEquals(listOf(PlainTestMutator), registered)
        assertEquals(
            "Mutator present_test_mutator is disabled: module present-module did not load",
            DisabledComponents.message(kind = "Mutator", id = "present_test_mutator")
        )
    }
}
