package com.dkn.jvm.bcommon.file.scan

import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.server.process.CmdRunnerIfc

fun f_list_files_2025OLD(
    scanFilter: IScanFilesFilterA,
): List<SimpleFileItemJava> {
    /*
     */
    val log = scanFilter.log
    val linesLMT = scanFilter.dev_max_lines_lmt
    val dir = scanFilter.scan_dir.absolutePath
    assert(
        scanFilter.scan_dir.exists() && scanFilter.scan_dir.isDirectory,
        { "err62743 ${scanFilter.scan_dir}" })

    run {
        val cmd =
            """  find . -name "*.mp4" -a \! -name "*.tmp" -printf "%M %s bytes %TF %TT %p\n" | head -n $linesLMT   """.trim()

        val cmd3 =
            """      find "$dir" -printf "%M %TF %TT %s bytes %p\n" | head -n $linesLMT  """.trim()
    }


    val cmd4 = """  find "$dir" -printf "%y %T+ %T@ secs %s bytes %p\n" | head -n $linesLMT  """.trim()

    assert(dir.contains('"').not()) { "err18702 $dir" }
    val cr = CmdRunnerIfc.defaultCmdRunner
    val prcs = cr.run_process_b(
        cmd = cmd4,
        verbose = false,
        timeoutMillis = scanFilter.timeoutMillis//Duration.ofMinutes(10).toMillis()
    )
//        assert(prcs.code != 0)

    val _logbase = scanFilter.log_base
    val alins: List<SimpleFileItemJava> = prcs.stdout
        .trim()
        .lineSequence()
        .mapNotNull { f_parse_find_output_line(it) }
        .sortedBy { it.path }
        .mapIndexed { index, fItem ->
            if (index % _logbase == 0) {
                scanFilter.log.trace("get file meta $index")
            }
            fItem.to_SimpleFileItemJava(index).apply {
                root_dir = scanFilter.scan_dir
            }
        }
        .filter { scanFilter.file_filter_before(it) }
        .filter { scanFilter.file_filter_after(it) }
        .onEach { sfi: SimpleFileItemJava ->
            if (sfi.isNormalFile
                && scanFilter.auto_load_file_content_filter(sfi)
            ) {
                sfi.file_ctt = sfi.file.readBytes()
                AT2.assert_(sfi.file_ctt!!.size <= scanFilter.load_file_content_maxsize) { "err26805" }
            }
        }
        .toList()

    assert(alins.all { it.mtime > 0 })

    log.debug(
        "step58879 gen file metas " +
                "size:${alins.size}, ${scanFilter.scan_dir}"
    )
    return alins
}