package dev.mmauro.komposer.model.job

import com.faendir.kotlin.autodsl.AutoDsl
import dev.mmauro.komposer.KomposerDsl
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@AutoDsl(KomposerDsl::class)
public data class Triggers(
    val manual: Boolean? = null,
    val schedule: List<Schedule>? = null,
) {
    init {
        require(manual != null || schedule != null) { "triggers need manual or schedule" }
    }
}

@Serializable
@AutoDsl(KomposerDsl::class)
public data class Schedule(
    val cron: String,
    val concurrency: Concurrency? = null,
    val missedFires: MissedFires? = null,
    val timezone: String? = null,
) {

    @Serializable
    public enum class Concurrency {
        @SerialName("forbid")
        FORBID,

        @SerialName("queue")
        QUEUE,
    }

    @Serializable
    public enum class MissedFires {
        @SerialName("one")
        ONE,

        @SerialName("skip")
        SKIP,
    }
}
