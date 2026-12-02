package com.takahome.server.p33download

import com.dkn.jvm.dcommon.AT3
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import java.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.toJavaDuration

enum class DownloadPhraseType {
    chan, direct, vphrase
}

@Serializable
class DownloadPhraseConfig(
    val name: String,
    val type: DownloadPhraseType,
    var percent: Int = -1,
    val v_count: Int? = null,
    val v_date_after: Int? = null,
    var once: Boolean = true,
    val file: String? = null,
    val enabled: Boolean = true,

    ) {

    var tmpIndex: Int = -1

    fun percentToJavaDur(): Duration {
        val phraseL = this
        return (phraseL.percent.toDouble() / 100 * 24).hours.toJavaDuration()

    }

    @Transient
    var run_vphrase: () -> Unit = { AT3.unimplemented() }

    fun percentAsDouble() = (percent.toDouble() / 100.0)

    companion object {
    }
}