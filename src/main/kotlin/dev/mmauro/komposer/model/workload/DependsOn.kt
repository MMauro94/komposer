package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeDsl
import dev.mmauro.komposer.model.service.Service
import dev.mmauro.komposer.model.service.ServiceBuilder
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@AutoDsl(DockerComposeDsl::class)
data class DependsOn(
    val condition: Condition,
    val restart: Boolean? = null,
    val required: Boolean? = null,
) {
    @Serializable
    enum class Condition {
        @SerialName("service_started")
        STARTED,

        @SerialName("service_healthy")
        HEALTHY,

        @SerialName("service_completed_successfully")
        COMPLETED_SUCCESSFULLY,
    }
}

fun ServiceBuilder.dependsOn(service: String, initializer: DependsOnBuilder.() -> Unit): DependsOn {
    return dependsOn(initializer).also {
        dependsOn = dependsOn.orEmpty().plus(service to it)
    }
}

fun ServiceBuilder.dependsOn(service: Service, initializer: DependsOnBuilder.() -> Unit): DependsOn {
    return dependsOn(service.key, initializer)
}
