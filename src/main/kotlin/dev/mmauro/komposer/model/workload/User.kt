package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@Serializable(with = User.Serializer::class)
data class User(
    val user: String,
    val group: String? = null,
) {

    override fun toString() = if (group == null) user else "$user:$group"

    object Serializer : KSerializerUnsupportedDeserialization<User> {
        override val descriptor = PrimitiveSerialDescriptor("User", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: User) {
            encoder.encodeString(value.toString())
        }
    }
}
