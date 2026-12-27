package dev.mmauro.komposer.model.config

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.model.DockerComposeBuilder
import dev.mmauro.komposer.model.Keyed
import dev.mmauro.komposer.model.KeyedListSerializer
import dev.mmauro.komposer.serializers.PathSerializer
import dev.mmauro.komposer.serializers.StringKeyValueListSerializer
import kotlinx.serialization.Serializable
import java.nio.file.Path

@Serializable
@AutoDsl(KomposerDsl::class)
public data class Config(
    override val key: String,
    val content: String? = null,
    val environment: String? = null,
    val external: Boolean? = null,
    @Serializable(with = PathSerializer::class)
    val file: Path? = null,
    @Serializable(with = StringKeyValueListSerializer::class)
    val labels: Map<String, String>? = null,
    val name: String? = null,
    val templateDriver: String? = null,
) : Keyed {
    init {
        val sources = listOfNotNull(content, environment, file).size
        if (external == true) {
            require(sources == 0) { "external configs can't set content, environment or file" }
        } else {
            require(sources == 1) { "exactly one of content, environment or file must be set" }
        }
    }

    internal object ListKeyedSerializer : KeyedListSerializer<Config>(serializer())
}

public fun DockerComposeBuilder.config(key: String, initializer: ConfigBuilder.() -> Unit): Config {
    return config {
        this.key = key
        initializer()
    }
}
