package com.takahome.server.p30service.pgsql

import com.dkn.common.acommon.NN
import com.dkn.common.acommon.ytb.concatArrays
import com.dkn.common.acommon.ytb.toByteArray
import com.dkn.dkmp.etc.SimpleFileItem
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.ytbtool.parse_ytb_item_from_file
import com.takahome.server.p35parser.search.hash_murmur3To64Bit
import generated.jooq.tables.pojos.Fsctt
import generated.jooq.tables.pojos.Fsitem
import org.springframework.beans.BeanUtils
import java.io.File


fun Fsitem.fromSFI(sfi: SimpleFileItem): Fsitem {
    var yida = parse_ytb_item_from_file(sfi.path.toFile())
    yida = yida ?: parse_ytb_item_from_file(sfi.path.toFile().parentFile)
    val ytbid = yida.NN("err22409 ${sfi.path}").ytbid!!

    if (!app_is_prod) {
        assert(sfi.chash != -1L && sfi.metaUuid.isNotEmpty()) { "err46295" }
    }

    BeanUtils.copyProperties(sfi, this)

    val file = sfi.path.toFile()

    this.apply {
        chash = sfi.chash
//        path = sfi.path
        pppath = file.parentFile.parentFile.absolutePath
        pname = File(sfi.path).parentFile.name
        name = sfi.name

        pathhash = sfi.path.hash_murmur3To64Bit()
        metauuid = sfi.metaUuid.toJavaUUID()
        this.ytbid = ytbid
        ext = sfi.ext
        extlower = sfi.ext_lowercase
        mtime = sfi.mtime.toOffsetDateTime()
        length = sfi.length
        repotype = sfi.repotype
//        cttAa = null
    }

    return this
}

fun SimpleFileItem.toFsitem(): Fsitem {
    return Fsitem().fromSFI(this)
}

fun copy_properties(fsi: Fsitem, fsct: Fsctt) {

    //source, target
    BeanUtils.copyProperties(fsi, fsct)
}

fun Fsitem.toSFI(): SimpleFileItem {
    val fsi = this
    val path = "${fsi.pppath}/${fsi.pname}/${fsi.name}"
    val sfi = SimpleFileItem(
        metaUuid = fsi.metauuid!!.toByteArray(),
        chash = fsi.chash!!,
        path = path,//fsi.path!!,
        pathhash = fsi.pathhash ?: path.hash_murmur3To64Bit(),
        // Fsitem可能只是部分字段从db中加载了。所以不是完整的对象，可能没有name字段。极少数这种情况。
        name = fsi.name ?: "",
        ext = fsi.ext,
        mtime = fsi.mtime!!.toEpochMillis_(),
        length = fsi.length!!,

        ).also {
        it.ytb_ytbid = fsi.ytbid

    }


    return sfi


}

/*

两个java pojo有相同名称和类型的属性
希望有自动拷贝对象属性值的库
从一个对象a拷贝到对象b

 */


fun SimpleFileItem.Companion.cal_3parts_metaUuid_bytearray(
    path: String,
    mtime: Long,
    length: Long
): ByteArray {
    /*
    Integer.MAX_VALUE   // 2,147,483,647

    这个内部的顺序是什么？ mtime还是存在一些重复，比如某些文件，同一个目录下的数据。
    pathba冲突的可能性最小。似乎应该放在最前面。

     */
    assert(path.isNotEmpty() && mtime > 0 && length >= 0) { "err99687" }
    val msecs = (mtime.toDouble() / 1000).toInt().toByteArray()
    val lenba = if (length > Int.MAX_VALUE) Int.MAX_VALUE.toByteArray() else length.toInt().toByteArray()
    val pathba = path.hash_murmur3To64Bit().toByteArray()

    val r = concatArrays(pathba, msecs, lenba)
    assert(msecs.size == 4 && lenba.size == 4 && pathba.size == 8 && r.size == 16) { "err28721" }

    return r
}

