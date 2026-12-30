package wiki.ecohub.rules.holder

import org.bukkit.Bukkit
import wiki.ecohub.core.platform.ownsGlobal
import wiki.ecohub.core.plugin
import wiki.ecohub.util.attemptExternal
import java.util.Collections
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.logging.Level

/**
 * Holds back marks made off the flush thread, or during a flush, until the next flush.
 */
internal class HolderMarks {
    private val offThreadMarks = ConcurrentLinkedQueue<() -> Unit>()

    private val nextFlushMarks: MutableList<() -> Unit> = Collections.synchronizedList(ArrayList())

    /** If a flush is running. */
    @Volatile
    var isFlushing = false
        private set

    /** If this is the thread flushes run on. */
    val isFlushThread: Boolean
        get() = Bukkit.getServer().ownsGlobal()

    /** Runs [action] now, or in the next flush if off the flush thread or during a flush. */
    fun mark(action: () -> Unit) {
        when {
            !isFlushThread -> {
                offThreadMarks.add(action)
            }

            isFlushing -> {
                nextFlushMarks.add(action)
            }

            else -> {
                action()
            }
        }
    }

    /**
     * Run [action] now on the flush thread, or queue it for the next flush.
     */
    fun onFlushThread(action: () -> Unit) {
        if (isFlushThread) {
            action()
        } else {
            offThreadMarks.add(action)
        }
    }

    /** Runs everything held back. */
    fun applyAll() {
        while (true) {
            val action = offThreadMarks.poll() ?: break
            guarded("apply a mark", action)
        }

        val marks = nextFlushMarks.toList()
        nextFlushMarks.clear()
        marks.forEach { guarded("apply a mark", it) }
    }

    /** Runs [block] as a flush, during which marks are held back. */
    inline fun flush(block: () -> Unit) {
        isFlushing = true
        try {
            block()
        } finally {
            isFlushing = false
        }
    }

    /** Drops everything held back. */
    fun clear() {
        offThreadMarks.clear()
        nextFlushMarks.clear()
    }
}

/** Runs [block], logging anything it throws as a failure to do [what]. */
internal inline fun guarded(what: String, block: () -> Unit) {
    attemptExternal(block).onFailure { e ->
        if (e is LinkageError) {
            plugin.logger.warning("Failed to $what: ${e.message.orEmpty()}")
        } else {
            plugin.logger.log(Level.WARNING, "Failed to $what", e)
        }
    }
}
