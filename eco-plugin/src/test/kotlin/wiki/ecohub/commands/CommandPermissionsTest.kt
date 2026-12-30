package wiki.ecohub.commands

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.bukkit.Bukkit
import org.bukkit.Server
import org.bukkit.permissions.PermissibleBase
import org.bukkit.permissions.ServerOperator
import org.bukkit.plugin.Plugin
import org.bukkit.plugin.PluginDescriptionFile
import org.bukkit.plugin.PluginManager
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The permissions in plugin.yml, resolved the way a server resolves them for a player who isn't an operator. */
class CommandPermissionsTest {
    private val plugin = mockk<Plugin>(relaxed = true) {
        every { isEnabled } returns true
    }

    @BeforeEach
    fun setUp() {
        val permissions = checkNotNull(javaClass.getResourceAsStream("/plugin.yml"))
            .use { PluginDescriptionFile(it) }
            .permissions
            .associateBy { it.name.lowercase() }

        val pluginManager = mockk<PluginManager>(relaxed = true) {
            every { getPermission(any()) } answers { permissions[firstArg<String>().lowercase()] }
            every { getDefaultPermissions(false) } returns
                permissions.values.filterTo(mutableSetOf()) { it.default.getValue(false) }
        }
        val server = mockk<Server>(relaxed = true)

        every { server.pluginManager } returns pluginManager
        mockkStatic(Bukkit::class)
        every { Bukkit.getServer() } returns server
        every { Bukkit.getPluginManager() } returns pluginManager
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic(Bukkit::class)
    }

    private fun allowedWith(vararg granted: String): Set<String> {
        val permissible = PermissibleBase(object : ServerOperator {
            override fun isOp() = false
            override fun setOp(value: Boolean) = Unit
        })
        granted.forEach { permissible.addAttachment(plugin, it, true) }

        return COMMANDS.filterTo(mutableSetOf()) { permissible.hasPermission("eco.command.$it") }
    }

    @Test
    fun `nothing is allowed by default`() {
        assertEquals(emptySet<String>(), allowedWith())
    }

    @Test
    fun `wildcards allow every command`() {
        for (wildcard in listOf("eco.*", "eco.command.*", "libreforge.*", "libreforge.command.*")) {
            assertEquals(COMMANDS, allowedWith(wildcard), wildcard)
        }
    }

    @Test
    fun `group wildcards stay in group`() {
        for (prefix in listOf("eco", "libreforge")) {
            for (group in listOf("points", "item_level")) {
                assertEquals(
                    COMMANDS.filterTo(mutableSetOf()) { it.startsWith(group) },
                    allowedWith("$prefix.command.$group.*"),
                    "$prefix.command.$group.*"
                )
            }
        }
    }

    @Test
    fun `old names give the new one`() {
        for (command in COMMANDS - "ecocore") {
            assertEquals(setOf(command), allowedWith("libreforge.command.$command"), command)
        }

        assertEquals(setOf("ecocore"), allowedWith("libreforge.command.libreforge"))
        assertEquals(setOf("ecocore"), allowedWith("libreforge.command.eco"))
    }

    private companion object {
        val COMMANDS = setOf(
            "ecocore", "reload", "debug", "trigger", "getitemdata",
            "points", "points.get", "points.give", "points.set", "points.take", "points.reset",
            "item_level", "item_level.give_xp", "item_level.give_level"
        )
    }
}
