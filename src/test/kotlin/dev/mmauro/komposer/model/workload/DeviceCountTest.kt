package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.map

fun Arb.Companion.deviceCount(): Arb<DeviceCount> = Arb.choice(
    Arb.constant(DeviceCount.All),
    Arb.int(0..4).map { DeviceCount.Exactly(it) },
)
