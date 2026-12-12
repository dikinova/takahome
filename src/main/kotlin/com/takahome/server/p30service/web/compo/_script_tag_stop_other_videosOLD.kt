package com.takahome.server.p30service.web.compo

val _script_tag_stop_other_videosOLD: String by lazy {


//    return@lazy ""

    """
        
<script>        

document.addEventListener('play', function(e) {

  // 确认触发事件的元素是 video 标签
  if (e.target && e.target.nodeName === 'VIDEO') {
    // 获取页面中所有的 video 元素
    const videos = document.getElementsByTagName('video');
    
    // 遍历所有视频，暂停除了当前播放之外的其他视频
    for (let i = 0; i < videos.length; i++) {
      if (videos[i] !== e.target) {
        videos[i].pause();
      }
    }
  }
}, true); // 使用捕获阶段 (true)，确保能拦截到 HTML5 视频的 play 事件   
     
</script>     
        
    """.trimIndent()

}