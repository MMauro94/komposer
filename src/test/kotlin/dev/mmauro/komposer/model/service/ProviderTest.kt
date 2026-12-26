package dev.mmauro.komposer.model.service

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern

fun Arb.Companion.provider() = arbitrary {
    Provider(
        type = Arb.element("model", "awesomecloud", "mysql-provider").bind(),
        options = Arb.map(
            Arb.pattern("[a-z][a-z0-9_-]{0,15}"),
            Arb.list(Arb.element("mysql", "256", "true", "a b"), 1..3),
            maxSize = 3,
        ).orNull().bind(),
    )
}
