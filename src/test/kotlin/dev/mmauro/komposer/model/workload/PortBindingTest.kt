package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.model.network.ipAddress
import dev.mmauro.komposer.model.service.ServiceBuilder
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern
import io.kotest.property.checkAll

// The builder finds the constructor by reflection, which needs a hand-written one since containerPort is a non-null
// value class (https://github.com/F43nd1r/autodsl/issues/163)
class PortBindingTest : FunSpec(
    {
        test("the builder creates the same binding as the constructor") {
            checkAll(Arb.portBinding()) { expected ->
                val actual = portBinding {
                    hostIp = expected.hostIp
                    hostPort = expected.hostPort
                    containerPort = expected.containerPort
                    protocol = expected.protocol
                    appProtocol = expected.appProtocol
                    mode = expected.mode
                    name = expected.name
                }
                actual shouldBe expected
            }
        }

        test("the builder leaves unset fields to their defaults") {
            portBinding { containerPort = Port(80u) } shouldBe PortBinding(containerPort = Port(80u))
        }

        test("the port helper adds the binding to the service") {
            val service = ServiceBuilder().apply {
                port(hostPort = 8080u, containerPort = 80u) { protocol = NetworkProtocol.UDP }
            }
            service.ports shouldBe listOf(
                PortBinding(hostPort = PortRange(Port(8080u)), containerPort = Port(80u), protocol = NetworkProtocol.UDP),
            )
        }
    },
)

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
