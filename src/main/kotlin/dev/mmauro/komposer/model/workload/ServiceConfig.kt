package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.model.config.Config
import kotlinx.serialization.Serializable

@Serializable
@AutoDsl(KomposerDsl::class)
public data class ServiceConfig(
    val source: String,
    val gid: String? = null,
    val mode: FileMode? = null,
    val target: String? = null,
    val uid: String? = null,
) {
    public constructor(source: Config) : this(source.key)
}
