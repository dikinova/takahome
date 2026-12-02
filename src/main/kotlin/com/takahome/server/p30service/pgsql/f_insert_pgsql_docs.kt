@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p30service.pgsql

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.log_info
import com.dkn.dkmp.etc.SimpleFileItem
import com.dkn.dkmp.ytb.*
import com.dkn.jvm.bcommon._app_get_logger
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.listSequence_WalkAllFilesAndDirs
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.pgsql.recur.ILoopBatch_递归与尾递归与迭代
import com.takahome.server.p35parser.search.hash_md5hex
import com.takahome.server.p35parser.search.hash_murmur3To64Bit
import org.slf4j.Logger
import org.slf4j.spi.LoggingEventBuilder
import java.nio.file.Files
import java.nio.file.Files.readAttributes
import java.nio.file.attribute.BasicFileAttributes
import java.security.MessageDigest
import java.util.*
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.contracts.ExperimentalContracts
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours

val app_logger_pgdev: Logger by lazy { _app_get_logger(s = "pgdev") }

val log_pgdev_a by lazy { app_logger_pgdev.atInfo() }

val log_pg_b: LoggingEventBuilder by lazy { app_logger_pgdev.atInfo() }
val log_pgdev_c by lazy { app_logger_pgdev.atDebug() }


@OptIn(ExperimentalContracts::class)
public fun require_dev(value: Boolean): Unit {
    /*
    这是一个几乎可以关闭的语句。
     */
    if (!app_is_prod) {
        require(value) { "Failed requirement." }
    }
}

@OptIn(ExperimentalContracts::class)
inline fun require_dev(value: Boolean, lazyMessage: () -> Any): Unit {
    if (!app_is_prod) {
        require(value, lazyMessage)
    }
}


data class LongInterval(
    val start: Long,
    val end: Long
) {

    init {
        assureCheck()
    }

    fun assureCheck(): LongInterval {
        require(start >= 0 && end > 0 && start < end) { "err46140" }
        return this
    }
}

fun f_insert_pgsql_docs(ymjs: List<YtbMetaJson>) {
    //获得firefox bookmark的数据
    // todo 必须配置好user的bookmark文件？？


    return

//    dataSource.close()


    /*

关于yvid重复的情况
    下载是有可能重复下载的（比如在下载程序有bug的情况下）。
    对于重复下载，给予统计数据上的报警。
    此处处理策略
        将下载失败的去掉。
        对于下载成功的多个视频，获取最新的一个视频 保存到meili之中。

 */

    log_info("step76943 ymjs ${ymjs.size.WTS_}")

    val ss = PgSqlRepoIfc.curr




}


interface IHashAccu {
    fun add(s: String);
    fun hash_str(): String

    companion object {

    }
}


class Sha256HashAccu : IHashAccu {

    /*
实现这个类。工作过程是，不断添加string进去。最后调用 hash_str函数生成最终的hash结果。使用sha256计算。
 */

    private val digest = MessageDigest.getInstance("SHA-256")

    override fun add(s: String) {
        digest.update(s.toByteArray(Charsets.UTF_8))
    }

    override fun hash_str(): String {
        return digest.digest().joinToString("") {
            "%02x".format(it)
        }
    }
}

inline fun SimpleFileItem.hash_3parts_simple(): String {
    val it = this
    return "${it.path} ${it.mtime} ${it.length}".hash_md5hex()
}


enum class RepoType {
    save, repo
    ;

    companion object {
        val RepoType.toDBColumnValue: String
            get() {
                return when (this) {
                    save -> "S"
                    repo -> "R"
                }
            }
    }

}


@ExperimentalAtomicApi
fun fcheck_核实DB与FS是完全同步的(
    files_seq: Sequence<SimpleFileItem>,
    repotype: RepoType,
    ignore: Duration = 24.hours
) {
    /*
    之所以限制时间 因为是多线程的app 文件系统随时在任意变动 文件可能在增加
     */
    val LMT = AtSys_now_ms - ignore.inWholeMilliseconds
    val fs_accu = Sha256HashAccu()
    val db_accu = Sha256HashAccu()
    val ss = PgSqlRepoIfc.curr

    files_seq
        .filter { it.mtime < LMT }
        .sortedWith(
            compareBy<SimpleFileItem> { it.mtime }
                .thenBy { it.pathhash }
        )
        .forEach {
            fs_accu.add(it.hash_3parts_simple())
        }

    ss.list_TblFsitem_callback_basic_a(
        repotype = repotype,
    ) { it, cntout ->
        if (it.mtime!!.toEpochMillis_() < LMT) {
            db_accu.add(it.toSFI().hash_3parts_simple())
        } else {
            //
        }
        true
    }
    ATAssert(fs_accu.hash_str() == db_accu.hash_str()) { "err35314 database 与fs不完全同步" }

    AT2.recordCnt(TakaServerLogEvent.v2290_CheckDirAllSynced)
}


