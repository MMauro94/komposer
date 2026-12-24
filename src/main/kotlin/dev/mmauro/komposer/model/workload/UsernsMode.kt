package dev.mmauro.komposer.model.workload

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public enum class UsernsMode {
    @SerialName("host")
    HOST,
}
