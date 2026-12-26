package dev.mmauro.komposer.model.workload

import io.kotest.property.Arb
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.pattern
import io.kotest.property.arbitrary.set

// Arbs for the Workload fields, shared by services and jobs

fun Arb.Companion.portExposures() = Arb.list(Arb.portExposure(), 0..5)

fun Arb.Companion.portBindings() = Arb.list(Arb.portBinding(), 0..5)

fun Arb.Companion.profiles() = Arb.set(Arb.pattern("[a-zA-Z0-9][a-zA-Z0-9_.-]{0,15}"), 0..3)
