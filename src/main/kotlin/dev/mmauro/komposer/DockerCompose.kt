package dev.mmauro.komposer

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.model.network.Network
import dev.mmauro.komposer.model.service.Service
import dev.mmauro.komposer.model.service.ServiceBuilder
import dev.mmauro.komposer.model.service.service
import dev.mmauro.komposer.model.volume.Volume
import dev.mmauro.komposer.model.volume.VolumeBuilder
import dev.mmauro.komposer.model.volume.volume
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import java.nio.file.Path
import kotlin.io.path.writeText

private val JSON = Json {
    prettyPrint = true
    namingStrategy = JsonNamingStrategy.SnakeCase
    encodeDefaults = false
}

@AutoDsl(DockerComposeDsl::class)
@Serializable
data class DockerCompose(
    val name: String? = null,
    val services: Map<String, Service>,
    val volumes: Map<String, Volume>? = null,
    val networks: Map<String, Network>? = null,
) {

    fun serialize(): String {
        return JSON.encodeToString(this)
    }

    fun serialize(file: Path) {
        file.writeText(serialize())
    }
}

fun DockerComposeBuilder.volume(key: String, initializer: VolumeBuilder.() -> Unit): Volume {
    return volume(initializer).also {
        volumes = volumes.orEmpty().plus(key to it)
    }
}

fun DockerComposeBuilder.service(key: String, initializer: ServiceBuilder.() -> Unit): Service {
    return service(initializer).also {
        services = services.orEmpty().plus(key to it)
    }
}
