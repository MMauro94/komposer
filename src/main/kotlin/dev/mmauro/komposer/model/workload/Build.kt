package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeDsl
import dev.mmauro.komposer.serializers.PathSerializer
import kotlinx.serialization.Serializable
import java.nio.file.Path

@AutoDsl(DockerComposeDsl::class)
@Serializable
public data class Build(
    @Serializable(with = PathSerializer::class)
    val context: Path? = null,
    val tags: List<ImageReference>? = null,
)
