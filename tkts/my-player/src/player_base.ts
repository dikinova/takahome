
import SparkMD5 from 'spark-md5';

import { MyApp, myapp_curr } from "zkts-shared";
void MyApp;

// ============================================================
// Global type declarations
// ============================================================

// interface AppState {
//     video_encoded: boolean;
//     video_mime: string;
// }

interface UserPasswordRecord {
    hash: string;
    savedAt: number;
}

// interface Window {
//     appState: AppState;
//     ManagedMediaSource?: typeof MediaSource;
// }

// declare const SparkMD5: {
//     hash(value: string): string;
// };

// ============================================================
// Global configuration
// ============================================================

const video_mime_2026a = 'video/mp4; codecs="avc1.42C01E,mp4a.40.2"';
void video_mime_2026a;

const video_mime_audio_a = 'video/mp4; codecs="avc1,mp4a.40.2"';
void video_mime_audio_a;


// export class AppState {
//     video_encoded: boolean = true;
//     video_mime: string = video_mime_2026a;
// }

export class AppState {
    video_encoded: boolean;
    video_mime: string;

    constructor(options: {
        video_encoded?: boolean;
        video_mime?: string;
    }) {
        this.video_encoded = options.video_encoded ?? true;
        this.video_mime = options.video_mime ?? video_mime_2026a;
    }

    /*
js中初始化

const state = new AppState({
    video_encoded: false,
    video_mime: "video/mp4"
});
*/

}


export let appState = new AppState({});


// ============================================================
// App state
// ============================================================

export function setupAppState(cfg: AppState): void {
    appState = cfg;
}

export function appSleep(ms: number): Promise<void> {
    return new Promise(resolve => {
        setTimeout(resolve, ms);
    });
}


// ============================================================
// App state helpers
// ============================================================

export function f_app_video_encoded(): boolean {
    return appState.video_encoded;
}


export function f_app_video_mime(): string {
    return appState.video_mime.trim();
}


export function f_app_image_encoded(): boolean {
    return appState.video_encoded;
}


// ============================================================
// Test memory allocation
// ============================================================



export const getBitDecodeTable = (() => {
    // let table = null;
    let table: Uint8Array | null = null;

    return () => {
        if (table === null) {
            const myapp = myapp_curr();
            table = new Uint8Array(256);

            for (let i = 0; i < 256; i++) {
                let x = i;
                if (true) {
                    x = myapp.video_decode_byte(x);
                }
                table[i] = x;
            }
        }

        return table;
    };
})();

export function allocateTestMemory(
    sizeMB: number = 222
): Uint8Array {
    /*
     * 写入数据，确保这块内存确实被使用。
     *
     * 注意：
     * 这里只保留原 JS 中的行为。
     */

    const buffer = new Uint8Array(
        sizeMB * 1024 * 1024
    );

    buffer.fill(9);

    const maxr = 1000;

    crypto.getRandomValues(
        buffer.subarray(
            0,
            Math.min(buffer.length, maxr)
        )
    );

    return buffer;
}


// ============================================================
// Base64
// ============================================================

function base64Decode(str: string): string {
    return new TextDecoder().decode(
        Uint8Array.from(
            atob(str),
            c => c.charCodeAt(0)
        )
    );
}


// ============================================================
// Custom decode
// ============================================================

function tak_decode(str: string): string {

    if (false) {
        const encoded2 = str
            .trim()
            .replace(/[^\x21-\x7E]/g, "");

        const reversed = Array
            .from(encoded2)
            .reverse()
            .join("");

        const decd = base64Decode(reversed);

        return decd;
    }

    const appc = myapp_curr().appc
    return appc.cutils.decode_myspecial(str)

}

export function decodeBody(): void {
    const encoded = document.body.textContent ?? "";
    document.body.innerHTML = tak_decode(encoded);
}


export function replaceSpecialDivs(): void {
    const divs =
        document.querySelectorAll<HTMLDivElement>(
            "div.myspecial"
        );

    divs.forEach(div => {
        const text = div.textContent ?? "";
        const tt = tak_decode(text);
        div.outerHTML = tt;
    });
}





function arrayDecodeBits(
    data: Uint8Array
): Uint8Array {

    const table = getBitDecodeTable();
    for (let i = 0; i < data.length; i++) {
        data[i] = table[data[i]];
    }

    return data;
}



// ============================================================
// IndexedDB
// ============================================================



function openDatabase(): Promise<IDBDatabase> {

    return new Promise(
        (resolve, reject) => {
            const request =
                indexedDB.open(
                    "my_local_db",
                    1
                );


            request.onupgradeneeded = (): void => {

                const db =
                    request.result;


                if (
                    !db.objectStoreNames.contains(
                        "kv"
                    )
                ) {

                    db.createObjectStore(
                        "kv"
                    );
                }
            };


            request.onsuccess = (): void => {
                resolve(request.result);
            };


            request.onerror = (): void => {
                reject(request.error);
            };
        }
    );
}


function getValue<T = unknown>(
    db: IDBDatabase,
    key: IDBValidKey
): Promise<T | undefined> {

    return new Promise(
        (resolve, reject) => {

            const tx =
                db.transaction(
                    "kv",
                    "readonly"
                );


            const store =
                tx.objectStore("kv");


            const request =
                store.get(key);


            request.onsuccess = (): void => {
                resolve(
                    request.result as T | undefined
                );
            };


            request.onerror = (): void => {
                reject(request.error);
            };
        }
    );
}


