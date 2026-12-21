package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.model.network.ipAddress
import io.kotest.property.Arb
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.domain
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.set

fun Arb.Companion.extraHosts(): Arb<Map<String, Set<HostAddress>>> = Arb.map(
    Arb.domain(),
    Arb.set(Arb.hostAddress(), 1..2),
    maxSize = 3,
)

private fun Arb.Companion.hostAddress(): Arb<HostAddress> = Arb.choice(
    Arb.ipAddress().map { HostAddress.Ip(it) },
    Arb.constant(HostAddress.HostGateway),
)
