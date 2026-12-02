package com.dkn.jvm.bcommon.file.scan

import com.dkn.jvm.server.process.CmdRunnerIfc


fun find_cmdstr_B(dir: String, find_cons: String = "", lmt: Int? = null): String {
    assert(lmt == null || lmt > 0) { "err40634" }
    if (false) {
        val cmd =
            """  find . -name "*.mp4" -a \! -name "*.tmp" -printf "%M %s bytes %TF %TT %p\n" | head -n $lmt   """.trim()

        val cmd3 =
            """      find "$dir" -printf "%M %TF %TT %s bytes %p\n" | head -n $lmt  """.trim()
    }

    val find_v4 = """  find "$dir" $find_cons -printf "%y %T+ %T@ secs %s bytes %p\n" """.trim()
    val cmd_v4 = """  $find_v4 | head -n $lmt  """.trim()

    return when {
        lmt == null -> find_v4
        else -> cmd_v4
    }

}

fun f_find_files_B(
    scanFilter: IScanFilesFilterB,
): Sequence<SimpleFileItemJava> {
    /*
     */
    val log = scanFilter.log
//    val linesLMT = scanFilter.dev_max_lines_lmt
    val dir = scanFilter.scan_dir.absolutePath
    assert(
        scanFilter.scan_dir.exists() && scanFilter.scan_dir.isDirectory,
        { "err62743 ${scanFilter.scan_dir}" })


    assert(dir.contains('"').not()) { "err18702 $dir" }
    val cr = CmdRunnerIfc.defaultCmdRunner
    val prcs = cr.run_process_b(
        cmd = find_cmdstr_B(dir, find_cons = scanFilter.find_cmd_cons, lmt = null),
        verbose = false,
        timeoutMillis = scanFilter.timeoutMillis//Duration.ofMinutes(10).toMillis()
    )
//        assert(prcs.code != 0)

    val _logbase = scanFilter.dev_log_base
    val alins: Sequence<SimpleFileItemJava> = prcs.stdout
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
        .filter { scanFilter.file_filter(it) }
        .onEach { sfi: SimpleFileItemJava ->
            assert(sfi.mtime > 0)
        }

    log.debug(
        "step58879 gen file metas begin. " +
                " ${scanFilter.scan_dir}"
    )
    return alins
}