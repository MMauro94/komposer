package dev.mmauro.komposer.model.service

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeBuilder
import dev.mmauro.komposer.DockerComposeDsl
import dev.mmauro.komposer.model.Keyed
import dev.mmauro.komposer.model.workload.Build
import dev.mmauro.komposer.model.workload.DependsOn
import dev.mmauro.komposer.model.workload.EnvFile
import dev.mmauro.komposer.model.workload.ImageReference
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
    val envFile: List<EnvFile>? = null,
    val environment: Map<String, String>? = null,
) : Keyed {

    internal object ListKeyedSerializer : Keyed.Serializer<Service>(serializer())
}

fun DockerComposeBuilder.service(key: String, initializer: ServiceBuilder.() -> Unit): Service {
    return service {
        this.key = key
        initializer()
    }
}
