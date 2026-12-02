@file:Suppress("SpellCheckingInspection")

package com.takahome.server.p33download.user_data.config

import com.takahome.server.p33download.DownloadPhraseConfig
import com.takahome.server.p33download.DownloadPhraseType
import com.takahome.server.p33download.config.UserInfo
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
class UserConfigJson(
    val version: String,
    val user: UserInfo? = null,
    val bookmarkRoot: String = "takahome",
    val downloadPhrases: List<DownloadPhraseConfig>,
) {


    /*
    bookmark     ignore-tags
    unlimited-tags
     */
    @Transient
    val firefox_ignore_tags: Set<String> = setOf(
//        "L-audio",
    )

    @Transient
    val firefox_audio_tags: Set<String> = setOf(
        "L-audio",
    )

    @Transient
    val firefox_download_tags: Set<String> = setOf(
        "L-download",
    )

    companion object {

        fun load_local_dev(): UserConfigJson {
            return UserConfigJson(

                version = "0.5",
                user = UserInfo(
                    id = "123456788765",
                    name = "zac",
                    note = "I am a little bird.",
                    email = "hellworld@google.com",
                ),

                bookmarkRoot = "ytb",
                downloadPhrases = listOf(
                    DownloadPhraseConfig(
                        name = "L",
                        type = DownloadPhraseType.chan,
                        percent = 33,
                        v_count = 3,
                        v_date_after = 7,
                        once = true,
                        file = "channel_phrase_L.chans.md",
                    ),
                    DownloadPhraseConfig(
                        name = "M",
                        type = DownloadPhraseType.chan,
                        percent = 22,
                        v_count = 99,
                        v_date_after = 1000,
                        once = false,
                        file = "channel_phrase_M.chans.md",
                    ),
                    DownloadPhraseConfig(
                        name = "N",
                        type = DownloadPhraseType.direct,
                        percent = 44,
                        once = false,
                    ),
                ),
            )

        }

     }
}