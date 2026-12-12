package com.takahome.server.p30service.web.html

import com.dkn.common.acommon.ytb.VideoActionType
import com.dkn.jvm.ytbtool.YtbIdJava
import com.takahome.server.p30service.web.compo.IMetaJsonData
import com.takahome.server.p35parser.app_index_video_path
import com.takahome.server.p35parser.ytbid_findLeftmostAndRightmostMatches_lower


fun meili_url_video(yvid: YtbIdJava): String {
    /*

http://192.168.0.142:5244/ytb_video/z_all_videos/ad/%5BAsEbPhfOmd0%5D/%5BAsEbPhfOmd0%5D.mp4

     */

    val (a, b) = ytbid_findLeftmostAndRightmostMatches_lower(yvid.id)

    return """/d/${app_index_video_path}/z_all_videos/$a$b/[${yvid.id}]/[${yvid.id}].mp4""".trimIndent()


}


interface PublicFlagIfc {
    val public_flag: Boolean

}

interface GenCtxIfc : PublicFlagIfc {
    val load_video: Boolean

    val action: VideoActionType


    val metaJsonData: IMetaJsonData? get() = null

    companion object {
        val all_false_a = object : GenCtxIfc {
            override val public_flag: Boolean
                get() = false
            override val load_video: Boolean
                get() = false
            override val action: VideoActionType
                get() = VideoActionType.video
        }
    }
}


/*

    <div>note: ${ymj?.ytb_info_json?.description}</div>


 */

/*

<style>
  .sample-text {
    /* 保留所有的换行和空格，同时超出容器宽度时会自动换行 */
    white-space: pre-wrap;
    /* (可选) 强制在长单词或无空格字符串内换行 */
    word-break: break-word;
    font-family: monospace; /* (可选) 设为等宽字体，更贴近样本代码/格式 */
  }
</style>

 */






/**
 * 将字符串中连续的多个空白行合并为 1 个空白行
 */
fun String.compressBlankLines(): String {
    // 匹配连续的 2 个或更多空白行（包含仅含空格/制表符的空行）
    return this.trim().replace(Regex("(\\r?\\n\\s*){2,}"), "\n\n")
}


// 测试示例
private fun f_test_main() {
    val text = """
        第一段内容

        第二段内容（中间有多个纯空行）


        第三段内容（中间有包含空格和 tab 的空白行）
    """.trimIndent()

    println(text.compressBlankLines())
}


/*


    <div style="height: 50px; display: block;"></div>


如何使用html 在浏览器中播放mp4文件


<video width="640" height="360" controls>
  <source src="your-video.mp4" type="video/mp4">
  您的浏览器不支持 HTML5 video 标签。
</video>


<video controls poster="cover.jpg" preload="none">
  <source src="video.mp4" type="video/mp4">
</video>



http://192.168.0.142:5244/d/ytb_video/z_all_videos/ad/%5BAsEbPhfOmd0%5D/%5BAsEbPhfOmd0%5D.mp4?sign=xMc4i1CnJqHD9Klt1qqplPep4blxVdn5qULB4MPVaK0=:0


AList关闭全局签名
后台 - 设置 - 全局，关闭sign all选项。


kotlin写一个函数 处理字符串 多个空白行合并为1个空白行


 */