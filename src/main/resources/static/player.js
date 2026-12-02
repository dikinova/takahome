

const video = document.getElementById("video");

if (!window.MediaSource) {
    alert("浏览器不支持 MediaSource");
    throw new Error("MediaSource not supported");
}

const mediaSource = new MediaSource();

video.src = URL.createObjectURL(mediaSource);

mediaSource.addEventListener("sourceopen", async () => {

    /*
     * H.264 + AAC
     *
     * 具体 codec 字符串必须与你的视频实际编码匹配。
     */
    const mime = 'video/mp4; codecs="avc1.640028,mp4a.40.2"';

    if (!MediaSource.isTypeSupported(mime)) {
        console.error("浏览器不支持:", mime);
        return;
    }

    const sourceBuffer = mediaSource.addSourceBuffer(mime);

    try {
        await streamVideo(sourceBuffer);

        if (mediaSource.readyState === "open") {
            mediaSource.endOfStream();
        }

    } catch (e) {
        console.error("播放失败:", e);

        if (mediaSource.readyState === "open") {
            mediaSource.endOfStream("network");
        }
    }
});


async function streamVideo(sourceBuffer) {

    const response = await fetch("./video.mp4");

    if (!response.ok) {
        throw new Error(
            `HTTP error: ${response.status}`
        );
    }

    if (!response.body) {
        throw new Error("ReadableStream not supported");
    }

    const reader = response.body.getReader();

    while (true) {

        const {
            done,
            value
        } = await reader.read();

        if (done) {
            break;
        }




        /*
         * value 是 Uint8Array
         *
         * 这里直接交给 MediaSource。
         */
        await appendBuffer(
            sourceBuffer,
            value
        );
    }
}


function appendBuffer(sourceBuffer, data) {

    return new Promise((resolve, reject) => {

        const onUpdateEnd = () => {
            cleanup();
            resolve();
        };

        const onError = (event) => {
            cleanup();
            reject(event);
        };

        function cleanup() {
            sourceBuffer.removeEventListener(
                "updateend",
                onUpdateEnd
            );

            sourceBuffer.removeEventListener(
                "error",
                onError
            );
        }

        sourceBuffer.addEventListener(
            "updateend",
            onUpdateEnd
        );

        sourceBuffer.addEventListener(
            "error",
            onError
        );

        sourceBuffer.appendBuffer(data);
    });
}

