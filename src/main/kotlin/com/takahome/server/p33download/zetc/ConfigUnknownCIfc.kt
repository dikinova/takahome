package com.takahome.server.p33download.zetc

import com.dkn.dkmp.etc.IHasNMaxProperty
import com.dkn.dkmp.ytb.YvidLen
import com.takahome.server.APPVERSION
import com.takahome.server.p30service.etc.work_dir
import com.takahome.server.p33download.starter._dev_tmp_bad_keywords
import java.io.File
import kotlin.math.pow

interface ConfigUnknownCIfc : IConfigUknownB, IHasNMaxProperty {

    val work_dir get() = work_dir()

    val firefox_bookmark_writefile get() = true

    val dev_ytbrepo_check_mp4files get() = false

    @Deprecated("")
    val personal_work_dir: File get() = work_dir

    @Deprecated("")
    val outdir get() = File(work_dir, "out")
    val workdir_subdir_tmp get() = File(work_dir, "tmp")

    val appversion_ get() = APPVERSION

    val tmp_clean_outdir: Boolean
        get() {
            return false
        }

    fun s_name_meta7z(iv: String): String {
        assert(iv.length == YvidLen)
        return "_meta[$iv].7z"
    }

    val ts_wait_a_300ms get() = 250L

    val tmp允许覆盖存在的meta7z文件 get() = false

    val tmp_number_LMT_video get() = 1000 * 300

    val dev_LMAX: Int get() = 10.0.pow(8.0).toInt()


    /*
    临时使用的。这些文件可能存在问题。
    往往是重复的数据。
     */
    val tmp_bad_keywords
        get() = _dev_tmp_bad_keywords


    val dev_写入真实数据 get() = true

    companion object {
        @Deprecated("")
        lateinit var curr: ConfigUnknownCIfc
    }

}