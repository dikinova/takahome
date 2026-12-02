package com.takahome.server.p30service.pgsql

import com.dkn.common.acommon.NN
import com.dkn.common.acommon.size_1KB
import com.dkn.dkmp.etc.SimpleFileItem
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.dkmp.ytb.ext_webp
import com.dkn.jvm.bcommon.file.scan.FileFilterSimpleBasicIfc
import com.dkn.jvm.bcommon.toEpochMillis
import com.dkn.jvm.ytbtool.parse_dir_parts_from_dir_name
import com.takahome.server.jcommon.FnPD
import java.io.File
import java.time.LocalDate

object FileFilterMySimple202609 : FileFilterSimpleBasicIfc {

    /*

    从文件系统中加载文件元数据，以及部分json等文本文件的文件数据。使用了缓存文件cache30文件。

    不需要目录。

    所有相关的普通文件。都是有扩展名的。

    父目录ctt20开略并
    var ok = f_PD10_名称CT20开头(file.parentFile)

    sf_PD15_相对路径中不存在_tmp_之类的目录(file.parentFile!!.absolutePath)

     */


    private fun filter_sfi_10(file: File, item: SimpleFileItem): Boolean {

        val p_dirparts by lazy { parse_dir_parts_from_dir_name(file.parentFile.name)!! }

        when {

            //不需要目录
            item.isDir -> return false

            !item.isNormalFile -> return false

            //没有扩展名 或者扩展名太长的 忽略
            item.ext == null || item.ext!!.length > 20 -> return false

            //这是临时文件
            item.name.startsWith("_tmp_") -> return false

            /*
            这是临时文件
            以 __ 双下划线 开头的文件名称 需要排除 这都是临时文件
            */
            item.name.startsWith("__") -> return false

            /*
            路径不能太长，否则无法在db中存储。
             */
            file.parentFile.absolutePath.length > 1000 -> return false

            !FnPD.PD10_目录名称CT20开头(file.parentFile) -> return false

            !FnPD.PD15_目录路径中不存在_tmp_之类的目录(file.parentFile!!.absolutePath) -> return false

            /*
            一些下载失败的目录下 可能存在多余的文件。
            这些文件可能是下载了一部分的缓存文件，存在问题，比如名称并不规范。这些文件本来应该删除之。
             */
            !p_dirparts.ok_really && !item.name.startsWith("_") -> return false


            else -> return true

        }
    }


    private fun filter_sfi_20_olddata(file: File, item: SimpleFileItem): Boolean {
        /*
        以前有一些 ct-2023..._ytbip-这样的目录 下面是遗留的plist文件。后来废弃了这样的目录结构。
        这些目录下面的文件都必须忽略。
        */
        val oka = !file.parentFile.name.contains("_ytbip-")

        /*
        以前有一些mp4文件 存放在目录 ctt-2-..._ok-no....这样目录下 甚至可能有多个mp4文件
        这些mp4文件都必须忽略
         */
        val okb = file.extension != ext_mp4
                || (
                parse_dir_parts_from_dir_name(file.parentFile.name).NN { "err45827 $file" }.ok
                    ?: true)

        // ok-no目录下的webp也去掉。
        /*
        这开始变得复杂。webp可能在正常目录下，但是 dirname没有ok字段。
         */
        val okwebp =
            file.extension != ext_webp
                    || (
                    parse_dir_parts_from_dir_name(file.parentFile.name).NN { "err75115 $file" }.ok
                        ?: true)

        /*
        以前下载了一些webp文件，size奇怪的很小，比如不到1kb 这样的文件直接忽略.
        */
        val okwebp2 = file.extension != ext_webp || item.length > size_1KB


        return oka && okb && okwebp && okwebp2
    }

    override fun filter_sfi(file: File, item: SimpleFileItem): Boolean {

        when {
            !filter_sfi_10(file, item) -> return false

            item.mtime < _old_day_20260101 && !filter_sfi_20_olddata(file, item) -> return false

            else -> return true

        }
    }

    private val _old_day_20260101: Long by lazy {
        LocalDate.of(2026, 1, 1).atStartOfDay().toEpochMillis()
    }


}