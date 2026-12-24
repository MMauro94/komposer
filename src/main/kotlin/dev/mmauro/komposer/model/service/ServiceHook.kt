package dev.mmauro.komposer.model.service

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.model.workload.User
import dev.mmauro.komposer.serializers.PathSerializer
import dev.mmauro.komposer.serializers.StringKeyValueListSerializer
import kotlinx.serialization.Serializable
import java.nio.file.Path

@Serializable
@AutoDsl(KomposerDsl::class)
public data class ServiceHook(
    val command: List<String>,
    @Serializable(with = StringKeyValueListSerializer::class)
    val environment: Map<String, String>? = null,
    val privileged: Boolean? = null,
    val user: User? = null,
    @Serializable(with = PathSerializer::class)
    val workingDir: Path? = null,
) {
    init {
        require(command.isNotEmpty()) { "command must not be empty" }
    }
}
