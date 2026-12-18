package dev.mmauro.komposer.model.service

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeDsl
import dev.mmauro.komposer.model.Keyed
import kotlinx.serialization.Serializable

@Serializable
@AutoDsl(DockerComposeDsl::class)
data class Service(
    override val key: String,
    val build: Build? = null,
    val image: ImageReference? = null,
    val containerName: String? = null,
    val restart: RestartPolicy? = null,
    val dependsOn: Map<String, DependsOn>? = null,
) : Keyed {

    internal object ListKeyedSerializer : Keyed.Serializer<Service>(serializer())
}

var ServiceBuilder.imageName: String
    get() = image.toString()
    set(value) {
        this.image = ImageReference(value)
    }

fun ServiceBuilder.dependsOn(service: String, initializer: DependsOnBuilder.() -> Unit): DependsOn {
    return dependsOn(initializer).also {
        dependsOn = dependsOn?.plus(service to it)
    }
}

fun ServiceBuilder.dependsOn(service: Service, initializer: DependsOnBuilder.() -> Unit): DependsOn {
    return dependsOn(service.key, initializer)
}
