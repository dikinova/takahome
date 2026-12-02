package com.takahome.server.p30service.web.html

import com.dkn.common.acommon.ytb.base64_encode_str
import com.takahome.server.jcommon.ffmpeg.FFMpegUtils
import com.takahome.server.p33download.appPara


private fun div_special_wrap(s: String? = null): String {
    /*

     */
    val s = base64_encode_str(s ?: "").reversed()

    val r = """
<div class="myspecial">$s</div>        
     
    """.trimIndent().trim()
    return r
}


fun js_functionsOLD(
    pubflag: Boolean,
    add_LoadedEventListener_specialDivs: Boolean = false,
    add_DecodedEventListener_setupVideo: Boolean = false,
): String {

    /*

用javascript写一个函数
将所有的div元素（class=myspecial）的文本内容，做一个简单的变形（将文本倒序过来），然后去掉div标签，将倒序的文本放置在原来div元素的位置。


用javascript写一个函数
1 将html body中的文本使用base64Decode进行解码
2 将解码的到的str设置为body的内容。str中可能有html元素tag 比如可能有div a h1等等元素。


这里 \x21-\x7E 表示可打印 ASCII 字符：
可以去掉空格，中文等。

const str = "Hello 你好\tWorld\n123！";
const result = str.replace(/[^\x21-\x7E]/g, "");
console.log(result);
// HelloWorld123



*/

    val video_encoded = if (pubflag) appPara.dev_para_http_video_encoded else false;


    val r = """

;



async function init(){
    ${
        "//doc"
        /*
            //分配较多的内存 给某些审查系统增加一些分配内存的负担。             分配 5GB 内存。
//    const ddd=allocateTestMemory(${app_para.http_js_dummy_allocate});

         */
    }
    
    globalThis.appState.video_encoded = $video_encoded;
    globalThis.appState.video_mime = '${FFMpegUtils.FMP4_mime_2026a}';    
    
    ${
        "//doc"
        /*
        用js实现一个函数
        在html document中搜索特定的div列表 通过 class=myspecial
        将搜索到的div全部替换为 <h2>abc</h2> 这样的内容（div本身也替换掉）
        
        转换格式之后
        替换该div（该div将完全删除）
        为了效果，可以将对应的div设置为display:none 如此就不会产生视觉上的闪动。
        
        
         */

    }    
    
    await setupMedia();    
    
}



document.addEventListener("DOMContentLoaded", async () => {
    await init();
});    

;
        
    """.trimIndent().trim()

    return r
}

