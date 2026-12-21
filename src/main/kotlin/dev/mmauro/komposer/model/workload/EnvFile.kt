package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeDsl
import dev.mmauro.komposer.model.service.ServiceBuilder
import dev.mmauro.komposer.serializers.PathSerializer
import kotlinx.serialization.Serializable
import java.nio.file.Path

@AutoDsl(DockerComposeDsl::class)
@Serializable
public data class EnvFile(
    @Serializable(with = PathSerializer::class)
    val path: Path,
    val required: Boolean? = null,
)

public fun ServiceBuilder.envFile(path: Path, required: Boolean? = null): EnvFile = this.envFile {
    this.path = path
    this.required = required
}

public fun ServiceBuilder.environment(name: String, value: String) {
    environment = environment.orEmpty().plus(name to value)
}
