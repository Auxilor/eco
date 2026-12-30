package wiki.ecohub.core.plugin.startup

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

class FoliaSupportTest {
    @Test
    fun supportedOffFolia() {
        Assertions.assertFalse(FoliaSupport.isUnsupported("Anything"))
    }

    @Test
    fun requireDoesNotThrowOffFolia() {
        Assertions.assertDoesNotThrow { FoliaSupport.requireSupported("Anything") }
    }
}
