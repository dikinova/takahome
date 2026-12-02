
// ============================================================
// Byte inversion
// ============================================================

import { f_app_video_encoded, f_app_video_mime } from "./player_base";

void reverseBytes;
function reverseBytes(
    buffer: ArrayBuffer
): Uint8Array {

    const data = new Uint8Array(buffer);

    for (let i = 0; i < data.length; i++) {
        data[i] = ~data[i] & 0xff;
    }

    return data;
}

// ============================================================
// Bit reversal
// ============================================================
void reverseBits8
function reverseBits8(byte: number): number {
    return (
        ((byte & 0x01) << 7) |
        ((byte & 0x02) << 5) |
        ((byte & 0x04) << 3) |
        ((byte & 0x08) << 1) |
        ((byte & 0x10) >> 1) |
        ((byte & 0x20) >> 3) |
        ((byte & 0x40) >> 5) |
        ((byte & 0x80) >> 7)
    );
}


// ============================================================
// Video handler
// ============================================================
void handleVideoAById
function handleVideoAById(
    vid: string
): void {

    /*
     * 页面只有一个 id=video 元素。
     * 从 source 中获取 URL。
     */

    const video =
        document.getElementById(vid);

    if (!(video instanceof HTMLVideoElement)) {
        console.error(
            "err32437 video not found"
        );

        return;
    }


    const source =
        video.querySelector("source");

    if (!source) {
        console.error(
            "video source not found"
        );

        return;
    }


    const srcPath =
        source.getAttribute("src");

    if (!srcPath) {
        console.error(
            "video source src not found"
        );

        return;
    }


    if (!window.MediaSource) {
        alert(
            "err13891 浏览器不支持 MediaSource"
        );

        throw new Error(
            "MediaSource not supported"
        );
    }


    const mediaSource =
        new MediaSource();


    video.src =
        URL.createObjectURL(mediaSource);


    const handler = async (): Promise<void> => {

        const mime =
            f_app_video_mime();


        if (!MediaSource.isTypeSupported(mime)) {
            console.error(
                "浏览器不支持:",
                mime
            );

            return;
        }


        const sourceBuffer =
            mediaSource.addSourceBuffer(mime);


        try {

            await streamVideo(
                sourceBuffer,
                srcPath,
                f_app_video_encoded()
            );


            if (
                mediaSource.readyState === "open"
            ) {
                mediaSource.endOfStream();
            }

        } catch (e: unknown) {

            console.error(
                "播放失败:",
                e
            );


            if (
                mediaSource.readyState === "open"
            ) {
                mediaSource.endOfStream(
                    "network"
                );
            }
        }
    };


    if (
        mediaSource.readyState === "open"
    ) {

        handler();

    } else {

        mediaSource.addEventListener(
            "sourceopen",
            () => {
                void handler();
            },
            {
                once: true
            }
        );
    }
}







// ============================================================
// Stream video
// ============================================================

async function streamVideo(
    sourceBuffer: SourceBuffer,
    srcPath: string,
    encoded: boolean
): Promise<void> {
    void sourceBuffer;

    const response = await fetch(srcPath);

    if (!response.ok) {
        throw new Error(
            `HTTP error: ${response.status}`
        );
    }

    if (!response.body) {
        throw new Error(
            "ReadableStream not supported"
        );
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

        if (!value) {
            continue;
        }

        /*
         * value 是服务器返回的 Uint8Array。
         *
         * 如果数据经过 bit reversal，
         * 这里先恢复成正常的 MP4/fMP4 数据。
         */

        const reversed: Uint8Array = encoded
            ? arrayDecodeBits(value)
            : value;
        void reversed;

        throw new Error("err62792 unsupported");

        // await appendSourceBuffer(
        //     sourceBuffer,
        //     reversed
        // );
    }
}




function arrayDecodeBits(value: Uint8Array): Uint8Array {
    void value;
    throw new Error("Function not implemented.");
}



// ============================================================
// SourceBuffer helper
// ============================================================
void appendSourceBuffer
function appendSourceBuffer(
    sourceBuffer: SourceBuffer,
    data: BufferSource
): Promise<void> {

    return new Promise((resolve, reject) => {

        const onUpdateEnd = (): void => {
            cleanUp();
            resolve();
        };


        const onError = (event: Event): void => {
            cleanUp();
            reject(event);
        };


        function cleanUp(): void {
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



