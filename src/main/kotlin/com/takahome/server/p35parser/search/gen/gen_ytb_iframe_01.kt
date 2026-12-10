package com.takahome.server.p35parser.search.gen

import com.dkn.jvm.bcommon.iprint_info
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.ytbtool.YtbIdJava
import com.github.houbb.heaven.util.util.RandomUtil
import com.takahome.server.p30service.web.html.GenCtxIfc
import com.takahome.server.p30service.web.html.page_local_videos_html
import com.takahome.server.p35parser.search.gen.IGenYtbIFrame.Companion.fromYtbId
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File


interface IGenYtbIFrame {
    val width get() = 640
    val height get() = 390
    val videoIds: List<YtbIdJava>

    val divIds: List<String>


    companion object {

        fun fromYtbId(yvids: List<YtbIdJava>): IGenYtbIFrame {
            return object : IGenYtbIFrame {
                override val videoIds = yvids
                override val divIds: List<String> = yvids.map { "ytb-player-" + RandomUtil.randomChar(12) }

            }
        }
    }


}


val local_video_ids = listOf(
    "F0gwz8Yh3as",
    "VPCn_q759cQ",

    //home/dkadmin/MBS_Backup2T/_DISC_X_/etc/adults/2026B/[NA]-The Clinic of Desire - Chill R B Vibes ｜ Candy Babe.[VPCn_q759cQ].mp4
)

fun f_gen_iframe_test(dir: File) {
    dir.makedirsIfNotExist()

//    val yvids: List<YtbId> = ytb_yid_ppps.map { YtbId(it) }
    val yvids: List<YtbIdJava> = local_video_ids.map { YtbIdJava(it) }

//    val jss = f_gen_ytb_iframe_html(fromYtbId(yvids))
    val jss2 = page_local_videos_html(fromYtbId(yvids), GenCtxIfc.all_false_a)

    val readme = File(dir, "readme.md")

    readme.writeText(jss2)

    iprint_info("step64713 iframe end")

}


fun f_gen_ytb_iframe_html(para: IGenYtbIFrame): String {

    @Serializable
    class JsArrEle(val containerId: String, val videoId: String) {
        /*
        严格对应js中的map结构。字段名称不能随意修改。
         */
    }

    val divids = para.divIds// para.videoIds.map { "ytb-player-" + RandomUtil.randomChar(12) }

    val dividstr = divids.map { id -> """<div id="${id}"></div>""".trim() }
        .joinToString("\n")

    val arraystr: String = divids.mapIndexed { idx, divid ->
        JsArrEle(containerId = divid, videoId = para.videoIds[idx].id)
    }.let { array -> Json.encodeToString(array) }


    val tt2 = """
       

<!-- 1. 定义多个用来放视频的容器，给它们不同的 id -->
$dividstr

<script>
  // 2. 异步加载 YouTube IFrame API（整个页面只需要加载一次）
  var tag = document.createElement('script');
  tag.src = "https://www.youtube.com/iframe_api";
  var firstScriptTag = document.getElementsByTagName('script')[0];
  firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

  // 用一个全局数组保存所有的 player 实例，方便后续控制
  var players = [];

  // 3. API 准备就绪后会调用这个函数
  function onYouTubeIframeAPIReady() {
    // 定义你要嵌入的视频列表配置
//    var videoConfigs = [
//      { containerId: 'player1', videoId: 'M7lc1UVf-VE' },
//      { containerId: 'player3', videoId: 'kJQP7kiw5Fk' }
//    ];
    var videoConfigs = ${arraystr};

    // 循环创建每个播放器
    videoConfigs.forEach(function(config) {
      var player = new YT.Player(config.containerId, {
        height: '${para.height}',
        width: '${para.width}',
        videoId: config.videoId,
        playerVars: {
          'playsinline': 1
        },
        events: {
          'onReady': onPlayerReady,
          'onStateChange': onPlayerStateChange
        }
      });

      // 保存到数组中
      players.push(player);
    });
  }

  // 4. 当任意一个播放器准备好时触发
  function onPlayerReady(event) {
    // 如果希望所有视频自动播放，可以取消下面这行的注释
    // event.target.playVideo();
  }

  // 5. 监听状态改变
  function onPlayerStateChange(event) {
    // event.target 可以拿到当前发生状态改变的那个具体播放器
    if (event.data == YT.PlayerState.PLAYING) {
      console.log('某个视频开始播放了！');
    }
  }
</script>
        
    """.trimIndent()

    return tt2


    val tt = """
        
        

<!-- 1. The <iframe> (and video player) will replace this <div> tag. -->
${dividstr}

<script>
  // 2. This code loads the IFrame Player API code asynchronously.
  var tag = document.createElement('script');

  tag.src = "https://www.youtube.com/iframe_api";
  var firstScriptTag = document.getElementsByTagName('script')[0];
  firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

  // 3. This function creates an <iframe> (and YouTube player)
  //    after the API code downloads.
  var player;
  function onYouTubeIframeAPIReady() {
    player = new YT.Player('${123}', {
      height: '${para.height}',
      width: '${para.width}',
      videoId: '${para.videoIds[0].id}',
      playerVars: {
        'playsinline': 1
      },
      events: {
        'onReady': onPlayerReady,
        'onStateChange': onPlayerStateChange
      }
    });
  }

  // 4. The API will call this function when the video player is ready.
  function onPlayerReady(event) {
    //event.target.playVideo();
  }

  // 5. The API calls this function when the player's state changes.
  //    The function indicates that when playing a video (state=1),
  //    the player should play for six seconds and then stop.
  var done = false;
  function onPlayerStateChange(event) {
    if (event.data == YT.PlayerState.PLAYING && !done) {
      setTimeout(stopVideo, 6000);
      done = true;
    }
  }
  function stopVideo() {
    player.stopVideo();
  }
</script>

        
        
        
        
    """.trimIndent().trim()



    return tt2


}


