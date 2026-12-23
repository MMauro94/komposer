package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.model.service.Service
import dev.mmauro.komposer.model.service.ServiceBuilder
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@AutoDsl(KomposerDsl::class)
public data class DependsOn(
    val condition: Condition,
    val required: Boolean? = null,
    val restart: Boolean? = null,
) {
    @Serializable
    public enum class Condition {
        @SerialName("service_started")
        STARTED,

        @SerialName("service_healthy")
        HEALTHY,

        @SerialName("service_completed_successfully")
        COMPLETED_SUCCESSFULLY,
    }
}

public fun ServiceBuilder.dependsOn(service: String, initializer: DependsOnBuilder.() -> Unit): DependsOn {
    return dependsOn(initializer).also {
        dependsOn = dependsOn.orEmpty().plus(service to it)
    }
}

public fun ServiceBuilder.dependsOn(service: Service, initializer: DependsOnBuilder.() -> Unit): DependsOn {
    return dependsOn(service.key, initializer)
}
