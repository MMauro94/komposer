package dev.mmauro.komposer.model.network

import at.asitplus.cidre.IpNetwork
import dev.mmauro.komposer.driverOpts
import dev.mmauro.komposer.model.ComposeArbsContext
import dev.mmauro.komposer.model.labels
import dev.mmauro.komposer.model.volume.volume
import dev.mmauro.komposer.pluginName
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern

context(context: ComposeArbsContext)
fun Arb.Companion.networks() = arbitrary {
    context.networkKeys.map { key -> network(key).bind() }
}

private fun Arb.Companion.network(key: String) = arbitrary {
    Network(
        key = key,
        name = Arb.name().orNull().bind(),
        driver = Arb.networkDriver().orNull().bind(),
        driverOpts = Arb.driverOpts().orNull().bind(),
        external = Arb.boolean().orNull().bind(),
        attachable = Arb.boolean().orNull().bind(),
        enableIpv4 = Arb.boolean().orNull().bind(),
        enableIpv6 = Arb.boolean().orNull().bind(),
        ipam = Arb.ipam().orNull().bind(),
        internal = Arb.boolean().orNull().bind(),
        labels = Arb.labels().orNull().bind(),
    )
}

private fun Arb.Companion.ipam() = arbitrary {
    Network.Ipam(
        driver = Arb.ipamDriver().orNull().bind(),
        config = Arb.list(Arb.networkIpamConfig(), range = 0..5).orNull().bind(),
        options = Arb.driverOpts().orNull().bind(),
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

    val auxAddress = if (subnet is IpNetwork.V4) Arb.ipv4Address() else Arb.ipv6Address()

    Network.Ipam.Config(
        subnet = subnet,
        ipRange = ipRange,
        gateway = gateway,
        // keys starting with x- are compose extensions, and aux_addresses has no list form
        auxAddresses = Arb.map(Arb.name().filter { !it.startsWith("x-") }, auxAddress, maxSize = 3).orNull().bind(),
    )
}

private fun Arb.Companion.name() = Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]*")

private fun Arb.Companion.networkDriver(): Arb<NetworkDriver> = Arb.choice(
    Arb.element(
        NetworkDriver.Bridge,
        NetworkDriver.Host,
        NetworkDriver.None,
        NetworkDriver.Overlay,
        NetworkDriver.Macvlan,
        NetworkDriver.Ipvlan,
    ),
    Arb.pluginName().map { NetworkDriver.Plugin(it) },
)

private fun Arb.Companion.ipamDriver(): Arb<IpamDriver> = Arb.choice(
    Arb.constant(IpamDriver.Default),
    Arb.pluginName().map { IpamDriver.Plugin(it) },
)

fun Arb.Companion.networkKey() = Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]*")
    // keys starting with x- are compose extensions
    .filter { !it.startsWith("x-") }
