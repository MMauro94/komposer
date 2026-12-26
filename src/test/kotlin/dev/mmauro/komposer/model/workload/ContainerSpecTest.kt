package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.model.dockerComposeEscapedString
import dev.mmauro.komposer.model.network.ipAddress
import io.kotest.property.Arb
import io.kotest.property.arbitrary.domain
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern
import io.kotest.property.arbitrary.set
import me.saket.bytesize.binaryBytes
import kotlin.io.path.Path
import kotlin.time.Duration.Companion.microseconds
import kotlin.time.Duration.Companion.milliseconds

// Arbs for the ContainerSpec fields, shared by services, jobs and pre_start hooks

private const val MAX_SHM_SIZE = 1L shl 30
private const val MAX_MEMORY = 1L shl 34
private const val MAX_DURATION_MILLIS = 10L * 60 * 1000

/** Image is optional when the image can come from elsewhere, like a build. */
fun Arb.Companion.image(required: Boolean): Arb<ImageReference?> =
    if (required) Arb.imageReference() else Arb.imageReference().orNull(0.5)

/** One of the build [platforms], if any. */
fun Arb.Companion.platform(platforms: List<String>?) = Arb.element(platforms ?: BUILD_PLATFORMS)

fun Arb.Companion.environment() = Arb.map(
    // the list form splits on '=' and rejects names with trailing spaces
    Arb.dockerComposeEscapedString().filter { it.isNotEmpty() && '=' !in it && it == it.trimEnd() },
    Arb.dockerComposeEscapedString().orNull(),
    maxSize = 10,
)

fun Arb.Companion.commandArgs() = Arb.list(Arb.dockerComposeEscapedString(), 0..5)

fun Arb.Companion.devices() = Arb.list(Arb.device(), 0..5)

fun Arb.Companion.capabilities() = Arb.set(Arb.enum<Capability>(), 0..5)

fun Arb.Companion.hostname() = Arb.pattern("[a-z0-9]([a-z0-9-]{0,30}[a-z0-9])?")

fun Arb.Companion.shmSize() = Arb.long(0L..MAX_SHM_SIZE).map { it.binaryBytes }

fun Arb.Companion.memory() = Arb.long(0L..MAX_MEMORY).map { it.binaryBytes }

/** Label files must exist. */
fun Arb.Companion.labelFiles() = Arb.list(Arb.element(Path("/dev/null")), 1..2)

/** A positive duration, used for stop_grace_period and pull_refresh_after. */
fun Arb.Companion.shortDuration() = Arb.long(1L..MAX_DURATION_MILLIS).map { it.milliseconds }

fun Arb.Companion.dnsServers() = Arb.set(Arb.ipAddress(), 0..3)

fun Arb.Companion.dnsOptions() = Arb.set(Arb.element("ndots:2", "timeout:1", "attempts:3", "rotate", "use-vc", "edns0"), 0..3)

fun Arb.Companion.dnsSearch() = Arb.set(Arb.domain(), 0..3)

fun Arb.Companion.cpus() = Arb.int(1..800).map { it / 100.0 }

fun Arb.Companion.pidsLimit() = Arb.long(-1L..4096L)

fun Arb.Companion.cpuCount() = Arb.long(1L..64L)

fun Arb.Companion.cpuShares() = Arb.long(2L..262_144L)

/** cpu_period, cpu_quota, cpu_rt_period and cpu_rt_runtime. */
fun Arb.Companion.cpuTime() = Arb.long(1_000L..1_000_000L).map { it.microseconds }

fun Arb.Companion.cpuset() = Arb.element("0", "0-3", "0,2", "1-2,4")

fun Arb.Companion.oomScoreAdj() = Arb.int(-1000..1000)

fun Arb.Companion.storageOpt() = Arb.element(mapOf("size" to "1G"), mapOf("size" to "20G"))

fun Arb.Companion.cgroupParent() = Arb.pattern("[a-z][a-z0-9-]{0,20}")

fun Arb.Companion.runtime() = Arb.element("runc", "crun", "nvidia", "io.containerd.runc.v2")

fun Arb.Companion.sysctls() = Arb.element(
    mapOf("net.core.somaxconn" to "1024"),
    mapOf("net.ipv4.tcp_syncookies" to "0", "net.ipv4.ip_forward" to "1"),
)

fun Arb.Companion.securityOpt() = Arb.set(
    Arb.element("no-new-privileges:true", "seccomp:unconfined", "apparmor:unconfined", "label:disable"),
    0..3,
)

fun Arb.Companion.groupAdd() = Arb.set(Arb.element("mail", "video", "audio", "100", "1000"), 0..3)

fun Arb.Companion.deviceCgroupRules() = Arb.set(Arb.element("c 1:3 mr", "a 7:* rmw", "b 8:0 r"), 0..3)
