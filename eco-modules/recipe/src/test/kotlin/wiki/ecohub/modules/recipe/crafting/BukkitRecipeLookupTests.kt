package wiki.ecohub.modules.recipe.crafting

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
import java.util.concurrent.CopyOnWriteArrayList

@Suppress("DEPRECATION")
internal class BukkitRecipeLookupTests {
    private val serverRecipes = CopyOnWriteArrayList<Recipe>()

    private fun item(material: Material, damage: Short = 0) = mockk<ItemStack> {
        every { type } returns material
        every { durability } returns damage
    }

    private fun recipe(output: ItemStack) = mockk<Recipe> {
        every { result } returns output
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
    fun `finds recipes in server order`() {
        val first = recipe(item(Material.STICK))
        val other = recipe(item(Material.STONE))
        val second = recipe(item(Material.STICK))
        serverRecipes += listOf(first, other, second)

        assertEquals(listOf(first, second), Recipes.getBukkitRecipesFor(item(Material.STICK)))
        assertTrue(Recipes.getBukkitRecipesFor(item(Material.DIRT)).isEmpty())
    }

    @Test
    fun `matches durability like Bukkit`() {
        val undamaged = recipe(item(Material.BOW))
        serverRecipes += undamaged

        assertTrue(Recipes.getBukkitRecipesFor(item(Material.BOW, 5)).isEmpty())
        assertEquals(listOf(undamaged), Recipes.getBukkitRecipesFor(item(Material.BOW, -1)))
    }

    @Test
    fun `many lookups read recipes once`() {
        serverRecipes += recipe(item(Material.STICK))

        listOf(Material.STICK, Material.STONE, Material.DIRT).forEach { Recipes.getBukkitRecipesFor(item(it)) }

        verify(exactly = 1) { Bukkit.recipeIterator() }
    }

    @Test
    fun `invalidating finds new recipes`() {
        Recipes.getBukkitRecipesFor(item(Material.STICK))
        val added = recipe(item(Material.STICK))
        serverRecipes += added

        Recipes.invalidateBukkitRecipes()

        assertEquals(listOf(added), Recipes.getBukkitRecipesFor(item(Material.STICK)))
    }

    @Test
    fun `invalidating mid-read is kept`() {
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
