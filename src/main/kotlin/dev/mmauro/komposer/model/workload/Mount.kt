@file:UseSerializers(PathSerializer::class)

package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeDsl
import dev.mmauro.komposer.model.service.ServiceBuilder
import dev.mmauro.komposer.model.service.service
import dev.mmauro.komposer.model.volume.Volume
import dev.mmauro.komposer.serializers.ByteSizeSerializer
import dev.mmauro.komposer.serializers.PathSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import me.saket.bytesize.ByteSize
import java.nio.file.Path

@Serializable
sealed interface Mount {
    val target: Path
    val readOnly: Boolean?
}

@Serializable
@SerialName("bind")
@AutoDsl(DockerComposeDsl::class)
data class BindMount(
    val source: Path,
    override val target: Path,
    override val readOnly: Boolean? = null,
    @SerialName("bind")
    val options: BindOptions? = null,
) : Mount {

    @Serializable
    @AutoDsl(DockerComposeDsl::class)
    data class BindOptions(
        val propagation: PropagationMode? = null,
        val createHostPath: Boolean? = null,
    )

    @Serializable
    enum class PropagationMode {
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
@AutoDsl(DockerComposeDsl::class)
data class VolumeMount(
    @SerialName("source")
    val volumeName: String,
    override val target: Path,
    override val readOnly: Boolean? = null,
    @SerialName("volume")
    val options: VolumeOptions? = null,
) : Mount {

    @Serializable
    @AutoDsl(DockerComposeDsl::class)
    data class VolumeOptions(
        val nocopy: Boolean? = null,
        val subpath: Path? = null,
    )
}

@Serializable
@SerialName("tmpfs")
@AutoDsl(DockerComposeDsl::class)
data class TmpfsMount(
    override val target: Path,
    override val readOnly: Boolean? = null,
    @SerialName("tmpfs")
    val options: TmpfsOptions? = null,
) : Mount {

    @Serializable
    @AutoDsl(DockerComposeDsl::class)
    data class TmpfsOptions(
        @Serializable(with = ByteSizeSerializer::class)
        val size: ByteSize? = null,
        /** Unix permission bits, e.g. `"1777".toUShort(8)`. */
        val mode: UShort? = null,
    ) {
        init {
            require(size == null || size.inWholeBytes >= 0) { "tmpfs size must not be negative: $size" }
            require(mode == null || mode <= MAX_MODE) { "invalid tmpfs mode: ${mode?.toString(radix = 8)}" }
        }

        companion object {
            /** `0o7777` */
            private const val MAX_MODE: UShort = 0xFFFu
        }
    }
}

fun ServiceBuilder.bindMount(initializer: BindMountBuilder.() -> Unit): BindMount {
    return BindMountBuilder().apply(initializer).build().also {
        volumes = volumes.orEmpty() + it
    }
}

fun ServiceBuilder.bindMount(source: Path, target: Path = source, initializer: BindMountBuilder.() -> Unit = {}): BindMount {
    return bindMount {
        this.source = source
        this.target = target
        initializer()
    }
}

fun ServiceBuilder.volumeMount(initializer: VolumeMountBuilder.() -> Unit): VolumeMount {
    return VolumeMountBuilder().apply(initializer).build().also {
        volumes = volumes.orEmpty() + it
    }
}

context(serviceBuilder: ServiceBuilder)
fun Volume.mount(initializer: VolumeMountBuilder.() -> Unit): VolumeMount {
    val volumeName = this.key
    return serviceBuilder.volumeMount {
        this.volumeName = volumeName
        initializer()
    }
}

fun ServiceBuilder.tmpfsMount(initializer: TmpfsMountBuilder.() -> Unit): TmpfsMount {
    return TmpfsMountBuilder().apply(initializer).build().also {
        volumes = volumes.orEmpty() + it
    }
}
