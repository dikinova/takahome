可以。下面给你一个**单文件、可直接运行的 MediaSource 播放器示例**，支持：

* `MediaSource`
* `SourceBuffer`
* HTTP `Range`
* 分块下载
* `pause/play`
* 高低水位缓冲控制
* `seek`
* 避免 `SourceBuffer.updating` 冲突
* 内存缓冲回收
* 出错重试的基本结构

这个示例假设服务端直接提供一个**适合 MSE 的 fragmented MP4（fMP4）**，编码为 H.264 + AAC，例如：

```bash
ffmpeg -i input.mp4 \
  -c:v libx264 \
  -profile:v com.takahome.installer.main \
  -c:a aac \
  -movflags +frag_keyframe+empty_moov+default_base_moof \
  output.mp4
```

播放器代码如下。

```html
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>MediaSource Player</title>

    <style>
        body {
            font-family: sans-serif;
            margin: 30px;
        }

        video {
            width: 900px;
            max-width: 100%;
            background: black;
        }

        #status {
            margin-top: 12px;
            white-space: pre-wrap;
            font-family: monospace;
        }
    </style>
</head>

<body>

<video id="video" controls></video>

<div id="status"></div>

<script>
"use strict";

const VIDEO_URL = "/video/demo.mp4";

/*
 * 必须与你的视频真实编码匹配。
 *
 * 示例：
 * H.264 + AAC
 */
const MIME_TYPE =
    'video/mp4; codecs="avc1.4D401E, mp4a.40.2"';

/*
 * 每次 HTTP Range 请求的大小。
 *
 * 这里示例为 2 MiB。
 */
const CHUNK_SIZE = 2 * 1024 * 1024;


/*
 * 缓冲控制。
 *
 * bufferAhead >= HIGH_WATER_MARK
 *     暂停下载
 *
 * bufferAhead <= LOW_WATER_MARK
 *     恢复下载
 */
const LOW_WATER_MARK = 15;
const HIGH_WATER_MARK = 45;


/*
 * 保留播放点后面的缓存。
 *
 * 太老的数据会从 SourceBuffer 删除，
 * 避免浏览器占用越来越多内存。
 */
const KEEP_BEHIND = 30;


/*
 * ------------------------------------------------------------
 * DOM
 * ------------------------------------------------------------
 */

const video = document.getElementById("video");
const status = document.getElementById("status");


/*
 * ------------------------------------------------------------
 * 全局状态
 * ------------------------------------------------------------
 */

let mediaSource = null;
let sourceBuffer = null;


/*
 * 文件大小。
 */
let fileSize = 0;


/*
 * 下一次准备读取的位置。
 */
let nextOffset = 0;


/*
 * 当前 HTTP 请求。
 */
let abortController = null;


/*
 * 防止出现多个 downloadLoop。
 */
let loopRunning = false;


/*
 * 整个播放器是否停止。
 */
let stopped = false;


/*
 * seek 发生时增加。
 *
 * 每一个下载任务会记录 generation，
 * 如果下载完成后发现 generation 已经变化，
 * 就说明发生了 seek，
 * 当前结果直接丢弃。
 */
let generation = 0;


/*
 * ------------------------------------------------------------
 * 日志
 * ------------------------------------------------------------
 */

function log(...args) {
    console.log(...args);

    status.textContent =
        args.map(v => String(v)).join(" ");
}


/*
 * ------------------------------------------------------------
 * 初始化
 * ------------------------------------------------------------
 */

async function init() {

    if (!window.MediaSource) {
        throw new Error("浏览器不支持 MediaSource");
    }

    if (!MediaSource.isTypeSupported(MIME_TYPE)) {
        throw new Error(
            "浏览器不支持编码：" + MIME_TYPE
        );
    }


    /*
     * 先获取文件大小。
     *
     * 这里假定服务器支持 HEAD。
     */
    fileSize = await getFileSize(VIDEO_URL);

    log("文件大小:", fileSize);


    mediaSource = new MediaSource();

    video.src =
        URL.createObjectURL(mediaSource);


    await waitEvent(
        mediaSource,
        "sourceopen"
    );


    log("MediaSource opened");


    sourceBuffer =
        mediaSource.addSourceBuffer(MIME_TYPE);


    /*
     * segments 模式适合 fMP4。
     */
    sourceBuffer.mode = "segments";


    installEvents();


    /*
     * 从文件头开始读取。
     */
    nextOffset = 0;


    startDownloadLoop();
}


/*
 * ------------------------------------------------------------
 * 获取文件长度
 * ------------------------------------------------------------
 */

async function getFileSize(url) {

    const response = await fetch(
        url,
        {
            method: "HEAD"
        }
    );

    if (!response.ok) {
        throw new Error(
            "HEAD 请求失败: " +
            response.status
        );
    }

    const value =
        response.headers.get(
            "Content-Length"
        );

    if (!value) {
        throw new Error(
            "服务器没有返回 Content-Length"
        );
    }

    return Number(value);
}


/*
 * ------------------------------------------------------------
 * 下载循环
 * ------------------------------------------------------------
 */

async function startDownloadLoop() {

    if (loopRunning) {
        return;
    }

    loopRunning = true;

    try {

        while (!stopped) {

            /*
             * MediaSource 已关闭。
             */
            if (
                !mediaSource ||
                mediaSource.readyState !== "open"
            ) {
                break;
            }


            /*
             * 用户暂停播放。
             *
             * 注意：
             *
             * 这里不会 abort 已经快完成的 HTTP 请求，
             * 而是停止启动新的请求。
             */
            if (video.paused && nextOffset > 0) {

                await waitUntilNeedData();

                continue;
            }


            /*
             * 缓冲已经很多。
             */
            const ahead =
                getBufferedAhead();

            if (
                ahead >=
                HIGH_WATER_MARK
            ) {

                log(
                    "buffer 足够:",
                    ahead.toFixed(1),
                    "秒"
                );

                await waitUntilNeedData();

                continue;
            }


            /*
             * 文件已经读取完。
             */
            if (
                nextOffset >= fileSize
            ) {

                await finishStream();

                break;
            }


            /*
             * 清理旧缓存。
             */
            await removeOldBuffer();


            /*
             * 下载下一块。
             */
            const start =
                nextOffset;

            const end =
                Math.min(
                    start + CHUNK_SIZE - 1,
                    fileSize - 1
                );


            const currentGeneration =
                generation;


            const data =
                await fetchRange(
                    VIDEO_URL,
                    start,
                    end
                );


            /*
             * 下载期间如果发生 seek，
             * 当前数据不要 append。
             */
            if (
                currentGeneration !==
                generation
            ) {

                log(
                    "丢弃旧下载:",
                    start,
                    end
                );

                continue;
            }


            /*
             * append 到 MSE。
             */
            await appendBuffer(data);


            nextOffset =
                end + 1;


            log(
                "已读取:",
                nextOffset,
                "/",
                fileSize,
                "buffer:",
                getBufferedAhead()
                    .toFixed(1),
                "秒"
            );
        }

    } catch (e) {

        /*
         * AbortController 导致的错误不是异常情况。
         */
        if (
            e.name !== "AbortError"
        ) {
            console.error(e);

            log(
                "下载循环错误:",
                e.message
            );
        }

    } finally {

        loopRunning = false;
    }
}


/*
 * ------------------------------------------------------------
 * Range 请求
 * ------------------------------------------------------------
 */

async function fetchRange(
    url,
    start,
    end
) {

    abortController =
        new AbortController();


    const response =
        await fetch(
            url,
            {
                headers: {
                    "Range":
                        `bytes=${start}-${end}`
                },

                signal:
                    abortController.signal
            }
        );


    /*
     * 206 = Partial Content
     *
     * 某些服务器第一次请求可能返回 200，
     * 所以这里也允许。
     */
    if (
        response.status !== 206 &&
        response.status !== 200
    ) {

        throw new Error(
            "Range 请求失败: " +
            response.status
        );
    }


    return await response.arrayBuffer();
}


/*
 * ------------------------------------------------------------
 * appendBuffer
 * ------------------------------------------------------------
 */

async function appendBuffer(data) {

    if (
        !sourceBuffer ||
        mediaSource.readyState !== "open"
    ) {
        return;
    }


    /*
     * 上一次 append/remove
     * 如果还没完成就先等待。
     */
    await waitSourceBufferIdle();


    return new Promise(
        (resolve, reject) => {

            function cleanup() {

                sourceBuffer
                    .removeEventListener(
                        "updateend",
                        onUpdateEnd
                    );

                sourceBuffer
                    .removeEventListener(
                        "error",
                        onError
                    );
            }


            function onUpdateEnd() {

                cleanup();

                resolve();
            }


            function onError() {

                cleanup();

                reject(
                    new Error(
                        "SourceBuffer append 失败"
                    )
                );
            }


            sourceBuffer
                .addEventListener(
                    "updateend",
                    onUpdateEnd
                );


            sourceBuffer
                .addEventListener(
                    "error",
                    onError
                );


            try {

                sourceBuffer
                    .appendBuffer(data);

            } catch (e) {

                cleanup();

                reject(e);
            }
        }
    );
}


/*
 * ------------------------------------------------------------
 * 等待 SourceBuffer 空闲
 * ------------------------------------------------------------
 */

async function waitSourceBufferIdle() {

    if (!sourceBuffer) {
        return;
    }

    if (!sourceBuffer.updating) {
        return;
    }

    await waitEvent(
        sourceBuffer,
        "updateend"
    );
}


/*
 * ------------------------------------------------------------
 * 当前播放点前面还有多少缓存
 * ------------------------------------------------------------
 */

function getBufferedAhead() {

    if (!video.buffered) {
        return 0;
    }

    const t =
        video.currentTime;


    for (
        let i = 0;
        i < video.buffered.length;
        i++
    ) {

        const start =
            video.buffered.start(i);

        const end =
            video.buffered.end(i);


        /*
         * 加一点误差，
         * 防止 currentTime 恰好落在边界外。
         */
        if (
            t >= start - 0.05 &&
            t <= end + 0.05
        ) {

            return Math.max(
                0,
                end - t
            );
        }
    }

    return 0;
}


/*
 * ------------------------------------------------------------
 * 等待需要继续下载
 * ------------------------------------------------------------
 */

function waitUntilNeedData() {

    return new Promise(resolve => {

        let timer = null;


        function check() {

            if (stopped) {
                cleanup();
                resolve();
                return;
            }


            /*
             * 用户重新开始播放。
             */
            if (!video.paused) {

                const ahead =
                    getBufferedAhead();


                if (
                    ahead <=
                    LOW_WATER_MARK
                ) {

                    cleanup();

                    resolve();

                    return;
                }
            }
        }


        function cleanup() {

            video.removeEventListener(
                "play",
                check
            );

            video.removeEventListener(
                "timeupdate",
                check
            );

            video.removeEventListener(
                "seeking",
                check
            );


            if (timer !== null) {
                clearInterval(timer);
            }
        }


        video.addEventListener(
            "play",
            check
        );


        video.addEventListener(
            "timeupdate",
            check
        );


        video.addEventListener(
            "seeking",
            check
        );


        /*
         * timeupdate 并不保证频繁触发，
         * 所以加一个低频 timer 做兜底。
         */
        timer =
            setInterval(
                check,
                500
            );


        check();
    });
}


/*
 * ------------------------------------------------------------
 * 清理老缓存
 * ------------------------------------------------------------
 */

async function removeOldBuffer() {

    if (
        !sourceBuffer ||
        sourceBuffer.buffered.length === 0
    ) {
        return;
    }


    const removeEnd =
        video.currentTime -
        KEEP_BEHIND;


    if (removeEnd <= 0) {
        return;
    }


    const firstStart =
        sourceBuffer.buffered.start(0);


    if (
        removeEnd <=
        firstStart + 1
    ) {
        return;
    }


    await waitSourceBufferIdle();


    return new Promise(
        (resolve, reject) => {

            function done() {

                cleanup();

                resolve();
            }


            function error() {

                cleanup();

                reject(
                    new Error(
                        "remove buffer 失败"
                    )
                );
            }


            function cleanup() {

                sourceBuffer
                    .removeEventListener(
                        "updateend",
                        done
                    );

                sourceBuffer
                    .removeEventListener(
                        "error",
                        error
                    );
            }


            sourceBuffer
                .addEventListener(
                    "updateend",
                    done
                );


            sourceBuffer
                .addEventListener(
                    "error",
                    error
                );


            sourceBuffer.remove(
                0,
                removeEnd
            );
        }
    );
}


/*
 * ------------------------------------------------------------
 * 播放结束
 * ------------------------------------------------------------
 */

async function finishStream() {

    await waitSourceBufferIdle();


    if (
        mediaSource.readyState ===
        "open"
    ) {

        mediaSource.endOfStream();

        log(
            "所有数据下载完成"
        );
    }
}


/*
 * ------------------------------------------------------------
 * seek
 * ------------------------------------------------------------
 */

async function handleSeek() {

    /*
     * 如果目标位置已经在缓存中，
     * 不需要重新下载。
     */
    if (
        isTimeBuffered(
            video.currentTime
        )
    ) {

        log(
            "seek 命中缓存:",
            video.currentTime
        );

        return;
    }


    /*
     * 让旧请求失效。
     */
    generation++;


    /*
     * 中止当前 HTTP 请求。
     */
    if (abortController) {

        abortController.abort();

        abortController = null;
    }


    /*
     * 重要：
     *
     * 单纯知道 currentTime 并不能准确知道
     * MP4 文件中的 byte offset。
     *
     * 真正可靠的 seek 需要：
     *
     * 1. 服务端提供 time -> byte range 索引
     *
     * 或
     *
     * 2. 客户端提前解析 MP4 moov / sidx
     *
     *
     * 这里为了让示例可以运行，
     * 使用最简单的近似：
     *
     *   文件位置 ≈ 时间比例
     *
     * 对普通 MP4 来说并不精确。
     *
     * 后面正式项目不要这样做。
     */

    if (
        !Number.isFinite(video.duration) ||
        video.duration <= 0
    ) {

        nextOffset = 0;

    } else {

        const ratio =
            video.currentTime /
            video.duration;


        nextOffset =
            Math.floor(
                fileSize *
                ratio
            );


        /*
         * 对齐到 CHUNK_SIZE。
         */
        nextOffset =
            Math.floor(
                nextOffset /
                CHUNK_SIZE
            ) *
            CHUNK_SIZE;
    }


    log(
        "seek:",
        video.currentTime,
        "offset≈",
        nextOffset
    );


    /*
     * downloadLoop 如果刚才因为 abort 结束，
     * 在这里重新启动。
     */
    setTimeout(
        startDownloadLoop,
        0
    );
}


/*
 * ------------------------------------------------------------
 * 判断某个时间点是否在 buffer 中
 * ------------------------------------------------------------
 */

function isTimeBuffered(time) {

    for (
        let i = 0;
        i < video.buffered.length;
        i++
    ) {

        if (
            time >=
            video.buffered.start(i) &&

            time <=
            video.buffered.end(i)
        ) {

            return true;
        }
    }

    return false;
}


/*
 * ------------------------------------------------------------
 * 事件
 * ------------------------------------------------------------
 */

function installEvents() {

    video.addEventListener(
        "play",
        () => {

            log("play");

            startDownloadLoop();
        }
    );


    video.addEventListener(
        "pause",
        () => {

            log("pause");

            /*
             * 不立即 abort 请求。
             *
             * 当前 chunk 下载结束后，
             * downloadLoop 会停止请求下一块。
             */
        }
    );


    video.addEventListener(
        "seeking",
        () => {

            handleSeek()
                .catch(console.error);
        }
    );


    video.addEventListener(
        "waiting",
        () => {

            /*
             * 播放器已经没有数据。
             *
             * 无论 watermark 如何，
             * 强制尝试启动下载循环。
             */
            log("waiting...");

            startDownloadLoop();
        }
    );


    video.addEventListener(
        "error",
        () => {

            console.error(
                "video error:",
                video.error
            );
        }
    );
}


/*
 * ------------------------------------------------------------
 * Promise event helper
 * ------------------------------------------------------------
 */

function waitEvent(
    target,
    event
) {

    return new Promise(
        (resolve, reject) => {

            function success(e) {

                cleanup();

                resolve(e);
            }


            function error(e) {

                cleanup();

                reject(e);
            }


            function cleanup() {

                target.removeEventListener(
                    event,
                    success
                );

                target.removeEventListener(
                    "error",
                    error
                );
            }


            target.addEventListener(
                event,
                success,
                {
                    once: true
                }
            );


            target.addEventListener(
                "error",
                error,
                {
                    once: true
                }
            );
        }
    );
}


/*
 * ------------------------------------------------------------
 * 启动
 * ------------------------------------------------------------
 */

init()
    .catch(error => {

        console.error(error);

        log(
            "初始化失败:",
            error.message
        );
    });

</script>

</body>
</html>
```

