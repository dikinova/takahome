package com.takahome.server.p30service.pgsql

import com.dkn.dkmp.ytb.*
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.service.RepoServiceBaseIfc


interface DatabaseServiceIfc : RepoServiceBaseIfc {


    /*
    当save-dir文件发生减少的时候 调用该接口 重新扫描repo-dir
     */
    fun refresh_repo_dir_async()


    /*
    给出几个系统内部存在的yvid作为demo
     */
    fun demo_yvids(): List<String>


    val fsctt_sizeLMT: Long
        get() {
            /*
            之所以是这个数据 主要是考虑到所有的metajson都要进去
            info.json也最好进去？
                    meta.json 最多16KB
                    info.json很多有500KB

             */
            return appPara.sys_fsctt_sizeLMT// size_1KB * 64
        }

    val fsctt_exts: List<String>
        get() {
            /*

            是否不应该限制扩展名呢？ 其本质目的是提升性能。

            txt
            meta.json
            info.json
            md5

_cmd_1790116321382_[ukzMFO0LJSY].txt
_gen_1790116321382_md5base32-27ynm_[ukzMFO0LJSY].md5
_gen_1790116321382_[ukzMFO0LJSY].ffpb.json
_result_1790116321382_[ukzMFO0LJSY].json
_simple_[ukzMFO0LJSY].meta.json
tt-今天讲的这个故事，也收在刚出版的书《异乡故人》中。书中还有三十多位故人，三十多个故事，都是我经历过的_s-854x480_ud-20260917[UCETfu038u78m_aOzpZ8EIcQ][ukzMFO0LJSY].description
tt-今天讲的这个故事，也收在刚出版的书《异乡故人》中。书中还有三十多位故人，三十多个故事，都是我经历过的_s-854x480_ud-20260917[UCETfu038u78m_aOzpZ8EIcQ][ukzMFO0LJSY].md5
tt-今天讲的这个故事，也收在刚出版的书《异乡故人》中。书中还有三十多位故人，三十多个故事，都是我经历过的_s-854x480_ud-20260917[UCETfu038u78m_aOzpZ8EIcQ][ukzMFO0LJSY].mp4
tt-今天讲的这个故事，也收在刚出版的书《异乡故人》中。书中还有三十多位故人，三十多个故事，都是我经历过的_s-854x480_ud-20260917[UCETfu038u78m_aOzpZ8EIcQ][ukzMFO0LJSY].webp
tt-今天讲的这个故事，也收在刚出版的书《异乡故人》中。书中还有三十多位故人，三十多个故事，都是我经历过的_s-854x480_ud-20260917[UCETfu038u78m_aOzpZ8EIcQ][ukzMFO0LJSY].info.json


             */
            val VER = 2
            return when (VER) {
                2 -> emptyList()
                else -> listOf(ext_json, ext_md5, ext_txt, ext_mpd, ext_xml)
            }

        }


}