function setValue<T>(
    db: IDBDatabase,
    key: IDBValidKey,
    value: T
): Promise<void> {

    return new Promise(
        (resolve, reject) => {

            const tx =
                db.transaction(
                    "kv",
                    "readwrite"
                );


            const store =
                tx.objectStore("kv");


            const request =
                store.put(
                    value,
                    key
                );


            request.onsuccess = (): void => {
                resolve();
            };


            request.onerror = (): void => {
                reject(request.error);
            };
        }
    );
}


// ============================================================
// SHA-256
// ============================================================

void sha256Hex;
async function sha256Hex(
    text: string
): Promise<string> {

    const data =
        new TextEncoder().encode(text);


    const hashBuffer =
        await crypto.subtle.digest(
            "SHA-256",
            data
        );


    const hashArray =
        new Uint8Array(hashBuffer);


    return Array
        .from(
            hashArray,
            b =>
                b
                    .toString(16)
                    .padStart(2, "0")
        )
        .join("");
}

// ============================================================
// Password hash
// ============================================================
void f_pwd_hash
function f_pwd_hash(
    s: string
): string {

    return SparkMD5.hash(s);
}



// ============================================================
// Password check
// ============================================================

export async function checkUserPwd(): Promise<boolean> {

    const appc = myapp_curr().appc
    const invHint = appc.invHint26

    const ukey_name = appc.routes.browser_db_ukey_name// "user_pwd"
    const EXPIRE_SEC = appc.routes.browser_db_ukey_expire// 60 * 60 * 12;


    const EXPIRE_MS = 1000 * EXPIRE_SEC;


    const exp_md5hash_pwdzh =
        "65e9f9f0cc89cb7c600e39de30814ce1";

    const EXPECTED_HASH_sha256_pwdzh =
        "40e98e4aeb7cc0602a0141020ea220e6bcf74a9dfbf225e4a8d02316cc97ca73";
    void EXPECTED_HASH_sha256_pwdzh;

    const EXPECTED_HASH = exp_md5hash_pwdzh;
    void EXPECTED_HASH


    const pwd_prompt = `请输入用户访问数据的提取码[${invHint.hint}]`;


    const db = await openDatabase();

    let cnt = 0;
    while (true) {
        cnt = cnt + 1;
        if (cnt > 3) {
            break;
        }

        const record =
            await getValue<UserPasswordRecord>(
                db,
                ukey_name
            );


        const valid =
            record !== undefined &&
            typeof record.savedAt === "number" &&
            Date.now() - record.savedAt < EXPIRE_MS;


        if (valid) {
            return true;
        }


        const input = prompt(pwd_prompt);


        if (input === null) {
            continue;
        }


        const hashVerify = invHint.verify(input);
        // f_pwd_hash(input);

        const vAlwaysOk = false;

        if (
            vAlwaysOk || hashVerify
            // hashHex === EXPECTED_HASH
        ) {

            await setValue(
                db,
                ukey_name,
                {
                    hash: invHint.hash,
                    savedAt: Date.now()
                } satisfies UserPasswordRecord
            );


            return true;
        }


        alert("输入错误，请重新输入。");
    }

    alert("输入密码错误过多次数");

    return false;
}


// ============================================================
// Video poster
// ============================================================

/*
我网页中的图片webp都是自定义格式（字节内的bit reversal）采用如下函数对页面所有video poster重新进行设置和获取数据。
似乎只有第一个video是有效的 后续的都失败了 不知什么原因
*/

export async function fixVideoPoster(): Promise<void> {

    const myapp = myapp_curr();
    const appCommon = myapp.appCommon();
    const appc = myapp.appc;

    const PRE = "TAK";
    const videos = Array.from(
        //这种匹配是忽略大小写的 id可能在html中生成小写？
        document.querySelectorAll<HTMLVideoElement>(
            `video[id^="${PRE}" i]`
        )
    )
    .filter(video => {
        return appc.check_tag_load_image(video.id);
    })
    /*
    仅仅取一部分？前面50个？是考虑的性能吗？
    暂时放开限制。
    */
    .slice(0, 5000);//

    for (const video of videos) {
        const tagid = video.id
        const vid = appCommon.get_yid_from_tagId(tagid);
        let url = appCommon.routes.yv_image_url_public(vid)
        const posterUrl = url;//video.poster;

        try {

            const response = await fetch(posterUrl);
            if (!response.ok) {
                throw new Error(
                    `err60841 Failed to fetch poster: ${response.status} ${response.statusText}`
                );
            }

            const arrayBuffer =
                await response.arrayBuffer();

            const data = new Uint8Array(arrayBuffer);

            if (f_app_image_encoded()) {
                // 对每一个 byte 做 bit reversal
                arrayDecodeBits(data);
            }


            const blob =
                new Blob(
                    [data],
                    {
                        type: "image/webp"
                    }
                );


            const blobUrl = URL.createObjectURL(blob);

            video.poster = blobUrl;

            // return blobUrl;

        } catch (error: unknown) {
            console.error(
                "Failed to fix poster:",
                error
            );
        }

    }

}


