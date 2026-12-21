package dev.mmauro.komposer.serializers

import at.asitplus.cidre.IpNetwork
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

internal object IpNetworkSerializer : KSerializer<IpNetwork<*, *>> {

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("IpNetwork", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: IpNetwork<*, *>) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(decoder: Decoder): IpNetwork<*, *> {
        return IpNetwork(decoder.decodeString())
    }
}
