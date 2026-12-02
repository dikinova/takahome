package com.takahome.server.z_taka_etc3.p44jkj

import com.dkn.dkmp.etc.FFBookMarkItem
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.bcommon.formatter_date_yyyyMMdd
import com.dkn.jvm.ccommon.padZeroStr
import com.dkn.jvm.dcommon.AT2.Companion.log_warn
import com.dkn.jvm.ytbtool.YtbInfoJsonJava
import com.dkn.jvm.ytbtool.download.VFileItem
import com.dkn.z_taka_etc1.p42etc.old.IYtbChannelLib
import java.time.Duration
import java.time.LocalDate


fun f_num_iter(start: Int, step: Int, padn: Int): Iterator<String> = iterator {
    /*

        run {
            val _cs = listOf('a'..'z').flatMap { it }.map { it.toString() }//.shuffled()
            val nidx_iter = repeatSequence(_cs.asSequence()).iterator()
        }

     */
    assert(padn in 1..8)
//    val b = (10.0.pow(n)).toInt()

    var i = start
    while (true) {
        val s = i.padZeroStr(n = padn)//   (b + i).toString().drop(1)
        yield(s)
        i += step
    }

}

fun daystr_get_current_day(): String {
    return LocalDate.now().format(formatter_date_yyyyMMdd)
}


fun f_pd_upload_date(yij: YtbInfoJsonJava, maxspan: Duration): Boolean {
    assert(yij.tmpfile != null)
    if (yij.upload_date == null || yij.channel_id == null) {
        log_warn("warn44947 bad. ${yij.tmpfile}")
        return false
    }
    val upload_date = yij.upload_date_LocalDate()// LocalDate.parse(yij.upload_date, formatter_date_yyyyMMdd)
    val oka = Duration.between(
        upload_date.atStartOfDay(),
        LocalDate.now().atStartOfDay()
    ) <= maxspan
    return oka

}

fun f_pd_mtime(
    jkj_start_ms: Long,
    sfile: SimpleFileItemJava,
    maxfilesize: Long,
    mtimespan: Long,
): Boolean {
    val TA = jkj_start_ms
    var ok = sfile.length < maxfilesize
    ok = ok && TA - mtimespan <= sfile.mtime
    ok = ok && sfile.mtime <= TA - 1000 * 3
    return ok
}

fun contains_tag_single(bki: FFBookMarkItem, t: String): Boolean {
    return bki.split_tag_tokens().any { it.lowercase() == t }
}


fun get_cha_name(yclib: IYtbChannelLib, vfi: VFileItem): String? {
    val yc = yclib.all_channels[vfi.ytbid]
    val r = yc?.title ?: vfi.tmp_info!!.channel
    return r
}






