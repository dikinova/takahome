package com.dkn.jvm.ytbtool.download

import com.dkn.common.acommon.reg_spaces
import com.dkn.common.acommon.trimToNull
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.YtbInfoJsonJava
import com.dkn.jvm.ytbtool.to_normalized_filename_v2026


fun f_res_version(): String {
    return ""
}

fun lmtOutputStrip(s: String, lmt: Int, ellipsis: String = "..."): String {
    assert(lmt >= 2)
    val s = s.trimStart()
    if (s.length <= lmt) {
        return s
    } else {
        val plm = (lmt / 2)
        assert(plm > 0)
        val sa = s.take(plm)
        val sb = s.takeLast(plm)
        return "$sa$ellipsis$sb"
    }
}


class DownResult(
    val version: String = f_res_version(),
    val uuid: String = "",
    /*
    每次运行下载，都会生成随机的id标识。
     */
    var ok: Boolean = false,
    var rcode: Int = -1,
    var rstatus: DownResultStatusType? = null,

    val cmd: String = "",

    var start_epoch: Double = 0.0,
    var start_epoch_ms: Long = 0,
    var start_epoch_str: String = "",
    var end_epoch: Double = 0.0,
    var end_epoch_str: String = "",
    val run_id: String,
    val run_start: Long,

    var err: String = "",
    var url: String = "",
    var stdout: String = "",
    var stderr: String = "",
    val req: VideoParaIfc,

    val infos: ArrayList<String> = ArrayList(),
    var files_cnt: Int = 0,
    var files_size: Long = 0L,
    val files: ArrayList<String> = ArrayList(),

    var ytb_duration: Long = -1,
    var ytb_channel_id: String? = null,
    var ytb_channel_name: String? = null,

    var ytb_info_json: YtbInfoJsonJava? = null,
) {


    var error_hint: String? = null

    @Transient
    var print_debug: ((s: String) -> Unit)? = null

    fun print_channelinfo(): String {
        return "cid=$ytb_channel_id," +
                "cname=${ytb_channel_name?.to_normalized_filename_v2026()}"
    }

    fun infos_add(s: String) {
        val ts = AT3.dt_datetime_str_logger()
        val msg = "$ts $s"
        infos.add(msg)
        this.print_debug?.invoke(s)
    }

}

/*
ERROR: [youtube] KXsqUZFRAB0: Sign in to confirm you’re not a bot. Use --cookies-from-browser or --cookies for the authentication. See  https://github.com/yt-dlp/yt-dlp/wiki/FAQ#how-do-i-pass-cookies-to-yt-dlp  for how to manually pass cookies. Also see  https://github.com/yt-dlp/yt-dlp/wiki/Extractors#exporting-youtube-cookies  for tips on effectively exporting YouTube cookies


ERROR: [youtube] DG5AAqnBbbo: Sign in to confirm your age. This video may be inappropriate for some users. Use --cookies-from-browser or --cookies for the authentication. See  https://github.com/yt-dlp/yt-dlp/wiki/FAQ#how-do-i-pass-cookies-to-yt-dlp  for how to manually pass cookies. Also see  https://github.com/yt-dlp/yt-dlp/wiki/Extractors#exporting-youtube-cookies  for tips on effectively exporting YouTube cookies

account cookies are no longer valid


 */
val ErrSign_Keyword = "Sign in to confirm"
val ErrAccCookiesInvalid = "account cookies are no longer valid"

val ErrJoinChannel_Keyword = "Join this channel"

val ErrFormatNotAvailable_Keyword = "Requested format is not available"

/*
ERROR: unable to download video data: HTTP Error 403: Forbidden
 */
val ErrHttp403_Keyword = "HTTP Error 403"

/*
ERROR: [youtube] xXdhUQ22mFA: Video unavailable. This video has been removed by the uploader

ERROR: [youtube] KKSavEEacMA: Video unavailable. This video is no longer available because the YouTube account associated with this video has been terminated.


 */
val ErrVideoUnavailable_Keyword = "Video unavailable"


