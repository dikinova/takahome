package com.takahome.server.jcommon

import com.alibaba.fastjson2.JSON
import com.alibaba.fastjson2.JSONWriter
import com.dkn.common.acommon.AtSys
import com.dkn.common.acommon.EDatasourceType
import com.dkn.common.acommon.EUserResItem
import com.dkn.common.acommon.IToSimpleStr
import com.dkn.common.acommon.ytb.to_yid_encoded
import com.dkn.dkmp.etc.FFBookMarkItem
import com.dkn.dkmp.etc.UserMainmdAppend
import com.dkn.dkmp.ytb.ResItemPicInfo
import com.dkn.dkmp.ytb._reg_user_fftag_default
import com.dkn.jvm.ytbtool.YtbRepoDItem
import com.dkn.jvm.ytbtool.YtbRepoVideo
import java.beans.Transient as JBTransient


val compare_UserResItemKmp_dir_java = compareBy<UserResItemJava>({ it.ychannel }, { it.title })


/*

使用 dataclass是方便copyable 方便在创建复制数据的时候可以简单的进行修改。


 */
data class UserResItemJava(
    val guid: MyGuidJava,
    var title: String,
    val type: EUserResItem,
    val datasource: EDatasourceType,
    val children: MutableList<UserResItemJava> = mutableListOf(),
    val mtime: Long = 0,
    val url: String? = null,
    val yvid: String? = null,
    val ychannel: String? = null,
    val ychannel_id: String? = null,
    val ui_order: Int = 100,
    val tags: String? = null,
    val typeCode: Int = 0,
    val ctime: Long = AtSys.fepochMS(),
    @get:JBTransient
    val pic_info: ResItemPicInfo? = null,

    ) : IToSimpleStr {

    var tmpParentGuid: MyGuidJava? = null

    var md_ctt: String? = null

    var zytb_ditem: YtbRepoDItem? = null

    var zff_bmk: FFBookMarkItem? = null
    var zuser_append: UserMainmdAppend? = null

    var rvideo: YtbRepoVideo? = null


    fun tag_list(): List<String> {
        val sppart = _reg_user_fftag_default
        val kws = tags.orEmpty().trim()
//            .split(cfg.reg_user_fftag)
            .split(sppart)
            .asSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toList()

        return kws

    }

    fun list_eles_aslist() = list_eles().asSequence().toList()

    fun list_eles(): Iterator<UserResItemJava> {
        /*
        中序遍历
         */

        return iterator<UserResItemJava> {
            yield(this@UserResItemJava)
            for (c in children) {
                yieldAll(c.list_eles())
            }
        }
    }

    override fun toSimpleStr(): String {
        val r = "guid:${guid.value} type:$type title:$title"
        return r
    }

    companion object {


        val root_dummy = UserResItemJava(
            guid = MyGuidJava.root,
            mtime = 1,
            title = "root",
            type = EUserResItem.root,
            datasource = EDatasourceType.user,

            )


        fun f_gen_guid_from_yid(yid: String): String {
            return "v1_yid-${yid.to_yid_encoded()}"
        }


    }


}


fun UserResItemJava.toJSONString_alibaba(): String {
    val ds = JSON.toJSONString(
        this,
        JSONWriter.Feature.PrettyFormat,
        JSONWriter.Feature.LargeObject
    )

    return ds
}