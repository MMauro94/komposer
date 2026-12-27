package dev.mmauro.komposer.model.model

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.model.DockerComposeBuilder
import dev.mmauro.komposer.model.Keyed
import dev.mmauro.komposer.model.KeyedListSerializer
import kotlinx.serialization.Serializable

@Serializable
@AutoDsl(KomposerDsl::class)
public data class Model(
    override val key: String,
    val model: String,
    val contextSize: Int? = null,
    val name: String? = null,
    val runtimeFlags: List<String>? = null,
) : Keyed {
    init {
        require(contextSize == null || contextSize > 0) { "context_size must be positive" }
    }

    internal object ListKeyedSerializer : KeyedListSerializer<Model>(serializer())
}

public fun DockerComposeBuilder.model(key: String, initializer: ModelBuilder.() -> Unit): Model {
    return model {
        this.key = key
        initializer()
    }
}
