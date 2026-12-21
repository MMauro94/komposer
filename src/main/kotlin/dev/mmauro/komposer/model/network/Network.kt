package dev.mmauro.komposer.model.network

import at.asitplus.cidre.IpAddress
import at.asitplus.cidre.IpNetwork
import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeBuilder
import dev.mmauro.komposer.DockerComposeDsl
import dev.mmauro.komposer.model.Keyed
import dev.mmauro.komposer.model.KeyedListSerializer
import dev.mmauro.komposer.model.service.Service
import dev.mmauro.komposer.serializers.IpAddressSerializer
import dev.mmauro.komposer.serializers.IpNetworkSerializer
import dev.mmauro.komposer.serializers.StringKeyValueListSerializer
import kotlinx.serialization.Serializable

@AutoDsl(DockerComposeDsl::class)
@Serializable
public data class Network(
    override val key: String,
    val name: String? = null,
    val driver: NetworkDriver? = null,
    val driverOpts: Map<String, String>? = null,
    val external: Boolean? = null,
    val attachable: Boolean? = null,
    val enableIpv4: Boolean? = null,
    val enableIpv6: Boolean? = null,
    val ipam: Ipam? = null,
    val internal: Boolean? = null,
    @Serializable(with = StringKeyValueListSerializer::class)
    val labels: Map<String, String>? = null,
) : Keyed {

    @AutoDsl(DockerComposeDsl::class)
    @Serializable
    public data class Ipam(
        val driver: IpamDriver? = null,
        val config: List<Config>? = null,
        val options: Map<String, String>? = null,
    ) {

        @AutoDsl(DockerComposeDsl::class)
        @Serializable
        public data class Config(
            @Serializable(with = IpNetworkSerializer::class)
            val subnet: IpNetwork<*, *>? = null,

            @Serializable(with = IpNetworkSerializer::class)
            val ipRange: IpNetwork<*, *>? = null,

            @Serializable(with = IpAddressSerializer::class)
            val gateway: IpAddress<*, *>? = null,

            val auxAddresses: Map<
                String,
                @Serializable(with = IpAddressSerializer::class)
                IpAddress<*, *>,
                >? = null,
        )
    }

    internal object ListKeyedSerializer : KeyedListSerializer<Network>(serializer())
}

public fun DockerComposeBuilder.network(key: String, initializer: NetworkBuilder.() -> Unit): Network {
    return network {
        this.key = key
        initializer()
    }
}
