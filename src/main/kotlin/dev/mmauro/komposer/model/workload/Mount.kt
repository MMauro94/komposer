@file:UseSerializers(PathSerializer::class)

package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.model.service.ServiceBuilder
import dev.mmauro.komposer.model.service.service
import dev.mmauro.komposer.model.volume.Volume
import dev.mmauro.komposer.serializers.ByteSizeSerializer
import dev.mmauro.komposer.serializers.PathSerializer
import dev.mmauro.komposer.serializers.StringKeyValueListSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import me.saket.bytesize.ByteSize
import java.nio.file.Path

@Serializable
public sealed interface Mount {
    public val target: Path
    public val consistency: Consistency?
    public val readOnly: Boolean?

    @Serializable
    public enum class Consistency {
        @SerialName("default")
        DEFAULT,

        @SerialName("consistent")
        CONSISTENT,

        @SerialName("cached")
        CACHED,

        @SerialName("delegated")
        DELEGATED,
    }
}

@Serializable
@SerialName("bind")
@AutoDsl(KomposerDsl::class)
public data class BindMount(
    val source: Path,
    override val target: Path,
    @SerialName("bind")
    val options: BindOptions? = null,
    override val consistency: Mount.Consistency? = null,
    override val readOnly: Boolean? = null,
) : Mount {

    init {
        val readOnlyModes = setOf(RecursiveMode.WRITABLE, RecursiveMode.READONLY)
        require(options?.recursive !in readOnlyModes || readOnly == true) { "recursive ${options?.recursive} needs read_only" }
    }

    @Serializable
    @AutoDsl(KomposerDsl::class)
    public data class BindOptions(
        val createHostPath: Boolean? = null,
        val propagation: PropagationMode? = null,
        val recursive: RecursiveMode? = null,
        val selinux: SelinuxRelabel? = null,
    )

    @Serializable
    public enum class RecursiveMode {
        @SerialName("enabled")
        ENABLED,

        @SerialName("disabled")
        DISABLED,

        @SerialName("writable")
        WRITABLE,

        @SerialName("readonly")
        READONLY,
    }

    @Serializable
    public enum class SelinuxRelabel {
        @SerialName("z")
        SHARED,

        @SerialName("Z")
        PRIVATE,
    }

    @Serializable
    public enum class PropagationMode {
        @SerialName("shared")
        SHARED,

        @SerialName("slave")
        SLAVE,

        @SerialName("private")
        PRIVATE,

        @SerialName("rshared")
        RSHARED,

        @SerialName("rslave")
        RSLAVE,

        @SerialName("rprivate")
        RPRIVATE,
    }
}

@Serializable
@SerialName("volume")
@AutoDsl(KomposerDsl::class)
public data class VolumeMount(
    @SerialName("source")
    val volumeName: String,
    override val target: Path,
    @SerialName("volume")
    val options: VolumeOptions? = null,
    override val consistency: Mount.Consistency? = null,
    override val readOnly: Boolean? = null,
) : Mount {

    @Serializable
    @AutoDsl(KomposerDsl::class)
    public data class VolumeOptions(
        @Serializable(with = StringKeyValueListSerializer::class)
        val labels: Map<String, String>? = null,
        val nocopy: Boolean? = null,
        val subpath: Path? = null,
    )
}

@Serializable
@SerialName("image")
@AutoDsl(KomposerDsl::class)
public data class ImageMount(
    @SerialName("source")
    val image: ImageReference,
    override val target: Path,
    @SerialName("image")
    val options: ImageOptions? = null,
    override val consistency: Mount.Consistency? = null,
    override val readOnly: Boolean? = null,
) : Mount {

    @Serializable
    @AutoDsl(KomposerDsl::class)
    public data class ImageOptions(
        val subpath: Path? = null,
    )
}

@Serializable
@SerialName("cluster")
@AutoDsl(KomposerDsl::class)
public data class ClusterMount(
    @SerialName("source")
    val volumeName: String,
    override val target: Path,
    override val consistency: Mount.Consistency? = null,
    override val readOnly: Boolean? = null,
) : Mount

@Serializable
@SerialName("npipe")
@AutoDsl(KomposerDsl::class)
public data class NpipeMount(
    val source: Path,
    override val target: Path,
    override val consistency: Mount.Consistency? = null,
    override val readOnly: Boolean? = null,
) : Mount

@Serializable
@SerialName("tmpfs")
@AutoDsl(KomposerDsl::class)
public data class TmpfsMount(
    override val target: Path,
    @SerialName("tmpfs")
    val options: TmpfsOptions? = null,
    override val consistency: Mount.Consistency? = null,
    override val readOnly: Boolean? = null,
) : Mount {

    @Serializable
    @AutoDsl(KomposerDsl::class)
    public data class TmpfsOptions(
        val mode: FileMode? = null,
        @Serializable(with = ByteSizeSerializer::class)
        val size: ByteSize? = null,
    ) {
        init {
            require(size == null || size.inWholeBytes >= 0) { "tmpfs size must not be negative: $size" }
        }
    }
}

public fun ServiceBuilder.bindMount(initializer: BindMountBuilder.() -> Unit): BindMount {
    return BindMountBuilder().apply(initializer).build().also {
        volumes = volumes.orEmpty() + it
    }
}

public fun ServiceBuilder.bindMount(source: Path, target: Path = source, initializer: BindMountBuilder.() -> Unit = {}): BindMount {
    return bindMount {
        this.source = source
        this.target = target
        initializer()
    }
}

public fun ServiceBuilder.volumeMount(initializer: VolumeMountBuilder.() -> Unit): VolumeMount {
    return VolumeMountBuilder().apply(initializer).build().also {
        volumes = volumes.orEmpty() + it
    }
}

context(serviceBuilder: ServiceBuilder)
public fun Volume.mount(initializer: VolumeMountBuilder.() -> Unit): VolumeMount {
    val volumeName = this.key
    return serviceBuilder.volumeMount {
        this.volumeName = volumeName
        initializer()
    }
}

public fun ServiceBuilder.imageMount(initializer: ImageMountBuilder.() -> Unit): ImageMount {
    return ImageMountBuilder().apply(initializer).build().also {
        volumes = volumes.orEmpty() + it
    }
}

public fun ServiceBuilder.clusterMount(initializer: ClusterMountBuilder.() -> Unit): ClusterMount {
    return ClusterMountBuilder().apply(initializer).build().also {
        volumes = volumes.orEmpty() + it
    }
}

public fun ServiceBuilder.npipeMount(initializer: NpipeMountBuilder.() -> Unit): NpipeMount {
    return NpipeMountBuilder().apply(initializer).build().also {
        volumes = volumes.orEmpty() + it
    }
}

public fun ServiceBuilder.tmpfsMount(initializer: TmpfsMountBuilder.() -> Unit): TmpfsMount {
    return TmpfsMountBuilder().apply(initializer).build().also {
        volumes = volumes.orEmpty() + it
    }
}
