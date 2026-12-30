package wiki.ecohub.core

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.startup.Prerequisite

class PrerequisiteFoliaTest {
    @Test
    fun notMetOffFolia() {
        Assertions.assertFalse(Prerequisite.HAS_FOLIA.isMet)
    }

    @Test
    fun hasADescription() {
        Assertions.assertFalse(Prerequisite.HAS_FOLIA.description.isEmpty())
    }
}
