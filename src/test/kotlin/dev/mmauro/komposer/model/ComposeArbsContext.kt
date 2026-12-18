package dev.mmauro.komposer.model

import dev.mmauro.komposer.model.network.networkKey
import dev.mmauro.komposer.model.service.serviceKey
import dev.mmauro.komposer.model.volume.volumeKey
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.list

data class ComposeArbsContext(
    val serviceKeys: List<String>,
    val volumeKeys: List<String>,
    val networkKeys: List<String>,
) {

    fun servicesBefore(key: String): List<String> {
        return serviceKeys.take(serviceKeys.indexOf(key))
    }
}

fun Arb.Companion.composeArbsContext() = arbitrary {
    ComposeArbsContext(
        serviceKeys = Arb.list(Arb.serviceKey(), range = 0..10).bind(),
        volumeKeys = Arb.list(Arb.volumeKey(), range = 0..10).bind(),
        networkKeys = Arb.list(Arb.networkKey(), range = 0..10).bind(),
    )
}
