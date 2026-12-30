package wiki.ecohub.data

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch

class ExternalDataStoreTest {
    @Test
    fun concurrentWritesAreAllVisible() {
        val threads = 8
        val perThread = 500
        val start = CountDownLatch(1)
        val failures = CopyOnWriteArrayList<Throwable>()

        val workers = List(threads) { id ->
            Thread {
                try {
                    start.await()
                    for (i in 0 until perThread) {
                        ExternalDataStore.put("key-$id-$i", i)
                    }
                } catch (e: Throwable) {
                    failures.add(e)
                }
            }.apply {
                setUncaughtExceptionHandler { _, e -> failures.add(e) }
            }
        }

        workers.forEach(Thread::start)
        start.countDown()
        workers.forEach(Thread::join)

        Assertions.assertTrue(failures.isEmpty()) { "threw: ${failures[0]}" }

        var missing = 0
        for (t in 0 until threads) {
            for (i in 0 until perThread) {
                if (ExternalDataStore.get("key-$t-$i", Int::class.javaObjectType) == null) {
                    missing++
                }
            }
        }

        Assertions.assertEquals(0, missing)
    }

    private class Stored(val text: String)

    @Test
    fun `adapters convert both ways`() {
        ExternalDataStore.registerAdapter(object : ExternalDataStoreObjectAdapter<StringBuilder, Stored>(
            StringBuilder::class.java,
            Stored::class.java
        ) {
            override fun toStoredObject(obj: StringBuilder): Stored = Stored(obj.toString())

            override fun toAccessedObject(obj: Stored): StringBuilder = StringBuilder(obj.text)
        })
        ExternalDataStore.put("adapted", StringBuilder("core"))

        Assertions.assertEquals("core", ExternalDataStore.get("adapted", Stored::class.java)?.text)
        Assertions.assertEquals("core", ExternalDataStore.get("adapted", StringBuilder::class.java)?.toString())
    }

    @Test
    fun `missing data has a default`() {
        ExternalDataStore.put("number", 1)

        Assertions.assertNull(ExternalDataStore.get("number", String::class.java))
        Assertions.assertEquals("a", ExternalDataStore.get("missing", String::class.java, "a"))
        Assertions.assertEquals("b", ExternalDataStore.get("missing", String::class.java) { "b" })
    }
}
