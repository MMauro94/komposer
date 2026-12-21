package dev.mmauro.komposer.model.service

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@Serializable(with = RestartPolicySerializer::class)
public sealed interface RestartPolicy {

    public data object No : RestartPolicy

    public data class OnFailure(val maxRetries: Int? = null) : RestartPolicy

    public data object Always : RestartPolicy

    public data object UnlessStopped : RestartPolicy
}

internal object RestartPolicySerializer : KSerializerUnsupportedDeserialization<RestartPolicy> {
    override val descriptor = PrimitiveSerialDescriptor("RestartPolicy", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: RestartPolicy) {
        val encoded = when (value) {
            RestartPolicy.No -> "no"
            RestartPolicy.Always -> "always"
            is RestartPolicy.OnFailure -> "on-failure" + value.maxRetries?.let { ":$it" }.orEmpty()
            RestartPolicy.UnlessStopped -> "unless-stopped"
        }
        encoder.encodeString(encoded)
    }
}
