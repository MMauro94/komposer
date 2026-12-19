package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.orNull

fun Arb.Companion.portExposure() = arbitrary {
    PortExposure(
        port = Arb.portRange(Arb.int(0..MAX_PORT_RANGE_SIZE).bind()).bind(),
        protocol = Arb.enum<NetworkProtocol>().orNull().bind(),
    )
}
