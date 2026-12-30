package wiki.ecohub.core.platform

import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.unmockkStatic
import io.mockk.verify
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.permissions.Permission
import org.bukkit.plugin.PluginManager
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PermissionRegistrationTest {
    private val pluginManager = mockk<PluginManager>()
    private val permission = mockk<Permission>()

    @Test
    fun addsOnceWhenNothingFails() {
        every { pluginManager.addPermission(permission) } just runs

        pluginManager.registerPermission(permission)

        verify(exactly = 1) { pluginManager.addPermission(permission) }
        verify(exactly = 0) { permission.recalculatePermissibles() }
    }

    @Test
    fun recalculatesAfterAFailure() {
        every { pluginManager.addPermission(permission) } throws NullPointerException()
        every { permission.recalculatePermissibles() } throws NullPointerException() andThenAnswer { }

        pluginManager.registerPermission(permission)

        verify(exactly = 1) { pluginManager.addPermission(permission) }
        verify(exactly = 2) { permission.recalculatePermissibles() }
    }

    @Test
    fun parentFailureStillRegisters() {
        val parent = mockk<Permission>()
        every { permission.addParent(parent, true) } throws NullPointerException()
        every { parent.recalculatePermissibles() } just runs
        every { pluginManager.addPermission(permission) } just runs

        pluginManager.registerPermission(permission, parent)

        verify(exactly = 1) { parent.recalculatePermissibles() }
        verify(exactly = 1) { pluginManager.addPermission(permission) }
    }

    @Test
    fun otherFailuresAreThrown() {
        every { pluginManager.addPermission(permission) } throws IllegalArgumentException()

        assertThrows<IllegalArgumentException> { pluginManager.registerPermission(permission) }
    }

    @Test
    fun abandonedSenderIsPassedOver() {
        val player = mockk<Player>()
        every { player.recalculatePermissions() } just runs
        every { pluginManager.addPermission(permission) } throws NullPointerException()
        every { permission.recalculatePermissibles() } throws NullPointerException()
        mockkStatic(Bukkit::class)
        every { Bukkit.getOnlinePlayers() } returns listOf(player)

        pluginManager.registerPermission(permission)
        unmockkStatic(Bukkit::class)

        verify(exactly = 1) { player.recalculatePermissions() }
    }
}