fun finsert_files_ctt() {

    /*
    所有的json等扩展名的文件

    获取fctt表中所有的metauuid

    如果不存在 则插入数据


     */

    val batchSize = 100
    val ss = PgSqlRepoIfc.curr

    val fcttMap = ss.listAllFsitemsHash_fctt_b().map { it.metauuid }.toSet()

    val insertSet: Set<UUID> = f_listfiles_202609()
        .filter { sfi ->
            val file = sfi.path.toFile()
            file.extension.lowercase() in
                    listOf(ext_json, ext_md5, ext_txt, ext_mpd, ext_xml)
        }
        .filter {
            ATAssert(it.metaUuid.isNotEmpty()) { "err27720" }
            it.metaUuid.toJavaUUID() !in fcttMap
        }
        .map { it.metaUuid.toJavaUUID() }
        .toSet()

    if (insertSet.isNotEmpty()) {
        log_pg_b.log("step71470 insert_files_ctt ${insertSet.size.WTS_}")
    }

    val scan_dirs = listOf(
        appDirLayout.app_repo_base,
        appDirLayout.work_save_dir,
    )

    /*
    之所以采用这种方法 是希望这种遍历方式能够具备更高的读取文件内容的性能。
     */
    scan_dirs.asSequence()
        .map { it.listSequence_WalkAllFilesAndDirs() }
        .flatten()
        .mapNotNull { file ->
            val path = file.toPath()
            val attr = readAttributes(
                path, BasicFileAttributes::class.java
            )

            val metaArray = SimpleFileItem.cal_3parts_metaUuid_bytearray(
                file.absolutePath,
                attr.lastModifiedTime().toMillis(),
                attr.size()
            )
            val metaUuid = metaArray.toJavaUUID()
            if (metaUuid !in insertSet) {
                return@mapNotNull null
            }

            val mtime = attr.lastModifiedTime().toMillis()

            val sfi = SimpleFileItem(
                name = file.name,
                path = file.absolutePath,
                pathhash = file.absolutePath.hash_murmur3To64Bit(),
                metaUuid = metaArray,
                ext = file.extension,
                isNormalFile = file.isFile,
                mtime = mtime,
                length = attr.size(),
                chash = SimpleFileItem.cal_chash_simple(mtime, attr.size()),
            )

            val content = Files.readAllBytes(path)
            sfi.file_ctt = content

            sfi
        }
        .chunked(batchSize)
        .forEach { sfis: List<SimpleFileItem> ->
            //insert into db
            ss.addFscttDocumentsSync("", sfis.asSequence())
        }


}

fun f_sync_fs_meta_with_pgsql() {
    /*
    文件系统中的数据集合A
    database中的集合H
    集合M = H - A，通过id计算相等，需要从DB中删除。delete db
    集合N = A - H 通过id计算相等，需要增加。insert db。

    集合Q A交集H，并且chash不一致，需要更新。delete db, then, insert db。
    集合P A交集H（通过id计算），并且chash一致，不用处理。

    集合U = N+Q 这都是需要更新的（更新+增加）

     */

    val ss = PgSqlRepoIfc.curr

    val batchBase = if (app_is_prod) 99 else 11

    fun files_seq_202609(): Sequence<SimpleFileItem> {
        return f_listfiles_202609()
    }

    val epoch最早文件mtime = run {
        var ms = AtSys_now_ms
        files_seq_202609().forEach { if (it.mtime < ms) ms = it.mtime }
        ms
    }

    val msIntervals = ILoopBatch_递归与尾递归与迭代.spans_尾递归版本(
        min = epoch最早文件mtime,
        max_exclusive = AtSys_now_ms,
        n = batchBase
    )
    ATAssert(msIntervals.size in 0..batchBase) { "err20970" }

    log_pgdev_c.log("step60214 ${msIntervals.size} min-mtime:$epoch最早文件mtime")

    (0 until batchBase).forEach { batchIdx ->
        if (batchIdx >= msIntervals.size) {
            return@forEach
        }
        val interval = msIntervals[batchIdx]
        log_pgdev_c.log("step96548 $interval")

        val AMap: Map<ByteArrayHashKey, SimpleFileItem> = files_seq_202609()
            .filter {
                it.mtime in interval.start..<interval.end
            }
            .associateBy { it.metaUuid.toHashKeyWrapper() }

        val HMap: Map<ByteArrayHashKey, SimpleFileItem> =
            ss.listFsitemsByMtimeSpan(
                interval.start,
                interval.end, RepoType.save
            )
                .associateBy { it.metaUuid.toHashKeyWrapper() }

        val MKeys = HMap.keys - AMap.keys
        val NKeys = AMap.keys - HMap.keys

        val QKeys = HMap.keys.intersect(AMap.keys)
            .asSequence()
            .filter { HMap[it]!!.chash != AMap[it]!!.chash }
            .toSet()

        log_pg_b.log("step62660 batchIdx:$batchIdx A:${AMap.size} H:${HMap.size} M:${MKeys.size} N:${NKeys.size} Q:${QKeys.size}")

        //集合M需要从DB中删除
//        ss.deleteFsitemsPhysicalSync("", MKeys.asSequence().map { HMap[it]!!.id })

        //集合N需要insert
        ss.addFsitemsSync("", RepoType.save, NKeys.asSequence().map { AMap[it]!! })

        //Q 先delete 再insert
//        ss.deleteFsitemsPhysicalSync("", QKeys.asSequence().map { HMap[it]!!.id })
        ss.addFsitemsSync("", RepoType.save, QKeys.asSequence().map { AMap[it]!! })


        /*
        现在需要将数十万的文本文件插入到db之中
        如何才能尽量快速的完成？
        应该如何从fs中读出这些数据，才能更快？

         */


    }

    fcheck_核实DB与FS是完全同步的(
        files_seq_202609(), RepoType.save
    )


}

