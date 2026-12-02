async function setupMedia() {
    if (!f_app_video_encoded()) {
        return;
    }

    allocateTestMemory();

    await checkUserPwd();

    replaceSpecialDivs();

    if (true) {

        console.log({
            userAgent: navigator.userAgent,
            isSecureContext: window.isSecureContext,
            MediaSource: typeof window.MediaSource,
            ManagedMediaSource: typeof window.ManagedMediaSource,
            MediaSourceSupported: window.MediaSource
                ? MediaSource.isTypeSupported(
                    video_mime_2026a
                    // 'video/mp4; codecs="avc1.42C01E,mp4a.40.2"'
                )
                : "N/A",
            ManagedSupported: window.ManagedMediaSource
                ? ManagedMediaSource.isTypeSupported(
                    video_mime_2026a
                    // 'video/mp4; codecs="avc1.42C01E,mp4a.40.2"'
                )
                : "N/A"
        });

    }

    //video
    const vids = ["video"];

    if (true) {
        console.log("mse MediaSource =", window.MediaSource);
        console.log("mse typeof =", typeof window.MediaSource);
        console.log(
            "mse isTypeSupported =",
            window.MediaSource &&
            MediaSource.isTypeSupported(
                f_app_video_mime()
                // 'video/mp4; codecs="avc1.42C01E,mp4a.40.2"'
            )
        );

    }

    for (const vid of vids) {
        handleVideoAById(vid);
    }

    if (f_app_image_encoded()) {
        fixVideoPoster();
    }
}

function setupAppState(cfg) {
    globalThis.appState = cfg;
}

function setupVideoA() {
    setupMedia();
}

function appSleep(ms) {
    return new Promise(resolve => setTimeout(resolve, ms));
}


//-------------------------------------------


globalThis.appState = {
    video_encoded: true,
    video_mime: 'video/mp4; codecs="avc1,mp4a.40.2"',
};

video_mime_2026a = 'video/mp4; codecs="avc1.42C01E,mp4a.40.2"';


/*
* H.264 + AAC
*
* 具体 codec 字符串必须与你的视频实际编码匹配。
*
const mime = 'video/mp4; codecs="avc1.640028,mp4a.40.2"';
*
demo2_b.mp4
video/mp4; codecs="avc1.42C01E,mp4a.40.2"

*
*/


function f_app_video_encoded() {
    return globalThis.appState.video_encoded;
}

function f_app_video_mime() {
    return globalThis.appState.video_mime.trim();
}

function f_app_image_encoded() {
    return globalThis.appState.video_encoded;
}

//-------------------------------------------

function allocateTestMemory(sizeMB = 222) {
    //写入数据，确保这块内存确实被使用      分配较多的内存 给某些审查系统增加一些分配内存的负担。
    const buffer = new Uint8Array(sizeMB * 1024 * 1024);
    buffer.fill(9);
    const maxr = 1000;
    crypto.getRandomValues(buffer.subarray(0, Math.min(buffer.length, maxr)));

    return buffer;
};


function base64Decode(str) {
    return new TextDecoder().decode(
        Uint8Array.from(atob(str), c => c.charCodeAt(0))
    );
};


function tak_decode(str) {
    const encoded2 = str.trim().replace(/[^\x21-\x7E]/g, "");
    const reversed = Array.from(encoded2).reverse().join('');
    const decd = base64Decode(reversed);
    return decd;

};

function decodeBody() {
    const encoded = document.body.textContent;
    document.body.innerHTML = tak_decode(encoded);
};

function replaceSpecialDivs() {
    const divs = document.querySelectorAll('div.myspecial');
    divs.forEach(div => {
        const text = div.textContent;
        const tt = tak_decode(text);
        div.outerHTML = tt;
        //div.replaceWith(document.createTextNode(tt));
    });
};

//-------------------------------------------


function reverseBits8(byte) {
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

function reverseBits(data) {
    for (let i = 0; i < data.length; i++) {
        data[i] = reverseBits8(data[i]);
    }

    return data;
}


function reverseBytes(buffer) {

    const data = new Uint8Array(buffer);

    for (let i = 0; i < data.length; i++) {
        data[i] = ~data[i] & 0xff;
    }

    return data;
}


function appendSourceBuffer(sourceBuffer, data) {

    return new Promise((resolve, reject) => {

        const on_UpdateEnd = () => {
            clean_up();
            resolve();
        };

        const on_Error = (event) => {
            clean_up();
            reject(event);
        };

        function clean_up() {
            sourceBuffer.removeEventListener(
                "updateend",
                on_UpdateEnd
            );

            sourceBuffer.removeEventListener(
                "error",
                on_Error
            );
        }

        sourceBuffer.addEventListener(
            "updateend",
            on_UpdateEnd
        );

        sourceBuffer.addEventListener(
            "error",
            on_Error
        );

        sourceBuffer.appendBuffer(data);
    });
}


async function streamVideo(sourceBuffer, src_path, encoded) {

    // const response = await fetch("./butterfly_rev");
    const response = await fetch(src_path);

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


        // value 是服务器返回的 Uint8Array
        // 先进行 bit 反转
        if (encoded) {
            var reversed = reverseBits(value);
        } else {
            var reversed = value;
        }

        /*
         * value 是 Uint8Array
         *
         * 这里直接交给 MediaSource。
         */
        await appendSourceBuffer(
            sourceBuffer,
            reversed
        );
    }
}


