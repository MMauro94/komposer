package dev.mmauro.komposer.serializers

import at.asitplus.cidre.IpAddress
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

object IpAddressSerializer : KSerializer<IpAddress<*, *>> {

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("IpAddress", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: IpAddress<*, *>) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(decoder: Decoder): IpAddress<*, *> {
        return IpAddress(decoder.decodeString())
    }
}
