package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.map

fun Arb.Companion.percent() = Arb.int(Percent.MIN_VALUE..Percent.MAX_VALUE).map { Percent(it) }
