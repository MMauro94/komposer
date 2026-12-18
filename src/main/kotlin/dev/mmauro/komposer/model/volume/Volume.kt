package dev.mmauro.komposer.model.volume

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeDsl
import kotlinx.serialization.Serializable

@Serializable
@AutoDsl(DockerComposeDsl::class)
data class Volume(
    val driver: String? = null,
    val driverOpts: Map<String, String>? = null,
    val external: Boolean? = null,
    val labels: Map<String, String>? = null,
    val name: String? = null,
) {
    init {
        require(external != true || (driver == null && driverOpts.isNullOrEmpty() && labels.isNullOrEmpty())) {
            "External volumes cannot specify driver, driver_opts, or labels"
        }
    }
}
