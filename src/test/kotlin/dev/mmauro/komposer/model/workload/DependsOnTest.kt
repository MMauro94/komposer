package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.orNull

fun Arb.Companion.dependsOn() = arbitrary {
    DependsOn(
        condition = Arb.enum<DependsOn.Condition>().bind(),
        restart = Arb.boolean().orNull().bind(),
        required = Arb.boolean().orNull().bind(),
    )
}
