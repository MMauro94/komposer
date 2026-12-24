package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import dev.mmauro.komposer.serializers.toComposeString
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@Serializable(with = PullPolicySerializer::class)
public sealed interface PullPolicy {

    public data object Always : PullPolicy

    public data object Never : PullPolicy

    public data object Missing : PullPolicy

    public data object Build : PullPolicy

    public data object Refresh : PullPolicy

    public data object Daily : PullPolicy

    public data object Weekly : PullPolicy

    public data class Every(val interval: Duration) : PullPolicy {
        init {
            require(interval.isPositive() && interval.isFinite()) { "interval must be positive" }
            require(interval.inWholeSeconds.seconds == interval) { "interval must be whole seconds" }
        }
    }
}

internal object PullPolicySerializer : KSerializerUnsupportedDeserialization<PullPolicy> {
    override val descriptor = PrimitiveSerialDescriptor("PullPolicy", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: PullPolicy) {
        val encoded = when (value) {
            PullPolicy.Always -> "always"
            PullPolicy.Never -> "never"
            PullPolicy.Missing -> "missing"
            PullPolicy.Build -> "build"
            PullPolicy.Refresh -> "refresh"
            PullPolicy.Daily -> "daily"
            PullPolicy.Weekly -> "weekly"
            is PullPolicy.Every -> "every_${value.interval.toComposeString()}"
        }
        encoder.encodeString(encoded)
    }
}
