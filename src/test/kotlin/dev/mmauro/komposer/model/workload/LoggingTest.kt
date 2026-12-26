package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.driverOpts
import dev.mmauro.komposer.pluginName
import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull

fun Arb.Companion.logging() = arbitrary {
    Logging(
        driver = Arb.loggingDriver().orNull().bind(),
        options = Arb.driverOpts().orNull().bind(),
    )
}

private fun Arb.Companion.loggingDriver(): Arb<LoggingDriver> = Arb.choice(
    Arb.constant(LoggingDriver.JsonFile),
    Arb.constant(LoggingDriver.Local),
    Arb.constant(LoggingDriver.None),
    Arb.constant(LoggingDriver.Syslog),
    Arb.constant(LoggingDriver.Journald),
    Arb.constant(LoggingDriver.Gelf),
    Arb.constant(LoggingDriver.Fluentd),
    Arb.constant(LoggingDriver.Awslogs),
    Arb.constant(LoggingDriver.Splunk),
    Arb.constant(LoggingDriver.Etwlogs),
    Arb.constant(LoggingDriver.Gcplogs),
    Arb.pluginName().map { LoggingDriver.Plugin(it) },
)
