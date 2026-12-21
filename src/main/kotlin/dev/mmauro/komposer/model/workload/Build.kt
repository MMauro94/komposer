package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import kotlinx.serialization.Serializable

@AutoDsl(KomposerDsl::class)
@Serializable
public data class Build(
    val context: String? = null,
    val tags: List<ImageReference>? = null,
)
