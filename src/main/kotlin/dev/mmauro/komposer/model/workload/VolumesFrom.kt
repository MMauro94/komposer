package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder
import dev.mmauro.komposer.model.service.Service as ComposeService

@Serializable(with = VolumesFrom.Serializer::class)
@AutoDsl(KomposerDsl::class)
public data class VolumesFrom(
    val source: Source,
    val readOnly: Boolean? = null,
) {

    public sealed interface Source {

        public data class Service(val service: String) : Source {
            public constructor(service: ComposeService) : this(service.key)
        }

        public data class Container(val container: String) : Source
    }

    internal object Serializer : KSerializerUnsupportedDeserialization<VolumesFrom> {
        override val descriptor = PrimitiveSerialDescriptor("VolumesFrom", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: VolumesFrom) {
            val encoded = buildString {
                when (value.source) {
                    is Source.Service -> append(value.source.service)
                    is Source.Container -> append("container:${value.source.container}")
                }
                when (value.readOnly) {
                    true -> append(":ro")
                    false -> append(":rw")
                    null -> Unit
                }
            }
            encoder.encodeString(encoded)
        }
    }
}
