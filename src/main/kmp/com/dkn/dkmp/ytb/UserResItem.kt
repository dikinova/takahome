package com.dkn.dkmp.ytb

import com.dkn.dkmp.etc.FFBookMarkItem
import com.dkn.dkmp.etc.UserMainmdAppend
import com.dkn.dkmp.ytb.pojo.YtbVideoInfoJson
import com.dkn.common.acommon.EDatasourceType
import com.dkn.common.acommon.EUserResItem
import com.dkn.common.acommon.INode
import com.dkn.common.acommon.IToSimpleStr
import com.dkn.common.acommon.MyGuid
import com.dkn.common.acommon.ytb.to_yid_encoded
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonIgnoreUnknownKeys


interface IResItemSimple {
    /*
    这个接口的价值是约束server client共享数据的数据结构。
     */

    val guid: MyGuid

    //    @Transient
    val id: String get() = guid.value

    val title: String

    val ychannel: String?

    val pic_info: ResItemPicInfo?

    val description: String
        get() {
            val m = mapOf(
                "id" to id,
                "title" to title,
            )

            return Json.encodeToString(m)
        }

}

@Serializable
data class ResItemPicInfo(
    var url: String,
    var title: String? = null,

    )


/*

使用 dataclass是方便copyable 方便在创建复制数据的时候可以简单的进行修改。


 */
@Serializable
@JsonIgnoreUnknownKeys
data class UserResItem(
    override val guid: MyGuid,
    override var title: String,
    val type: EUserResItem,
    val datasource: EDatasourceType,
    val cids: MutableList<MyGuid> = mutableListOf(),
    val mtime: Long = 0,
    val url: String? = null,
    val yvid: String? = null,
    override val ychannel: String? = null,
    val ychannel_id: String? = null,
    val ui_order: Int = 100,
    val tags: String? = null,
    val typeCode: Int = 0,
    var path:String?=null,//对应文件的绝对路径
//    val ctime: Long = AtSys.fepochMS(),
    override val pic_info: ResItemPicInfo? = null,
    var info_json: YtbVideoInfoJson? = null,
    override val children: MutableList<UserResItem> = mutableListOf(),
) : IResItemSimple, IToSimpleStr, INode<UserResItem> {

    override var tmpParentGuid: MyGuid? = null

    override val id = guid.value

    var md_ctt: String? = null

    //    var zytb_ditem: YtbRepoDItem? = null
    @Transient
    var zff_bmk: FFBookMarkItem? = null

    @Transient
    val info_jsonN get() = info_json!!

    var zuser_append: UserMainmdAppend? = null

//    var rvideo:YtbRepoVideo?=null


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

//    fun list_eles_aslist() = list_eles().asSequence().toList()

    fun list_eles(): Iterator<UserResItem> {
        /*
        中序遍历
         */

        return iterator<UserResItem> {
            yield(this@UserResItem)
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

        const val url_dummy = "http://192.168.0.219:8015/etc/001.png"

        fun String.toMyGuid(): MyGuid {
            return MyGuid(value = this)
        }

        val root_dummy by lazy {
            UserResItem(
                guid = MyGuid.Companion.root,
                mtime = 1,
                title = "root",
                type = EUserResItem.root,
                datasource = EDatasourceType.user,

                )
        }


        fun f_gen_guid_from_yid(yid: String): String {
            return "v1_yid-${yid.to_yid_encoded()}"
        }


    }


}

val compare_UserResItemKmp_dir_a = compareBy<IResItemSimple>({ it.ychannel }, { it.title })


