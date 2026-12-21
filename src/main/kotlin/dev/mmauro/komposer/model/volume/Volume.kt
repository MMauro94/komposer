package dev.mmauro.komposer.model.volume

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeBuilder
import dev.mmauro.komposer.DockerComposeDsl
import dev.mmauro.komposer.model.Keyed
import dev.mmauro.komposer.model.KeyedListSerializer
import dev.mmauro.komposer.serializers.StringKeyValueListSerializer
import kotlinx.serialization.Serializable

@Serializable
@AutoDsl(DockerComposeDsl::class)
public data class Volume(
    override val key: String,
    val driver: VolumeDriver? = null,
    val driverOpts: Map<String, String>? = null,
    val external: Boolean? = null,
    @Serializable(with = StringKeyValueListSerializer::class)
    val labels: Map<String, String>? = null,
    val name: String? = null,
) : Keyed {
    init {
        require(external != true || (driver == null && driverOpts.isNullOrEmpty() && labels.isNullOrEmpty())) {
            "External volumes cannot specify driver, driver_opts, or labels"
        }
    }

    internal object ListKeyedSerializer : KeyedListSerializer<Volume>(serializer())
}

public fun DockerComposeBuilder.volume(key: String, initializer: VolumeBuilder.() -> Unit): Volume {
    return volume {
        this.key = key
        initializer()
    }
}
