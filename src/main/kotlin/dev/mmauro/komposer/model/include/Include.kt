package dev.mmauro.komposer.model.include

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.serializers.PathSerializer
import kotlinx.serialization.Serializable
import java.nio.file.Path

@Serializable
@AutoDsl(KomposerDsl::class)
public data class Include(
    val path: Set<
        @Serializable(with = PathSerializer::class)
        Path,
        >,
    val envFile: Set<
        @Serializable(with = PathSerializer::class)
        Path,
        >? = null,
    @Serializable(with = PathSerializer::class)
    val projectDirectory: Path? = null,
) {
    init {
        require(path.isNotEmpty()) { "include path must not be empty" }
    }
}
