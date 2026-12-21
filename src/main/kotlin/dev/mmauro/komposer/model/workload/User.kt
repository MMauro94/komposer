package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@Serializable(with = User.Serializer::class)
public data class User(
    val user: String,
    val group: String? = null,
) {

    override fun toString(): String = if (group == null) user else "$user:$group"

    internal object Serializer : KSerializerUnsupportedDeserialization<User> {
        override val descriptor = PrimitiveSerialDescriptor("User", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: User) {
            encoder.encodeString(value.toString())
        }
    }
}
