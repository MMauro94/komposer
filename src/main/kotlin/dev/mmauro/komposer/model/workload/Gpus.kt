package dev.mmauro.komposer.model.workload

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.encoding.Encoder

@Serializable(with = GpusSerializer::class)
public sealed interface Gpus {

    public data object All : Gpus

    public data class Devices(val devices: List<Device>) : Gpus {
        public constructor(vararg devices: Device) : this(devices.toList())
    }

    @Serializable
    @AutoDsl(KomposerDsl::class)
    public data class Device(
        val capabilities: Set<String>? = null,
        val count: DeviceCount? = null,
        val deviceIds: Set<String>? = null,
        val driver: String? = null,
        val options: Map<String, String>? = null,
    ) {
        init {
            require(count == null || deviceIds == null) { "count and device_ids must not be both set" }
        }
    }
}

internal object GpusSerializer : KSerializerUnsupportedDeserialization<Gpus> {
    private val devicesSerializer = ListSerializer(Gpus.Device.serializer())
    override val descriptor = devicesSerializer.descriptor

    override fun serialize(encoder: Encoder, value: Gpus) {
        when (value) {
            Gpus.All -> encoder.encodeString("all")
            is Gpus.Devices -> encoder.encodeSerializableValue(devicesSerializer, value.devices)
        }
    }
}
