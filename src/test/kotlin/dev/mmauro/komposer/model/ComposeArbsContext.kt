package dev.mmauro.komposer.model

import dev.mmauro.komposer.model.config.configKey
import dev.mmauro.komposer.model.model.modelKey
import dev.mmauro.komposer.model.network.networkKey
import dev.mmauro.komposer.model.secret.secretKey
import dev.mmauro.komposer.model.service.serviceKey
import dev.mmauro.komposer.model.volume.volumeKey
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.set

data class ComposeArbsContext(
    val serviceKeys: List<String>,
    val jobKeys: List<String>,
    val configKeys: List<String>,
    val modelKeys: List<String>,
    val volumeKeys: List<String>,
    val networkKeys: List<String>,
    val secretKeys: List<String>,
) {

    fun servicesBefore(key: String): List<String> {
        return serviceKeys.take(serviceKeys.indexOf(key))
    }
}

fun Arb.Companion.composeArbsContext() = arbitrary {
    // services and jobs share one namespace
    val workloadKeys = Arb.set(Arb.serviceKey(), range = 0..13).bind().toList()
    val jobCount = Arb.int(0..minOf(3, workloadKeys.size)).bind()
    ComposeArbsContext(
        serviceKeys = workloadKeys.drop(jobCount),
        jobKeys = workloadKeys.take(jobCount),
        configKeys = Arb.set(Arb.configKey(), range = 0..5).bind().toList(),
        modelKeys = Arb.set(Arb.modelKey(), range = 0..3).bind().toList(),
        volumeKeys = Arb.set(Arb.volumeKey(), range = 0..10).bind().toList(),
        networkKeys = Arb.set(Arb.networkKey(), range = 0..10).bind().toList(),
        secretKeys = Arb.set(Arb.secretKey(), range = 0..5).bind().toList(),
    )
}
