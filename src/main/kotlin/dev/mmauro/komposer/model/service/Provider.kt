package dev.mmauro.komposer.model.service

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import kotlinx.serialization.Serializable

@Serializable
@AutoDsl(KomposerDsl::class)
public data class Provider(
    val type: String,
    val options: Map<String, List<String>>? = null,
)
