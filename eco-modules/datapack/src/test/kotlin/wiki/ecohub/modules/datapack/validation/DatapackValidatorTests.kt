package wiki.ecohub.modules.datapack.validation

import org.bukkit.NamespacedKey
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.nms.PendingContent
import wiki.ecohub.core.nms.server.DatapackCodecProxy
import wiki.ecohub.modules.datapack.handle.DatapackEntry
import wiki.ecohub.modules.datapack.handle.pendingContentOf

internal class DatapackValidatorTests {
    /**
     * Stands in for the server's own codec. Rejects the exact content that killed a live 1.21.11
     * test server: a damage_type with an enum value that does not exist.
     *
     * It also models the behaviour that makes [PendingContent] necessary: some reference fields
     * resolve eagerly during decode, against the live registries plus whatever the same publish is
     * writing.
     */
    private object FakeCodec : DatapackCodecProxy {
        /** What the running server already has, standing in for the live registries. */
        private val live = setOf("minecraft:flower_plain")

        private val reference = Regex("\"(feature|biomes)\"\\s*:\\s*\"([^\"]+)\"")

        private val targets = mapOf(
            "feature" to "worldgen/configured_feature",
            "biomes" to "worldgen/biome"
        )

        override fun validate(registryDirPath: String, json: String, pending: PendingContent): String? {
            if (json.contains("NOT_A_VALID_SCALING")) {
                return "Unknown element name: NOT_A_VALID_SCALING; No key message_id in MapLike[...]"
            }

            for (match in reference.findAll(json)) {
                val (field, raw) = match.destructured
                val target = targets[field] ?: continue
                val isTag = raw.startsWith("#")
                val id = raw.removePrefix("#")

                val known = if (isTag) pending.tagsIn(target) else live + pending.elementsIn(target)

                if (id !in known) {
                    return if (isTag) {
                        "Missing tag: '$id' in 'minecraft:$target'"
                    } else {
                        "Failed to get element ResourceKey[minecraft:$target / $id]"
                    }
                }
            }

            return null
        }

        override fun validatableRegistries() = setOf(
            "damage_type",
            "worldgen/biome",
            "worldgen/placed_feature",
            "worldgen/structure"
        )
    }

    private fun entry(registry: String, key: String, content: String, namespace: String = "test") =
        DatapackEntry(registry, NamespacedKey(namespace, key), content.toByteArray(), true)

    @Test
    fun `valid content passes`() {
        val validator = DatapackValidator(FakeCodec)

        Assertions.assertNull(
            validator.validate(entry(registry = "damage_type", key = "custom", content = """{"scaling":"never","exhaustion":0.0}"""))
        )
    }

    @Test
    @DisplayName("the entry that killed a live server is rejected")
    fun `entry killed live server`() {
        val validator = DatapackValidator(FakeCodec)

        val error = validator.validate(
            entry(registry = "damage_type", key = "broken", content = """{"scaling":"NOT_A_VALID_SCALING","exhaustion":0.0}""", namespace = "badpack")
        )

        Assertions.assertNotNull(error)
        Assertions.assertTrue(error!!.contains("NOT_A_VALID_SCALING"), error)
    }

    @Test
    @DisplayName("malformed json is rejected before the codec sees it")
    fun `malformed json rejected before`() {
        val validator = DatapackValidator(FakeCodec)

        Assertions.assertNotNull(validator.validate(entry(registry = "damage_type", key = "broken", content = """{"scaling":}""")))
        Assertions.assertNotNull(validator.validate(entry(registry = "damage_type", key = "broken", content = "{a: 1}")))
    }

    @Test
    @DisplayName("a non-object top level is rejected")
    fun `non-object top level rejected`() {
        val validator = DatapackValidator(FakeCodec)

        Assertions.assertNotNull(validator.validate(entry(registry = "damage_type", key = "broken", content = "[1, 2]")))
    }

    @Test
    @DisplayName("an invalid registry directory is rejected")
    fun `invalid registry directory`() {
        val validator = DatapackValidator(FakeCodec)

        Assertions.assertNotNull(validator.validate(entry(registry = "Worldgen Biome", key = "thing", content = "{}")))
        Assertions.assertNotNull(validator.validate(entry(registry = "", key = "thing", content = "{}")))
    }

    @Test
    @DisplayName("path traversal in the id is rejected")
    fun `path traversal id rejected`() {
        val validator = DatapackValidator(FakeCodec)

        Assertions.assertNotNull(validator.validate(entry(registry = "worldgen/biome", key = "../escape", content = "{}")))
    }

