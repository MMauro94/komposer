package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder
import dev.mmauro.komposer.model.service.Service as ComposeService

@Serializable(with = Link.Serializer::class)
@AutoDsl(KomposerDsl::class)
public data class Link(
    val service: String,
    val alias: String? = null,
) {
    public constructor(service: ComposeService, alias: String? = null) : this(service.key, alias)

    internal object Serializer : KSerializerUnsupportedDeserialization<Link> {
        override val descriptor = PrimitiveSerialDescriptor("Link", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: Link) {
            encoder.encodeString(if (value.alias == null) value.service else "${value.service}:${value.alias}")
        }
    }
}

@Serializable(with = ExternalLink.Serializer::class)
@AutoDsl(KomposerDsl::class)
public data class ExternalLink(
    val container: String,
    val alias: String? = null,
) {

    internal object Serializer : KSerializerUnsupportedDeserialization<ExternalLink> {
        override val descriptor = PrimitiveSerialDescriptor("ExternalLink", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: ExternalLink) {
            encoder.encodeString(if (value.alias == null) value.container else "${value.container}:${value.alias}")
        }
    }
}
