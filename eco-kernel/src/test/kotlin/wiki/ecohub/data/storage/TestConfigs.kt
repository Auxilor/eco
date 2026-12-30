package wiki.ecohub.data.storage

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.bukkit.NamespacedKey
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.section.EcoConfigSection
import wiki.ecohub.config.toMap
import wiki.ecohub.core.Eco
import wiki.ecohub.data.KeyRegistry

/**
 * The CONFIG key type serializes through [wiki.ecohub.config.readConfig], which reaches the
 * eco singleton, so a config round trip cannot be tested against a relaxed mock -- it has to answer
 * with a real config implementation.
 *
 * Implementation notes:
 * - `every { eco.createNamespacedKey(any(), any()) } answers`: A value's stored path and column are built from the key's string form, so a mocked key
 *   would read and write at a path no fixture can be written against.
 * - `every { eco.registerPersistentKey(any()) } answers { KeyRegistry.regis...`: getSavedUUIDs decides which tables to scan from the key registry, which is where the real
 *   implementation routes key registration.
 */
fun stubEcoConfigFactory() {
    val eco = mockk<Eco>(relaxed = true)

    every { eco.createConfig(any<String>(), any<ConfigType>()) } answers {
        val type = secondArg<ConfigType>()
        EcoConfigSection(type, type.toMap(firstArg<String>()))
    }

    every { eco.createConfig(any<Map<String, Any>>(), any<ConfigType>()) } answers {
        EcoConfigSection(secondArg(), firstArg<Map<String, Any>>())
    }

    every { eco.createNamespacedKey(any(), any()) } answers {
        NamespacedKey(firstArg<String>(), secondArg<String>())
    }

    every { eco.registerPersistentKey(any()) } answers { KeyRegistry.registerKey(firstArg()) }

    mockkObject(Eco)
    every { Eco.get() } returns eco
}

fun unstubEcoConfigFactory() {
    unmockkObject(Eco)
}

fun configOf(vararg values: Pair<String, Any?>): Config =
    EcoConfigSection(ConfigType.YAML, mapOf(*values))
