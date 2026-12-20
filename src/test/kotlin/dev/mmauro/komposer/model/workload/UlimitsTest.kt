package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import me.saket.bytesize.ByteSize
import me.saket.bytesize.binaryBytes
import kotlin.time.Duration.Companion.microseconds
import kotlin.time.Duration.Companion.seconds

private const val MAX_LIMIT = 1L shl 30

fun Arb.Companion.ulimits() = arbitrary {
    val bytes: Arb<ByteSize> = Arb.long(0L..MAX_LIMIT).map { it.binaryBytes }
    val count = Arb.long(0L..MAX_LIMIT)
    Ulimits(
        addressSpace = Arb.limit(bytes).orNull().bind(),
        core = Arb.limit(bytes).orNull().bind(),
        cpu = Arb.limit(Arb.long(0L..MAX_LIMIT).map { it.seconds }).orNull().bind(),
        data = Arb.limit(bytes).orNull().bind(),
        fsize = Arb.limit(bytes).orNull().bind(),
        locks = Arb.limit(count).orNull().bind(),
        memlock = Arb.limit(bytes).orNull().bind(),
        msgqueue = Arb.limit(bytes).orNull().bind(),
        nice = Arb.limit(Arb.long(0L..40L)).orNull().bind(),
        nofile = Arb.limit(count).orNull().bind(),
        nproc = Arb.limit(count).orNull().bind(),
        rss = Arb.limit(bytes).orNull().bind(),
        rtprio = Arb.limit(Arb.long(0L..99L)).orNull().bind(),
        rttime = Arb.limit(Arb.long(0L..MAX_LIMIT).map { it.microseconds }).orNull().bind(),
        sigpending = Arb.limit(count).orNull().bind(),
        stack = Arb.limit(bytes).orNull().bind(),
    )
}

private fun <T : Comparable<T>> Arb.Companion.limit(value: Arb<T>) = arbitrary {
    val soft = value.orNull(0.1).bind()
    val hard = value.bind()
    when {
        soft == null -> Ulimits.Limit<T>(null, null)
        Arb.boolean().bind() -> Ulimits.Limit(soft, null)
        else -> Ulimits.Limit(minOf(soft, hard), maxOf(soft, hard))
    }
}
