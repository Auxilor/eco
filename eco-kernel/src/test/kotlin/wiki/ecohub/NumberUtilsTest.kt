package wiki.ecohub

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import wiki.ecohub.math.NumberUtils

class NumberUtilsTest {
    @Test
    fun testFormatDouble() {
        Assertions.assertEquals("3", NumberUtils.format(3.0))
    }

    @Test
    fun testFormatRoundsToWhole() {
        Assertions.assertEquals("2", NumberUtils.format(1.999))
        Assertions.assertEquals("-2", NumberUtils.format(-1.999))
        Assertions.assertEquals("0", NumberUtils.format(-0.001))
    }

    @Test
    fun testLog2() {
        Assertions.assertEquals(1, NumberUtils.log2(2))
    }

    @Test
    fun testNumerals() {
        Assertions.assertEquals(4, NumberUtils.fromNumeral("IV"))
        Assertions.assertEquals(9, NumberUtils.fromNumeral("IX"))
        Assertions.assertEquals("XIV", NumberUtils.toNumeral(14))
        Assertions.assertEquals("XXI", NumberUtils.toNumeral(21))
    }
}
