package dev.mmauro.komposer.model.network

import at.asitplus.cidre.IpNetwork
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.int

fun Arb.Companion.ipNetwork() = Arb.choice(
    ipv4Network(),
    ipv6Network(),
)

fun Arb.Companion.ipv4Network() = arbitrary {
    IpNetwork.V4(
        "10.${Arb.int(0..255).bind()}." +
            "${Arb.int(0..255).bind()}.0/24",
    )
}

fun Arb.Companion.ipv6Network() = arbitrary {
    IpNetwork.V6(
        "fd00:" +
            "${Arb.int(0..65535).bind().toString(16)}:" +
            "${Arb.int(0..65535).bind().toString(16)}:" +
            "${Arb.int(0..65535).bind().toString(16)}::/64",
    )
}
