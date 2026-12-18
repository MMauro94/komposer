package dev.mmauro.komposer.model.service

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeDsl
import kotlinx.serialization.Serializable

@Serializable
@AutoDsl(DockerComposeDsl::class)
data class Service(
    val build: Build? = null,
    val image: ImageReference? = null,
    val containerName: String? = null,
    val restart: RestartPolicy? = null,
)

var ServiceBuilder.imageName: String
    get() = image.toString()
    set(value) {
        this.image = ImageReference(value)
    }
