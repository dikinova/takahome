package com.dkn.dkmp.gui

import com.dkn.common.acommon.AtSys
import com.dkn.common.acommon.IToSimpleStr
import com.dkn.dkmp.ytb.UserResItem


interface IUiBaseEntry {
    val title: String
    val guid: String
    val tmpIdx: Int
    val entity: IToSimpleStr? get() = null
    val details: String? get() = null
    val entity_id: String? get() = null
    val pathStr: String

}

interface IUiResEntry : IUiBaseEntry {


    companion object {

    }

}


fun sinfo(t: IUiResEntry): String = t.run { "$guid $title $pathStr" }

fun title1_dummy(): List<IUiResEntry> {
    fun faa(i: Int): IUiResEntry {

        val rd = UserResItem.root_dummy


        return object : IUiResEntry {
            override val title: String
                get() = "ITitle $i"
            override val pathStr: String
                get() = "pathstr $i"
            override val guid: String
                get() = "guid $i ${AtSys.fepochMS()}"
            override val entity: IToSimpleStr?
                get() {
                    return rd
//                    return object : IToSimpleStr {
//                        override fun toSimpleStr(): String {
//                            return "tostr $i"
//                        }
//                    }
                }
            override var tmpIdx: Int
                get() = 0
                set(value) {}
            override val entity_id: String?
                get() = "$i"
        }
    }

    return (0 until 10).map { faa(it) }
}

typealias IUiDirItem = IUiResEntry

fun sinfo2(t: com.dkn.dkmp.gui.IUiDirItem): String = t.run { "$guid $title $pathStr" }

fun title2_dummy(): List<com.dkn.dkmp.gui.IUiDirItem> {
    fun faa(i: Int) =
        object : com.dkn.dkmp.gui.IUiDirItem {
            override val title: String
                get() = "ITitle2 $i"
            override val pathStr: String
                get() = "pathstr $i"
            override val guid: String
                get() = "guid $i ${AtSys.fepochMS()}"
            override val entity: IToSimpleStr?
                get() = null
            override val tmpIdx: Int
                get() = 0
        }

    return (0 until 10).map { faa(it) }
}