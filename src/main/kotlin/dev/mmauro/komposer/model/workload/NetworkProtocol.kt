package dev.mmauro.komposer.model.workload

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public enum class NetworkProtocol {
    @SerialName("tcp")
    TCP,

    @SerialName("udp")
    UDP,
}
