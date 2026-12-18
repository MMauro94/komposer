package dev.mmauro.komposer.model.service

import io.kotest.property.Arb
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull

fun Arb.Companion.restartPolicy() = Arb.choice(
    Arb.constant(RestartPolicy.No),
    Arb.onFailureRestartPolicy(),
    Arb.constant(RestartPolicy.Always),
    Arb.constant(RestartPolicy.UnlessStopped),
)

private fun Arb.Companion.onFailureRestartPolicy() = Arb.int(1..10)
    .orNull()
    .map { RestartPolicy.OnFailure(maxRetries = it) }
