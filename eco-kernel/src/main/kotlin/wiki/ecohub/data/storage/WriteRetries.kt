package wiki.ecohub.data.storage

private const val CEILING_ATTEMPT = 11

// A dropped write is silent data loss, so the handler waits far longer than the old ~124ms total
// before giving up. On sqlite busy_timeout already blocks instead of throwing, so reaching the end
// of this loop means something other than contention is wrong.
/** How many times a failed write is retried before it is given up. */
const val MAX_WRITE_RETRIES = 10
/** The longest wait between write retries, in milliseconds. */
const val RETRY_BACKOFF_CEILING_MILLIS = 2_000L

/** How long to wait before retry [attempt] of a failed write: doubling, capped at the ceiling. */
fun retryBackoffMillis(attempt: Int): Long =
    minOf(a = 1L shl attempt.coerceAtMost(CEILING_ATTEMPT), b = RETRY_BACKOFF_CEILING_MILLIS)
