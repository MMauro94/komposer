package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.set

fun Arb.Companion.gpus(): Arb<Gpus> = Arb.choice(
    Arb.constant(Gpus.All),
    Arb.list(Arb.gpuDevice(), 0..2).map { Gpus.Devices(it) },
)

private fun Arb.Companion.gpuDevice() = arbitrary {
    val byCount = Arb.boolean().bind()
    Gpus.Device(
        capabilities = Arb.set(Arb.element("gpu", "compute", "utility", "video"), 0..3).orNull().bind(),
        count = if (byCount) Arb.deviceCount().orNull().bind() else null,
        deviceIds = if (byCount) null else Arb.set(Arb.element("0", "1", "2", "GPU-abc"), 1..3).orNull().bind(),
        driver = Arb.element("nvidia", "amd").orNull().bind(),
        options = Arb.element(mapOf("virtualization" to "false")).orNull().bind(),
    )
}
