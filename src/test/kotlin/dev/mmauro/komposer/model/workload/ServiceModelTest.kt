package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.model.ComposeArbsContext
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern

context(context: ComposeArbsContext)
fun Arb.Companion.serviceModels(): Arb<Map<String, ServiceModel>> = if (context.modelKeys.isEmpty()) {
    Arb.constant(emptyMap())
} else {
    Arb.map(Arb.element(context.modelKeys), Arb.serviceModel(), maxSize = context.modelKeys.size)
}

private fun Arb.Companion.serviceModel() = arbitrary {
    val envVar = Arb.pattern("[A-Z_][A-Z0-9_]{0,15}")
    ServiceModel(
        endpointVar = envVar.orNull().bind(),
        modelVar = envVar.orNull().bind(),
    )
}
