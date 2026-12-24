package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder
import java.nio.file.Path
import kotlin.io.path.invariantSeparatorsPathString

@Serializable(with = Tmpfs.Serializer::class)
@AutoDsl(KomposerDsl::class)
public data class Tmpfs(
    val path: Path,
    val options: Set<String>? = null,
) {

    internal object Serializer : KSerializerUnsupportedDeserialization<Tmpfs> {
        override val descriptor = PrimitiveSerialDescriptor("Tmpfs", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: Tmpfs) {
            val encoded = buildString {
                append(value.path.invariantSeparatorsPathString)
                if (!value.options.isNullOrEmpty()) {
                    append(':')
                    append(value.options.joinToString(","))
                }
            }
            encoder.encodeString(encoded)
        }
    }
}
