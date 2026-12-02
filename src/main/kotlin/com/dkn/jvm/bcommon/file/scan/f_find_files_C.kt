package com.dkn.jvm.bcommon.file.scan

fun f_find_files_C(
    scanFilter: IScanFilesFilterB,
): Sequence<SimpleFileItemJava> {
    /*
     */
    val log = scanFilter.log
    val dir = scanFilter.scan_dir.absolutePath
    assert(
        scanFilter.scan_dir.exists() && scanFilter.scan_dir.isDirectory
    ) { "err62743 ${scanFilter.scan_dir}" }

    assert(dir.contains('"').not()) { "err18702 $dir" }

    val _logbase = scanFilter.dev_log_base
    val alins: Sequence<SimpleFileItemJava> =
//        run_process_flow().asSequence(bufferSize = 1024 * 100)
        run_process_sequence_c(scanFilter)
            .mapNotNull { f_parse_find_output_line(it) }
            //此处一定不要sortedby 否则将耗用大量内存
//            .sortedBy { it.path }
            .mapIndexed { index, item: _LItem ->
                if (index % _logbase == 0) {
                    scanFilter.log.trace("get file meta $index")
                }
                item.to_SimpleFileItemJava(index).apply {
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