/*



https://developers.google.com/youtube/iframe_api_reference?hl=zh-cn


<!DOCTYPE html>
<html>
  <body>


<!-- 1. The <iframe> (and video player) will replace this <div> tag. -->
<div id="player"></div>

<script>
  // 2. This code loads the IFrame Player API code asynchronously.
  var tag = document.createElement('script');

  tag.src = "https://www.youtube.com/iframe_api";
  var firstScriptTag = document.getElementsByTagName('script')[0];
  firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

  // 3. This function creates an <iframe> (and YouTube player)
  //    after the API code downloads.
  var player;
  function onYouTubeIframeAPIReady() {
    player = new YT.Player('player', {
      height: '390',
      width: '640',
      videoId: 'M7lc1UVf-VE',
      playerVars: {
        'playsinline': 1
      },
      events: {
        'onReady': onPlayerReady,
        'onStateChange': onPlayerStateChange
      }
    });
  }

  // 4. The API will call this function when the video player is ready.
  function onPlayerReady(event) {
    event.target.playVideo();
  }

  // 5. The API calls this function when the player's state changes.
  //    The function indicates that when playing a video (state=1),
  //    the player should play for six seconds and then stop.
  var done = false;
  function onPlayerStateChange(event) {
    if (event.data == YT.PlayerState.PLAYING && !done) {
      setTimeout(stopVideo, 6000);
      done = true;
    }
  }
  function stopVideo() {
    player.stopVideo();
  }
</script>




  </body>
</html>





<iframe width="560" height="315" src="https://www.youtube.com/embed/VIDEO_ID" title="YouTube video player" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" allowfullscreen></iframe>







 */


/*


<!-- 1. 定义多个用来放视频的容器，给它们不同的 id -->
<div id="player1"></div>
<div id="player2"></div>
<div id="player3"></div>

<script>
  // 2. 异步加载 YouTube IFrame API（整个页面只需要加载一次）
  var tag = document.createElement('script');
  tag.src = "https://www.youtube.com/iframe_api";
  var firstScriptTag = document.getElementsByTagName('script')[0];
  firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

  // 用一个全局数组保存所有的 player 实例，方便后续控制
  var players = [];

  // 3. API 准备就绪后会调用这个函数
  function onYouTubeIframeAPIReady() {
    // 定义你要嵌入的视频列表配置
    var videoConfigs = [
      { containerId: 'player1', videoId: 'M7lc1UVf-VE' },
      { containerId: 'player2', videoId: 'dQw4w9WgXcQ' },
      { containerId: 'player3', videoId: 'kJQP7kiw5Fk' }
    ];

    // 循环创建每个播放器
    videoConfigs.forEach(function(config) {
      var player = new YT.Player(config.containerId, {
        height: '390',
        width: '640',
        videoId: config.videoId,
        playerVars: {
          'playsinline': 1
        },
        events: {
          'onReady': onPlayerReady,
          'onStateChange': onPlayerStateChange
        }
      });

      // 保存到数组中
      players.push(player);
    });
  }

  // 4. 当任意一个播放器准备好时触发
  function onPlayerReady(event) {
    // 如果希望所有视频自动播放，可以取消下面这行的注释
    // event.target.playVideo();
  }

  // 5. 监听状态改变
  function onPlayerStateChange(event) {
    // event.target 可以拿到当前发生状态改变的那个具体播放器
    if (event.data == YT.PlayerState.PLAYING) {
      console.log('某个视频开始播放了！');
    }
  }
</script>





 */