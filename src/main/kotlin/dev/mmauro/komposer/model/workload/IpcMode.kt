package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder
import dev.mmauro.komposer.model.service.Service as ComposeService

@Serializable(with = IpcModeSerializer::class)
public sealed interface IpcMode {

    public data object None : IpcMode

    public data object Private : IpcMode

    public data object Shareable : IpcMode

    public data object Host : IpcMode

    public data class Service(val service: String) : IpcMode {
        public constructor(service: ComposeService) : this(service.key)
    }

    public data class Container(val container: String) : IpcMode
}

internal object IpcModeSerializer : KSerializerUnsupportedDeserialization<IpcMode> {
    override val descriptor = PrimitiveSerialDescriptor("IpcMode", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: IpcMode) {
        val encoded = when (value) {
            IpcMode.None -> "none"
            IpcMode.Private -> "private"
            IpcMode.Shareable -> "shareable"
            IpcMode.Host -> "host"
            is IpcMode.Service -> "service:${value.service}"
            is IpcMode.Container -> "container:${value.container}"
        }
        encoder.encodeString(encoded)
    }
}
