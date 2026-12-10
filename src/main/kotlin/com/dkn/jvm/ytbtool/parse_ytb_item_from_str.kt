@file:Suppress("SimplifyBooleanWithConstants", "RedundantLabel")

package com.dkn.jvm.ytbtool

import com.dkn.common.acommon.AtLogger
import com.dkn.common.acommon.log_warn
import com.dkn.common.acommon.ytb.to_yid_original
import com.dkn.dkmp.ytb.*
import com.dkn.jvm.bcommon.etc.UrlParserUtils2
import com.dkn.jvm.bcommon.log2_trace
import com.dkn.jvm.bcommon.toURL
import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.p33download.PLdemoSimpleA
import java.io.File
import java.net.URL


fun parse_ytb_item_from_file(f: File): YtbUrlItem? {
    return when {
        f.isDirectory -> {
            parseYtbItemFromStrLine(f.name)
        }

        else -> {
            parseYtbItemFromStrLine(f.absolutePath)
        }
    }
}


/*
仅仅支持单行文本

ct-20_ytbid--cGjz7MZAPY

https://docs.oracle.com/javase/tutorial/networking/urls/urlInfo.html

https://www.youtube.com/results?search_query=%E8%93%9D%E6%96%B9

https://www.youtube.com/watch?v=84ac93vcl7k

https://www.youtube.com/shorts/FPCq6YfqzQo


https://www.youtube.com/watch?v=yFNE_KpG5FU&t=113s

 */
