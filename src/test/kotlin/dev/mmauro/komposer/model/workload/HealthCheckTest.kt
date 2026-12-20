package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.model.dockerComposeEscapedString
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import kotlin.time.Duration.Companion.milliseconds

private const val MAX_DURATION_MILLIS = 2L * 60 * 60 * 1000

fun Arb.Companion.healthCheck() = arbitrary {
    val duration = Arb.long(1L..MAX_DURATION_MILLIS).map { it.milliseconds }
    HealthCheck(
        test = Arb.healthCheckTest().orNull().bind(),
        interval = duration.orNull().bind(),
        timeout = duration.orNull().bind(),
        retries = Arb.int(0..10).orNull().bind(),
        startPeriod = duration.orNull().bind(),
        startInterval = duration.orNull().bind(),
    )
}

private fun Arb.Companion.healthCheckTest(): Arb<HealthCheck.Test> = Arb.choice(
    Arb.constant(HealthCheck.Test.None),
    Arb.list(Arb.dockerComposeEscapedString(minLength = 1), 1..3).map { HealthCheck.Test.Cmd(it) },
    Arb.dockerComposeEscapedString(minLength = 1).map { HealthCheck.Test.Shell(it) },
)
