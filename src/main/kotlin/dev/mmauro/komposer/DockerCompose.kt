package dev.mmauro.komposer

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.model.network.Network
import dev.mmauro.komposer.model.network.NetworkBuilder
import dev.mmauro.komposer.model.service.Service
import dev.mmauro.komposer.model.service.ServiceBuilder
import dev.mmauro.komposer.model.volume.Volume
import dev.mmauro.komposer.model.volume.VolumeBuilder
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
    @Serializable(with = Service.ListKeyedSerializer::class)
    val services: List<Service>,
    @Serializable(with = Volume.ListKeyedSerializer::class)
    val volumes: List<Volume>? = null,
    @Serializable(with = Network.ListKeyedSerializer::class)
    val networks: List<Network>? = null,
) {

    fun serialize(): String {
        return JSON.encodeToString(this)
    }

    fun serialize(file: Path) {
        file.writeText(serialize())
    }
}

fun DockerComposeBuilder.service(key: String, initializer: ServiceBuilder.() -> Unit): Service {
    return service {
        this.key = key
        initializer()
    }
}

fun DockerComposeBuilder.network(key: String, initializer: NetworkBuilder.() -> Unit): Network {
    return network {
        this.key = key
        initializer()
    }
}

fun DockerComposeBuilder.volume(key: String, initializer: VolumeBuilder.() -> Unit): Volume {
    return volume {
        this.key = key
        initializer()
    }
}
