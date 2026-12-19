package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.model.network.ipAddress
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.orNull

fun Arb.Companion.portBinding() = arbitrary {
    val containerSize = if (Arb.boolean().bind()) 0 else Arb.int(1..MAX_PORT_RANGE_SIZE).bind()
    val hostSize = if (containerSize == 0) Arb.int(0..MAX_PORT_RANGE_SIZE).bind() else containerSize
    val hasHost = Arb.boolean().bind()
    PortBinding(
        hostIp = if (hasHost) Arb.ipAddress().orNull().bind() else null,
        hostPort = if (hasHost) Arb.portRange(hostSize).bind() else null,
        containerPort = Arb.portRange(containerSize).bind(),
        protocol = Arb.enum<NetworkProtocol>().orNull().bind(),
    )
}
