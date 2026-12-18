package dev.mmauro.komposer.model.network

import at.asitplus.cidre.IpAddress
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.int

fun Arb.Companion.ipAddress() = Arb.choice(
    ipv4Address(),
    ipv6Address(),
)

fun Arb.Companion.ipv4Address() = arbitrary {
    IpAddress.V4(
        "${Arb.int(0..255).bind()}." +
            "${Arb.int(0..255).bind()}." +
            "${Arb.int(0..255).bind()}." +
            Arb.int(0..255).bind(),
    )
}

fun Arb.Companion.ipv6Address() = arbitrary {
    val segments = (0 until 8).map {
        Arb.int(0..65535).bind().toString(16)
    }

    IpAddress.V6(segments.joinToString(":"))
}