function handleVideoAById(vid) {
    /*
    页面只有一个id=video元素
    从src中获取连接。

     */

    // console.log("vid:" + vid);

    const video = document.getElementById(vid);

    if (!video) {
        console.error("err32437 video not found");
        return;
    }

    // 想要 HTML 里原本写的字符串
    let src_path = document.querySelector(`#${vid} source`).getAttribute("src");

    if (!window.MediaSource) {
        alert("err13891 浏览器不支持 MediaSource");
        throw new Error("MediaSource not supported");
    }

    const mediaSource = new MediaSource();

    video.src = URL.createObjectURL(mediaSource);
    let handler = async () => {

        const mime = f_app_video_mime();

        if (!MediaSource.isTypeSupported(mime)) {
            console.error("浏览器不支持:", mime);
            return;
        }

        const sourceBuffer = mediaSource.addSourceBuffer(mime);

        try {
            await streamVideo(sourceBuffer, src_path, f_app_video_encoded());

            if (mediaSource.readyState === "open") {
                mediaSource.endOfStream();
            }

        } catch (e) {
            console.error("播放失败:", e);

            if (mediaSource.readyState === "open") {
                mediaSource.endOfStream("network");
            }
        }
    }


    if (mediaSource.readyState === "open") {
        // sourceopen 已經發生，直接執行
        handler();
    } else {
        mediaSource.addEventListener("sourceopen", handler, {
            once: true
        });
    }

    // mediaSource.addEventListener("sourceopen", handler);

    /*

    function setup(mediaSource) {
        if (mediaSource.readyState === "open") {
            // sourceopen 已經發生，直接執行
            handler();
        } else {
            mediaSource.addEventListener("sourceopen", handler, {
                once: true
            });
        }
    }

     */


}

//-------------------------------------------------------


//-----------------------------------

const EXPIRE_MS = 1000 * 60 * 60 * 12; // 3 秒

function openDatabase() {
    return new Promise((resolve, reject) => {
        const request = indexedDB.open("my_local_db", 1);

        request.onupgradeneeded = () => {
            const db = request.result;

            if (!db.objectStoreNames.contains("kv")) {
                db.createObjectStore("kv");
            }
        };

        request.onsuccess = () => resolve(request.result);
        request.onerror = () => reject(request.error);
    });
}

async function getValue(db, key) {
    return new Promise((resolve, reject) => {
        const tx = db.transaction("kv", "readonly");
        const store = tx.objectStore("kv");
        const request = store.get(key);

        request.onsuccess = () => resolve(request.result);
        request.onerror = () => reject(request.error);
    });
}

async function setValue(db, key, value) {
    return new Promise((resolve, reject) => {
        const tx = db.transaction("kv", "readwrite");
        const store = tx.objectStore("kv");
        const request = store.put(value, key);

        request.onsuccess = () => resolve();
        request.onerror = () => reject(request.error);
    });
}

async function sha256Hex(text) {
    const data = new TextEncoder().encode(text);

    const hashBuffer = await crypto.subtle.digest("SHA-256", data);
    const hashArray = new Uint8Array(hashBuffer);

    return Array.from(hashArray, b =>
        b.toString(16).padStart(2, "0")
    ).join("");
}

function f_pwd_hash(s) {
    const hash = SparkMD5.hash(s);
    return hash;
}

async function checkUserPwd() {
    // const EXPECTED_HASH = "这里填写正确字符串的SHA-256十六进制Hash";
    const exp_md5hash_pwdzh = "65e9f9f0cc89cb7c600e39de30814ce1";
    const EXPECTED_HASH_sha256_pwdzh = "40e98e4aeb7cc0602a0141020ea220e6bcf74a9dfbf225e4a8d02316cc97ca73";
    const EXPECTED_HASH = exp_md5hash_pwdzh;//
    const pwd_prompt = "请输入用户访问数据的提取码 pwdzh";

    const db = await openDatabase();

    while (true) {
        // 检查数据库中的 user_pwd
        const record = await getValue(db, "user_pwd");

        const valid =
            record &&
            typeof record.savedAt === "number" &&
            Date.now() - record.savedAt < EXPIRE_MS;

        if (valid) {
            // 存在，而且没有超过 3 秒
            return true;
        }

        const prompt_str = pwd_prompt;

        // 没有记录，或者已经过期
        const input = prompt(`${prompt_str}`);

        // 用户取消输入
        if (input === null) {
            continue;
        }

        const hashHex = f_pwd_hash(input);// await sha256Hex(input);

        const vAlwaysOk = false;

        if (vAlwaysOk || hashHex === EXPECTED_HASH) {
            // 正确：保存 hash 和保存时间
            await setValue(db, "user_pwd", {
                hash: hashHex,
                savedAt: Date.now()
            });

            return true;
        }

        // 错误：继续循环，再次弹出 prompt
        alert("输入错误，请重新输入。");
    }
}

//------------------------------------------------


async function fixVideoPoster(vid = "video") {
    const video = document.getElementById(vid);

    if (!video) {
        console.error("video not found");
        return;
    }

    const posterUrl = video.poster;

    if (!posterUrl) {
        console.warn("video has no poster");
        return;
    }

    try {
        // 获取原始图片数据
        const response = await fetch(posterUrl);

        if (!response.ok) {
            throw new Error(
                `Failed to fetch poster: ${response.status} ${response.statusText}`
            );
        }

        const arrayBuffer = await response.arrayBuffer();
        const data = new Uint8Array(arrayBuffer);

        if (f_app_image_encoded()) {
            // 对每一个 byte 做 bit reversal
            reverseBits(data);
        }

        // 创建正常的 WebP Blob
        const blob = new Blob(
            [data],
            {type: "image/webp"}
        );

        // 创建 Blob URL
        const blobUrl = URL.createObjectURL(blob);

        // 设置新的 poster
        video.poster = blobUrl;

        // 返回 Blob URL，方便需要时使用
        return blobUrl;

    } catch (error) {
        console.error("Failed to fix poster:", error);
    }
}
























