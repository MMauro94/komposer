package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.model.service.ServiceBuilder
import dev.mmauro.komposer.serializers.PathSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.nio.file.Path

@AutoDsl(KomposerDsl::class)
@Serializable
public data class EnvFile(
    @Serializable(with = PathSerializer::class)
    val path: Path,
    val format: Format? = null,
    val required: Boolean? = null,
) {

    @Serializable
    public enum class Format {
        @SerialName("raw")
        RAW,
    }
}

public fun ServiceBuilder.envFile(path: Path, required: Boolean? = null): EnvFile = this.envFile {
    this.path = path
    this.required = required
}

public fun ServiceBuilder.environment(name: String, value: String) {
    environment = environment.orEmpty().plus(name to value)
}
