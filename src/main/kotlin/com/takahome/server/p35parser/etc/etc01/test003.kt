package com.takahome.server.p35parser.etc.etc01


fun main() {
    val s="tt-【#原音重現】陳水扁挺國防特別預算 感嘆非常同情賴清德！比我那時還難做 痛批藍白把國家安全都玩掉 能開這種政治玩笑嗎 稱_s-854x480_ud-20260207[UCIU8ha-NHmLjtUwU7dFiXUA][0dspQH7kqx0].info.json"



    val sl=s.length

    val bs=s.toByteArray(Charsets.UTF_8).size

    println("cs:$sl bytes:$bs")


    /*
单文件名长度限制：对于常见的 Ext4、XFS 文件系统，文件名最大长度为 255 个字节。

需要注意的是，如果是中文字符，一个汉字可能占用 3 个字节（如 UTF-8 编码），所以实际能输入的中文字符数会少于 255 个。

完整路径长度限制：包含目录和文件名的完整路径（如 /home/user/.../filename），其最大长度通常为 4096 个字节。
     */

}