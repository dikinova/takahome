package com.takahome.server.z_taka_etc3.etc

import com.dkn.common.acommon.size_1KB
import com.takahome.server.p30service.etc.work_cache_dir
import com.takahome.server.p33download.load_resfile_as_bytes
import java.io.File

interface IAppOLDV1 {

    val m4afile_good_end: File

    val m4afile_bad_end: File


}

val _appOLD: IAppOLDV1 by lazy {


    val good_end_file = File(work_cache_dir(), "good.m4a")
    val bad_end_file = File(work_cache_dir(), "bad.m4a")

    object : IAppOLDV1 {

        fun f_check_ends_file() {

            if (good_end_file.exists().not()) {
                good_end_file.writeBytes(load_resfile_as_bytes("good02.m4a"))
                bad_end_file.writeBytes(load_resfile_as_bytes("bad02.m4a"))
                assert(good_end_file.length() > size_1KB)
            }
        }

        override val m4afile_good_end: File
            get() {
                /*
                原始的wav文件是在这个网站下载的 经过了响度规范化的处理。
                https://sc.chinaz.com/tag_yinxiao/tishiyin.html
                 */
                f_check_ends_file()
                return good_end_file
            }


        override val m4afile_bad_end: File
            get() {
                f_check_ends_file()
                return bad_end_file
            }

    }

}