package wiki.ecohub.game.world

import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import wiki.ecohub.game.sound.SoundUtils

/** Tests for looking up sounds by name. */
class SoundUtilsTests {
    /** A name that can't be a key is an unknown sound, not an error. */
    @ParameterizedTest
    @ValueSource(strings = ["", " ", "not a sound!", "bad namespace:sound", "a:b:c"])
    fun `invalid names have no sound`(name: String) {
        assertNull(SoundUtils.getSound(name))
    }
}
