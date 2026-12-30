package wiki.ecohub.core.command

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.bukkit.Bukkit
import org.bukkit.Server
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.EcoPlugin

internal class CommandTests {
    private lateinit var plugin: EcoPlugin
    private lateinit var server: Server

    @BeforeEach
    fun setup() {
        plugin = mockk(relaxed = true)
        every { plugin.langYml.getMessage(any()) } answers { "msg:${firstArg<String>()}" }
        every { plugin.langYml.getNoPermission() } returns "msg:no-permission"

        server = mockk(relaxed = true)
        mockkStatic(Bukkit::class)
        every { Bukkit.getServer() } returns server
    }

    @AfterEach
    fun teardown() {
        unmockkStatic(Bukkit::class)
    }

    private fun console(): CommandSender = mockk(relaxed = true) {
        every { hasPermission(any<String>()) } returns true
    }

    private fun player(name: String = "Steve", vararg permissions: String): Player {
        val player = mockk<Player>(relaxed = true)
        every { player.name } returns name
        every { player.hasPermission(any<String>()) } answers { firstArg<String>() in permissions }

        return player
    }

    private fun EcoCommand.run(sender: CommandSender, vararg args: String) {
        onCommand(sender, mockk(), name, arrayOf(*args))
    }

    private fun EcoCommand.complete(sender: CommandSender, vararg args: String): List<String> =
        onTabComplete(sender, mockk(), name, arrayOf(*args))

    @Test
    fun `executes gets the args`() {
        var received: List<String>? = null
        val command = plugin.command("test", null) {
            executes { received = args }
        }

        command.run(console(), "a", "b")

        assertEquals(listOf("a", "b"), received)
    }

    @Test
    @DisplayName("subcommands route by name and drop it from the args")
    fun `subcommands route by name drop`() {
        var received: List<String>? = null
        val command = plugin.command("test", null) {
            subcommand("points") {
                subcommand("give") {
                    executes { received = args }
                }
            }
        }

        command.run(console(), "POINTS", "give", "Steve", "10")

        assertEquals(listOf("Steve", "10"), received)
    }

    @Test
    @DisplayName("no executor sends invalid command")
    fun `no executor sends invalid`() {
        val sender = console()
        val command = plugin.command("test", null) {
            subcommand("give") {}
        }

        command.run(sender)

        verify { sender.sendMessage("msg:invalid-command") }
    }

    @Test
    @DisplayName("players without the permission are told and nothing runs")
    fun `players without permission`() {
        var ran = false
        val sender = player(permissions = arrayOf("test.use"))
        val command = plugin.command(name = "test", permission = "test.use") {
            subcommand(name = "admin", permission = "test.admin") {
                executes { ran = true }
            }
        }

        command.run(sender, "admin")

        assertEquals(false, ran)
        verify { sender.sendMessage("msg:no-permission") }
    }

    @Test
    @DisplayName("subcommands inherit the parent permission")
    fun `subcommands inherit parent`() {
        var ran = false
        val command = plugin.command(name = "test", permission = "test.use") {
            subcommand("give") {
                executes { ran = true }
            }
        }

        command.run(player(permissions = arrayOf("test.use")), "give")

        assertTrue(ran)
    }

    @Test
    @DisplayName("console bypasses permissions on execution")
    fun `console bypasses permissions`() {
        var ran = false
        val sender = mockk<CommandSender>(relaxed = true) {
            every { hasPermission(any<String>()) } returns false
        }
        val command = plugin.command(name = "test", permission = "test.use") {
            executes { ran = true }
        }

        command.run(sender)

        assertTrue(ran)
    }

    @Test
    @DisplayName("playerCommand gives a player and rejects console")
    fun `playerCommand gives player`() {
        val consoleSender = console()
        val player = player()
        val received = mutableListOf<Player>()
        val command = plugin.playerCommand("test", null) {
            executes { received += sender }
        }

        command.run(consoleSender)
        command.run(player)

        assertEquals(listOf(player), received)
        verify { consoleSender.sendMessage("msg:not-player") }
    }

    @Test
    @DisplayName("subcommands of a player command get a player")
    fun `subcommands player command get`() {
        val player = player()
        val received = mutableListOf<Player>()
        val command = plugin.playerCommand("test", null) {
            subcommand("claim") {
                executes { received += sender }
            }
        }

        command.run(player, "claim")

        assertEquals(listOf(player), received)
    }

