package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.pattern

fun Arb.Companion.pidMode(): Arb<PidMode> = Arb.choice(
    Arb.constant(PidMode.Host),
    Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]{1,62}").map { PidMode.Container(it) },
)