fun parseYtbItemFromStrLine(ctt: String): YtbUrlItem? {

    val ctt = ctt.trim()
    AtLogger.trace { "step1163 parse line: $ctt" }
    //断言必须是单行文本
    ATAssert(ctt.lines().size == 1) { "err89206 must be single line. $ctt" }

    when {

        L是注释@ ctt.isEmpty()
                || ctt.startsWith("#")
                || ctt.startsWith("//") -> {
            return null
        }

        L是精确匹配yvid@ ctt.length == YvidLen
                && reg_yvid_original_bracket_a.matchEntire("[$ctt]") != null -> {
            /*
            todo 应该有正则来严格限定yvid的格式。不需要使用URL类。

                        if (reg_yvid_original_bracket_a.matchEntire("[$ytbid]") == null) {
                return null
            }
             */
            assert(ctt.trim().endsWith(".mp4").not()) { "err43308" }
            return YtbUrlItem(
                url = URL("https://${www_youtube_com_watch}?v=$ctt").toUrl().toString(),
                urlstr = "https://${www_youtube_com_watch}?v=$ctt",
                ytbid = ctt,
                ytbip = null,
            )
        }

        /*
        精确匹配的标准是什么？

         */
        L精确匹配ypid@ ctt.length == PLdemoSimpleA.length
                && ctt.startsWith(PLdemoSimpleA.take(2)) -> {
            return YtbUrlItem(
                url = null,// URL("https://$www_youtube_com_watch?v=$ctt"),
                urlstr = ctt,// "https://$www_youtube_com_watch?v=$ctt",
                ytbid = null,
                ytbip = ctt
            )
        }


        L是video的目录名称@ ctt.startsWith("ct-20")
                && ctt.contains("ytbid-")
                && true -> {
            val yvid = ctt.takeLast(YvidLen)
                .to_yid_original()
            return YtbUrlItem(
                url = ("https://${www_youtube_com_watch}?v=$yvid"),
                urlstr = "https://${www_youtube_com_watch}?v=$yvid",
                ytbid = yvid,
                ytbip = null
            )
        }

        L是本地mp4文件的全路径@ ctt.trim().endsWith(".mp4")
                && !ctt.startsWith("https://")
                && ctt.let {
            val f = File(it);
            val yid = parse_yid_from_filename_by_最后一个正则匹配区域(f.name)
            yid != null
        } -> {
            /*
            可能是mp4文件的全路径。 如果是文件名也是可以的。
            /mnt/ss/_DISC_S_/ytb_download_server/sdownload/ct-2024-11-05_r-10000161_ok-yes_tt-[NA]-《中华文明史》第四集-进化论与伪科学_ytbid-e-fuO-GjTA8/[NA]-《中华文明史》第四集-进化论与伪科学[e-fuO-GjTA8].mp4
            /mnt/ss/_DISC_S_/ytb_download_server/sdownload/化论与伪科学[e-fuO-GjTA8].mp4

            file:///mnt/ss/_DISC_S_/ytb_scan/videos/aa9/ct-20_ytbid-FGWeeIdr880/Why-we-must-protect-our-right-to-protest-%EF%BD%9C-Miriam-Turner-%EF%BD%9C-TEDxLondon[FGWeeIdr880].mp4

             */
            val f = File(ctt)
            val fname = f.name
            val yid = parse_yid_from_filename_by_最后一个正则匹配区域_old(fname)!!
            if (yid.length != YvidLen) return null
            return YtbUrlItem(
                url = File(ctt).toURI().toURL().toString(),
                urlstr = ctt,
                ytbid = yid,
                ytbip = null
            )


        }

        L是本地普通文件的绝对路径@ true
                && ctt.startsWith("/takahome/")
                && ctt.let {
            val f = File(it);
            val yid = parse_yid_from_filename_by_最后一个正则匹配区域(f.name)
            yid != null
        } -> {
            /*
            将前面对mp4文件的匹配 扩展到其他一般的文件。

            可能是mp4文件的全路径。 如果是文件名也是可以的。
            /mnt/ss/_DISC_S_/ytb_download_server/sdownload/ct-2024-11-05_r-10000161_ok-yes_tt-[NA]-《中华文明史》第四集-进化论与伪科学_ytbid-e-fuO-GjTA8/[NA]-《中华文明史》第四集-进化论与伪科学[e-fuO-GjTA8].mp4
            /mnt/ss/_DISC_S_/ytb_download_server/sdownload/化论与伪科学[e-fuO-GjTA8].mp4

            file:///mnt/ss/_DISC_S_/ytb_scan/videos/aa9/ct-20_ytbid-FGWeeIdr880/Why-we-must-protect-our-right-to-protest-%EF%BD%9C-Miriam-Turner-%EF%BD%9C-TEDxLondon[FGWeeIdr880].mp4

             */
            val f = File(ctt)
            val fname = f.name
            val yid = parse_yid_from_filename_by_最后一个正则匹配区域_old(fname)!!
            if (yid.length != YvidLen) return null
            return YtbUrlItem(
                url = File(ctt).toURI().toURL().toString(),
                urlstr = ctt,
                ytbid = yid,
                ytbip = null
            )


        }


        L是playlist形式的url@ ctt.startsWith("https://www.youtube.com/playlist")
            -> {
            /*
            https://www.youtube.com/playlist?list=PLQcqtNjPiASfzttndNc64ycB1dyS2Vnjd
             */
            ctt.toURL() ?: return null
            val q: List<Pair<String, String>> = parseUrlParasB(ctt) ?: return null

            val ytbip = q.firstOrNull { it.first == "list" }?.second

            return YtbUrlItem(
                url = URL(ctt).toUrl().toString(),
                urlstr = ctt,
                ytbid = null,
                ytbip = ytbip!!
            )

        }

        /*
            是这样的url v参数是必须要有的
            https://www.y.c/watch?v=xxxx&list=yyyyy&t=123

         */
        L是watch形式的URL@ ctt.startsWith(https_youtube_com_watch)
            -> {
            /*

             */
            ctt.toURL() ?: return null
            val q = parseUrlParasB(ctt) ?: return null

            val ytbid = q.firstOrNull { it.first == "v" }?.second
            val ytbip = q.firstOrNull { it.first == "list" }?.second

            if (reg_yvid_original_bracket_a.matchEntire("[$ytbid]") == null) {
                return null
            }

            return YtbUrlItem(
                url = URL(ctt).toUrl().toString(),
                urlstr = ctt,
                ytbid = ytbid,
                ytbip = ytbip
            )
        }

        L是short形式的URL@ ctt.startsWith(YtbCtt.https_www_youtube_com_shorts)
            -> {
            /*
            https://www.y.c/short/xxxx

             */
            ctt.toURL() ?: return null
            val cleanurl = UrlParserUtils2.removeParameters(ctt) ?: return null
            val lastid = cleanurl.drop(YtbCtt.https_www_youtube_com_shorts.length + 1)
            if (lastid.length != YvidLen) {
                log_warn("warn69958 $cleanurl")
                return null
//            assert(lastid.length == yvidlen){"err39388 $L"}
            }
            return YtbUrlItem(
                url = URL(cleanurl).toUrl().toString(),
                urlstr = ctt,
                ytbid = lastid,
                ytbip = null
            )
        }


        L是youtu_be形式的URL@ ctt.startsWith("https://youtu.be/")
            -> {
            // https://youtu.be/y2jvpfbMHaQ
            /*
            https://youtu.be/7EtchcLFkUM?si=e0UI39I9m58Q6Rcc 使用java URL类解析 去掉后面的parameter部分 如何做到

             */
            val pre = "https://youtu.be/"
            ctt.toURL() ?: return null

            val cleanurl = UrlParserUtils2.removeParameters(ctt) ?: return null
            val lastid = cleanurl.drop(pre.length)
            assert(lastid.length == YvidLen)
            return YtbUrlItem(
                url = URL(ctt).toUrl().toString(),
                urlstr = ctt,
                ytbid = lastid,
                ytbip = null
            )
        }


        else -> {
            return null
        }
    }


}

