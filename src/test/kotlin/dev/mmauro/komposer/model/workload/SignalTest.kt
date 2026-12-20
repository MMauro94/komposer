package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.map

fun Arb.Companion.signal(): Arb<Signal> = Arb.choice(
    Arb.enum<Signal.Standard>(),
    Arb.int(0..Signal.RealTime.MAX_OFFSET).map { Signal.RealTime(it) },
)
