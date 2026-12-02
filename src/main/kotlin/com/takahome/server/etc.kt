package com.takahome.server


val APPTITLE = "TAKAHOME"

val app_meili_index_version = "V04"

/*
如果修改repo之中的文件 需要更改版本号
 */
val app_Cache30_Version = "V11"

val app_Cache110_version = "V02"



//val dev_INSTANCE_dev_ZQD_n142main = "n142main"
val dev_parser_mp4_LMT: Int by lazy {
    /*
    10000个视频 大概占用空间300MB

    目前的数据，大概需要6G的空间才能完成存储。

用pve安装ubuntu虚拟机。如果内存不太足够，设置32GB的swap分区，并将这个分区存储在ssd磁盘上。如此 是否可以勉强使用 尤其是后台服务的应用 不需要直接用户交互的应用

在局域网中 为了防止samba共享文件的读写沾满带宽 能否在server端限制读写速度？

     */

    10000 * 100
    Int.MAX_VALUE
}
