package dev.mmauro.komposer.model.workload

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public enum class Isolation {
    @SerialName("default")
    DEFAULT,

    @SerialName("process")
    PROCESS,

    @SerialName("hyperv")
    HYPERV,
}
