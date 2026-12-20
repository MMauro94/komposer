package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.driverOpts
import dev.mmauro.komposer.model.ComposeArbsContext
import dev.mmauro.komposer.model.network.ipAddress
import dev.mmauro.komposer.model.network.ipv4Address
import dev.mmauro.komposer.model.network.ipv6Address
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern
import io.kotest.property.arbitrary.subsequence

/** Networks attached to a workload. They only reference networks in [ComposeArbsContext.networkKeys]. */
context(context: ComposeArbsContext)
fun Arb.Companion.networkAttachments(): Arb<List<NetworkAttachment>?> = if (context.networkKeys.isEmpty()) {
    Arb.constant(null)
} else {
    arbitrary {
        Arb.subsequence(context.networkKeys).bind().map { key -> Arb.networkAttachment(key).bind() }
    }.orNull()
}

private fun Arb.Companion.networkAttachment(key: String) = arbitrary {
    NetworkAttachment(
        key = key,
        aliases = Arb.list(Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]{0,30}"), 0..3).orNull().bind(),
        useServiceNameAlias = Arb.boolean().orNull().bind(),
        interfaceName = Arb.pattern("[a-z][a-z0-9]{0,14}").orNull().bind(),
        ipv4Address = Arb.ipv4Address().orNull().bind(),
        ipv6Address = Arb.ipv6Address().orNull().bind(),
        linkLocalIps = Arb.list(Arb.ipAddress(), 0..3).orNull().bind(),
        macAddress = Arb.macAddress().orNull().bind(),
        driverOpts = Arb.driverOpts().orNull().bind(),
        priority = Arb.int(-1000..1000).orNull().bind(),
        gwPriority = Arb.int(-1000..1000).orNull().bind(),
    )
}

private fun Arb.Companion.macAddress() = Arb.pattern("([0-9a-f]{2}:){5}[0-9a-f]{2}")
