package dev.mmauro.komposer.model.workload

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public enum class CgroupMode {
    @SerialName("host")
    HOST,

    @SerialName("private")
    PRIVATE,
}
