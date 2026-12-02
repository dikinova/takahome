package com.dkn.common.acommon

const val MD_EYES = "@==@"

val reg_dashes = Regex("""[\-]+""")
val reg_spaces = Regex("""[\s]+""")

val ffbmk_tags_LLs = (0..5).map { "LL$it" }.toList()

val size_1KB = 1024L
val size_1MB = size_1KB * size_1KB
val size_1GB = size_1KB * size_1MB


interface IToSimpleStr {
    fun toSimpleStr(): String
}