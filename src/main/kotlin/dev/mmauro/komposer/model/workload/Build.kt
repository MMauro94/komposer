package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.serializers.ByteSizeSerializer
import dev.mmauro.komposer.serializers.NullableStringKeyValueListSerializer
import dev.mmauro.komposer.serializers.PathSerializer
import dev.mmauro.komposer.serializers.StringKeyValueListSerializer
import kotlinx.serialization.Serializable
import me.saket.bytesize.ByteSize
import java.nio.file.Path

@AutoDsl(KomposerDsl::class)
@Serializable
public data class Build(
    @Serializable(with = StringKeyValueListSerializer::class)
    val additionalContexts: Map<String, String>? = null,
    @Serializable(with = NullableStringKeyValueListSerializer::class)
    val args: Map<String, String?>? = null,
    val cacheFrom: List<String>? = null,
    val cacheTo: List<String>? = null,
    val context: String? = null,
    @Serializable(with = PathSerializer::class)
    val dockerfile: Path? = null,
    val dockerfileInline: String? = null,
    val entitlements: List<String>? = null,
    @Serializable(with = HostAddressesKeyValueListSerializer::class)
    val extraHosts: Map<String, Set<HostAddress>>? = null,
    val isolation: Isolation? = null,
    @Serializable(with = StringKeyValueListSerializer::class)
    val labels: Map<String, String>? = null,
    val network: String? = null,
    val noCache: Boolean? = null,
    val noCacheFilter: Set<String>? = null,
    val platforms: List<String>? = null,
    val privileged: Boolean? = null,
    val provenance: String? = null,
    val pull: Boolean? = null,
    val sbom: String? = null,
    val secrets: List<ServiceSecret>? = null,
    @Serializable(with = ByteSizeSerializer::class)
    val shmSize: ByteSize? = null,
    @Serializable(with = NullableStringKeyValueListSerializer::class)
    val ssh: Map<String, String?>? = null,
    val tags: List<ImageReference>? = null,
    val target: String? = null,
    val ulimits: Ulimits? = null,
) {
    init {
        require(dockerfile == null || dockerfileInline == null) { "dockerfile and dockerfile_inline must not be both set" }
    }
}
