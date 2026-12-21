package dev.mmauro.komposer

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.model.Keyed
import dev.mmauro.komposer.model.network.Network
import dev.mmauro.komposer.model.service.Service
import dev.mmauro.komposer.model.volume.Volume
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
public data class DockerCompose(
    val name: String? = null,
    @Serializable(with = Service.ListKeyedSerializer::class)
    val services: List<Service>,
    @Serializable(with = Volume.ListKeyedSerializer::class)
    val volumes: List<Volume>? = null,
    @Serializable(with = Network.ListKeyedSerializer::class)
    val networks: List<Network>? = null,
) {

    init {
        requireNoDuplicates("services", services)
        requireNoDuplicates("volumes", volumes)
        requireNoDuplicates("networks", networks)
    }

    public fun serialize(): String {
        return JSON.encodeToString(this)
    }

    public fun serialize(file: Path) {
        file.writeText(serialize())
    }

    public companion object {
        private fun <T : Keyed> requireNoDuplicates(what: String, list: List<T>?) {
            if (list != null) {
                val counts = list.groupingBy { it.key }.eachCount().filterValues { it > 1 }
                require(counts.isEmpty()) { "Duplicate $what found: ${counts.keys}" }
            }
        }
    }
}
