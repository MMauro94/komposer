package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeDsl
import dev.mmauro.komposer.model.service.ServiceBuilder
import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@AutoDsl(DockerComposeDsl::class)
@Serializable(with = ImageReference.Serializer::class)
public data class ImageReference(
    val name: String,
    val registry: String? = null,
    val tag: String? = null,
    val digest: String? = null,
) {

    override fun toString(): String = buildString {
        if (registry != null) {
            append(registry)
            append('/')
        }
        append(name)
        if (tag != null) {
            append(':')
            append(tag)
        }
        if (digest != null) {
            append('@')
            append(digest)
        }
    }

    public companion object {
        private const val GITHUB_REGISTRY_HOSTNAME = "ghcr.io"
        private const val LINUXSERVER_REGISTRY_HOSTNAME = "lscr.io"

        public fun github(
            name: String,
            tag: String? = null,
        ): ImageReference {
            return ImageReference(
                name = name,
                registry = GITHUB_REGISTRY_HOSTNAME,
                tag = tag,
            )
        }

        public fun linuxserver(
            packageName: String,
            tag: String? = null,
        ): ImageReference {
            return ImageReference(
                name = "linuxserver/$packageName",
                registry = LINUXSERVER_REGISTRY_HOSTNAME,
                tag = tag,
            )
        }
    }

    internal object Serializer : KSerializerUnsupportedDeserialization<ImageReference> {
        override val descriptor = PrimitiveSerialDescriptor("ImageReference", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: ImageReference) {
            encoder.encodeString(value.toString())
        }
    }
}

public var ServiceBuilder.imageName: String?
    get() = image?.name
    set(value) {
        this.image = value?.let { ImageReference(it) }
    }
