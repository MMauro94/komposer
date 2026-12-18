package dev.mmauro.komposer.model.service

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeDsl
import dev.mmauro.komposer.model.Keyed
import dev.mmauro.komposer.model.volume.Volume
import kotlinx.serialization.Serializable
import java.security.Key

@Serializable
@AutoDsl(DockerComposeDsl::class)
data class Service(
    override val key: String,
    val build: Build? = null,
    val image: ImageReference? = null,
    val containerName: String? = null,
    val restart: RestartPolicy? = null,
) : Keyed {

    internal object ListKeyedSerializer : Keyed.Serializer<Service>(serializer())
}

var ServiceBuilder.imageName: String
    get() = image.toString()
    set(value) {
        this.image = ImageReference(value)
    }
