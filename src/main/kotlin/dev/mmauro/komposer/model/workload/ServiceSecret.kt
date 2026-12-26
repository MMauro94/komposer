package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.model.secret.Secret
import kotlinx.serialization.Serializable

@Serializable
@AutoDsl(KomposerDsl::class)
public data class ServiceSecret(
    val source: String,
    val gid: String? = null,
    val mode: FileMode? = null,
    val target: String? = null,
    val uid: String? = null,
) {
    public constructor(source: Secret) : this(source.key)
}
