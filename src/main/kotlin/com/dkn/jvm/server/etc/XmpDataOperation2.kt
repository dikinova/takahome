package com.dkn.jvm.server.etc

import java.io.File

class XmpDataOperation2(
    /*
    如果字段非null，则更新到 dc:description
     */
    val description: String? = null,
    /*
    在更新的时候，如果字段非null，则更新到特定语言之中。否则更新到x-default
     */
    val description_lang: String? = null,
    /*
    创建日期和时间。如果非null 更新到 xmp:CreateDate
     */
    val createDate: String? = null,

    /*
    标签集合。如果非null 添加到 digiKam:TagsList
     */
    val tags: List<String>? = null,

    /*
    分数评估。如果非null 设置到 xmp:Rating
     */
    val rating: Int? = null,
) {
    companion object {
        fun update_xmp_file(xmpfile: File, oper: XmpDataOperation) {
            /*
            todo
            完成这个函数。功能是将操作数据更新或者添加到xmpfile之中。
            如果xmpfile文件不存在，则创建该文件。如果文件存在，则在已经存在的文件之中更新其中元素。

             */
        }
    }
}