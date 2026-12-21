package dev.mmauro.komposer.model.volume

import dev.mmauro.komposer.driverOpts
import dev.mmauro.komposer.model.ComposeArbsContext
import dev.mmauro.komposer.model.labels
import dev.mmauro.komposer.pluginName
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.flatMap
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern

context(context: ComposeArbsContext)
fun Arb.Companion.volumes() = arbitrary {
    context.volumeKeys.map { key -> volume(key).bind() }
}

private fun Arb.Companion.volumeDriver(): Arb<VolumeDriver> = Arb.choice(
    Arb.constant(VolumeDriver.Local),
    Arb.pluginName().map { VolumeDriver.Plugin(it) },
)

private fun Arb.Companion.volume(key: String) = Arb.boolean().flatMap { external ->
    arbitrary {
        if (external) {
            Volume(
                key = key,
                external = true,
                name = Arb.name().orNull().bind(),
            )
        } else {
            Volume(
                key = key,
                driver = Arb.volumeDriver().orNull().bind(),
                driverOpts = Arb.driverOpts().orNull().bind(),
                external = false,
                labels = Arb.labels().orNull().bind(),
                name = Arb.name().orNull().bind(),
            )
        }
    }
}

fun Arb.Companion.volumeKey() = Arb.pattern("[a-zA-Z0-9._-]+")
    // keys starting with x- are compose extensions
    .filter { !it.startsWith("x-") }

private fun Arb.Companion.name() = Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9._-]*")
