package com.willfp.eco.core.recipe

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.Recipe
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@Suppress("DEPRECATION")
internal class BukkitRecipeLookupTests {
    private val serverRecipes = mutableListOf<Recipe>()

    private fun item(material: Material, damage: Short = 0) = mockk<ItemStack> {
        every { type } returns material
        every { durability } returns damage
    }

    private fun recipe(result: ItemStack) = mockk<Recipe> {
        every { this@mockk.result } returns result
    }

    @BeforeEach
    fun setUp() {
        mockkStatic(Bukkit::class)
        every { Bukkit.recipeIterator() } answers { serverRecipes.iterator() }
        Recipes.invalidateBukkitRecipes()
    }

    @AfterEach
    fun tearDown() {
        Recipes.invalidateBukkitRecipes()
        unmockkStatic(Bukkit::class)
    }

    @Test
    fun `finds every recipe for the item in server order`() {
        val first = recipe(item(Material.STICK))
        val other = recipe(item(Material.STONE))
        val second = recipe(item(Material.STICK))
        serverRecipes += listOf(first, other, second)

        assertEquals(listOf(first, second), Recipes.getBukkitRecipesFor(item(Material.STICK)))
        assertTrue(Recipes.getBukkitRecipesFor(item(Material.DIRT)).isEmpty())
    }

    @Test
    fun `matches durability like Bukkit does`() {
        val undamaged = recipe(item(Material.BOW))
        serverRecipes += undamaged

        assertTrue(Recipes.getBukkitRecipesFor(item(Material.BOW, 5)).isEmpty())
        assertEquals(listOf(undamaged), Recipes.getBukkitRecipesFor(item(Material.BOW, -1)))
    }

    @Test
    fun `many lookups read the server recipes once`() {
        serverRecipes += recipe(item(Material.STICK))

        listOf(Material.STICK, Material.STONE, Material.DIRT).forEach { Recipes.getBukkitRecipesFor(item(it)) }

        verify(exactly = 1) { Bukkit.recipeIterator() }
    }

    @Test
    fun `recipe added after a lookup is found once invalidated`() {
        Recipes.getBukkitRecipesFor(item(Material.STICK))
        val added = recipe(item(Material.STICK))
        serverRecipes += added

        Recipes.invalidateBukkitRecipes()

        assertEquals(listOf(added), Recipes.getBukkitRecipesFor(item(Material.STICK)))
    }

    @Test
    fun `invalidating while the recipes are being read is not lost`() {
        val added = recipe(item(Material.STICK))
        every { Bukkit.recipeIterator() } answers {
            val snapshot = serverRecipes.toList().iterator()
            if (serverRecipes.isEmpty()) {
                serverRecipes += added
                Recipes.invalidateBukkitRecipes()
            }
            snapshot
        }

        Recipes.getBukkitRecipesFor(item(Material.STICK))

        assertEquals(listOf(added), Recipes.getBukkitRecipesFor(item(Material.STICK)))
    }
}
