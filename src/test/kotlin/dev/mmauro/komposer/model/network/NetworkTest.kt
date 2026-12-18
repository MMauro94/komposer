package dev.mmauro.komposer.model.network

import at.asitplus.cidre.IpNetwork
import dev.mmauro.komposer.driverOpts
import dev.mmauro.komposer.model.labels
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern
import io.kotest.property.arbitrary.string

fun Arb.Companion.networks() = Arb.map(Arb.networkKey(), Arb.network(), maxSize = 10)

private fun Arb.Companion.network() = arbitrary {
    Network(
        name = Arb.dockerNetworkName().bind(),
        driver = Arb.dockerNetworkDriver().orNull().bind(),
        driverOpts = Arb.driverOpts().orNull().bind(),
        external = Arb.boolean().orNull().bind(),
        attachable = Arb.boolean().orNull().bind(),
        enableIpv6 = Arb.boolean().orNull().bind(),
        ipam = Arb.networkIpam().orNull().bind(),
        internal = Arb.boolean().orNull().bind(),
        labels = Arb.labels().orNull().bind(),
    )
}

private fun Arb.Companion.networkIpam() = arbitrary {
    Network.Ipam(
        driver = Arb.dockerNetworkDriver().orNull().bind(),
        config = Arb.list(Arb.networkIpamConfig(), range = 0..5).bind(),
    )
}

private fun Arb.Companion.networkIpamConfig() = arbitrary {
    val subnet = Arb.ipNetwork().bind()

    val ipRange = if (Arb.boolean().bind()) {
        IpNetwork(subnet.address, subnet.prefix + 1u)
    } else {
        null
    }

    val gateway = if (Arb.boolean().bind()) {
        subnet.firstAssignableHost.address
    } else {
        null
    }

    Network.Ipam.Config(
        subnet = subnet,
        ipRange = ipRange,
        gateway = gateway,
    )
}

private fun Arb.Companion.dockerNetworkName() = Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]*")

private fun Arb.Companion.dockerNetworkDriver() = Arb.element(
    "bridge",
    "host",
    "none",
    "overlay",
    "macvlan",
    "ipvlan",
)

private fun Arb.Companion.networkKey() = Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]*")