    /**
     * Implementation notes:
     * - `Assertions.assertNull(validator.validate(entry(registry = "recipe", ke...`: recipe is not in validatableRegistries, so the codec tier is skipped.
     */
    @Test
    @DisplayName("registries with no reachable codec get syntax checks only")
    fun `registries no reachable codec`() {
        val validator = DatapackValidator(FakeCodec)

        Assertions.assertNull(validator.validate(entry(registry = "recipe", key = "thing", content = """{"scaling":"NOT_A_VALID_SCALING"}""")))
        Assertions.assertNotNull(validator.validate(entry(registry = "recipe", key = "thing", content = "{")))
    }

    @Test
    @DisplayName("a missing proxy degrades to syntax checks")
    fun `missing proxy degrades syntax`() {
        val validator = DatapackValidator(null)

        Assertions.assertNull(
            validator.validate(entry(registry = "damage_type", key = "broken", content = """{"scaling":"NOT_A_VALID_SCALING"}"""))
        )
        Assertions.assertNotNull(validator.validate(entry(registry = "damage_type", key = "broken", content = "{")))
    }

    @Test
    fun `a throwing proxy fails closed`() {
        val throwing = object : DatapackCodecProxy {
            override fun validate(registryDirPath: String, json: String, pending: PendingContent): String? =
                error("boom")

            override fun validatableRegistries() = setOf("damage_type")
        }

        Assertions.assertNotNull(DatapackValidator(throwing).validate(entry(registry = "damage_type", key = "thing", content = "{}")))
    }

    @Test
    @DisplayName("binary entries skip json checks")
    fun `binary entries skip json`() {
        val validator = DatapackValidator(FakeCodec)
        val binary = DatapackEntry("structure", NamespacedKey("test", "a"), byteArrayOf(0x0A, 0x00), false)

        Assertions.assertNull(validator.validate(binary))
    }

    @Test
    @DisplayName("a reference to an entry the same publish writes is accepted")
    fun `reference entry same publish`() {
        val validator = DatapackValidator(FakeCodec)

        val entries = listOf(
            entry(registry = "worldgen/configured_feature", key = "my_cf", content = """{"type":"minecraft:flower"}"""),
            entry(registry = "worldgen/placed_feature", key = "my_pf", content = """{"feature":"test:my_cf"}""")
        )

        Assertions.assertNull(validator.validate(entries[1], pendingContentOf(entries)))
    }

    @Test
    @DisplayName("a reference to an entry nobody writes is still rejected")
    fun `reference entry nobody writes`() {
        val validator = DatapackValidator(FakeCodec)

        val entries = listOf(entry(registry = "worldgen/placed_feature", key = "my_pf", content = """{"feature":"test:absent"}"""))
        val error = validator.validate(entries[0], pendingContentOf(entries))

        Assertions.assertNotNull(error)
        Assertions.assertTrue(error!!.contains("Failed to get element"), error)
    }

    @Test
    @DisplayName("a tag reference to a tag the same publish writes is accepted")
    fun `tag reference tag same publish`() {
        val validator = DatapackValidator(FakeCodec)

        val entries = listOf(
            entry(registry = "tags/worldgen/biome", key = "has_probe", content = """{"values":["test:my_biome"]}"""),
            entry(registry = "worldgen/structure", key = "my_structure", content = """{"biomes":"#test:has_probe"}""")
        )

        Assertions.assertNull(validator.validate(entries[1], pendingContentOf(entries)))
    }

    @Test
    @DisplayName("a tag reference to a tag nobody writes is still rejected")
    fun `tag reference tag nobody`() {
        val validator = DatapackValidator(FakeCodec)

        val entries = listOf(entry(registry = "worldgen/structure", key = "my_structure", content = """{"biomes":"#test:absent"}"""))
        val error = validator.validate(entries[0], pendingContentOf(entries))

        Assertions.assertNotNull(error)
        Assertions.assertTrue(error!!.contains("Missing tag"), error)
    }

    @Test
    @DisplayName("an entry written as a file still contributes the bare id")
    fun `entry written as file`() {
        val entries = listOf(
            entry(registry = "worldgen/configured_feature", key = "my_cf.json", content = """{"type":"minecraft:flower"}"""),
            entry(registry = "worldgen/structure", key = "my_structure.nbt", content = "not json")
        )

        val pending = pendingContentOf(entries)

        Assertions.assertEquals(setOf("test:my_cf"), pending.elementsIn("worldgen/configured_feature"))
        Assertions.assertEquals(setOf("test:my_structure"), pending.elementsIn("worldgen/structure"))
    }

    @Test
    @DisplayName("a reference to live content needs no pending set")
    fun `reference live content needs`() {
        val validator = DatapackValidator(FakeCodec)

        Assertions.assertNull(
            validator.validate(
                entry(registry = "worldgen/placed_feature", key = "my_pf", content = """{"feature":"minecraft:flower_plain"}""")
            )
        )
    }
}
