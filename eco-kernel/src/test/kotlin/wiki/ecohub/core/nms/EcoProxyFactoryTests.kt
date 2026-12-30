package wiki.ecohub.core.nms

import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.concurrent.CountDownLatch

internal class EcoProxyFactoryTests {
    interface FirstProxy
    interface SecondProxy

    private fun plugin(): EcoPlugin = mockk(relaxed = true) {
        every { proxyPackage } returns "wiki.ecohub.proxy.fixture"
    }

    @Test
    @DisplayName("concurrent lookups do not corrupt the cache")
    fun `concurrent lookups do not`() {
        val factory = EcoProxyFactory(plugin())
        val start = CountDownLatch(1)
        val failures = mutableListOf<Throwable>()

        val threads = (1..8).map {
            Thread {
                start.await()
                repeat(2000) {
                    runCatching { factory.getProxy(FirstProxy::class.java) }
                    runCatching { factory.getProxy(SecondProxy::class.java) }
                }
            }.apply {
                setUncaughtExceptionHandler { _, e -> synchronized(failures) { failures.add(e) } }
            }
        }

        threads.forEach { it.start() }
        start.countDown()
        threads.forEach { it.join(30_000) }

        Assertions.assertTrue(threads.none { it.isAlive }) { "a lookup thread hung" }
        Assertions.assertTrue(failures.isEmpty()) { "threw: ${failures.joinToString()}" }
    }
}
