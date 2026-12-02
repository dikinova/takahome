package com.dkn.jvm.bcommon.file.scan

import com.dkn.jvm.bcommon.old.app_loggerOLD
import org.slf4j.Logger
import java.io.File
import kotlin.time.Duration

interface IScanCacheDataFilterC {

    //--------------跟 cachefile 相关的几个属性
    //    是否将读出的所有数据都写入到某个缓存文件。如此，方便下次直接读取该文件，不用再次遍历文件系统了。
    val cache_file: File// get() = null

    /*
    如果是zero 将导致缓存文件马上过期 其中的文件元数据完全失效。
     */
    val catchfile_expiration: Duration get() = Duration.ZERO

    /*
    //    判断是否将 文件内容 读入到内存中。
    如果返回true 那么对应文件的内容将被加载到内存中。缺省是false 将不会读入任何文件的内容。
    保存在何处？todo

     */
    fun auto_load_file_content_filter(item: SimpleFileItemJava): Boolean = false


    /*

    //    这个单位是字节。
    如果要缓存文件，这个参数将校验，确保文件字节数不会超过该数值。如果超出，将抛出异常。
     */
    val load_file_content_maxsize get() = 1024 * 1024

    //-----------------------------------------------

    /*
    缓存文件的最大行数 仅仅用于调试和开发的过程。
     */
    val dev_max_lines_lmt: Int get() = 10000

    val log: Logger get() = app_loggerOLD

    /*
    仅仅用于记录日志使用，控制记录日志的频次。
     */
    val dev_log_base: Int get() = 10000


    companion object {
    }


}