/*

当vpn不能连通的时候 会出现这种提示
ERROR: [youtube] __oj9IzF3h8: Unable to download API page: ('Connection aborted.', ConnectionResetError(104, 'Connection reset by peer')) (caused by TransportError("('Connection aborted.', ConnectionResetError(104, 'Connection reset by peer'))"))\n`


ERROR: \r[download] Got error: EOF occurred in violation of protocol (_ssl.c:1007). Giving up after 20 retries\n"

ERROR: \r[download] Got error: EOF occurred in violation of protocol (_ssl.c:1007). Giving up after 20 retries\n"

ERROR: [youtube] R-D_mJwccfY: Private video. Sign in if you've been granted access to this video. Use --cookies-from-browser or --cookies for the authentication. See  https://github.com/yt-dlp/yt-dlp/wiki/FAQ#how-do-i-pass-cookies-to-yt-dlp  for how to manually pass cookies. Also see  https://github.com/yt-dlp/yt-dlp/wiki/Extractors#exporting-youtube-cookies  for tips on effectively exporting YouTube cookies


========================= err:
WARNING: [youtube] No supported JavaScript runtime could be found. YouTube extraction without a JS runtime has been deprecated, and some formats may be missing. See  https://github.com/yt-dlp/yt-dlp/wiki/EJS  for details on installing one. To silence this warning, you can use  --extractor-args "youtube:player_client=default"
ERROR: [youtube] 6ckAf2iYvkk: Private video. Sign in if you've been granted access to this video. Use --cookies-from-browser or --cookies for the authentication. See  https://github.com/yt-dlp/yt-dlp/wiki/FAQ#how-do-i-pass-cookies-to-yt-dlp  for how to manually pass cookies. Also see  https://github.com/yt-dlp/yt-dlp/wiki/Extractors#exporting-youtube-cookies  for tips on effectively exporting YouTube cookies

2025-11-30 11:06:10,994 INFO -- step25266 rc:1 err:WARNING: [youtube] No supported JavaScript runtime could be found. YouTube extraction without a JS runtime has been deprecated, and some formats may be missing. See  https://github.com/yt-dlp/yt-dlp/wiki/EJS  for details on installing one. To silence this warning, you can use  --extractor-args "youtube:player_client=default"
ERROR: [youtube] 6ckAf2iYvkk: Private video. Sign in if you've been granted access to this video. Use --cookies-from-browser or --cookies for the authentication. See  https://github.com/yt-dlp/yt-dlp/wiki/FAQ#how-do-i-pass-cookies-to-yt-dlp  for how to manually pass cookies. Also see  https://github.com/yt-dlp/yt-dlp/wiki/Extractors#exporting-youtube-cookies  for tips on effectively exporting YouTube cookies




 */

interface IErrMsg {
    val match_key: String
    val hint: String
}

val dw_errors_hints: List<String> by lazy {

    listOf(
        /*
ERROR: [youtube] ZbJsN3BP8is: Sign in to confirm your age. This video may be inappropriate for some users. Use --cookies-from-browser or --cookies for the authentication. See  https://github.com/yt-dlp/yt-dlp/wiki/FAQ#how-do-i-pass-cookies-to-yt-dlp  for how to manually pass cookies. Also see  https://github.com/yt-dlp/yt-dlp/wiki/Extractors#exporting-youtube-cookies  for tips on effectively exporting YouTube cookies
         */
        "Sign in to confirm your age",

        /*
        ERROR: [youtube] P7T5NTYBxrA: Unable to download API page: EOF occurred in violation of protocol (_ssl.c:1007) (caused by SSLError('EOF occurred in violation of protocol (_ssl.c:1007)')); please report this issue on  https://github.com/yt-dlp/yt-dlp/issues?q= , filling out the appropriate issue template. Confirm you are on the latest version using  yt-dlp -U


         */
        "Unable to download API page",

        /*
ERROR: [youtube] 7uQPqs63QeE: Private video. Sign in if you've been granted access to this video. Use --cookies-from-browser or --cookies for the authentication. See  https://github.com/yt-dlp/yt-dlp/wiki/FAQ#how-do-i-pass-cookies-to-yt-dlp  for how to manually pass cookies. Also see  https://github.com/yt-dlp/yt-dlp/wiki/Extractors#exporting-youtube-cookies  for tips on effectively exporting YouTube cookies
         */
        "Private video",
        /*
        "ERROR: [youtube] vEMXlnsImWg: The uploader has not made this video available in your country\nThis video is available in Canada, Mexico, United States.\nYou might want to use a VPN or a proxy server (with --proxy) to workaround.\n"


         */
        "not made this video available",

        /*
[download] Got error: EOF occurred in violation of protocol (_ssl.c:1007). Giving up after 20 retries

         */
        "EOF occurred",


        "",
        ""
    ).mapNotNull { it.trimToNull() }
}

val dw_error_hints_list: List<IErrMsg> by lazy {

    fun f_hint(s: String) = s.replace(reg_spaces, "-")

    dw_errors_hints.map { eh ->
        object : IErrMsg {
            override val match_key: String = eh
            override val hint: String = f_hint(eh)
        }
    }

}

fun f_dw_check_error_hints(err: String, dr: DownResult) {
    val errhints: List<IErrMsg> = dw_error_hints_list

    errhints.forEach { im ->
        if (err.contains(im.match_key)) {
            dr.error_hint = im.hint
            return
        }
    }

}

