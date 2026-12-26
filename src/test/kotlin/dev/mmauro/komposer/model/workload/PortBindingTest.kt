package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.model.network.ipAddress
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern

fun Arb.Companion.portBinding() = arbitrary {
    PortBinding(
        hostIp = Arb.ipAddress().orNull().bind(),
        hostPort = Arb.portRange(Arb.int(0..MAX_PORT_RANGE_SIZE).bind()).orNull().bind(),
        containerPort = Arb.port().bind(),
        protocol = Arb.enum<NetworkProtocol>().orNull().bind(),
        appProtocol = Arb.element("http", "https", "grpc", "mysql").orNull().bind(),
        mode = Arb.enum<PortBinding.Mode>().orNull().bind(),
        name = Arb.pattern("[a-z][a-z0-9-]{0,15}").orNull().bind(),
    )
}
