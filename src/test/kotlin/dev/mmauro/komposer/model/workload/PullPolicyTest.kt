package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map
import kotlin.time.Duration.Companion.seconds

private const val MAX_INTERVAL_SECONDS = 30L * 24 * 3600

fun Arb.Companion.pullPolicy(): Arb<PullPolicy> = Arb.choice(
    Arb.constant(PullPolicy.Always),
    Arb.constant(PullPolicy.Never),
    Arb.constant(PullPolicy.Missing),
    Arb.constant(PullPolicy.Build),
    Arb.constant(PullPolicy.Refresh),
    Arb.constant(PullPolicy.Daily),
    Arb.constant(PullPolicy.Weekly),
    Arb.long(1L..MAX_INTERVAL_SECONDS).map { PullPolicy.Every(it.seconds) },
)
