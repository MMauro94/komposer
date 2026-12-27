package dev.mmauro.komposer.model

import com.faendir.kotlin.autodsl.AutoDsl
import com.faendir.kotlin.autodsl.AutoDslSingular
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.model.config.Config
import dev.mmauro.komposer.model.include.Include
import dev.mmauro.komposer.model.job.Job
import dev.mmauro.komposer.model.model.Model
import dev.mmauro.komposer.model.network.Network
import dev.mmauro.komposer.model.secret.Secret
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

@AutoDsl(KomposerDsl::class)
@Serializable
public data class DockerCompose(
    @Serializable(with = Service.ListKeyedSerializer::class)
    val services: List<Service>,
    @Serializable(with = Config.ListKeyedSerializer::class)
    val configs: List<Config>? = null,
    @AutoDslSingular("include")
    val include: List<Include>? = null,
    @Serializable(with = Job.ListKeyedSerializer::class)
    val jobs: List<Job>? = null,
    @Serializable(with = Model.ListKeyedSerializer::class)
    val models: List<Model>? = null,
    val name: String? = null,
    @Serializable(with = Network.ListKeyedSerializer::class)
    val networks: List<Network>? = null,
    @Serializable(with = Secret.ListKeyedSerializer::class)
    val secrets: List<Secret>? = null,
    @Serializable(with = Volume.ListKeyedSerializer::class)
    val volumes: List<Volume>? = null,
) {

    init {
        requireNoDuplicates("services", services)
        requireNoDuplicates("configs", configs)
        requireNoDuplicates("jobs", jobs)
        val serviceKeys = services.map { it.key }.toSet()
        require(jobs.orEmpty().none { it.key in serviceKeys }) { "service and job names must be unique" }
        requireNoDuplicates("models", models)
        requireNoDuplicates("volumes", volumes)
        requireNoDuplicates("networks", networks)
        requireNoDuplicates("secrets", secrets)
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
