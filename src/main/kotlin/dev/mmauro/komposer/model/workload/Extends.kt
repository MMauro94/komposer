package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.serializers.PathSerializer
import kotlinx.serialization.Serializable
import java.nio.file.Path
import dev.mmauro.komposer.model.service.Service as ComposeService

@Serializable
@AutoDsl(KomposerDsl::class)
public data class Extends(
    val service: String,
    @Serializable(with = PathSerializer::class)
    val file: Path? = null,
) {
    public constructor(service: ComposeService) : this(service.key)
}
