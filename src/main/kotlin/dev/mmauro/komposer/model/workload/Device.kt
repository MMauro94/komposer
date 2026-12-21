package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.DockerComposeDsl
import dev.mmauro.komposer.model.service.ServiceBuilder
import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder
import java.nio.file.Path
import kotlin.io.path.invariantSeparatorsPathString

@Serializable(with = DeviceSerializer::class)
public sealed interface Device

/**
 * `HOST_PATH[:CONTAINER_PATH][:CGROUP_PERMISSIONS]`. A missing [containerPath] means the same as [hostPath].
 */
@AutoDsl(DockerComposeDsl::class)
public data class DeviceBinding(
    val hostPath: Path,
    val containerPath: Path? = null,
    val permissions: Set<CgroupPermission>? = null,
) : Device {

    init {
        require(permissions == null || permissions.isNotEmpty()) { "device permissions must not be empty" }
    }

    override fun toString(): String = buildString {
        append(hostPath.invariantSeparatorsPathString)
        if (containerPath != null || permissions != null) {
            append(':')
            append((containerPath ?: hostPath).invariantSeparatorsPathString)
        }
        if (permissions != null) {
            append(':')
            CgroupPermission.entries.filter { it in permissions }.forEach { append(it.code) }
        }
    }

    public enum class CgroupPermission(public val code: Char) {
        READ('r'),
        WRITE('w'),
        MKNOD('m'),
    }
}

/**
 * A [CDI](https://github.com/cncf-tags/container-device-interface) device: `VENDOR/CLASS=NAME`.
 */
@AutoDsl(DockerComposeDsl::class)
public data class CdiDevice(
    val vendor: String,
    val deviceClass: String,
    val name: String,
) : Device {

    override fun toString(): String = "$vendor/$deviceClass=$name"
}

public fun ServiceBuilder.device(initializer: DeviceBindingBuilder.() -> Unit): DeviceBinding {
    return DeviceBindingBuilder().apply(initializer).build().also {
        devices = devices.orEmpty() + it
    }
}

public fun ServiceBuilder.device(
    host: Path,
    container: Path? = null,
    permissions: Set<DeviceBinding.CgroupPermission>? = null,
): DeviceBinding {
    return device {
        this.hostPath = host
        this.containerPath = container
        this.permissions = permissions
    }
}

public fun ServiceBuilder.cdiDevice(initializer: CdiDeviceBuilder.() -> Unit): CdiDevice {
    return CdiDeviceBuilder().apply(initializer).build().also {
        devices = devices.orEmpty() + it
    }
}

public fun ServiceBuilder.cdiDevice(vendor: String, deviceClass: String, name: String): CdiDevice {
    return cdiDevice {
        this.vendor = vendor
        this.deviceClass = deviceClass
        this.name = name
    }
}

internal object DeviceSerializer : KSerializerUnsupportedDeserialization<Device> {
    override val descriptor = PrimitiveSerialDescriptor("Device", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Device) {
        encoder.encodeString(value.toString())
    }
}
