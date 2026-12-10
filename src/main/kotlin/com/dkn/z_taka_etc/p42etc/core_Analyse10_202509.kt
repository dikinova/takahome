package com.dkn.z_taka_etc.p42etc

import com.alibaba.fastjson2.JSON
import com.dkn.common.acommon.log_debug
import com.dkn.common.acommon.printLines
import com.dkn.common.acommon.reg_spaces
import com.dkn.common.acommon.takeIfNotEmpty
import com.dkn.jvm.bcommon.f_最近N天估算epochms数值
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.bcommon.old.Md5Base32Example
import com.dkn.jvm.bcommon.old.logOLD
import com.dkn.jvm.ccommon.learn_java.CodecMD5
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.YtbInfoJsonJava
import com.dkn.jvm.ytbtool.YtbInfoJsonJava.Companion.to_video_ytbdownload_infojson_file
import com.dkn.jvm.ytbtool.YtbRepoDItem
import com.dkn.jvm.ytbtool.parse_mp4_fname_yvid
import com.google.common.collect.EvictingQueue
import com.takahome.server.p33download.repo.f_infojson_metafile
import com.takahome.server.p33download.repo.f_infojson_write_metafile
import org.apache.commons.io.FileUtils
import java.io.File

fun core_Analyse10_202509(core: YtbRepoBag) {
    log_debug("core_analyse_202509 start")
    /*
    _simple_[xxxx].meta.json
    这个文件的size尽量小。方才能缓存到内存上。

    每个 对应video的info.json都对应这样的一个文件。
    如果没有，将自动创建。
     */

    val faMap = core.cc文件FA.associateBy { it.file }
    run {

        val mp4map = core.cc文件FAmp4.associateBy { it.file }

        var cc文件infojson = core.cc文件FA.asSequence()
            .filter { it.iv_is_not_null && it.file.name.endsWith(".info.json") }
            .toSet()

        cc文件infojson = cc文件infojson.asSequence()
            .filter { pri ->
                val mp4fname = pri.file.name.dropLast(".info.json".length) + ".mp4"
                val mf = File(pri.file.parentFile, mp4fname)
                mf in mp4map
            }.toSet()

        assert(cc文件infojson.size == core.cc文件FAmp4.size) { "err52872" }

        var ci = 0
        cc文件infojson.asSequence()
            .forEachIndexed { idx, pri ->
                if (f_infojson_metafile(pri) !in faMap || false) {
                    f_infojson_write_metafile(pri)
                    ci += 1

                    if (ci % 100 == 0) {
                        logOLD.debug("write metajson. $idx $ci")
                    }
                }
            }

        logOLD.debug("total write metajson. $ci")

        log2_debug("step79780 infojson:${cc文件infojson.size}")


    }


    core.cc文件FAmp4.asSequence()
        .filter { parse_mp4_fname_yvid(it.file.name)!!.is_normal_规范的mp4名称().not() }
//            .filter { it in core.cc文件FV }
        .toList()
        .takeIf { it.isNotEmpty() }
        ?.let {
            it.map { it.file }.printLines().writeToTmpFile("analyse54938-a1")
        }


    if (true) {

        val FGoodmp4: Set<YtbRepoDItem> = core.cc文件FAmp4.asSequence()
            .filter { parse_mp4_fname_yvid(it.file.name)!!.is_normal_规范的mp4名称() }
            .filter { yri ->
                val infojson = yri.file.to_video_ytbdownload_infojson_file()
                val r =
                    infojson in faMap && faMap[infojson]!!.sfi.length > 0// infojson.exists() && infojson.length() > 0
                if (false) {
                    //这样读取文件内容太慢。该文件应该已经在缓存之中 不需要到文件系统中读取。
                    val obj = JSON.parseObject(infojson.readText(), YtbInfoJsonJava::class.java)!!
                    yri.tmp_infojson = obj
                }
                r
            }
            .toSet()

        core.FGoodmp4 = FGoodmp4

        log2_debug(
            "step89729 " +
                    "cc文件FAmp4:${core.cc文件FAmp4.size} " +
                    "FGoodmp4:${FGoodmp4.size} " +
                    "yids_in_FGoodmp4:${
                        FGoodmp4.map { it.yid }.toSet().size
                    }"
        )

        assert(core.FGoodmp4.size == core.cc文件FAmp4.size) { "err53675" }


        core.cc文件FAmp4.forEach { yri ->
            val yij = f_get_yij_(core, yri.yid!!, yri)
            yri.tmp_infojson = yij
        }

        //断言所有的 upload时间都是存在的
        assert(core.cc文件FAmp4.all {
            (it.tmp_infojson!!.upload_date?.length ?: 0) == "20251010".length
        }) { "err27007" }

    }


    L验证每个mp4文件都有对应的md5文件并读取md5数值@ run {
        val v为没有md5文件的视频生成md5文件 = true

        val ccfa: Map<File, YtbRepoDItem> = core.cc文件FA.associateBy { it.file }
        val DemoMd5 = "1970b1ce21c9528f201ea0a8d5f956c1"

        fun f_同名md5文件(file: File): File {
            val md5file = File(file.parentFile, file.nameWithoutExtension + ".md5")
            return md5file
        }

        fun f_md5ok(yri: YtbRepoDItem): String? {
            //这是同名的md5文件
            val md5file = f_同名md5文件(yri.file)
            val md5yri = ccfa[md5file] ?: return null
            md5yri.sfi.file_ctt ?: return null

            return run {
                val ln = String(md5yri.sfi.file_ctt!!)
                val md5value = ln.split(reg_spaces)[0]
                val ok = md5value.length == DemoMd5.length
                if (ok) {
                    md5value
                } else {
                    null
                }
            }

        }

        core.cc文件FAmp4.forEach { yri ->
            yri.tmp_md5hash = f_md5ok(yri)
        }

        core.cc文件FAmp4.filter { yri ->
            yri.tmp_md5hash == null
        }.let { mp4fs ->

            val msg by lazy {
                "err20586 no md5file. size:${mp4fs.size} ${
                    mp4fs.take(100).map { it.file }.printLines()
                }"
            }

            if (v为没有md5文件的视频生成md5文件 && mp4fs.isNotEmpty()) {
                //「自动覆盖旧数据」的真正循环队列
                val queue = EvictingQueue.create<String>(20) // 固定大小
                var cnt = 0
                mp4fs.take(Int.MAX_VALUE)
                    .forEachIndexed { idx, yri ->
                        val md5file = f_同名md5文件(yri.file)
                        val hex = CodecMD5.calculateMD5(yri.file.toPath())
                        val hexline = "$hex *${yri.file.name}"
                        md5file.writeText(hexline)
                        queue.add(yri.file.absolutePath)
                        cnt += 1
                        log2_debug("step93540 write md5 file: [$idx/${mp4fs.size}] $md5file")

                    }
                AT3.fail("err19249 md5数据改动。重新启动。 $msg")
            }

            assert(mp4fs.isEmpty()) { msg }
        }




        if (false) {
            /*
            为缺乏 _gen_1761050431176_[TNEqBXsW2vk].md5 的文件生成该文件

            与mp4同一个目录
            .md5
            文件包含yvid结尾
            _gen_ 开头
                在同一个目录下查找该文件。
                cc文件FMP 中间查找


             */
            var cntwrite = 0
            core.cc文件FAmp4.forEach { yri ->
                if (core.f_获取同目录同yid的MD5文件元素_列表(yri)
                        .filter {
                            it.file.name.startsWith(AutoGenPrefix)
                        }
                        .takeIfNotEmpty() == null
                ) {
                    val fname = "_gen_${AT3.fepochMS()}_[${yri.yid}].md5"
                    val ctt = "${yri.tmp_md5hash} *${yri.file.name}"
                    val f = File(yri.file.parentFile, fname)
                    log2_debug("step75377 write file. ctt:$ctt file:$f")
                    cntwrite += 1
                    if (true) f.writeText(ctt)
                }
            }

            if (cntwrite > 0) {
                AT3.fail("err77474 restart $cntwrite")
            }

            core.cc文件FAmp4.forEach { yri ->
                return@forEach
                val yid = yri.yid
                val md5yri = core.f_获取同目录同yid的MD5文件元素_列表(yri)
                    .filter {
                        it.file.name.startsWith(AutoGenPrefix)
                    }
                    .get(0)
                val hasbase32 = md5yri.file.name.contains(YtbRepoBag.Md5Base32Str)
                assert(hasbase32.not().not()) { "err62805" }
                val base32str = Md5Base32Example.f_md5_to_base32_lowercase(yri.tmp_md5hash!!)
                val fnewname = "_gen_${AT3.fepochMS()}_${YtbRepoBag.Md5Base32Str}-${
                    base32str.takeLast(5)
                }_[${yid}].md5"

                val tfile = File(yri.file.parentFile, fnewname)
                if (tfile.exists().not()) {
                    log2_debug("step32801 move file. ${md5yri.file} to $tfile")
                    if (false) FileUtils.moveFile(md5yri.file, tfile)
                }
            }


        }


    }


//    val FP_yid_map: Map<YtbId, List<YtbRepoDItem>> =
//        core.cc文件FP.groupBy { parse_yid_from_filename_202509标准(it.file)!! }

    //近似估计。忽略了发生的其他网络请求的流量。忽略其他文件的大小。
    val (_, todaystart, todayend) = f_最近N天估算epochms数值(1).last()
    core.v今日完成的全部下载量 = core.cc文件FAmp4.asSequence()
        .filter { it.sfi.mtime in todaystart..todayend }
        .sumOf { it.length }

}