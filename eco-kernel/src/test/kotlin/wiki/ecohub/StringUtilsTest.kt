package wiki.ecohub

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import wiki.ecohub.ui.text.StringUtils

class StringUtilsTest {
    @Test
    fun testSplitAround() {
        Assertions.assertArrayEquals(
            arrayOf("one", "two"),
            StringUtils.splitAround(input = "one ? two", separator = "?")
        )
        Assertions.assertArrayEquals(
            arrayOf("one? two"),
            StringUtils.splitAround(input = "one? two", separator = "?")
        )
        Assertions.assertArrayEquals(
            arrayOf("one", "two", "three"),
            StringUtils.splitAround(input = "one ? two ? three", separator = "?")
        )
        Assertions.assertArrayEquals(
            arrayOf("one", "two"),
            StringUtils.splitAround(input = "one || two", separator = "||")
        )
        Assertions.assertArrayEquals(
            arrayOf("one|| two"),
            StringUtils.splitAround(input = "one|| two", separator = "||")
        )
    }
}