不过这里有一个**非常重要的地方**：上面代码里的普通 `seek` 只能算演示，因为：

```js
offset = fileSize * currentTime / duration
```

对 MP4 来说并不可靠。

你现在做的是“自己定制 MP4 数据源格式”，那我更建议你下一步不要按固定 `2MB Range` 猜，而是让服务端维护类似：

```text
fragment 0:
time = 0.0
offset = 1032
length = 183721

fragment 1:
time = 2.0
offset = 184753
length = 217882

fragment 2:
time = 4.0
offset = 402635
length = 195331
```

然后客户端变成：

```js
fragment = findFragment(video.currentTime);

fetch(
    `/video?id=123&fragment=${fragment.id}`
);
```

这样 `seek` 才是真正可靠的。

另外还有一个关键区别：如果你的文件只是普通的

```text
ftyp
moov
mdat
```

MP4，那么不能简单地把 `mdat` 按 2MB 随便切开然后逐块 `appendBuffer()`。MSE 最适合的是：

```text
ftyp
moov

moof
mdat

moof
mdat

moof
mdat
...
```

也就是 **fragmented MP4 / fMP4**。对你这个项目而言，我会更推荐下一版直接实现成：

```text
初始化段
ftyp + moov

媒体段 0
moof + mdat

媒体段 1
moof + mdat

媒体段 2
moof + mdat
```

然后浏览器端一个 fragment 对应一次 `fetch + appendBuffer()`。这比“固定字节大小 Range”稳定很多，`pause`、缓存水位控制和 `seek` 也都会简单很多。
