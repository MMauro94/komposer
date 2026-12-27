package dev.mmauro.komposer.model.secret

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
public data class Secret(
    override val key: String,
    val driver: String? = null,
    val driverOpts: Map<String, String>? = null,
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
        if (external == true) {
            require(file == null && environment == null) { "external secrets can't set file or environment" }
        } else {
            require((file == null) != (environment == null)) { "exactly one of file or environment must be set" }
        }
    }

    internal object ListKeyedSerializer : KeyedListSerializer<Secret>(serializer())
}

public fun DockerComposeBuilder.secret(key: String, initializer: SecretBuilder.() -> Unit): Secret {
    return secret {
        this.key = key
        initializer()
    }
}
