package com.dkn.dkmp.ytb



val ext_mp4 = "mp4"
val ext_webp = "webp"
val ext_json = "json"
val ext_jpg = "jpg"
val ext_description = "description"
val ext_md5 = "md5"
val ext_txt = "txt"
val ext_xml = "xml"
val ext_mpd = "mpd"
val ext_7z = "7z"

val www_youtube_com = "www.youtube.com"
val www_youtube_com_watch = "www.youtube.com/watch"
val www_youtube_com_shorts = "www.youtube.com/shorts"

val https_www_youtube_com = "https://${www_youtube_com}"

val https_youtube_com_watch = "https://${www_youtube_com_watch}"

private val _exts = listOf("jpg", "webp", ext_mp4, "json", ext_description, "7z").map { "$it" }.toSet()

val _idcharsbase: Set<Char> = (('a'..'z') + ('A'..'Z') + ('0'..'9') + listOf()).toSet()
val ytb_idchars_original: Set<Char> = (_idcharsbase + listOf('-', '_')).toSet()
val ytb_idchars_my: Set<Char> = (_idcharsbase + listOf('-', '+')).toSet()


val reg_yvid_original_bracket_a = Regex("""\[([a-zA-Z0-9_-]{11})\]""")

//val ypid_idchars_original_bracket_regex = Regex("""\[[a-zA-Z0-9_-]{15,}\]""")
val reg_yvid_or_ypid_original_bracket_b = Regex("""\[([a-zA-Z0-9_-]{11,100})\]""")


/*

分作3个部分匹配 mp4文件名称 title yvid 某个后缀

大家好什么时候[xxxxxx].f123.mp4
大家好什么时候[xxxxxx].temp.mp4

第一个字符不能是# 这是m3u8的格式规范

 */
val ytb_mp4_name_regex_a =
    Regex("""  ([^#].*)${reg_yvid_original_bracket_a.pattern}(\..{3,6})?\.mp4 """.trim())


val Yvid_demo = "79gTdr9CC-4"

//assert(ytbidlen==11) YT网站的yvid的长度是固定的 11 个字节
val YvidLen = Yvid_demo.length.also {
    assert(it == 11) { "err89398" }
}


val ytbid_ = "ytbid-"
val ytbip_ = "ytbip-"

val ytb_dir_header_CT20 = "ct-20"

