package dev.mmauro.komposer.model.service

import dev.mmauro.komposer.model.absolutePath
import dev.mmauro.komposer.model.dockerComposeEscapedString
import dev.mmauro.komposer.model.workload.user
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern

fun Arb.Companion.serviceHook() = arbitrary {
    ServiceHook(
        command = Arb.list(Arb.dockerComposeEscapedString(minLength = 1), 1..3).bind(),
        environment = Arb.map(Arb.pattern("[A-Z_][A-Z0-9_]{0,10}"), Arb.dockerComposeEscapedString().orNull(), maxSize = 3).orNull().bind(),
        privileged = Arb.boolean().orNull().bind(),
        user = Arb.user().orNull().bind(),
        workingDir = Arb.absolutePath().orNull().bind(),
    )
}
