package wiki.ecohub.core.event.armor

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class ArmorTypeTest {
    @Test
    fun `armor has a slot`() {
        val materials = listOf("golden_helmet", "player_head", "elytra", "iron_leggings", "turtle_helmet", "leather_boots")

        assertEquals(
            listOf(
                ArmorType.HELMET,
                ArmorType.HELMET,
                ArmorType.CHESTPLATE,
                ArmorType.LEGGINGS,
                ArmorType.HELMET,
                ArmorType.BOOTS
            ),
            materials.map(ArmorType::matchKey)
        )
    }

    @Test
    fun `other items have none`() {
        assertNull(ArmorType.matchKey("golden_sword"))
    }
}
