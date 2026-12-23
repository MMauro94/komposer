package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.serializers.ByteSizeSerializer
import dev.mmauro.komposer.serializers.PathSerializer
import kotlinx.serialization.Serializable
import me.saket.bytesize.ByteSize
import java.nio.file.Path

@AutoDsl(KomposerDsl::class)
@Serializable
public data class BlkioConfig(
    val deviceReadBps: List<BpsLimit>? = null,
    val deviceReadIops: List<IopsLimit>? = null,
    val deviceWriteBps: List<BpsLimit>? = null,
    val deviceWriteIops: List<IopsLimit>? = null,
    val weight: BlkioWeight? = null,
    val weightDevice: List<WeightDevice>? = null,
) {

    @Serializable
    public data class WeightDevice(
        @Serializable(with = PathSerializer::class)
        val path: Path,
        val weight: BlkioWeight,
    )

    @Serializable
    public data class BpsLimit(
        @Serializable(with = PathSerializer::class)
        val path: Path,
        @Serializable(with = ByteSizeSerializer::class)
        val rate: ByteSize,
    )

    @Serializable
    public data class IopsLimit(
        @Serializable(with = PathSerializer::class)
        val path: Path,
        val rate: Long,
    )
}

@Serializable
@JvmInline
public value class BlkioWeight(public val value: Int) {
    init {
        require(value in MIN_VALUE..MAX_VALUE) { "blkio weight must be in $MIN_VALUE..$MAX_VALUE" }
    }

    public companion object {
        public const val MIN_VALUE: Int = 10
        public const val MAX_VALUE: Int = 1000
    }
}
