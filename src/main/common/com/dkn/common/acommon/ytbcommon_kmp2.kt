package com.dkn.common.acommon


val channel_title_lmt = 25

val StrPreEnd = "== end"


/**
-   空行，或者是空白字符组成的行，属于无效行，通过预处理忽略。
-   每一行首尾的空白字符，属于行内的无效字符，通过行内的预处理忽略。
-   以 // 或者 # or [ 开头的行，属于注释行，通过预处理忽略。

    可以使用
    == end
    特别行 来提前结束文件。

 */
fun String.splitLinesSimple2025aTextPreprocessor(): List<String> {
    /*

     */
    return this
        .trim()
        .lineSequence()
        .mapNotNull { it.trimToNull() }
        .filter { it.startsWith("#").not() }
        .filter { it.startsWith("//").not() }
        .filter { it.startsWith("[").not() }
        /*
        可以使用 == end 特别行 来提前结束文件。
         */
        .takeWhile { !it.startsWith(StrPreEnd) }
        .toList()
}