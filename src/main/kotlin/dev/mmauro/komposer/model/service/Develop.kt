package dev.mmauro.komposer.model.service

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.serializers.PathSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.nio.file.Path

@Serializable
@AutoDsl(KomposerDsl::class)
public data class Develop(
    val watch: List<Watch>? = null,
) {

    @Serializable
    @AutoDsl(KomposerDsl::class)
    public data class Watch(
        val action: Action,
        @Serializable(with = PathSerializer::class)
        val path: Path,
        val exec: ServiceHook? = null,
        val ignore: Set<String>? = null,
        val include: Set<String>? = null,
        val initialSync: Boolean? = null,
        @Serializable(with = PathSerializer::class)
        val target: Path? = null,
    ) {
        init {
            require(action == Action.REBUILD || target != null) { "target is required for $action" }
            require(action != Action.SYNC_EXEC || exec != null) { "exec is required for $action" }
        }
    }

    @Serializable
    public enum class Action {
        @SerialName("rebuild")
        REBUILD,

        @SerialName("sync")
        SYNC,

        @SerialName("restart")
        RESTART,

        @SerialName("sync+restart")
        SYNC_RESTART,

        @SerialName("sync+exec")
        SYNC_EXEC,
    }
}
