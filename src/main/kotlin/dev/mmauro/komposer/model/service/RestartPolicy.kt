package dev.mmauro.komposer.model.service

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@Serializable(with = RestartPolicy.Serializer::class)
sealed interface RestartPolicy {

    data object No : RestartPolicy

    data class OnFailure(val maxRetries: Int? = null) : RestartPolicy

    data object Always : RestartPolicy

    data object UnlessStopped : RestartPolicy

    object Serializer : KSerializerUnsupportedDeserialization<RestartPolicy> {
        override val descriptor = PrimitiveSerialDescriptor("RestartPolicy", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: RestartPolicy) {
            val encoded = when (value) {
                No -> "no"
                Always -> "always"
                is OnFailure -> "on-failure" + value.maxRetries?.let { ":$it" }.orEmpty()
                UnlessStopped -> "unless-stopped"
            }
            encoder.encodeString(encoded)
        }
    }
}
