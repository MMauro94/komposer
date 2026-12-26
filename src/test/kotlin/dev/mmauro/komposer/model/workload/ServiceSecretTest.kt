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
fun Arb.Companion.serviceSecrets(): Arb<List<ServiceSecret>> = if (context.secretKeys.isEmpty()) {
    Arb.constant(emptyList())
} else {
    Arb.list(Arb.serviceSecret(), 0..3)
}

context(context: ComposeArbsContext)
private fun Arb.Companion.serviceSecret() = arbitrary {
    ServiceSecret(
        source = Arb.element(context.secretKeys).bind(),
        gid = Arb.uInt().map { it.toString() }.orNull().bind(),
        mode = Arb.fileMode().orNull().bind(),
        target = Arb.pattern("(/run/secrets/)?[a-z][a-z0-9_.-]{0,15}").orNull().bind(),
        uid = Arb.uInt().map { it.toString() }.orNull().bind(),
    )
}
