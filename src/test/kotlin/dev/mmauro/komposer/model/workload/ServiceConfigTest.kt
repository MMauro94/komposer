package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.model.ComposeArbsContext
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern
import io.kotest.property.arbitrary.uInt

context(context: ComposeArbsContext)
fun Arb.Companion.serviceConfigs(): Arb<List<ServiceConfig>> = if (context.configKeys.isEmpty()) {
    Arb.constant(emptyList())
} else {
    Arb.list(Arb.serviceConfig(), 0..3)
}

context(context: ComposeArbsContext)
private fun Arb.Companion.serviceConfig() = arbitrary {
    ServiceConfig(
        source = Arb.element(context.configKeys).bind(),
        gid = Arb.uInt().map { it.toString() }.orNull().bind(),
        mode = Arb.fileMode().orNull().bind(),
        target = Arb.pattern("/?[a-z][a-z0-9_.-]{0,15}").orNull().bind(),
        uid = Arb.uInt().map { it.toString() }.orNull().bind(),
    )
}
