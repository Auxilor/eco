package wiki.ecohub.modules.datapack.publish

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

internal class LifecycleClassifierTests {
    @Test
    @DisplayName("the reloadable set is exactly the seven known registries")
    fun `reloadable set exactly seven`() {
        Assertions.assertEquals(
            setOf("recipe", "advancement", "function", "tags", "loot_table", "predicate", "item_modifier"),
            LifecycleClassifier.RELOADABLE
        )
    }

    @Test
    @DisplayName("reloadable registries are reloadable")
    fun `reloadable registries`() {
        for (registry in LifecycleClassifier.RELOADABLE) {
            Assertions.assertTrue(LifecycleClassifier.isReloadable(registry), registry)
        }
    }

    @Test
    @DisplayName("tag subdirectories are reloadable")
    fun `tag subdirectories reloadable`() {
        Assertions.assertTrue(LifecycleClassifier.isReloadable("tags/block"))
        Assertions.assertTrue(LifecycleClassifier.isReloadable("tags/worldgen/biome"))
    }

    @Test
    @DisplayName("bootstrap registries are not reloadable")
    fun `bootstrap registries not`() {
        for (registry in listOf("worldgen/biome", "dimension", "dimension_type", "enchantment", "damage_type")) {
            Assertions.assertFalse(LifecycleClassifier.isReloadable(registry), registry)
        }
    }

    /**
     * Implementation notes:
     * - `Assertions.assertFalse(LifecycleClassifier.isReloadable("worldgen/feat...`: The default must fail towards a needless restart prompt, never towards silently
     *   reporting that content is live when it is not.
     */
    @Test
    @DisplayName("unknown registries default to bootstrap")
    fun `unknown registries default`() {
        Assertions.assertFalse(LifecycleClassifier.isReloadable("worldgen/feature_type"))
        Assertions.assertFalse(LifecycleClassifier.isReloadable("something_mojang_adds_in_26_3"))
    }

    @Test
    @DisplayName("leading and trailing slashes and casing are ignored")
    fun `leading trailing slashes`() {
        Assertions.assertTrue(LifecycleClassifier.isReloadable("/recipe/"))
        Assertions.assertTrue(LifecycleClassifier.isReloadable("Recipe"))
    }

    @Test
    @DisplayName("a restart is required if any registry is bootstrap-only")
    fun `restart required if any`() {
        Assertions.assertFalse(LifecycleClassifier.requiresRestart(listOf("recipe", "advancement")))
        Assertions.assertTrue(LifecycleClassifier.requiresRestart(listOf("recipe", "worldgen/biome")))
        Assertions.assertFalse(LifecycleClassifier.requiresRestart(emptyList()))
    }

    @Test
    @DisplayName("registries that merely start with a reloadable name are not reloadable")
    fun `registries merely start`() {
        Assertions.assertFalse(LifecycleClassifier.isReloadable("recipe_type"))
        Assertions.assertFalse(LifecycleClassifier.isReloadable("functions"))
    }
}