    @Test
    @DisplayName("playerSubcommand is players only inside a console command")
    fun `playerSubcommand players only`() {
        val consoleSender = console()
        val player = player()
        val received = mutableListOf<Player>()
        val command = plugin.command("test", null) {
            playerSubcommand("claim") {
                executes { received += sender }
            }
        }

        command.run(consoleSender, "claim")
        command.run(player, "claim")

        assertEquals(listOf(player), received)
        verify { consoleSender.sendMessage("msg:not-player") }
    }

    @Test
    @DisplayName("fail sends the lang message and stops")
    fun `fail sends lang message stops`() {
        val sender = console()
        var reached = false
        val command = plugin.command("test", null) {
            executes {
                fail("nope")
                @Suppress("UNREACHABLE_CODE")
                reached = true
            }
        }

        command.run(sender)

        assertEquals(false, reached)
        verify { sender.sendMessage("msg:nope") }
    }

    @Test
    @DisplayName("player argument reports missing and unknown players")
    fun `player argument reports`() {
        val sender = console()
        val steve = player("Steve")
        every { server.getPlayer("Steve") } returns steve
        every { server.getPlayer("Alex") } returns null
        val received = mutableListOf<Player>()
        val command = plugin.command("test", null) {
            executes { received += player(0) }
        }

        command.run(sender)
        command.run(sender, "Alex")
        command.run(sender, "Steve")

        assertEquals(listOf(steve), received)
        verify { sender.sendMessage("msg:must-specify-player") }
        verify { sender.sendMessage("msg:invalid-player") }
    }

    @Test
    @DisplayName("double argument reports missing and invalid amounts")
    fun `double argument reports`() {
        val sender = console()
        val received = mutableListOf<Double>()
        val command = plugin.command("test", null) {
            executes { received += double(0) }
        }

        command.run(sender)
        command.run(sender, "abc")
        command.run(sender, "2.5")

        assertEquals(listOf(2.5), received)
        verify { sender.sendMessage("msg:must-specify-amount") }
        verify { sender.sendMessage("msg:invalid-amount") }
    }

    @Test
    fun `reply fills placeholders`() {
        val sender = console()
        every { plugin.langYml.getMessage("given") } returns "gave %amount% to %playername%"
        val command = plugin.command("test", null) {
            executes { reply("given", "amount" to 5, "playername" to "Steve") }
        }

        command.run(sender)

        verify { sender.sendMessage("gave 5 to Steve") }
    }

    @Test
    @DisplayName("completion lists permitted subcommands matching what is typed")
    fun `completion lists permitted`() {
        val command = plugin.command(name = "test", permission = "test.use") {
            subcommand("give") {}
            subcommand("get") {}
            subcommand(name = "admin", permission = "test.admin") {}
        }

        val sender = player(permissions = arrayOf("test.use"))

        assertEquals(listOf("get", "give"), command.complete(sender, "g"))
        assertEquals(listOf("get", "give"), command.complete(sender, ""))
    }

    @Test
    @DisplayName("completion follows subcommands and filters and sorts results")
    fun `completion follows subcommands`() {
        val command = plugin.command("test", null) {
            subcommand("give") {
                completes { listOf("100", "5", "10", "1") }
            }
        }

        assertEquals(listOf("1", "10", "100"), command.complete(console(), "give", "1"))
    }

    @Test
    @DisplayName("completion is empty without the permission")
    fun `completion empty without`() {
        val command = plugin.command(name = "test", permission = "test.use") {
            completes { listOf("a") }
        }

        assertEquals(emptyList<String>(), command.complete(player(), ""))
    }

    @Test
    @DisplayName("player command completions are hidden from console")
    fun `player command completions`() {
        val command = plugin.playerCommand("test", null) {
            completes { listOf(sender.name) }
        }

        assertEquals(emptyList<String>(), command.complete(console(), ""))
        assertEquals(listOf("Steve"), command.complete(player(), ""))
    }

    @Test
    @DisplayName("aliases and description are kept")
    fun `aliases description kept`() {
        val command = plugin.command(name = "test", permission = "test.use") {
            aliases("t", "tst")
            description("A test command")
        }

        assertEquals(listOf("t", "tst"), command.aliases)
        assertEquals("A test command", command.description)
        assertEquals("test.use", command.permission)
    }
}
