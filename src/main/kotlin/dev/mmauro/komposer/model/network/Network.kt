package dev.mmauro.komposer.model.network

import at.asitplus.cidre.IpAddress
import at.asitplus.cidre.IpNetwork
import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeBuilder
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.model.Keyed
import dev.mmauro.komposer.model.KeyedListSerializer
import dev.mmauro.komposer.model.service.Service
import dev.mmauro.komposer.serializers.IpAddressSerializer
import dev.mmauro.komposer.serializers.IpNetworkSerializer
import dev.mmauro.komposer.serializers.StringKeyValueListSerializer
import kotlinx.serialization.Serializable

@AutoDsl(KomposerDsl::class)
@Serializable
public data class Network(
    override val key: String,
    val attachable: Boolean? = null,
    val driver: NetworkDriver? = null,
    val driverOpts: Map<String, String>? = null,
    val enableIpv4: Boolean? = null,
    val enableIpv6: Boolean? = null,
    val external: Boolean? = null,
    val internal: Boolean? = null,
    val ipam: Ipam? = null,
    @Serializable(with = StringKeyValueListSerializer::class)
    val labels: Map<String, String>? = null,
    val name: String? = null,
) : Keyed {

    @AutoDsl(KomposerDsl::class)
    @Serializable
    public data class Ipam(
        val config: List<Config>? = null,
        val driver: IpamDriver? = null,
        val options: Map<String, String>? = null,
    ) {

        @AutoDsl(KomposerDsl::class)
        @Serializable
        public data class Config(
            val auxAddresses: Map<
                String,
                @Serializable(with = IpAddressSerializer::class)
                IpAddress<*, *>,
                >? = null,
            @Serializable(with = IpAddressSerializer::class)
            val gateway: IpAddress<*, *>? = null,
            @Serializable(with = IpNetworkSerializer::class)
            val ipRange: IpNetwork<*, *>? = null,
            @Serializable(with = IpNetworkSerializer::class)
            val subnet: IpNetwork<*, *>? = null,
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
