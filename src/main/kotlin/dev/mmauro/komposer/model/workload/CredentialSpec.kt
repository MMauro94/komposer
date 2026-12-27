package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.descriptors.element
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.encoding.encodeStructure
import java.nio.file.Path
import kotlin.io.path.invariantSeparatorsPathString
import dev.mmauro.komposer.model.config.Config as ComposeConfig

@Serializable(with = CredentialSpecSerializer::class)
public sealed interface CredentialSpec {

    public data class Config(val name: String) : CredentialSpec {
        public constructor(config: ComposeConfig) : this(config.key)
    }

    public data class File(val path: Path) : CredentialSpec

    public data class Registry(val name: String) : CredentialSpec
}

/** Writes the one key that is set, like `{config: name}`. */
internal object CredentialSpecSerializer : KSerializerUnsupportedDeserialization<CredentialSpec> {
    override val descriptor = buildClassSerialDescriptor("CredentialSpec") {
        element<String>("config", isOptional = true)
        element<String>("file", isOptional = true)
        element<String>("registry", isOptional = true)
    }

    override fun serialize(encoder: Encoder, value: CredentialSpec) {
        val (index, string) = when (value) {
            is CredentialSpec.Config -> 0 to value.name
            is CredentialSpec.File -> 1 to value.path.invariantSeparatorsPathString
            is CredentialSpec.Registry -> 2 to value.name
        }
        encoder.encodeStructure(descriptor) {
            encodeStringElement(descriptor, index, string)
        }
    }
}
