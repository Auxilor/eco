package com.willfp.eco.internal.items

import io.mockk.mockk
import io.mockk.verify
import org.bukkit.inventory.meta.ItemMeta
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class ArgParserAttributeTests {
    @Test
    fun `no args gives no predicate`() {
        val meta = mockk<ItemMeta>(relaxed = true)

        assertNull(ArgParserAttribute.parseArguments(emptyArray(), meta))
        verify(exactly = 0) { meta.addAttributeModifier(any(), any()) }
    }

    @Test
    fun `other args give no predicate`() {
        val meta = mockk<ItemMeta>(relaxed = true)

        assertNull(ArgParserAttribute.parseArguments(arrayOf("sharpness:5", "name:test"), meta))
    }
}
