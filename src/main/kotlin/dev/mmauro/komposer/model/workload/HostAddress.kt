package dev.mmauro.komposer.model.workload

import at.asitplus.cidre.IpAddress
import dev.mmauro.komposer.serializers.KeyValueListSerializer

sealed interface HostAddress {

    data class Ip(val address: IpAddress<*, *>) : HostAddress {
        override fun toString() = address.toString()
    }

    data object HostGateway : HostAddress {
        override fun toString() = "host-gateway"
    }
}

object HostAddressesKeyValueListSerializer : KeyValueListSerializer<Set<HostAddress>>({ it.toList() })
