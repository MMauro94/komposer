package dev.mmauro.komposer.model.workload

import at.asitplus.cidre.IpAddress
import dev.mmauro.komposer.serializers.KeyValueListSerializer

public sealed interface HostAddress {

    public data class Ip(val address: IpAddress<*, *>) : HostAddress {
        override fun toString(): String = address.toString()
    }

    public data object HostGateway : HostAddress {
        override fun toString(): String = "host-gateway"
    }
}

internal object HostAddressesKeyValueListSerializer : KeyValueListSerializer<Set<HostAddress>>({ it.toList() })
