package wiki.ecohub.data.profile

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.util.UUID

class ProfileSyncMessageTests {
    @Test
    @DisplayName("a message round trips, with a pipe in the field")
    fun `message round trips, pipe`() {
        val message = ProfileSyncMessage("server", UUID.randomUUID(), "eco:a|b")

        assertEquals(message, ProfileSyncMessage.parse(message.encode()))
    }

    @Test
    fun `anything else is not a message`() {
        assertNull(ProfileSyncMessage.parse("garbage"))
        assertNull(ProfileSyncMessage.parse("server|not-a-uuid|eco:key"))
    }
}
