package wiki.ecohub.modules.datapack.validation

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.modules.datapack.publish.JsonCanonicaliser

internal class PackMcmetaTests {
    @Test
    @DisplayName("the pre-1_21_9 version json shape is read")
    fun `pre-1_21_9 version json shape`() {
        Assertions.assertEquals(
            PackFormat(major = 81, minor = 0),
            PackMcmeta.parseVersionJson("""{"id":"1.21.8","pack_version":{"resource":64,"data":81}}""")
        )
    }

    /**
     * Implementation notes:
     * - `val cases = mapOf`: The shape changed at 1.21.9, from {"data": 81} to {"data_major": 88, "data_minor": 0}.
     */
    @Test
    @DisplayName("the post-1_21_9 version json shape is read")
    fun `post-1_21_9 version json shape`() {
        val cases = mapOf(
            88 to 0,
            94 to 1,
            101 to 1,
            107 to 1
        )

        for ((major, minor) in cases) {
            Assertions.assertEquals(
                PackFormat(major, minor),
                PackMcmeta.parseVersionJson(
                    """{"pack_version":{"resource_major":1,"data_major":$major,"data_minor":$minor}}"""
                )
            )
        }
    }

    @Test
    @DisplayName("a version json with no pack version yields null")
    fun `version json no pack version`() {
        Assertions.assertNull(PackMcmeta.parseVersionJson("""{"id":"1.21.8"}"""))
        Assertions.assertNull(PackMcmeta.parseVersionJson("""{"pack_version":{"resource":64}}"""))
        Assertions.assertNull(PackMcmeta.parseVersionJson("not json"))
    }

    @Test
    @DisplayName("the supported range spans from the minimum to the running server")
    fun `supported range spans from`() {
        for (format in listOf(48, 57, 61, 71, 80, 81, 88, 94, 101, 107)) {
            val mcmeta = PackMcmeta.generate("TestPlugin (eco)", PackFormat(format))
            val pack = JsonCanonicaliser.parseStrict(mcmeta).asJsonObject.getAsJsonObject("pack")

            Assertions.assertEquals(PackMcmeta.MIN_FORMAT, pack.get("pack_format").asInt)
            Assertions.assertEquals(PackMcmeta.MIN_FORMAT, pack.get("min_format").asInt)
            Assertions.assertEquals(format, pack.get("max_format").asInt)

            val supported = pack.getAsJsonObject("supported_formats")
            Assertions.assertEquals(PackMcmeta.MIN_FORMAT, supported.get("min_inclusive").asInt)
            Assertions.assertEquals(format, supported.get("max_inclusive").asInt)
        }
    }

    @Test
    @DisplayName("a server older than the minimum does not produce an inverted range")
    fun `server older than minimum does`() {
        val mcmeta = PackMcmeta.generate("TestPlugin (eco)", PackFormat(10))
        val pack = JsonCanonicaliser.parseStrict(mcmeta).asJsonObject.getAsJsonObject("pack")

        Assertions.assertEquals(PackMcmeta.MIN_FORMAT, pack.get("max_format").asInt)
    }

    /**
     * Implementation notes:
     * - `val mcmeta = PackMcmeta.generate("TestPlugin (eco)", null)`: Clamping to MIN_FORMAT would read as incompatible on every newer server, and an
     *   incompatible pack is never enabled, so the content would not load at all.
     */
    @Test
    @DisplayName("an unreadable server format declares an open-ended range")
    fun `unreadable server format`() {
        val mcmeta = PackMcmeta.generate("TestPlugin (eco)", null)
        val pack = JsonCanonicaliser.parseStrict(mcmeta).asJsonObject.getAsJsonObject("pack")

        Assertions.assertEquals(PackMcmeta.MIN_FORMAT, pack.get("min_format").asInt)
        Assertions.assertEquals(Int.MAX_VALUE, pack.get("max_format").asInt)
        Assertions.assertEquals(
            Int.MAX_VALUE,
            pack.getAsJsonObject("supported_formats").get("max_inclusive").asInt
        )
    }

    @Test
    fun `generation is deterministic`() {
        Assertions.assertEquals(
            PackMcmeta.generate("A (eco)", PackFormat(major = 94, minor = 1)),
            PackMcmeta.generate("A (eco)", PackFormat(major = 94, minor = 1))
        )
    }
}
