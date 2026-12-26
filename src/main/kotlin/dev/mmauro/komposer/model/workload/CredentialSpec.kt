package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.encoding.Encoder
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

internal object CredentialSpecSerializer : KSerializerUnsupportedDeserialization<CredentialSpec> {
    private val mapSerializer = MapSerializer(String.serializer(), String.serializer())
    override val descriptor = mapSerializer.descriptor

    override fun serialize(encoder: Encoder, value: CredentialSpec) {
        val entry = when (value) {
            is CredentialSpec.Config -> "config" to value.name
            is CredentialSpec.File -> "file" to value.path.invariantSeparatorsPathString
            is CredentialSpec.Registry -> "registry" to value.name
        }
        encoder.encodeSerializableValue(mapSerializer, mapOf(entry))
    }
}
